# SPEC: Harmonia Visual Global, Centralização de Calendário, Aba Casal Rosa Leve & Polimento do Beijo (`t20-design-harmony-and-kiss-polish`)

- **Slug:** `t20-design-harmony-and-kiss-polish`
- **Status:** AUDITED (Pronta para aprovação/implementação)
- **Data:** `2026-12-19`
- **Plataformas:** Compose Multiplatform (`:composeApp` — Android e Desktop)
- **Skills aplicadas na auditoria:** `spec-driven-development`, `ui-ux-pro-max`, `accessibility` (WCAG 2.2 AA), `compose-component-design`, `compose-state-and-effects`, `compose-ui-testing-patterns`, `compose-multiplatform-patterns`
- **Dependências:** `t18-navigation-dedup-ux-copy-overhaul`, `t19-dark-mode-pro-palette-and-tools`

---

## 1. Contexto & Objetivo

### Diagnóstico completo (4 capturas do usuário + auditoria linha a linha do código)

1. **`PhasesScreen.kt` (captura 1 — mistura laranja/azul + sobreposição de texto):**
   - **Causa raiz das cores:** `BrioPalette.AccentAmber` permaneceu hardcoded em 6 pontos (`SHIELD_SPACE` linha 184, `"Fase atual · ..."` linha 260, trecho ativo da curva linha 379, título ativo linha 459, `"Hoje · Dia X"` linha 471 e `"Explorando fase"` linha 481), enquanto os nós (`i < activeIdx` / `i == inspectedIdx`) e a `AuraBottomNav` já liam `LocalBrioPhaseColors.current.primary` (azul na Ovulação). Além disso, `activeIdx` lia `controller.ringState.phase` em vez de `controller.effectivePhase` (`previewPhaseOverride ?: ringState.phase`).
   - **Causa raiz da sobreposição em `"Ovulação"`:** `PHASE_NODES` posiciona `"Ovulação"` em `x = 185f` e `"Lútea"` em `x = 158f` numa grade `343f` escalada por `u = size.width / 343f`, enquanto o rótulo usa `offset(x = 16.dp)` fixo sem limite de largura (`widthIn`) e `32.sp` em `Plus Jakarta Sans` (~152dp para `"Ovulação"` e ~210dp para `"Menstruação"`). Em janelas compactas (< 340dp) — e mesmo em 375dp quando `"Menstruação"` está ativa — o texto invade o círculo branco do nó.

2. **`HormonesAndReportScreen.kt` + `AuraDesign.kt` (captura 2 — 4 acentos misturados + falha WCAG + textos quebrados/cortados):**
   - **Falha WCAG 2.2 AA real:** `HormoneSeries` usa as constantes estáticas `BrioPalette.HormoneEstrogen / HormoneProgesterone / HormoneTestosterone` (`#2B55D4` azul-marinho escuro = **`2.65:1` sobre `#1A1917`**, reprovando `4.5:1` para texto e `3.0:1` para curva!), ignorando `LocalBrioSurfaces.current.hormoneEstrogen / hormoneProgesterone / hormoneTestosterone` (`#74A8FF` = **`7.6:1`** no escuro).
   - **Quebra `"testost / erona"`:** `Row` da legenda usa `spacedBy(16.dp)` sem `maxLines = 1, softWrap = false`.
   - **Corte `"Unidad"` + alvo de toque < 44dp:** `CompactLabField` usa `height(38.dp)` e `padding(horizontal = 12.dp)` em 3 colunas (`weight(1.2f / 0.9f / 0.9f)`), restando < 58dp úteis para `"Unidade"` em viewports compactos.
   - **Mistura de 4 cores de acento na mesma tela:** `AuraThermometerIcon` defaulta `BrioPalette.AccentTeal` em `AuraDesign.kt:693`; `SPARKLE` de LH usa `BrioPalette.AccentAmber` (`linha 380`); `AuraDayScrubber` e cursor usam `BrioPalette.AccentAmber` (`linhas 671, 864, 876`); `lab.value` usa `AccentTealInk` (`linha 452`); botão `"Adicionar exame"` usa `AccentTeal` (`linha 512`); botão `"Preparar resumo PDF"` usa `AccentCoral` (`linha 574`). Também `AuraStepsIcon`, `AuraCheckIcon` e `AuraSlider` em `AuraDesign.kt` mantinham `AccentAmber`/`AccentTeal` fixos.

