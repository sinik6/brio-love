# SPEC: Modo Escuro Editorial Brio (Paleta Completa & Ferramentas de Auditoria)

- **Slug:** `t19-dark-mode-pro-palette-and-tools`
- **Status:** PROPOSED
- **Supersede / Estende:** `t15-dark-mode` (que cobriu apenas tokens semânticos básicos e `dark_theme_enabled`)
- **Plataformas:** Compose Multiplatform (`:composeApp` — Android e Desktop)
- **Dependência:** `t18-navigation-dedup-ux-copy-overhaul` (contrato `INV-09` de barras de sistema dinâmicas e `INV-10` de gestos/back)

---

## 1. Contexto & Objetivo

### Diagnóstico da auditoria atual
O modo escuro inicial (`t15-dark-mode`) cobre apenas parte dos tokens semânticos (`StudioBg`, `StudioPanel`, `StudioSurface`, `StudioBorder`, `StudioText`, `StudioTextMuted`) em `BrioTheme.kt`. A auditoria estática de `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/` revelou:

- **55 ocorrências de `Color.White`** (51 fora de `BrioTheme.kt`), muitas usadas como fundo de card, borda de dot ou tinta sobre superfícies claras que viram manchas brancas no escuro.
- **124 ocorrências de `Color(0x...)` fora de `BrioTheme.kt`**, distribuídas em telas e componentes (`BrioAvatarCanvas.kt`, `PrivacyAccountScreen.kt`, `PhasesScreen.kt`, `AuraDesign.kt`, `BrioCanvasGraphics.kt`, `BrioComposeApp.kt`, `AuraHomeComponents.kt`, `OnboardingScreen.kt`, `IntimacyScreen.kt`, `TodayScreen.kt`, `DailyLogScreen.kt`, `CalendarScreen.kt`, `CouplePermissionsScreen.kt`, `CoupleConnectionScreen.kt`, `NotificationCenterScreen.kt`).
- **`phaseColorSchemeFor(phase, isFertileDay)` não recebe `darkTheme`** e `BrioTheme(...)` não provê `LocalBrioPhaseColors`: todas as 5 fases mantêm fundos pastéis claros (`#FDECF2`, `#FDF1EB`, `#EDF4FD`, `#FDE9EE`, `#FCEEF2`) e tintas escuras mesmo no modo escuro.
- **Estado global mutável durante composição:** `BrioPalette.darkMode` é um `mutableStateOf(false)` alterado no corpo de `BrioTheme` (`BrioTheme.kt:449`). Isso pode gerar leitura defasada (flicker ou mistura claro/escuro) em recomposições rápidas e cenas simultâneas (`ImageComposeScene`).

### Escopo incluído (`IN`)
1. **Hierarquia de superfícies escuras editorial e aconchegante:** sem preto puro (`#000000`) e sem roxo/lavanda genérico; mantém profundidade ameixa-carvão/musgo quente (`#121211` → `#191817` → `#201F1D` → `#2A2724`).
2. **Paleta completa das 5 fases no modo escuro:** variantes `dark` dedicadas para `MENSTRUAL`, `FOLLICULAR`, `FERTILE`, `OVULATORY` e `LUTEAL`, preservando identidade cromática distinta (rosa, salmão-âmbar, vermelho-rosado, azul, rosa-malva) com contraste WCAG 2.2 AA.
3. **Curvas hormonais no modo escuro:** cores calibradas para `Estrogênio`, `Progesterona`, `Testosterona` e alertas (`AlertBrick`) sobre fundo escuro.
4. **Migração de cores hardcoded:** substituir `Color.White` e hexes claros indevidos em todas as telas e componentes por tokens semânticos (`CompositionLocal`).
5. **Preferência de tema 3 estados (`SYSTEM`, `LIGHT`, `DARK`):** com migração transparente de `dark_theme_enabled` já salvo em `app_preferences`.
6. **Ferramentas automáticas de qualidade e diagnóstico:**
   - Verificador determinístico de contraste WCAG 2.2 AA (`ContrastAuditTest.kt`).
   - Guarda estática anti-vazamento de cores hardcoded (`HardcodedColorLintTest.kt`).
   - Matriz de screenshots Light × Dark × Fases + Fertile + Moss + Overlays (`AllScreensScreenshotTest.kt`).
   - Painel inspetor de tema para Debug/Desktop (`ThemeInspectorOverlay.kt`) para validar tokens e contraste em tempo real sem poluir produção.

