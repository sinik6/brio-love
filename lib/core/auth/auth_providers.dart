import 'package:drift/drift.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:uuid/uuid.dart';

import '../database/encrypted_database.dart';
import 'age_gate.dart';
import 'consent_repository.dart';

enum UserProfileRole {
  titular('titular', 'Titular'),
  parceiro('parceiro', 'Parceiro(a)');

  const UserProfileRole(this.dbValue, this.label);
  final String dbValue;
  final String label;

  static UserProfileRole fromDb(String value) {
    return value == 'parceiro'
        ? UserProfileRole.parceiro
        : UserProfileRole.titular;
  }
}

class OnboardingException implements Exception {
  const OnboardingException(this.message);
  final String message;

  @override
  String toString() => message;
}

class SessionState {
  const SessionState({
    required this.isLoading,
    this.user,
    this.hasConsent = false,
  });

  final bool isLoading;
  final LocalUser? user;
  final bool hasConsent;

  bool get isAuthenticated => user != null && hasConsent;
}

final appDatabaseProvider = Provider<AppDatabase>((ref) {
  throw UnimplementedError(
    'appDatabaseProvider deve ser sobrescrito com o banco SQLCipher no main().',
  );
});

final consentRepositoryProvider = Provider<ConsentRepository>((ref) {
  return ConsentRepository(ref.watch(appDatabaseProvider));
});

final sessionProvider =
    AsyncNotifierProvider<SessionController, SessionState>(
  SessionController.new,
);

class SessionController extends AsyncNotifier<SessionState> {
  static const _uuid = Uuid();

  @override
  Future<SessionState> build() async {
    final db = ref.watch(appDatabaseProvider);
    final consentRepo = ref.watch(consentRepositoryProvider);

    final users = await (db.select(db.localUsers)
          ..where((t) => t.deletedAt.isNull())
          ..limit(1))
        .get();

    if (users.isEmpty) {
      return const SessionState(isLoading: false);
    }

    final user = users.first;
    final hasConsent = await consentRepo.hasValidConsent(userId: user.id);
    return SessionState(
      isLoading: false,
      user: user,
      hasConsent: hasConsent,
    );
  }

  /// RF01 + Constituição 3 e 6: valida maioridade 18+, consentimento LGPD Art. 11
  /// e persiste perfil localmente no banco cifrado SQLCipher.
  Future<void> completeOnboarding({
    required String nome,
    required String email,
    required DateTime birthDate,
    required UserProfileRole role,
    required bool lgpdConsentAccepted,
  }) async {
    final trimmedName = nome.trim();
    final trimmedEmail = email.trim().toLowerCase();

    if (trimmedName.isEmpty) {
      throw const OnboardingException('Informe como você gostaria de ser chamado(a).');
    }
    if (!trimmedEmail.contains('@') || !trimmedEmail.contains('.')) {
      throw const OnboardingException('Informe um e-mail válido.');
    }
    if (!AgeGate.isAdult(birthDate)) {
      throw const OnboardingException(
        'O Ciclo a Dois é restrito a pessoas maiores de 18 anos.',
      );
    }
    if (!lgpdConsentAccepted) {
      throw const OnboardingException(
        'É necessário aceitar o consentimento destacado da LGPD para dados de saúde e vida sexual.',
      );
    }

    final db = ref.read(appDatabaseProvider);
    final consentRepo = ref.read(consentRepositoryProvider);
    final now = DateTime.now().toUtc();
    final userId = _uuid.v4();

    await db.transaction(() async {
      await db.into(db.localUsers).insert(
            LocalUsersCompanion.insert(
              id: userId,
              nome: trimmedName,
              email: trimmedEmail,
              nascimento: birthDate,
              perfil: role.dbValue,
              modoDiscreto: const Value(true),
              createdAt: Value(now),
              updatedAt: Value(now),
            ),
          );

      await consentRepo.recordConsent(
        userId: userId,
        acceptedAt: now,
      );
    });

    final createdUser = await (db.select(db.localUsers)
          ..where((t) => t.id.equals(userId)))
        .getSingle();

    state = AsyncData(
      SessionState(
        isLoading: false,
        user: createdUser,
        hasConsent: true,
      ),
    );
  }
}