3. **`CalendarScreen.kt` (captura 3 — anel laranja conflitando + números desalinhados nos círculos):**
   - **Causa raiz do desalinhamento numérico:** `CalendarDay` usa dimensão ímpar `size(31.dp)` (raio `15.5.dp` gera arredondamento sub-pixel assimétrico), desenha `solid` via `Modifier.background`, `selected` via `drawBehind` externo (`radius + 2.dp`) e `dashedCoral`/`dottedTeal` via `Canvas` interno sem inset de metade do `Stroke`, além de `Text(fontSize = 12.5.sp)` sem `lineHeight = 12.5.sp` e sem `textAlign = TextAlign.Center`.
   - **Causa raiz da mistura cromática:** anel `selected` fixo em `BrioPalette.AccentAmber` (laranja), dias menstruais `solid` em `BrioPalette.AccentCoral` (`#E05D86` escuro com texto `onPrimary` `#171513` preto no modo escuro!) e botões `"Hoje"`, `"Ciclo + Previsão"`, `"Marcar menstruação"`, `"Abrir diário desta data"` e `QuickIntimacyChip` fixos em `AccentCoral` independentemente da fase.

4. **`PrivacyAccountScreen.kt` + `BrioComposeApp.kt` (captura 4 — aba Casal mudando de cor + borda vermelha + truncamentos):**
   - **Identidade da aba Casal:** quando a fase muda (ex.: Ovulação azul), a aba Casal inteira fica azul. A regra definida pelo usuário é que **a aba Casal e fluxos diretos do casal mantenham sempre a cor padrão rosa leve**, inclusive no ícone ativo da `AuraBottomNav` e no backdrop superior.
   - **Causa raiz da borda marrom/laranja em `"Abrir nosso chat"`:** `OutlinedPill` (`PrivacyAccountScreen.kt:926`) estava com `.border(1.dp, LocalBrioSurfaces.current.alertError.copy(alpha = 0.35f), ...)` hardcoded para **todos** os botões contornados da tela, aplicando borda de erro (`#FF7A70`) em ações normais!
   - **Truncamentos e quebras:** `"Mandar um carinho"` trunca para `"Mandar um cari..."` em 2 colunas; `"Personalizar"` nos tiles de avatar quebra em `"Personali / zar"`.

5. **`CoupleMoodOrbsCard.kt` (pílula `"Sintonia total"` destoante + nova regra de beijo + ciclo de vida `LaunchedEffect`):**
   - **Design:** pílula com borda flutuando em `Alignment.TopCenter` sobre o palco 3D invade as partículas solares e destoa da estética limpa de referência.
   - **Regra de negócio do beijo:** deve disparar beijinho quando os humores tiverem **diferença de até 1 nível para mais ou para menos** (`abs(leftMoodIndex - rightMoodIndex) <= 1`), além de quando as libidos coincidirem (`abs(leftLibido - rightLibido) <= 0.025f`), repetindo sempre que abrir a tela inicial enquanto a condição estiver ativa.
   - **Bug sutil de efeito (`compose-state-and-effects`):** usar `LaunchedEffect(shouldKiss)` booleano **não** re-dispara animação quando o usuário muda o humor de `diff = 1` (`true`) para `diff = 0` (`true`). A chave correta é `LaunchedEffect(leftMoodIndex, rightMoodIndex, libidoMatched)` (reage a cada ajuste discreto de humor válido sem reiniciar 60x/s durante o arrasto contínuo do slider de libido).

6. **`AuraHomeComponents.kt` (`AuraBottomNav`):**
   - Labels em `11.sp` com `overflow = TextOverflow.Visible` fazem `"Meu Corpo"` e `"Calendário"` encostarem em larguras <= 360dp.

