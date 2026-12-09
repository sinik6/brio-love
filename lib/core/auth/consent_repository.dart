import 'package:drift/drift.dart';
import 'package:uuid/uuid.dart';

import '../database/encrypted_database.dart';

/// Repositório de consentimento específico e destacado para dados sensíveis
/// de saúde e vida sexual (LGPD Lei 13.709/2018, Art. 5º, II e Art. 11).
class ConsentRepository {
  ConsentRepository(this._db, {Uuid? uuid}) : _uuid = uuid ?? const Uuid();

  static const String currentConsentVersion = '1.0.0';
  static const String healthAndSexualScope = 'saude_vida_sexual_art11';

  final AppDatabase _db;
  final Uuid _uuid;

  Future<LocalConsent> recordConsent({
    required String userId,
    String versao = currentConsentVersion,
    String escopo = healthAndSexualScope,
    DateTime? acceptedAt,
  }) async {
    final now = acceptedAt ?? DateTime.now().toUtc();
    final id = _uuid.v4();

    await _db.into(_db.localConsents).insert(
          LocalConsentsCompanion.insert(
            id: id,
            userId: userId,
            versao: versao,
            escopo: escopo,
            aceitoEm: now,
            createdAt: Value(now),
            updatedAt: Value(now),
          ),
        );

    return (_db.select(_db.localConsents)..where((t) => t.id.equals(id)))
        .getSingle();
  }

  Future<bool> hasValidConsent({
    required String userId,
    String requiredVersion = currentConsentVersion,
    String requiredScope = healthAndSexualScope,
  }) async {
    final query = _db.select(_db.localConsents)
      ..where(
        (t) =>
            t.userId.equals(userId) &
            t.versao.equals(requiredVersion) &
            t.escopo.equals(requiredScope) &
            t.deletedAt.isNull(),
      );
    final rows = await query.get();
    return rows.isNotEmpty;
  }
}
