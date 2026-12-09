# SPEC: App Nativo Kotlin Compose Multiplatform — 8 Telas (`t10-mobile-compose-8-screens`)

- **Status:** `APPROVED`
- **Data:** `2026-12-09`
- **Arquitetura Alvo:** `Mobile & Desktop Kotlin Compose Multiplatform (mobile/composeApp + mobile/shared)`
- **Referência Pai:** `.specs/mvp-ciclo-a-dois/SPEC.md` (Seção 9 — Telas 1 a 8; `CA01`–`CA10`)

## 1. Contexto & Objetivo

- **Problema:** Todo o núcleo de domínio KMP (`:shared`: previsão `RN01–RN09`, calendário acessível, diário + SQLDelight, avisos discretos, intimidade, sugestões e curvas hormonais) e o backend Rust (`Axum` + PostgreSQL 17 RLS) estão prontos; falta o aplicativo cliente nativo em **Compose Multiplatform (`mobile/composeApp`)** entregando as **8 telas completas da Seção 9** para Android (`.apk`) e Desktop JVM.
- **Escopo IN:**
  - Configuração multiplataforma Gradle (`androidTarget` API 35 + `jvm("desktop")`) em `:shared` e `:composeApp`.
  - Design System autoral anti-slop (`BrioTheme.kt` + `BrioCanvasGraphics.kt`): paleta mineral/botânica com contraste WCAG 2.2 AA (`>= 4.5:1`, claro e escuro, zero roxo/lavanda genérico), tipografia Serif/Sans sem ALL-CAPS artificiais, alvos de toque `>= 48.dp`, `Modifier.semantics` / `contentDescription` e ícones/gráficos 100% vetoriais em `Canvas` (zero emojis como ícone).
  - Gerenciador de estado reativo (`BrioAppController.kt`) integrando `BrioDatabase` (SQLDelight local), `CycleAndDiaryRepository`, `CyclePredictor`, `MonthlyCalendarBuilder`, `DiscreetScheduler`, `IntimacyPolicy`, `SuggestionEngine`, `HormoneReferenceCurve` e cliente HTTP (`BackendApiClient.kt`) para o backend Rust (`register`, `login`, `invites`, `permissions`, `pause`, `sync/push`, `partner/summary`, `me/export`, `DELETE /me`).
  - Implementação das **8 telas da Seção 9**:
    1. `OnboardingScreen`: verificação 18+, escolha de perfil (`Titular` / `Parceiro(a)`), consentimento destacado LGPD Art. 11 e login/cadastro Argon2id+JWT.
    2. `TodayScreen`: anel vetorial do ciclo (`RF08.1`), fase ativa, cartão educativo (`RF22.1`), vontades rápidas e sugestões com feedback `ajudou / não ajudou` (`RF25–RF28`, `CA07`).
    3. `CalendarScreen`: grade mensal com cor + glifo vetorial (`RF06`), supressão hormonal (`CA05`), marcador discreto de relação (`RF20.1`) e detalhe do dia selecionado.
    4. `DailyLogScreen`: seções rápidas (`Fluxo`, `Humor 1–5`, `Dores 0–10`, `Sensações`, `Desejo & Vontades`, `Notas Privadas RF12`) com salvamento offline + outbox (`CA04`).
    5. `IntimacyScreen`: data, proteção, métodos, orgasmo isolado por pessoa (`CA06`) e alerta educativo neutro em janela fértil (`CA08`).
    6. `HormonesAndReportScreen`: gráfico vetorial `Canvas` da curva típica **não medida** (`RF21`) separado de exames laboratoriais reais (`RF22`) e exportação JSON/PDF clínico (`US09`).
    7. `CouplePermissionsScreen`: convite 24h, 6 chaves opt-in desligadas por padrão (`CA02`/`CA03`), Modo Pausa (`RF04.1`), prévia da visão do parceiro e desvincular (`RF04`).
    8. `PrivacyAccountScreen`: Modo Discreto (`CA09`) com prévia real da tela bloqueada via `DiscreetScheduler`, contraceptivo hormonal (`CA05`), bloqueio por PIN e exclusão total LGPD (`CA10`).
- **Escopo OUT:**
  - Publicação direta nas lojas Google Play / App Store (depende de chaves de assinatura de produção e revisão jurídica/clínica da Seção 11).

## 2. Modelos de Domínio & Persistência

Reutiliza integralmente os modelos validados de `mobile/shared` (`CyclePredictionResult`, `MonthlyCalendarGrid`, `DailyLogEntry`, `PrivateNoteEntry`, `ScheduledNotification`, `SuggestionItem`, `HormoneCurveDataset`, `LabResultRecord`, `ShareCategory`) e `BrioDatabase` (SQLDelight), acrescentando:
- **`ClinicalCycleTaxonomy` (`mobile/shared`)**: catálogo clínico-emocional estruturado das 4 fases (`MENSTRUAL`, `FOLLICULAR`, `OVULATORY`, `LUTEAL`) com síntese fisiológica/neuroquímica (estrogênio, progesterona, LH, FSH, testosterona, serotonina, dopamina, GABA, TCB e metabolismo), mais de 60 opções categorizadas com chaves de ícones vetoriais próprios (`BrioGlyphKey`) para:
  - **Humor & Sentimentos** (Equilíbrio/Expansão, Sensibilidade/Introspecção, Tensão/Sobrecarga);
  - **Sintomas, Corpo, Sono & Muco Cervical** (Dores 0..10 para cólica, cabeça/enxaqueca, lombar e mamas; energia, pele, digestão, sono e evolução do muco cervical);
  - **Libido, Desejos Alimentares & Vontades Relacionais** (`DesireLevel` compatível com `public.desire_level` no PostgreSQL + nuances de desejo espontâneo/responsivo, desejos alimentares da fase lútea e vontades práticas a dois).