### Escopo excluído (`OUT`)
- Redesign estrutural de telas, mudança de navegação ou nova copy clínica (já tratados em `t18`).
- Troca automática por horário solar/nascer do sol.
- Sincronização da preferência visual com o parceiro ou servidor remoto.
- Alteração de lógica de predição de ciclo ou banco de dados clínico.

### Impacto sistêmico
- `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/theme/`
- `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/state/BrioAppController.kt`
- `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/ui/`
- `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/screens/`
- `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/BrioComposeApp.kt`
- `mobile/composeApp/src/androidMain/.../MainActivity.kt` (integração `isSystemInDarkTheme()` e `WindowInsetsControllerCompat`)
- `mobile/composeApp/src/commonTest/` e `mobile/composeApp/src/desktopTest/`

---

## 2. Modelos de Domínio & Persistência

### 2.1 Enum de modo de tema
```kotlin
enum class ThemeMode(val storageValue: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
}
```
- **Default inicial:** `ThemeMode.LIGHT` (mantém comportamento atual quando não há preferência salva).
- Quando o usuário seleciona `SYSTEM`, o app passa a acompanhar `isSystemInDarkTheme()`.

### 2.2 Persistência local (tabela existente `app_preferences`)
Reutiliza a tabela SQLite local já existente (`app_preferences(key TEXT NOT NULL PRIMARY KEY, value TEXT NOT NULL)`):

| Chave | Tipo lógico | Default | Escopo | Sincronização |
| :--- | :--- | :--- | :--- | :--- |
| `theme_mode` | `ThemeMode` (`"system"`, `"light"`, `"dark"`) | `"light"` | Dispositivo local | **Nenhuma (local-only)** |
| `dark_theme_enabled` | `Boolean` legado (`"true"`, `"false"`) | `"false"` | Dispositivo local | **Nenhuma (local-only)** |

**Estratégia de migração zero-downtime:**
1. Ao inicializar `BrioAppController`, lê `theme_mode`.
2. Se `theme_mode` estiver ausente ou inválido, faz fallback para `dark_theme_enabled`: `"true"` → `ThemeMode.DARK`, `"false"` ou ausente → `ThemeMode.LIGHT`.
3. Toda nova escrita grava `theme_mode` e mantém `dark_theme_enabled` espelhado (`DARK` → `"true"`, demais → `"false"`) durante transição, evitando regressão em testes/leitores legados.
4. Nenhuma tabela nova, nenhuma coluna nova, nenhuma migração destrutiva.

### 2.3 Tokens semânticos de superfície (Light vs Dark)

```kotlin
@Immutable
data class BrioSurfaceTokens(
    val isDark: Boolean,
    val bgCanvas: Color,         // Fundo global da tela
    val bgApricotTint: Color,    // Lavagem morna de cabeçalhos/hero
    val surfaceCard: Color,      // Cards primários
    val surfaceElevated: Color,  // Sheets, modais, tooltips, lightbox chrome
    val surfaceChip: Color,      // Chips, pílulas inativas, inputs
    val borderHairline: Color,   // Borda 1dp sutil (substitui sombra no escuro)
    val borderStrong: Color,     // Borda de foco/separador forte
    val divider: Color,          // Divisores horizontais
    val inkPrimary: Color,       // Títulos e texto principal (>= 7:1 desejado)
    val inkSecondary: Color,     // Corpo secundário (>= 4.5:1)
    val inkMuted: Color,         // Metadados/legendas (>= 4.5:1)
    val inkOnAccent: Color,      // Texto/ícone sobre botões coloridos
    val navSurface: Color,       // Fundo da barra inferior
    val navInactive: Color,      // Ícones/labels inativos da nav (>= 4.5:1)
    val scrim: Color,            // Backdrop de modais/sheets
    val shadowAmbient: Color,    // Sombra quente (atenuada no escuro)
    val shadowSpot: Color,       // Sombra spot (atenuada no escuro)
    val mossCardBg: Color,       // Superfície especial Modo Musgo
    val mossCardInk: Color,      // Texto sobre Modo Musgo
    val hormoneEstrogen: Color,  // Curva Estrogênio
    val hormoneProgesterone: Color, // Curva Progesterona
    val hormoneTestosterone: Color, // Curva Testosterona
    val alertError: Color,       // Erro / destrutivo
    val alertErrorContainer: Color,
    val successAccent: Color,    // Feedback positivo / sincronizado
    val successContainer: Color,
    val notificationDot: Color,  // Ponto de notificação
    val sheetHandle: Color,      // Alça de BottomSheet
    val waveTrack: Color,        // Trilha inativa da onda de fase
)
```

