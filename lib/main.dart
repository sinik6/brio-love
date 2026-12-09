import 'dart:io';

import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:path/path.dart' as p;
import 'package:path_provider/path_provider.dart';
import 'package:supabase_flutter/supabase_flutter.dart';

import 'app.dart';
import 'core/auth/auth_providers.dart';
import 'core/config/app_config.dart';
import 'core/database/encrypted_database.dart';
import 'core/security/key_manager.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();

  final config = AppConfig.fromEnvironment();
  if (config.hasSupabaseConfig) {
    await Supabase.initialize(
      url: config.supabaseUrl,
      publishableKey: config.supabaseAnonKey,
    );
  }

  final keyManager = DatabaseKeyManager(FlutterSecureKeyStore());
  final hexKey256 = await keyManager.getOrCreateDatabaseKey();

  final appDir = await getApplicationDocumentsDirectory();
  final dbFile = File(p.join(appDir.path, 'brio_love_encrypted.sqlcipher'));

  final database = AppDatabase.openEncrypted(
    file: dbFile,
    hexKey256: hexKey256,
  );

  runApp(
    ProviderScope(
      overrides: [
        appDatabaseProvider.overrideWithValue(database),
      ],
      child: const BrioLoveApp(),
    ),
  );
}
