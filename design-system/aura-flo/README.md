# Aura × Flo — Design System Híbrido (referência visual)

> **Fonte autoritativa de tokens e renderers.** O arquivo `aura_flo_design_system_h_brido_1.html`
> (e o corte de tela `reference-home.jpg`) é a fonte do redesenho do app **Ciclo a Dois**.
> O app nativo KMP Compose (`mobile/composeApp`) replica estes artboards pixel a pixel
> com **tokens estritos** — jamais aproximações Material 3.

---

## 1. Tokens Exatos (CSS `:root` ↔ `BrioPalette`)

| Token CSS | Hex | Alias Compose (`BrioPalette`) |
| :--- | :--- | :--- |
| `--bg-ivory` | `#FDF8F1` | `BgIvory` |
| `--bg-apricot` | `#F9E8D2` | `BgApricot` |
| `--accent-amber` | `#D88B30` | `AccentAmber` |
| `--accent-amber-ink` | `#915711` | `AccentAmberInk` |
| `--accent-coral` | `#E86480` | `AccentCoral` |
| `--accent-coral-ink` | `#B32F4D` | `AccentCoralInk` |
| `--accent-teal` | `#22B5C4` | `AccentTeal` |
| `--accent-teal-ink` | `#0E7682` | `AccentTealInk` |
| `--bg-moss` | `#3B3F2D` | `BgMoss` |
| `--bg-moss-deep` | `#26291C` | `BgMossDeep` |
| `--hormone-estrogen` | `#EE5A28` | `HormoneEstrogen` |
| `--hormone-progesterone` | `#D8902E` | `HormoneProgesterone` |
| `--hormone-testosterone` | `#2B55D4` | `HormoneTestosterone` |
| `--ink-dark` | `#25221E` | `InkDark` |
| `--ink-muted` | `#7C746A` | `InkMuted` |

### Geometria & Efeitos

- `--card-radius: 22px` → radius padrão dos cards editoriais (`AuraEditorialCard`).
- `--warm-shadow: 0 10px 30px rgba(138,102,58,0.08)` → `WarmShadow` (ambient+spot).
- Tip-icon-circle: **40px**, halo via `box-shadow 0 0 0 4px rgba(242,206,160,.18)` (sem layout shift).
- Orbe ambiente: `radial-gradient(circle, rgba(242,198,146,.72) 0%, rgba(253,248,241,0) 70%)`.
- Bottom nav: **64dp**, hairline `1px rgba(138,102,58,.10)`, ícone ativo 1.7dp / inativo 1.3dp.

### Tipografia (fontes embutidas via `Res.font`, nunca serif/sans do SO)

| Uso | Família | Peso / Tamanho | Exemplo |
| :--- | :--- | :--- | :--- |
| Título hero da fase | Cormorant Garamond | 600 / 36sp / ls −0.01em | "Fase Folicular" |
| Título de tela | Cormorant Garamond | 600 / 22sp | "Meu Corpo" |
| Corpo / UI | Plus Jakarta Sans | 400–600 / 10–14sp | labels, pills, cards |
| Kicker | Plus Jakarta Sans | 700 / 9.5sp / ls 0.14em / MAIÚSCULAS | "DICAS E RITUAIS PARA HOJE" |

---

## 2. Artboards ↔ Telas

| Artboard | HTML | Tela Compose | Arquivo |
| :--- | :--- | :--- | :--- |
| 01 Hoje (Híbrido) | `renderScreenHome` | `TodayScreen` | `screens/TodayScreen.kt` |
| 02 Fases (Creme) | `renderScreenPhases(false)` | `PhasesScreen` (creme) | `screens/PhasesScreen.kt` |
| 03 Minha Fase (Musgo) | `renderScreenPhases(true)` | `PhasesScreen` (musgo) | `screens/PhasesScreen.kt` |
| 04 Meu Corpo (Hormônios) | `renderScreenBody` | `HormonesAndReportScreen` | `screens/HormonesAndReportScreen.kt` |
| 05 Calendário | `renderScreenCalendar` | `CalendarScreen` | `screens/CalendarScreen.kt` |
| 06 Casal & LGPD | `renderScreenSettings` | `PrivacyAccountScreen` | `screens/PrivacyAccountScreen.kt` |

Rotas da bottom nav (prevalece a imagem de referência mais nova sobre o HTML):

```
Hoje · Fases · Meu Corpo · Calendário · Casal
```

- `TODAY → TodayScreen` · `MORE → PhasesScreen` · `DIARY → HormonesAndReportScreen`
- `CALENDAR → CalendarScreen` · `COUPLE → PrivacyAccountScreen`
- Menu e sino do Hoje abrem a aba **Casal** (`data-screen="settings"` no proto).
- Telas secundárias (Diário, Relações, Permissões, Hormônios & PDF) entram como `AppOverlay`
  cobrindo o shell — nunca substituem a tab bar.

---

## 3. REGRA ZERO — Anti-Material 3

- ❌ Sem `NavigationBar` / `Scaffold` / `TopAppBar` do M3.
- ❌ Sem `OutlinedTextField` genérico (campos são pills `BasicTextField` custom).
- ❌ Sem `FontFamily.Serif/SansSerif` do sistema (fontes embutidas sempre).
- ❌ Sem paddings inflados M3, sem `tonalElevation`, sem roxo/lavanda.
- ✅ Ícones 100% vetoriais em `Canvas` (`BrioCanvasGraphics.kt` / `AuraDesign.kt`), zero emoji.

---

## 4. Verificação Visual (screenshots headless)

Render offscreen de todas as telas em 390×844 (@2x) sem janela:

```bash
ANDROID_HOME=$HOME/Android/Sdk ./mobile/gradlew -p mobile \
  :composeApp:desktopTest --tests "com.briolove.app.AllScreensScreenshotTest" --no-daemon -q
# saída: /tmp/opencode/s_*.png (s_today, s_phases, s_phases_moss, s_body,
#        s_calendar, s_profile, s_onboarding, s_daily_log, s_intimacy, s_couple_perms)
```

Referência proporcional: `reference-home.jpg` (784×1726, escala interna ~1.82–1.89x).