#### Valores exatos do modo escuro (`isDark = true`)
| Token | Hex | Contraste / Observação |
| :--- | :--- | :--- |
| `bgCanvas` | `#121211` | Obsidian quente (sem `#000000`) |
| `bgApricotTint` | `#241D1B` | Lavagem quente sutil no topo |
| `surfaceCard` | `#1A1917` | Camada 1 acima do canvas |
| `surfaceElevated` | `#23211E` | Camada 2 para modais/sheets/dropdowns |
| `surfaceChip` | `#282522` | Camada 3 para pílulas e inputs |
| `borderHairline` | `#34302B` | Hairline 1dp (compensa ausência de sombra) |
| `borderStrong` | `#4A443D` | Contorno de foco e separadores ativos |
| `divider` | `#2B2824` | Linha divisória discreta |
| `inkPrimary` | `#F3EFE8` | ~15.8:1 sobre `#121211` (AAA) |
| `inkSecondary` | `#CFC7BC` | ~10.4:1 sobre `#1A1917` (AAA) |
| `inkMuted` | `#ABA296` | ~6.4:1 sobre `#1A1917` (AA+) |
| `inkOnAccent` | `#171513` | Alto contraste em pills/acentos claros |
| `navSurface` | `#171614` | Elevação sutil acima do conteúdo |
| `navInactive` | `#A79E92` | ~6.1:1 sobre `#171614` (AA+) |
| `scrim` | `#B30D0C0B` | 70% opacidade sobre fundos escuros |
| `mossCardBg` | `#262B1D` | Musgo profundo editorial |
| `mossCardInk` | `#EEF0E6` | ~13.0:1 sobre `#262B1D` (AAA) |
| `hormoneEstrogen` | `#FF8459` | Salmão-laranja luminoso (>= 4.5:1) |
| `hormoneProgesterone` | `#F2B65A` | Âmbar dourado luminoso (>= 4.5:1) |
| `hormoneTestosterone` | `#74A8FF` | Azul claro editorial (>= 4.5:1) |
| `alertError` | `#FF7A70` | Coral-erro legível sobre `#1A1917` |
| `alertErrorContainer` | `#3D1C1B` | Container erro quente |
| `successAccent` | `#6ED39A` | Verde folha suave |
| `successContainer` | `#1A3324` | Container sucesso escuro |
| `notificationDot` | `#F27B93` | Com borda em `bgCanvas` / `navSurface` |
| `sheetHandle` | `#4E4840` | Visível sem agredir |
| `waveTrack` | `#2D2926` | Trilha visível sobre `surfaceCard` |

### 2.4 Paleta completa das 5 fases (modo escuro — identidade preservada)
| Fase | `primary` | `softAccent` | `ink` (texto sobre `container`/`bg`) | `bg` (lavagem hero) | `container` (card/chip) | `glow` |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Menstrual** (Rosa) | `#F07CA0` | `#F59AB7` | `#FFC4D6` | `#2A181F` | `#361D27` | `#4DE05D86` |
| **Folicular** (Salmão-Âmbar) | `#F29A72` | `#F7B494` | `#FFD2BC` | `#291D17` | `#36241B` | `#4DE57F54` |
| **Fértil** (Vermelho rosado) | `#F26D8A` | `#F78DA4` | `#FFC1CF` | `#2B171D` | `#3A1D26` | `#4DD94A6A` |
| **Ovulação** (Azul suave) | `#74B2F5` | `#96C7F9` | `#CBE3FF` | `#17212C` | `#1D2B3B` | `#4D4C8EDB` |
| **Lútea** (Rosa malva) | `#E594A4` | `#EEB0BC` | `#FFD5DE` | `#271C20` | `#332329` | `#4DD47686` |

- **Proibição explícita:** nenhuma cor `#000000` pura e nenhum tom roxo/lavanda genérico em superfícies ou acentos de fase.
- `PhaseColorScheme` ganha `onPrimary: Color` para garantir contraste >= 4.5:1 em botões/badges sólidos de cada fase (no escuro usa `#171513`; no claro usa `#FFFFFF` ou tinta escura conforme teste WCAG).

---

## 3. Contratos de API & Interfaces

