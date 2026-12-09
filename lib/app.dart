import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import 'core/auth/auth_providers.dart';
import 'features/home/home_shell_screen.dart';
import 'features/onboarding/onboarding_screen.dart';

class BrioLoveApp extends ConsumerWidget {
  const BrioLoveApp({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final sessionAsync = ref.watch(sessionProvider);

    return MaterialApp(
      title: 'Ciclo a Dois',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        useMaterial3: true,
        colorScheme: ColorScheme.fromSeed(
          seedColor: const Color(0xFF7B3F61),
          brightness: Brightness.light,
        ),
      ),
      darkTheme: ThemeData(
        useMaterial3: true,
        colorScheme: ColorScheme.fromSeed(
          seedColor: const Color(0xFF7B3F61),
          brightness: Brightness.dark,
        ),
      ),
      home: sessionAsync.when(
        loading: () => const Scaffold(
          body: Center(child: CircularProgressIndicator()),
        ),
        error: (error, _) => Scaffold(
          body: Center(
            child: Padding(
              padding: const EdgeInsets.all(24),
              child: Text(
                'Não foi possível abrir o banco cifrado local: $error',
                textAlign: TextAlign.center,
              ),
            ),
          ),
        ),
        data: (session) => session.isAuthenticated
            ? const HomeShellScreen()
            : const OnboardingScreen(),
      ),
    );
  }
}