### Escopo incluído (`IN`)
- Paleta fixa **Rosa Leve do Casal** (`coupleRoseSchemeFor(darkTheme)`) aplicada via `BrioComposeApp.kt` quando `activeTab == AppPrimaryTab.COUPLE` ou overlay do casal estiver ativo, mantendo barra inferior, backdrop e subtelas do casal 100% coerentes.
- Unificação de acentos de fase em `PhasesScreen`, `HormonesAndReportScreen`, `CalendarScreen` e defaults de ícones/slider em `AuraDesign.kt`.
- Correção geométrica responsiva (`BoxWithConstraints`) da curva S em `PhasesScreen` eliminando sobreposição texto × círculo em qualquer largura.
- Correção de contraste WCAG dos 3 hormônios no escuro (`surfaces.hormone*`), eliminação da quebra `"testost / erona"` e ajuste de largura/altura (`44.dp`) de `CompactLabField` (`"Unidade"`).
- Centralização geométrica e concêntrica dos números `1..31` nos círculos de `34.dp` (alvo de toque `>= 44.dp`) em `CalendarScreen`.
- Correção de `OutlinedPill` (borda derivada de `textColor`, reservando `alertError` apenas para ações destrutivas) e eliminação de truncamentos em `PrivacyAccountScreen`.
- Novo cabeçalho editorial discreto de sintonia + regra `shouldTriggerOrbKiss` (`abs(moodDiff) <= 1 || abs(libidoDiff) <= 0.025f`) + `LaunchedEffect(leftMoodIndex, rightMoodIndex, libidoMatched)` + semântica acessível nos sliders de libido em `CoupleMoodOrbsCard`.
- Espaçamento seguro na `AuraBottomNav`.

### Escopo excluído (`OUT`)
- Mudanças em schema SQLite (`BrioDatabase.sq`), endpoints de backend ou algoritmo clínico `CyclePredictor`.
- Alteração das cores das 5 fases nas abas `Hoje`, `Fases`, `Meu Corpo` e `Calendário`.

---

## 2. Modelos de Domínio & Persistência

Nenhuma tabela ou coluna é criada ou alterada (`PII: NONE`).

### 2.1 Paleta `coupleRoseSchemeFor(darkTheme: Boolean)` (verificada matematicamente para WCAG 2.2 AA/AAA)

| Campo `PhaseColorScheme` | Modo Claro (`darkTheme = false`) | Modo Escuro (`darkTheme = true`) | Razão de Contraste Verificada |
| :--- | :--- | :--- | :--- |
| `primary` | `#C24975` | `#F2A7BE` | `4.66:1` sobre `#FFFFFF` (Light) · `9.24:1` sobre `#1A1917` (Dark) |
| `onPrimary` | `#FFFFFF` | `#171513` | `4.66:1` (Light AA) · `9.58:1` (Dark AAA) |
| `softAccent` | `#EAA2B9` | `#F7C3D4` | Gradientes e detalhes secundários |
| `ink` | `#8F2A50` | `#FFD6E3` | `7.49:1` sobre `bg` (Light AAA) · `13.82:1` sobre `bg` (Dark AAA) |
| `bg` | `#FDF5F8` | `#121211` | Canvas base da aba Casal |
| `container` | `#FCEAF0` | `#2D1E24` | `ink` sobre `container`: `6.95:1` (Light) · `12.08:1` (Dark AAA) |
| `glow` | `#73F4B8C8` | `#33EFA5BC` | Halo atmosférico suave |

### 2.2 Propriedade derivada `effectivePhase` em `BrioAppController`
```kotlin
val effectivePhase: CyclePhase
    get() = previewPhaseOverride ?: ringState.phase
```
Garante que `BrioComposeApp`, `PhasesScreen` e `HormonesAndReportScreen` reflitam sempre a mesma fase ativa (real ou em preview no `ThemeInspectorOverlay`).

---

## 3. Contratos de API & Interfaces