### 3.1 APIs remotas
Nenhuma. Preferência e paleta são 100% locais no cliente Compose Multiplatform.

### 3.2 Contratos Kotlin / Compose (`BrioTheme.kt`)
```kotlin
val LocalBrioSurfaces: ProvidableCompositionLocal<BrioSurfaceTokens>
val LocalBrioPhaseColors: ProvidableCompositionLocal<PhaseColorScheme>
val LocalBrioColors: ProvidableCompositionLocal<BrioSemanticColors>

fun phaseColorSchemeFor(
    phase: CyclePhase,
    isFertileDay: Boolean = false,
    darkTheme: Boolean = false,
): PhaseColorScheme

fun brioSurfaceTokensFor(darkTheme: Boolean): BrioSurfaceTokens

@Composable
fun BrioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    phase: CyclePhase = CyclePhase.FOLLICULAR,
    isFertileDay: Boolean = false,
    content: @Composable () -> Unit,
)
```
- **Remoção do estado global mutável:** componentes e telas passam a ler `LocalBrioSurfaces.current` e `LocalBrioPhaseColors.current`. `BrioPalette.darkMode` é mantido apenas como bridge depreciada (`@Deprecated`) durante migração e zerado para remoção final.

### 3.3 Contratos de Controller (`BrioAppController.kt`)
```kotlin
val themeMode: ThemeMode          // default: ThemeMode.LIGHT
fun setThemeMode(mode: ThemeMode) // persiste em app_preferences["theme_mode"] + espelha dark_theme_enabled
fun resolveIsDark(systemInDarkTheme: Boolean): Boolean
```
- `isDarkTopSystemBar` e `isDarkBottomSystemBar` (contrato `INV-09` de `t18`) passam a receber `isDarkTheme: Boolean` resolvido, garantindo ícones brancos de bateria/rede no modo escuro e ícones escuros no claro.

### 3.4 UI de Aparência (`PrivacyAccountScreen.kt`)
- Controle segmentado acessível com 3 opções: **`Sistema`**, **`Claro`**, **`Escuro`**.
- Altura mínima de toque: `48.dp`.
- Semântica explícita: `Role.RadioButton` + `selected = (themeMode == option)` + `contentDescription` claro.
- Feedback imediato sem reinício nem perda de estado de navegação.

### 3.5 Ferramentas de Qualidade & Diagnóstico
1. **`ContrastAuditTest.kt`** (`commonTest`):
   - Calcula luminância relativa WCAG 2.2 (`L`) e razão `(L1 + 0.05) / (L2 + 0.05)`.
   - Valida **todos** os pares `fg`/`bg` de `BrioSurfaceTokens` e das 5 `PhaseColorScheme` em **Light e Dark**:
     - Texto normal: `>= 4.5:1`
     - Ícones/UI/bordas interativas/texto grande: `>= 3.0:1`
     - `inkOnPrimary` sobre `phase.primary`: `>= 4.5:1`
     - Curvas hormonais sobre `surfaceCard`: `>= 3.0:1`
2. **`HardcodedColorLintTest.kt`** (`desktopTest`):
   - Varre `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/`.
   - Falha em qualquer `Color.White` ou `Color(0x...)` não autorizado fora de `BrioTheme.kt` e de uma allowlist explícita e documentada (ex.: pigmentos de cabelo/pele/olhos do `BrioAvatarCanvas`, overlays sobre foto real e gradientes abstratos de capa).
3. **`AllScreensScreenshotTest.kt`** (`desktopTest`):
   - Matriz visual determinística: `Home`, `Fases`, `Corpo/Diário`, `Calendário`, `Conexão/Casal`, `Conta`, `Permissões`, `Notificações`, `Onboarding` em:
     - Light (Folicular)
     - Dark (Menstrual, Folicular, Fértil, Ovulação, Lútea)
     - Dark + `mossPhasesEnabled = true`
     - Dark + `enlargedPhoto` lightbox
4. **`ThemeInspectorOverlay.kt`** (`commonMain`, exibido apenas via flag de debug/Desktop ou atalho em `Configurações → Diagnóstico visual` em build debug):
   - Permite alternar ao vivo entre `SYSTEM` / `LIGHT` / `DARK`, forçar fase (`MENSTRUAL`..`LUTEAL` + `Fértil`), alternar `mossPhasesEnabled`, exibir swatches com hex e badge WCAG (`AA`/`AAA`/`FAIL`) calculado em tempo real.
   - Nunca exibe ou coleta dados clínicos/PII.

