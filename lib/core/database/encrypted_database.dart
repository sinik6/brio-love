import 'dart:io';

import 'package:drift/drift.dart';
import 'package:drift/native.dart';

import '../security/key_manager.dart';

part 'encrypted_database.g.dart';

// -----------------------------------------------------------------------------
// Tabelas locais cifradas (SQLCipher) — espelho offline-first de SPEC.md Seção 2
// -----------------------------------------------------------------------------

class LocalUsers extends Table {
  TextColumn get id => text()();
  TextColumn get nome => text().withLength(min: 1, max: 120)();
  TextColumn get email => text().withLength(min: 3, max: 255)();
  DateTimeColumn get nascimento => dateTime()();
  TextColumn get perfil => text()(); // 'titular' | 'parceiro'
  BoolColumn get modoDiscreto => boolean().withDefault(const Constant(true))();
  DateTimeColumn get createdAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get updatedAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get deletedAt => dateTime().nullable()();

  @override
  Set<Column> get primaryKey => {id};
}

class LocalConsents extends Table {
  TextColumn get id => text()();
  TextColumn get userId => text()();
  TextColumn get versao => text()();
  TextColumn get escopo => text()();
  DateTimeColumn get aceitoEm => dateTime()();
  DateTimeColumn get createdAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get updatedAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get deletedAt => dateTime().nullable()();

  @override
  Set<Column> get primaryKey => {id};
}

class LocalCoupleLinks extends Table {
  TextColumn get id => text()();
  TextColumn get ownerId => text()();
  TextColumn get partnerId => text()();
  TextColumn get status => text().withDefault(const Constant('active'))();
  DateTimeColumn get pausedAt => dateTime().nullable()();
  DateTimeColumn get createdAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get updatedAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get deletedAt => dateTime().nullable()();

  @override
  Set<Column> get primaryKey => {id};
}

class LocalSharePermissions extends Table {
  TextColumn get linkId => text()();
  TextColumn get categoria => text()();
  BoolColumn get liberado => boolean().withDefault(const Constant(false))();
  DateTimeColumn get updatedAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get deletedAt => dateTime().nullable()();

  @override
  Set<Column> get primaryKey => {linkId, categoria};
}

class LocalCycles extends Table {
  TextColumn get id => text()();
  TextColumn get ownerId => text()();
  DateTimeColumn get inicio => dateTime()();
  DateTimeColumn get fim => dateTime().nullable()();
  TextColumn get fluxoMedio => text().nullable()();
  TextColumn get cor => text().nullable()();
  BoolColumn get coagulos => boolean().nullable()();
  DateTimeColumn get createdAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get updatedAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get deletedAt => dateTime().nullable()();

  @override
  Set<Column> get primaryKey => {id};
}

class LocalContraceptives extends Table {
  TextColumn get id => text()();
  TextColumn get ownerId => text()();
  TextColumn get tipo => text()();
  BoolColumn get suprimeOvulacao =>
      boolean().withDefault(const Constant(false))();
  DateTimeColumn get inicio => dateTime()();
  DateTimeColumn get fim => dateTime().nullable()();
  DateTimeColumn get createdAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get updatedAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get deletedAt => dateTime().nullable()();

  @override
  Set<Column> get primaryKey => {id};
}

class LocalDailyLogs extends Table {
  TextColumn get id => text()();
  TextColumn get ownerId => text()();
  DateTimeColumn get data => dateTime()();
  TextColumn get humorJson => text().withDefault(const Constant('[]'))();
  IntColumn get humorIntensidade => integer().nullable()();
  TextColumn get doresJson => text().withDefault(const Constant('{}'))();
  TextColumn get sensacoesJson => text().withDefault(const Constant('[]'))();
  TextColumn get desejo => text().nullable()();
  TextColumn get vontadesJson => text().withDefault(const Constant('[]'))();
  RealColumn get tempBasal => real().nullable()();
  TextColumn get testeLh => text().nullable()();
  RealColumn get pesoKg => real().nullable()();
  TextColumn get medicamentosJson => text().withDefault(const Constant('[]'))();
  DateTimeColumn get createdAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get updatedAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get deletedAt => dateTime().nullable()();

  @override
  Set<Column> get primaryKey => {id};
}

class LocalPrivateNotes extends Table {
  TextColumn get id => text()();
  TextColumn get ownerId => text()();
  DateTimeColumn get data => dateTime()();
  TextColumn get texto => text()();
  BoolColumn get compartilhada =>
      boolean().withDefault(const Constant(false))();
  DateTimeColumn get createdAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get updatedAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get deletedAt => dateTime().nullable()();

  @override
  Set<Column> get primaryKey => {id};
}

/// Fila persistente de sincronização offline com idempotência por UUID (CA04).
class LocalSyncOutbox extends Table {
  TextColumn get mutationId => text()();
  TextColumn get entity => text()();
  TextColumn get entityId => text()();
  TextColumn get operation => text()(); // 'upsert' | 'delete'
  TextColumn get payloadJson => text()();
  DateTimeColumn get clientUpdatedAt => dateTime()();
  IntColumn get retryCount => integer().withDefault(const Constant(0))();
  TextColumn get lastError => text().nullable()();

  @override
  Set<Column> get primaryKey => {mutationId};
}

@DriftDatabase(
  tables: [
    LocalUsers,
    LocalConsents,
    LocalCoupleLinks,
    LocalSharePermissions,
    LocalCycles,
    LocalContraceptives,
    LocalDailyLogs,
    LocalPrivateNotes,
    LocalSyncOutbox,
  ],
)
class AppDatabase extends _$AppDatabase {
  AppDatabase(super.e);

  @override
  int get schemaVersion => 1;

  /// Abre banco local cifrado em repouso com SQLCipher (AES-256).
  /// SQLCipher é empacotado automaticamente via Dart Native Assets (`hooks.user_defines.sqlite3.source: sqlcipher`).
  /// Lança [StateError] se SQLCipher não estiver ativo ou se a chave for inválida.
  static AppDatabase openEncrypted({
    required File file,
    required String hexKey256,
  }) {
    if (!DatabaseKeyManager.isValidHex256Key(hexKey256)) {
      throw ArgumentError.value(
        'REDACTED',
        'hexKey256',
        'Chave SQLCipher deve possuir exatamente 64 caracteres hexadecimais (256 bits).',
      );
    }

    final executor = NativeDatabase(
      file,
      setup: (rawDb) {
        final cipherVersion = rawDb.select('PRAGMA cipher_version;');
        if (cipherVersion.isEmpty ||
            (cipherVersion.first.values.first?.toString().isEmpty ?? true)) {
          throw StateError(
            'SQLCipher não está carregado. Recusando abrir banco sem criptografia.',
          );
        }

        rawDb.execute("PRAGMA key = \"x'$hexKey256'\";");
        rawDb.execute('PRAGMA cipher_compatibility = 4;');
        rawDb.execute('PRAGMA foreign_keys = ON;');

        // Valida imediatamente a chave contra o cabeçalho cifrado do arquivo.
        rawDb.select('SELECT count(*) FROM sqlite_master;');
      },
    );

    return AppDatabase(executor);
  }
}
