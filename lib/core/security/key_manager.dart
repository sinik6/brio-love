import 'dart:math';

import 'package:flutter_secure_storage/flutter_secure_storage.dart';

/// Abstração de armazenamento seguro (Keystore Android / Keychain iOS / libsecret Linux).
abstract interface class SecureKeyStore {
  Future<String?> read(String key);
  Future<void> write(String key, String value);
  Future<void> delete(String key);
}

class FlutterSecureKeyStore implements SecureKeyStore {
  FlutterSecureKeyStore({FlutterSecureStorage? storage})
      : _storage = storage ?? const FlutterSecureStorage();

  final FlutterSecureStorage _storage;

  @override
  Future<String?> read(String key) => _storage.read(key: key);

  @override
  Future<void> write(String key, String value) =>
      _storage.write(key: key, value: value);

  @override
  Future<void> delete(String key) => _storage.delete(key: key);
}

/// Gerencia a chave mestra AES-256 (64 caracteres hexadecimais) do banco SQLCipher.
class DatabaseKeyManager {
  DatabaseKeyManager(this._store);

  static const String _dbKeyStorageName = 'brio_love_sqlcipher_master_key_v1';
  static final RegExp _hex256Pattern = RegExp(r'^[0-9a-fA-F]{64}$');

  final SecureKeyStore _store;

  /// Valida formato estrito de chave raw 256-bit em hex (evita injeção em PRAGMA key).
  static bool isValidHex256Key(String value) => _hex256Pattern.hasMatch(value);

  /// Gera 32 bytes (256 bits) usando CSPRNG (`Random.secure()`).
  static String generateHex256Key() {
    final random = Random.secure();
    final buffer = StringBuffer();
    for (var i = 0; i < 32; i++) {
      buffer.write(random.nextInt(256).toRadixString(16).padLeft(2, '0'));
    }
    return buffer.toString();
  }

  Future<String> getOrCreateDatabaseKey() async {
    final existing = await _store.read(_dbKeyStorageName);
    if (existing != null && isValidHex256Key(existing)) {
      return existing;
    }
    final generated = generateHex256Key();
    await _store.write(_dbKeyStorageName, generated);
    return generated;
  }

  /// Usado na exclusão definitiva da conta (CA10 / LGPD).
  Future<void> destroyDatabaseKey() => _store.delete(_dbKeyStorageName);
}