---

## 4. Regras de Negócio & Invariantes

- **INV-01 (Sem preto puro nem roxo genérico):** nenhum token de fundo ou superfície escura pode ser `#000000` (luminância relativa deve estar em `[0.004, 0.04]` para canvas/cards) nem introduzir matiz roxo/lavanda fora das 5 fases especificadas.
- **INV-02 (Fidelidade das 5 fases):** todas as 5 fases permanecem visualmente distinguíveis no modo escuro tanto por matiz quanto por ícone/rótulo/forma (nunca apenas cor).
- **INV-03 (Sem vazamento de cor clara):** nenhum card, sheet, input, chip, dropdown, divider ou botão de texto pode usar `Color.White` ou hex claro hardcoded no modo escuro.
- **INV-04 (Exceções legítimas explícitas):** `Color.White` só é permitido em ícones/textos sobre fotografia real com scrim escuro, ilustrações vetoriais (`BrioAvatarCanvas`) ou quando o teste WCAG confirmar razão `>= 4.5:1`.
- **INV-05 (Hierarquia por elevação tonal + hairline):** no escuro, sombras difusas desaparecem; todo card e sheet deve ter diferença tonal mínima de superfície (`bgCanvas` → `surfaceCard` → `surfaceElevated`) e `borderHairline` de `1.dp`.
- **INV-06 (Paridade com barras de sistema — `t18 INV-09`):** no modo escuro, `isAppearanceLightStatusBars = false` e `isAppearanceLightNavigationBars = false` (ícones de bateria, hora e rede claros); no claro, o inverso conforme superfície sob a barra.
- **INV-07 (Reatividade sem estado global mutável):** alternar tema ou fase recomputa a árvore via `CompositionLocalProvider` sem restart, sem perda de scroll/formulário e sem flicker entre frames.
- **INV-08 (Interação com Modo Musgo):** quando `mossPhasesEnabled = true` no modo escuro, o hero e os cards especiais usam `mossCardBg` (`#262B1D`) e `mossCardInk` (`#EEF0E6`), preservando indicadores de fase sem conflito de contraste.

---

## 5. Conformidade LGPD & Segurança (Zero-Trust)

- **`PII: NONE`** — a preferência `theme_mode` (`"system" | "light" | "dark"`) é puramente visual e não constitui dado pessoal nem dado sensível de saúde (Art. 5º e Art. 11º da Lei 13.709/2018).
- Armazenamento exclusivamente local em `app_preferences` no dispositivo; nunca enviada ao servidor, nunca compartilhada com o parceiro, nunca registrada em logs/telemetria.
- O `ThemeInspectorOverlay` exibe apenas tokens de cor, nomes de fase enum e razões de contraste WCAG — zero acesso a notas, humor, sintomas, fotos ou dados de parceiro.
- Ferramentas de teste (`HardcodedColorLintTest`, `ContrastAuditTest`, `AllScreensScreenshotTest`) executam offline sem rede e sem credenciais.

---

## 6. Edge Cases & Modos de Falha

1. **Preferência ausente ou valor corrompido em `app_preferences`:** fallback silencioso para `dark_theme_enabled` e, se também ausente/inválido, `ThemeMode.LIGHT`.
2. **Mudança do tema do sistema em tempo real (`ThemeMode.SYSTEM`):** app acompanha imediatamente sem reiniciar; se estiver em `LIGHT` ou `DARK`, ignora o sistema.
3. **Alternância rápida `Claro ↔ Escuro ↔ Sistema`:** último estado vence, sem crash, sem cor presa de `BrioPalette.darkMode` residual.
4. **Modo Escuro + `enlargedPhoto` (lightbox de foto):** fundo `#EB0D0C0B` (92% opacidade), botão fechar com superfície elevada translúcida e contraste >= 4.5:1.
5. **Capas abstratas do casal (`ondas`, `coracoes`, `botanico`, `formas`) e foto customizada:** scrim gradiente vertical sutil garantindo legibilidade do título e metadados no escuro.
6. **Controles Material 3 (`DatePickerDialog`, `ModalBottomSheet`, `TextField` cursor/seleção, `Switch`, `Slider`):** herdam `DarkScheme`/`LightScheme` completos para evitar caixas brancas ou texto invisível.
7. **Renderização headless (`ImageComposeScene`):** cada cena recebe `darkTheme`, `phase` e `isFertileDay` explicitamente via parâmetro de `BrioTheme(...)`, nunca via estado global compartilhado entre testes paralelos.