### 3.1 `BrioTheme.kt` & `BrioComposeApp.kt`
```kotlin
fun coupleRoseSchemeFor(darkTheme: Boolean): PhaseColorScheme

fun isCoupleRoseContext(activeTab: AppPrimaryTab, activeOverlay: AppOverlay?): Boolean =
    activeOverlay in setOf(
        AppOverlay.COUPLE_PERMISSIONS,
        AppOverlay.PARTNER_NUDGES,
        AppOverlay.COUPLE_CHAT,
    ) || (activeOverlay == null && activeTab == AppPrimaryTab.COUPLE)
```
- Em `BrioComposeApp.kt`, `targetPhaseScheme` resolve `coupleRoseSchemeFor(isDark)` quando `isCoupleRoseContext(...)` for `true`; caso contrário, resolve `phaseColorSchemeFor(controller.effectivePhase, isFertileDay, isDark)`.

### 3.2 `CoupleMoodOrbsCard.kt`
```kotlin
internal const val LIBIDO_MATCH_TOLERANCE = 0.025f

fun shouldTriggerOrbKiss(
    leftMoodIndex: Int,
    rightMoodIndex: Int,
    leftLibido: Float,
    rightLibido: Float,
): Boolean =
    kotlin.math.abs(leftMoodIndex - rightMoodIndex) <= 1 ||
        kotlin.math.abs(leftLibido - rightLibido) <= LIBIDO_MATCH_TOLERANCE

fun orbHarmonyCaption(
    leftMoodIndex: Int,
    rightMoodIndex: Int,
    leftLibido: Float,
    rightLibido: Float,
): String?
```
- **`orbHarmonyCaption`:**
  - `moodClose && libidoMatched` → `"Em sintonia"`
  - `moodClose` → `"Clima próximo"`
  - `libidoMatched` → `"Mesma sintonia"`
  - Caso contrário → `null`
- **Ciclo de vida da animação (`compose-state-and-effects`):**
  - `LaunchedEffect(leftMoodIndex, rightMoodIndex, libidoMatched)`: se `shouldTriggerOrbKiss(...)` for `true`, executa a aproximação suave das esferas (`680ms`), coração sutil ascendente (`1250ms`) e retorno elástico ao repouso (`720ms`). Re-executa ao reabrir a Home enquanto a condição permanecer válida.
- **UI do indicador de sintonia:**
  - Removida a pílula flutuante sobre o `Canvas` das carinhas.
  - Quando `orbHarmonyCaption != null`, exibe uma **micro-linha editorial integrada** centralizada logo abaixo do palco das esferas (antes dos nomes): pequeno coração vetorial (`leftSunGlow`) + legenda em `10.5.sp`, `FontWeight.Medium`, `surfaces.inkSecondary`, ladeada por dois filetes `divider` de `24.dp`.
- **Acessibilidade (`accessibility` WCAG 2.5.7 / 2.5.8 / 4.1.2):**
  - `OrbLibidoSlider` recebe `ownerName: String` e expõe `semantics { contentDescription = "Libido de $ownerName: ${(value * 100).roundToInt()} por cento" }`.
  - Botões dos 5 humores mantêm círculo visual (`24.dp` / `30.dp`) dentro de caixa de toque mínima de `36.dp × 44.dp` sem deslocar layout.

### 3.3 `PhasesScreen.kt`
- `activeIdx` usa `controller.effectivePhase`.
- Todos os 6 usos de `BrioPalette.AccentAmber` migrados para `phaseColors.primary` (curva/ícone/título no claro) e `phaseColors.ink` / `phaseColors.primary` (textos no escuro; `surfaces.mossCardInk` quando `moss = true`).
- `PhaseSCurve` usa `BoxWithConstraints`:
  - Coordenadas `x` dos 5 nós reposicionadas para a faixa direita segura da grade `343f` (`234f, 254f, 236f, 214f, 232f`) com pontos de controle cúbicos proporcionais.
  - Cada `Column` de rótulo recebe `.widthIn(max = (nodeXDp - 16.dp - 22.dp).coerceAtLeast(108.dp))`, `maxLines = 1`, `overflow = TextOverflow.Ellipsis` e fonte ativa responsiva (`24.sp` se `maxWidth < 340.dp`, `28.sp` caso contrário), garantindo folga mínima de `22.dp` até o centro do círculo branco (raio ativo `11.dp` → `>= 11.dp` de espaço livre real).