- **Curva Hormonal Contínua de 5 Hormônios (`TypicalHormonePoint`)**: pontos fisiológicos educativos (Estrogênio, Progesterona, Testosterona, LH e FSH, `0..100`, explicitamente rotulados como curva típica não medida conforme `RF21`), renderizados via spline cúbica suave com isolamento interativo por hormônio e marcador do dia atual do ciclo.
- **Design System Híbrido Aura × Flo com Fluidez iOS**: tira semanal de 7 dias estilo Flo, onda senoidal e orbe luminoso do ciclo, linha do tempo em curva-S das 4 fases (modos Creme Editorial e Musgo Noturno `#3B3F2D`), cards educativos com referências visuais curadas dos apps Flo e Lively, bottom-sheet rápido estilo iOS e física spring sem animações infinitas decorativas.

## 3. Contratos de API & Interfaces

### `BackendApiClient` (`mobile/composeApp`)
- Conecta em `http://10.0.2.2:8090` (Android Emulator) ou `http://127.0.0.1:8090` (Desktop JVM / ADB reverse), consumindo:
  - `POST /api/v1/auth/register` e `POST /api/v1/auth/login`
  - `POST /api/v1/invites` e `POST /api/v1/invites/accept`
  - `PUT /api/v1/links/{id}/permissions`, `PATCH /api/v1/links/{id}/pause`, `DELETE /api/v1/links/{id}`
  - `POST /api/v1/sync/push` e `GET /api/v1/partner/summary`
  - `GET /api/v1/me/export?format=json|pdf` e `DELETE /api/v1/me`
- Em ausência de rede, todas as telas operam 100% offline sobre o banco local e enfileiram mutações em `local_sync_outbox` (`Constituição Regra 5`, `CA04`).

## 4. Regras de Negócio & Invariantes

- `INV-UI-01` (**WCAG 2.2 AA & Zero Color-Only — RF06**): Todo marcador de calendário, gráfico hormonal e alerta combina cor de contraste `>= 4.5:1`, forma vetorial distinta e `contentDescription` semântico para TalkBack/leitores de tela.
- `INV-UI-02` (**Zero Emoji Icons & Anti-Slop**): Nenhum emoji é usado como ícone de navegação, marcador ou status; todos os símbolos visuais são desenhados em `Canvas`/`Path` vetorial.
- `INV-UI-03` (**Navegação Enxuta <= 5 Abas**): Barra inferior contém exatamente 5 destinos (`Hoje`, `Calendário`, `Diário`, `Casal`, `Mais`), com acesso em 1 toque às subtelas `Relações`, `Hormônios & PDF` e `Avisos & Conta LGPD`, e alvos mínimos de `48.dp`.
- `INV-UI-04` (**Visão Distinta por Perfil**): Quando autenticado como `Parceiro(a)`, a UI oculta formulários exclusivos da titular e renderiza apenas os blocos autorizados por `share_permissions` e não pausados (`CA02`, `CA03`, `RF04.1`), mantendo edição apenas do próprio campo em `IntimacyScreen` (`CA06`).

## 5. Conformidade LGPD & Segurança (Zero-Trust)

- Consentimento LGPD Art. 11 exibido em cartão destacado no `OnboardingScreen` com bloqueio do botão de criação de conta até marcação explícita e idade `>= 18` anos.
- Exclusão de conta (`CA10`) exige confirmação em duas etapas na `PrivacyAccountScreen`, limpando estado/banco local e disparando `DELETE /api/v1/me`.

## 6. Edge Cases & Modos de Falha

- `EC-UI-01`: Backend offline ao salvar diário ou ciclo -> salva localmente no SQLDelight, mantém `local_sync_outbox` pendente e informa estado offline sem bloquear a usuária.
- `EC-UI-02`: Contraceptivo hormonal supressor ativado -> anel da tela Hoje, calendário mensal, tela de relações e prévia de avisos removem imediatamente qualquer referência ativa à janela fértil (`CA05`).
- `EC-UI-03`: Confirmar exclusão LGPD -> limpa sessão local e retorna imediatamente para `OnboardingScreen`.

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

### `AC-UI-01`: Fluxo completo do controlador das 8 telas offline-first (`CA01`–`CA10`)
- **Test Target:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/BrioAppControllerTest.kt`
- **Dado** o `BrioAppController` inicializado com banco SQLDelight em memória
- **Quando** a titular concluir o onboarding 18+ com consentimento LGPD, registrar ciclo e diário (`espaco` + `colica 7`), registrar relação sem preservativo na janela fértil, alternar contraceptivo supressor e solicitar exclusão LGPD
- **Então** as 8 telas refletem previsões (`CA01`), precedência de sugestões (`CA07`), alerta fértil (`CA08`), supressão hormonal (`CA05`), avisos discretos (`CA09`) e limpeza total na exclusão (`CA10`)

### `AC-UI-02`: Compilação nativa Android Debug APK e Desktop JVM sem erros
- **Test Target:** `:composeApp:assembleDebug` e `:composeApp:desktopJar`
- **Dado** o projeto Gradle multiplataforma configurado com Android SDK 35 e JDK 21
- **Quando** executar `./mobile/gradlew -p mobile :composeApp:desktopTest :composeApp:assembleDebug`
- **Então** os testes passam e o pacote Android `.apk` e o target Desktop compilam com `BUILD SUCCESSFUL`