---

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

### AC-01 — Paleta escura completa sem preto puro
- **Dado** `brioSurfaceTokensFor(darkTheme = true)` e `phaseColorSchemeFor(phase, isFertileDay, darkTheme = true)` para todas as 5 fases
- **Quando** os tokens são inspecionados
- **Então** nenhum fundo/superfície é `#000000`, todos os `bg`/`container`/`primary` são distintos entre as 5 fases e distintos dos valores do modo claro
- **Teste alvo:** `mobile/composeApp/src/commonTest/kotlin/com/briolove/app/theme/BrioThemeTest.kt`

### AC-02 — Contraste WCAG 2.2 AA em todos os pares
- **Dado** todos os pares `fg`/`bg` de `BrioSurfaceTokens`, `PhaseColorScheme` (Light e Dark), `mossCard` e séries hormonais
- **Quando** `ContrastAuditTest` calcula a razão de contraste WCAG 2.2
- **Então** todo texto normal atinge `>= 4.5:1` e todo elemento gráfico/ícone/curva hormonal atinge `>= 3.0:1`
- **Teste alvo:** `mobile/composeApp/src/commonTest/kotlin/com/briolove/app/theme/ContrastAuditTest.kt`

### AC-03 — Preferência 3 estados e migração legada
- **Dado** `app_preferences` contendo apenas `dark_theme_enabled = "true"` (sem `theme_mode`)
- **Quando** `BrioAppController` é inicializado
- **Então** `themeMode` resolve para `ThemeMode.DARK`
- **E** ao chamar `setThemeMode(ThemeMode.SYSTEM)`, `theme_mode` é persistido como `"system"` e `resolveIsDark(true)` retorna `true` enquanto `resolveIsDark(false)` retorna `false`
- **Teste alvo:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/BrioAppControllerTest.kt`

### AC-04 — Zero vazamento de cores claras hardcoded
- **Dado** o código-fonte em `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/`
- **Quando** `HardcodedColorLintTest` inspeciona todas as ocorrências de `Color.White` e `Color(0x...)`
- **Então** nenhuma ocorrência fora de `BrioTheme.kt` e da allowlist explícita de ilustrações/overlays é encontrada
- **Teste alvo:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/HardcodedColorLintTest.kt`

### AC-05 — Barras de sistema sincronizadas com modo escuro
- **Dado** `themeMode = ThemeMode.DARK` (ou `SYSTEM` com SO em escuro)
- **Quando** o estado das barras de sistema é consultado em qualquer aba principal ou overlay
- **Então** `isDarkTopSystemBar` e `isDarkBottomSystemBar` refletem superfície escura (ícones de bateria, relógio e rede claros)
- **Teste alvo:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/NavigationAndDedupAuditTest.kt`

### AC-06 — Reatividade visual e matriz de screenshots Light × Dark × Fases
- **Dado** as telas principais, overlays e as 5 fases do ciclo (mais `mossPhasesEnabled = true`)
- **Quando** `AllScreensScreenshotTest` renderiza cada combinação usando `BrioTheme(darkTheme, phase, isFertileDay)`
- **Então** todas as imagens renderizam sem exceções, sem cards brancos residuais no escuro e com distinção cromática clara entre fases
- **Teste alvo:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/AllScreensScreenshotTest.kt`

### AC-07 — Modo Escuro + Modo Musgo e Lightbox
- **Dado** `darkTheme = true` com `mossPhasesEnabled = true` e com `enlargedPhoto != null`
- **Quando** o card Musgo e o lightbox são renderizados
- **Então** `mossCardBg` (`#262B1D`) e `mossCardInk` (`#EEF0E6`) mantêm contraste AA+, e o botão fechar do lightbox permanece visível e clicável (`>= 48.dp`)
- **Teste alvo:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/AllScreensScreenshotTest.kt`

### AC-08 — Inspetor visual de tema sem PII
- **Dado** o `ThemeInspectorOverlay` aberto em modo Debug/Desktop
- **Quando** o usuário alterna `ThemeMode`, fase e `mossPhasesEnabled`
- **Então** os swatches exibem hex exato e status WCAG atualizado em tempo real sem acessar dados clínicos nem alterar `app_preferences` de produção
- **Teste alvo:** `mobile/composeApp/src/commonTest/kotlin/com/briolove/app/theme/ContrastAuditTest.kt`
