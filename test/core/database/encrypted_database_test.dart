import 'dart:convert';
import 'dart:io';

import 'package:brio_love/core/database/encrypted_database.dart';
import 'package:brio_love/core/security/key_manager.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:path/path.dart' as p;

void main() {
  group('AppDatabase SQLCipher AES-256 (T1 Base — Dados Locais Cifrados)', () {
    late Directory tempDir;

    setUp(() {
      tempDir = Directory.systemTemp.createTempSync('brio_sqlcipher_test_');
    });

    tearDown(() {
      if (tempDir.existsSync()) {
        tempDir.deleteSync(recursive: true);
      }
    });

    test('cifra arquivo em disco sem vazar texto plano e recusa chave inválida',
        () async {
      final dbFile = File(p.join(tempDir.path, 'vault.sqlcipher'));
      final validKey = DatabaseKeyManager.generateHex256Key();
      final wrongKey = DatabaseKeyManager.generateHex256Key();
      const sensitiveText = 'NOTA_CLINICA_ULTRA_SENSIVEL_COLICA_INTENSIDADE_8';

      // 1. Grava dado sensível no banco cifrado
      final db = AppDatabase.openEncrypted(file: dbFile, hexKey256: validKey);
      await db.into(db.localPrivateNotes).insert(
            LocalPrivateNotesCompanion.insert(
              id: '00000000-0000-4000-8000-000000000010',
              ownerId: '00000000-0000-4000-8000-000000000001',
              data: DateTime.utc(2026, 12, 8),
              texto: sensitiveText,
            ),
          );
      await db.close();

      // 2. Audita bytes brutos no disco: não pode ter header SQLite em texto claro nem o conteúdo
      final rawBytes = dbFile.readAsBytesSync();
      final rawLatin1 = latin1.decode(rawBytes, allowInvalid: true);
      expect(rawLatin1.startsWith('SQLite format 3'), isFalse);
      expect(rawLatin1.contains(sensitiveText), isFalse);

      // 3. Reabrir com chave incorreta deve falhar
      final wrongDb =
          AppDatabase.openEncrypted(file: dbFile, hexKey256: wrongKey);
      await expectLater(
        wrongDb.select(wrongDb.localPrivateNotes).get(),
        throwsA(anything),
      );
      await wrongDb.close();

      // 4. Reabrir com a chave correta recupera o dado intacto
      final reopened =
          AppDatabase.openEncrypted(file: dbFile, hexKey256: validKey);
      final notes = await reopened.select(reopened.localPrivateNotes).get();
      expect(notes, hasLength(1));
      expect(notes.first.texto, equals(sensitiveText));
      expect(notes.first.compartilhada, isFalse);
      await reopened.close();
    });

    test('rejeita chave fora do formato hexadecimal de 256 bits', () {
      final dbFile = File(p.join(tempDir.path, 'invalid_key.sqlcipher'));
      expect(
        () => AppDatabase.openEncrypted(
          file: dbFile,
          hexKey256: "'; DROP TABLE local_users; --",
        ),
        throwsArgumentError,
      );
    });
  });
}
