import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/auth/auth_providers.dart';

class HomeShellScreen extends ConsumerStatefulWidget {
  const HomeShellScreen({super.key});

  @override
  ConsumerState<HomeShellScreen> createState() => _HomeShellScreenState();
}

class _HomeShellScreenState extends ConsumerState<HomeShellScreen> {
  int _index = 0;

  @override
  Widget build(BuildContext context) {
    final session = ref.watch(sessionProvider).value;
    final user = session?.user;
    final role = user == null
        ? UserProfileRole.titular
        : UserProfileRole.fromDb(user.perfil);

    final pages = [
      _OverviewPlaceholder(
        title: 'Hoje',
        subtitle:
            'Base T1 ativa · Banco SQLCipher cifrado e consentimento LGPD registrado para ${user?.nome ?? ''} (${role.label}). Próxima etapa: Motor de Previsão (T2) e Anel do Ciclo (T3).',
        icon: Icons.donut_large_rounded,
      ),
      const _OverviewPlaceholder(
        title: 'Calendário',
        subtitle:
            'Calendário mensal com marcações acessíveis (cor + ícone) previsto para a fase T3.',
        icon: Icons.calendar_month_outlined,
      ),
      const _OverviewPlaceholder(
        title: 'Casal & Permissões',
        subtitle:
            'Convite único 24h, chaves opt-in desligadas por padrão e Modo Pausa previstos para a fase T4.',
        icon: Icons.favorite_outline_rounded,
      ),
      _OverviewPlaceholder(
        title: 'Privacidade & Conta',
        subtitle:
            'Modo Discreto: ${(user?.modoDiscreto ?? true) ? 'Ativo' : 'Desativado'} · Exportação JSON/PDF e exclusão total LGPD (CA10).',
        icon: Icons.shield_outlined,
      ),
    ];

    return Scaffold(
      appBar: AppBar(
        title: const Text('Ciclo a Dois'),
      ),
      body: pages[_index],
      bottomNavigationBar: NavigationBar(
        selectedIndex: _index,
        onDestinationSelected: (value) => setState(() => _index = value),
        destinations: const [
          NavigationDestination(
            icon: Icon(Icons.donut_large_outlined),
            selectedIcon: Icon(Icons.donut_large_rounded),
            label: 'Hoje',
          ),
          NavigationDestination(
            icon: Icon(Icons.calendar_month_outlined),
            selectedIcon: Icon(Icons.calendar_month_rounded),
            label: 'Calendário',
          ),
          NavigationDestination(
            icon: Icon(Icons.favorite_outline_rounded),
            selectedIcon: Icon(Icons.favorite_rounded),
            label: 'Casal',
          ),
          NavigationDestination(
            icon: Icon(Icons.shield_outlined),
            selectedIcon: Icon(Icons.shield_rounded),
            label: 'Conta',
          ),
        ],
      ),
    );
  }
}

class _OverviewPlaceholder extends StatelessWidget {
  const _OverviewPlaceholder({
    required this.title,
    required this.subtitle,
    required this.icon,
  });

  final String title;
  final String subtitle;
  final IconData icon;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 420),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(icon, size: 56, color: theme.colorScheme.primary),
              const SizedBox(height: 16),
              Text(title, style: theme.textTheme.headlineSmall),
              const SizedBox(height: 8),
              Text(
                subtitle,
                textAlign: TextAlign.center,
                style: theme.textTheme.bodyMedium?.copyWith(
                  color: theme.colorScheme.onSurfaceVariant,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
