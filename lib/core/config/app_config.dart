/// Configuração de runtime carregada via `--dart-define`.
/// Nenhum segredo real deve ser commitado no código-fonte.
class AppConfig {
  const AppConfig({
    required this.supabaseUrl,
    required this.supabaseAnonKey,
    this.discreetModeDefault = true,
  });

  final String supabaseUrl;
  final String supabaseAnonKey;

  /// Constituição Regra 8 e RF23: Modo Discreto ativo por padrão.
  final bool discreetModeDefault;

  bool get hasSupabaseConfig =>
      supabaseUrl.isNotEmpty &&
      supabaseAnonKey.isNotEmpty &&
      !supabaseAnonKey.startsWith('replace-with-');

  factory AppConfig.fromEnvironment() {
    return const AppConfig(
      supabaseUrl: String.fromEnvironment('SUPABASE_URL', defaultValue: ''),
      supabaseAnonKey: String.fromEnvironment(
        'SUPABASE_ANON_KEY',
        defaultValue: '',
      ),
    );
  }
}