### 3.4 `HormonesAndReportScreen.kt` & `AuraDesign.kt`
- `HormoneSeries.colorFor(surfaces: BrioSurfaceTokens)` retorna `surfaces.hormoneEstrogen`, `surfaces.hormoneProgesterone`, `surfaces.hormoneTestosterone` (eliminando `#2B55D4` ilegível no escuro).
- Legenda das 3 séries usa labels capitalizados (`"Estrogênio"`, `"Progesterona"`, `"Testosterona"`), `maxLines = 1`, `softWrap = false`, `Arrangement.spacedBy(10.dp)` e `horizontalScroll(rememberScrollState())`.
- `CompactLabField`: altura `44.dp`, `RoundedCornerShape(12.dp)`, `padding(horizontal = 10.dp)`, `fontSize = 11.sp`, pesos `1.25f` (`"Hormônio"`), `0.80f` (`"Valor"`), `0.95f` (`"Unidade"`), cursor `SolidColor(phaseColors.primary)`.
- `AuraDayScrubber`, `"Hoje (Dia X)"`, `SHIELD_SPACE`, `SPARKLE` de LH, `lab.value`, `"Adicionar exame"` e `"Preparar resumo PDF"` unificados em `phaseColors.primary` / `phaseColors.ink` / `phaseColors.onPrimary`.
- Em `AuraDesign.kt`: defaults de `AuraThermometerIcon`, `AuraStepsIcon`, `AuraCheckIcon` e trilha ativa/borda de `AuraSlider` migrados para `LocalBrioPhaseColors.current.primary`.

### 3.5 `CalendarScreen.kt`
- Célula `CalendarDay`:
  - Área clicável `minHeight = 44.dp`, círculo central par `size(34.dp)`.
  - Um único `Modifier.drawBehind` desenha de forma concêntrica em `center`:
    - `solid` (menstruação registrada): círculo cheio `menstrualScheme.primary` (rosa calibrado do modo atual).
    - `dashedCoral` (menstruação prevista): círculo tracejado `menstrualScheme.primary` com raio `(size.minDimension - strokePx) / 2f`.
    - `dottedTeal` (janela fértil/ovulação): círculo pontilhado `ovulatoryScheme.primary` com raio `(size.minDimension - strokePx) / 2f`.
    - `selected`: anel externo `phaseColors.primary` (`radius = size.minDimension / 2f + 2.5.dp.toPx()`, `width = 1.8.dp.toPx()`), sem laranja hardcoded.
  - `Text` do número: `fontSize = 12.5.sp`, `lineHeight = 12.5.sp`, `textAlign = TextAlign.Center`, `color = menstrualScheme.onPrimary` quando `solid` (`#171513` sobre `#F07CA0` no escuro = `7.9:1`; `#FFFFFF` sobre `#C43A67` no claro = `5.06:1`).
- Pills `"Hoje"`, `"Ciclo + Previsão"`, `"Abrir diário desta data"` e `QuickIntimacyChip` usam `phaseColors` da fase ativa (`"Marcar menstruação"` mantém `menstrualScheme.primary` apenas quando `isMenstrual = true`).

### 3.6 `PrivacyAccountScreen.kt` & `AuraHomeComponents.kt`
- `OutlinedPill` ganha `borderColor: Color = textColor.copy(alpha = 0.42f)` e `heightIn(min = 44.dp)`; somente botões destrutivos passam `textColor = surfaces.alertError`.
- `FilledPill` ganha `heightIn(min = 44.dp)`.
- Botões do card `"Nosso cantinho & carinhos"` usam labels concisos sem truncamento: **`"Enviar carinho"`** e **`"Nosso chat"`** (`maxLines = 1`).
- Tiles de avatar (`Bruna` / `Meu par`) trocam subtítulo quebrado `"Personali / zar"` por **`"Editar"`** (`maxLines = 1`, `softWrap = false`, `overflow = TextOverflow.Ellipsis`).
- `AuraBottomNav`: `fontSize = 10.sp`, `lineHeight = 12.sp`, `maxLines = 1`, `overflow = TextOverflow.Ellipsis`, `padding(horizontal = 2.dp)`.

