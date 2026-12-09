import 'dart:io';

import 'package:brio_love/core/auth/consent_repository.dart';
import 'package:brio_love/core/database/encrypted_database.dart';
import 'package:brio_love/core/security/key_manager.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:path/path.dart' as p;

void main() {
  group('ConsentRepository (LGPD Art. 5º, II e Art. 11)', () {
    late Directory tempDir;
    late AppDatabase db;
    late ConsentRepository repo;

    setUp(() {
      tempDir = Directory.systemTemp.createTempSync('brio_consent_test_');
      final dbFile = File(p.join(tempDir.path, 'consent_test.sqlcipher'));
      db = AppDatabase.openEncrypted(
        file: dbFile,
        hexKey256: DatabaseKeyManager.generateHex256Key(),
      );
      repo = ConsentRepository(db);
    });

    tearDown(() async {
      await db.close();
      if (tempDir.existsSync()) {
        tempDir.deleteSync(recursive: true);
      }
    });

    test('retorna falso antes do aceite explícito e verdadeiro após registrar',
        () async {
      const userId = '00000000-0000-4000-8000-000000000001';

      expect(await repo.hasValidConsent(userId: userId), isFalse);

      final saved = await repo.recordConsent(userId: userId);
      expect(saved.userId, equals(userId));
      expect(saved.versao, equals(ConsentRepository.currentConsentVersion));
      expect(saved.escopo, equals(ConsentRepository.healthAndSexualScope));

      expect(await repo.hasValidConsent(userId: userId), isTrue);
      expect(
        await repo.hasValidConsent(userId: userId, requiredVersion: '2.0.0'),
        isFalse,
      );
    });
  });
}