---

## 4. Regras de Negócio & Invariantes

- **INV-01 (Coerência cromática por contexto):** quando `isCoupleRoseContext` é `true`, todo o shell (incluindo aba ativa da `AuraBottomNav`, backdrop e subtelas do casal) usa `coupleRoseSchemeFor(isDark)`. Nos demais contextos, todo controle de UI segue `phaseColorSchemeFor(effectivePhase, isFertileDay, isDark)`.
- **INV-02 (Zero competição de acentos):** `BrioPalette.AccentAmber`, `AccentTeal` e `AccentCoral` não podem ser usados diretamente em botões, sliders, anéis de seleção ou títulos de `PhasesScreen`, `HormonesAndReportScreen`, `CalendarScreen` e `PrivacyAccountScreen`.
- **INV-03 (Folga geométrica na curva S):** em qualquer largura `>= 280.dp`, o limite direito dos textos de `PhaseSCurve` mantém distância `>= 11.dp` da borda do círculo branco ativo.
- **INV-04 (Centralização numérica e paridade de raio):** todos os números `1..31` em `CalendarDay` usam caixa par (`34.dp`), `lineHeight == fontSize` e traçados concêntricos no mesmo `DrawScope`.
- **INV-05 (Gatilho determinístico do beijinho):** o beijo ocorre se e somente se `abs(leftMoodIndex - rightMoodIndex) <= 1 || abs(leftLibido - rightLibido) <= 0.025f`, disparando na abertura da Home e a cada transição válida de humor ou empate de libido.
- **INV-06 (Conformidade WCAG 2.2 AA & Guardas `t19`):** todos os pares de `coupleRoseSchemeFor`, séries hormonais e células de calendário atingem `>= 4.5:1` (texto) e `>= 3.0:1` (UI/traços), mantendo `HardcodedColorLintTest` com zero violações.

---

## 5. Conformidade LGPD & Segurança (Zero-Trust)

- **`PII: NONE`** — alterações estritamente visuais, tipográficas, geométricas e de animação local em memória.
- Nenhum dado pessoal ou sensível de saúde (Art. 11 LGPD) é adicionado, persistido, exportado ou registrado em logs.
- As guardas de privacidade do parceiro (`controller.canPartnerAccess(...)` de `t18`) permanecem intactas em `PhasesScreen`, `HormonesAndReportScreen` e `CalendarScreen` (apenas o ícone `SHIELD_SPACE` passa a herdar `phaseColors.primary`).

---

## 6. Edge Cases & Modos de Falha

- **EC-01 (Janela desktop estreita 280–340dp):** `PhaseSCurve` reduz largura máxima do texto com `Ellipsis` antes de encostar no nó; legenda hormonal faz scroll horizontal em vez de quebrar `"testosterona"`; `"Unidade"`, `"Editar"`, `"Enviar carinho"` e `"Nosso chat"` permanecem em linha única.
- **EC-02 (Transição `moodDiff = 1` → `moodDiff = 0`):** como `LaunchedEffect` observa `(leftMoodIndex, rightMoodIndex, libidoMatched)`, aproximar ainda mais o humor dispara um novo beijinho suave sem travar no booleano anterior.
- **EC-03 (Arrasto rápido e contínuo do slider de libido):** o slider não reinicia a corrotina a cada frame porque a chave de libido no `LaunchedEffect` é o booleano discretizado `libidoMatched`.
- **EC-04 (Modo Musgo ativo na aba Fases):** quando `mossPhasesEnabled = true`, fundo musgo e textos creme (`mossCardInk`) continuam prevalecendo sobre o fundo da fase, enquanto o trecho ativo da curva usa `phaseColors.primary` luminoso (`>= 3.0:1` sobre `#262B1D`).
- **EC-05 (Preview de fase no `ThemeInspectorOverlay`):** mudar a fase no inspetor atualiza `Hoje`, `Fases`, `Meu Corpo` e `Calendário` imediatamente via `controller.effectivePhase`, mas ao tocar na aba `Casal`, a paleta muda suavemente para **rosa leve** (`coupleRoseSchemeFor`), provando o isolamento de `INV-01`.

---

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

### `AC-01` — Regra de beijo por humor (`diff <= 1`) ou libido igual
- **Dado** qualquer par `(leftMoodIndex, rightMoodIndex)` e `(leftLibido, rightLibido)`
- **Quando** `shouldTriggerOrbKiss` e `orbHarmonyCaption` são avaliados
- **Então** retorna `true` para `abs(leftMoodIndex - rightMoodIndex) <= 1` (ex.: `2` e `3`, `0` e `1`, `4` e `4`) mesmo com libidos distintas (`0.1f` e `0.9f`)
- **E** retorna `true` para `abs(leftLibido - rightLibido) <= 0.025f` mesmo com humores distantes (`0` e `4`)
- **E** retorna `false` e legenda `null` quando `abs(moodDiff) >= 2` e `abs(libidoDiff) > 0.025f`
- **Teste alvo:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/CoupleMoodOrbsLogicTest.kt`

### `AC-02` — Paleta Rosa Leve do Casal aprovada em WCAG 2.2 AA (Light e Dark)
- **Dado** `coupleRoseSchemeFor(darkTheme = false)` e `coupleRoseSchemeFor(darkTheme = true)`
- **Quando** `ContrastAuditTest` audita todos os pares (`ink/bg`, `ink/container`, `onPrimary/primary`, `primary/surfaceCard`)
- **Então** todos os pares de texto atingem `>= 4.5:1` e `primary/surfaceCard` atinge `>= 3.0:1`
- **Teste alvo:** `mobile/composeApp/src/commonTest/kotlin/com/briolove/app/theme/ContrastAuditTest.kt`

### `AC-03` — Isolamento do contexto Rosa Leve na aba Casal e subtelas do casal
- **Dado** `controller.previewPhaseOverride = CyclePhase.OVULATORY` (azul)
- **Quando** `activeTab == AppPrimaryTab.COUPLE` ou `activeOverlay == AppOverlay.PARTNER_NUDGES`
- **Então** `isCoupleRoseContext(activeTab, activeOverlay)` retorna `true`
- **E** nas abas `TODAY`, `MORE` (`Fases`), `DIARY` (`Meu Corpo`) e `CALENDAR` sem overlay do casal retorna `false` e `controller.effectivePhase` retorna `CyclePhase.OVULATORY`
- **Teste alvo:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/NavigationAndDedupAuditTest.kt`

### `AC-04` — Renderização limpa sem sobreposição, truncamento ou mistura de acentos (320dp e 390dp)
- **Dado** o app em modo escuro e claro na fase `OVULATORY` em larguras `640px` (320dp @ 2x) e `780px` (390dp @ 2x)
- **Quando** `TodayScreen`, `PhasesScreen`, `HormonesAndReportScreen`, `CalendarScreen` e `PrivacyAccountScreen` são renderizadas via `ImageComposeScene`
- **Então** todas renderizam sem exceção, com `PhasesScreen` sem colisão texto/círculo, `HormonesAndReportScreen` com séries hormonais AA, `CalendarScreen` com dígitos centralizados e `PrivacyAccountScreen` em rosa leve sem borda de erro em `"Nosso chat"`
- **Teste alvo:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/NavigationAndDedupAuditTest.kt`

### `AC-05` — Zero regressão na guarda estática de cores hardcoded
- **Dado** todo o código de `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/`
- **Quando** `HardcodedColorLintTest` é executado
- **Então** nenhuma ocorrência não autorizada de `Color.White` ou `Color(0x...)` existe fora de `BrioTheme.kt` e `BrioAvatarCanvas.kt`
- **Teste alvo:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/HardcodedColorLintTest.kt`
