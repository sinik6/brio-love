# Arquitetura SDD, Fluxo de Telas e Fluxogramas — Brio Love

Documentação técnica consolidada do projeto **Brio Love (Ciclo a Dois)**, refletindo o estado atual do código em `mobile/` (Kotlin Multiplatform + Compose Multiplatform) e `backend/` (Rust Axum + PostgreSQL 17 RLS), organizada sob **Spec-Driven Development (SDD)**.

---

## 1. Catálogo SDD (`.specs/`)

Todas as decisões de domínio, contratos HTTP, invariantes LGPD e critérios Gherkin residem em `.specs/<slug>/SPEC.md` e `.specs/<slug>/dag.json`.

| Slug | Escopo Principal | Status na Spec |
| :--- | :--- | :--- |
| `mvp-ciclo-a-dois` | Constituição, modelo de dados RLS, sync delta e MVP completo | `APPROVED` |
| `t3-ciclo-calendario-diario` | Telas Hoje, Calendário acessível e Diário offline-first | `APPROVED` |
| `t4-casal-permissoes-sync` | Convite 24h, permissões opt-in, Modo Pausa e revogação silenciosa | `APPROVED` |
| `t5-avisos-modo-discreto` | Notificações locais agendadas e Modo Discreto | `APPROVED` |
| `t6-t7-intimidade-sugestoes-hormonios` | Intimidade bilateral, `SuggestionEngine`, curvas hormonais e PDF | `APPROVED` |
| `t9-production-auth-ratelimit-pdf` | Auth Argon2id/JWT HS256, rate limiting e relatório PDF clínico | `APPROVED` |
| `t10-mobile-compose-8-screens` | App nativo Compose Multiplatform (8+ telas, Aura × Flo, sem M3) | `APPROVED` |
| `t11-cycle-history-import` | Importação de histórico (Flo, Clue, Apple Saúde, Maya, CSV/JSON) | `PARTIAL` |
| `t12-adaptive-cycle-hormone-engine` | Motor estatístico adaptativo e dinâmica hormonal normalizada | `Draft` |
| `t13-modular-open-peeps-avatars` | Sistema modular de avatares customizáveis (Open Peeps) | `Draft` |
| `t14-couple-rituals-dialogue` | Rituais colaborativos do casal (rascunho inicial) | `Draft` |
| `t14-dialogo-rituais-casal` | Diálogo silencioso de rituais, limite de ajuste e cancelamento | `APPROVED` |
| `t15-dark-mode` | Tema noturno Aura (`darkThemeEnabled`) | `APPROVED` |
| `t16-couple-nudges-chat` | Cutucadas visuais e fotos do casal (`POST/GET /api/v1/couple/messages`) | `APPROVED` |
| `t17-in-app-notification-center` | Central interna de notificações (`NotificationCenterScreen`) | `APPROVED` |
| `t18-navigation-dedup-ux-copy-overhaul` | Deduplicação de navegação ("1 Destino = 1 Casa"), copywriting Dual-Label do casal, guarda LGPD multi-abas, status bar Android e gestos | `APPROVED` |

### Pipeline SDD Obrigatório

```mermaid
flowchart TD
    G0["Gate 0: .specs/&lt;slug&gt;/SPEC.md + dag.json"] --> ValG0{"sdd_gate.py == 0"}
    ValG0 -- "Erro de schema / conflito owned_files" --> G0
    ValG0 -- "OK" --> P1["Fase 1: TDD-Red (Gherkin AC-01..AC-N)"]
    P1 --> P2["Fase 2: Build Paralelo (owned_files disjuntos)"]
    P2 --> P3["Fase 3: TDD-Green (cargo test + gradlew jvmTest/desktopTest)"]
    P3 --> P4["Fase 4: Auditoria Zero-Trust (LGPD / OWASP / RLS)"]
    P4 --> P5["Fase 5: git_guard.py --check-staged + Conventional Commits"]
```

---

## 2. Fluxo de Telas & Navegação Mobile (`BrioComposeApp.kt`)

### 2.1 Estrutura do Shell e Ordem das Abas

O shell principal (`AuthenticatedAppShell`) não utiliza `Scaffold` ou `TopAppBar` do Material 3. Ele combina:
1. **Flag de Autenticação (`AUTH_FLOW_ENABLED`):** atualmente `false` para acesso direto ao shell; quando `true`, exibe `OnboardingScreen` até `controller.isAuthenticated == true`.
2. **Bottom Navigation (`AuraBottomNav`):** exibe **5 abas primárias** em ordem visual fixa (`visualTabIndex`):
   - Índice `0`: `AppPrimaryTab.TODAY` (**Hoje**) → `TodayScreen`
   - Índice `1`: `AppPrimaryTab.MORE` (**Fases**) → `PhasesScreen`
   - Índice `2`: `AppPrimaryTab.DIARY` (**Meu Corpo**) → `HormonesAndReportScreen`
   - Índice `3`: `AppPrimaryTab.CALENDAR` (**Calendário**) → `CalendarScreen`
   - Índice `4`: `AppPrimaryTab.COUPLE` (**Casal**) → `PrivacyAccountScreen`
3. **Camada Modal (`AppOverlay`):** 9 overlays canônicos renderizados acima do shell com `fadeIn(180ms)` / `fadeOut(140ms)` (sem `DialogWindow` separada e sem duplicar abas primárias).
4. **Banners Globais (`inAppNotification` & `UiFeedbackBanner`):** alerta do casal no topo (abre `NOTIFICATION_CENTER`) e confirmação/erro de ações na base (`LiveRegionMode.Polite`).
5. **Barras do Sistema Android (`MainActivity.kt` — `enableEdgeToEdge` + `WindowInsetsControllerCompat`):** `isDarkTopSystemBar` e `isDarkBottomSystemBar` sincronizam em tempo real ícones escuros de bateria/rede em fundos claros e brancos no modo Escuro, Fases Musgo e foto ampliada.
6. **Precedência Hierárquica do Botão/Gesto Voltar (`BrioAppController.handleBackPress()`):**
   - `enlargedPhoto != null` → fecha lightbox da foto.
   - `NUDGE_INBOX` / `PHOTO_INBOX` → retorna para `NOTIFICATION_CENTER`.
   - `COUPLE_CHAT` → retorna para `PARTNER_NUDGES`.
   - Demais overlays → fecha overlay (`activeOverlay = null`).
   - `activeOverlay == null && activeTab != TODAY` → retorna para `AppPrimaryTab.TODAY`.

### 2.2 Fluxograma Completo de Telas e Overlays

```mermaid
flowchart TD
    Start(["Entrada do App"]) --> AuthCheck{"AUTH_FLOW_ENABLED?"}
    AuthCheck -- "true e !isAuthenticated" --> Onb["OnboardingScreen<br/>(Cadastro, 18+ DatePicker, LGPD Art. 11)"]
    Onb -- "Sucesso" --> Shell
    AuthCheck -- "false ou isAuthenticated" --> Shell["AuthenticatedAppShell<br/>(AuraBottomNav 5 abas raiz sem Voltar/Fechar)"]

    subgraph Tabs["Abas Primárias (visualTabIndex 0..4)"]
        T0["0: TodayScreen<br/>(AppPrimaryTab.TODAY — Hoje)"]
        T1["1: PhasesScreen<br/>(AppPrimaryTab.MORE — Fases Curva-S)"]
        T2["2: HormonesAndReportScreen<br/>(AppPrimaryTab.DIARY — Meu Corpo, Exames & PDF)"]
        T3["3: CalendarScreen<br/>(AppPrimaryTab.CALENDAR — Calendário Multi-Mês)"]
        T4["4: PrivacyAccountScreen<br/>(AppPrimaryTab.COUPLE — Nosso Espaço & Conta)"]
    end

    Shell --> T0 & T1 & T2 & T3 & T4

    %% Banner in-app
    Banner["Banner Top (inAppNotification)"] -- "Toque (se overlay == null)" --> O_NC

    %% Overlays
    subgraph Overlays["Camada Modal Canônica (AppOverlay)"]
        O_DL["DAILY_LOG<br/>DailyLogScreen (seção contextual)"]
        O_INT["INTIMACY<br/>IntimacyScreen (DatePicker)"]
        O_CP["COUPLE_PERMISSIONS<br/>CouplePermissionsScreen"]
        O_CH["CLINICAL_HELP<br/>ClinicalHelpScreen"]
        O_NC["NOTIFICATION_CENTER<br/>NotificationCenterScreen"]
        O_NI["NUDGE_INBOX<br/>NotificationCenterScreen"]
        O_PI["PHOTO_INBOX<br/>NotificationCenterScreen"]
        O_PN["PARTNER_NUDGES<br/>CoupleConnectionScreen"]
        O_CC["COUPLE_CHAT<br/>CoupleConnectionScreen"]
    end

    T0 -- "Ícone Sino (Notificações)" --> O_NC
    T0 -- "Ícone Conexão / Card Mandar Carinho" --> O_PN
    T0 -- "CTA Hero (FLOW/ALL) & Como estou hoje" --> O_DL
    T0 -- "Card Registrar Intimidade" --> O_INT
    T2 -- "Toque em TCB / LH" --> O_DL
    T3 -- "Editar Diário da Data" --> O_DL
    T3 -- "Detalhes e Proteção" --> O_INT
    T4 -- "Conexão e Permissões" --> O_CP
    T4 -- "Nosso Cantinho & Carinhos" --> O_PN & O_CC
    T4 -- "Cuidado Clínico & Ajuda" --> O_CH

    O_NC -- "Cutucadas Recebidas" --> O_NI
    O_NC -- "Fotos Recebidas" --> O_PI
    O_NC -- "Mandar Carinho de Volta" --> O_PN
    O_CC -- "Voltar Hierárquico" --> O_PN
    O_PN -- "Abrir Nosso Chat" --> O_CC
```

### 2.3 Mapeamento Arquivo ↔ Tela

| Tela / Componente | Arquivo (`mobile/composeApp/src/commonMain/kotlin/com/briolove/app/`) | Papel |
| :--- | :--- | :--- |
| Shell & Navegação | `BrioComposeApp.kt` | `AUTH_FLOW_ENABLED`, `AuthenticatedAppShell`, `AuraBottomNav`, `AppOverlay`, banner in-app |
| Back Android | `androidMain/.../MainActivity.kt` | `BackHandler` para fechar overlay e retornar à aba `TODAY` |
| Onboarding | `screens/OnboardingScreen.kt` | Nome, e-mail, senha, `BirthDatePickerField` (18+) e aceite LGPD Art. 11 |
| Hoje | `screens/TodayScreen.kt` | Anel do ciclo, humor, sugestões do dia, check-in menstrual e atalhos |
| Fases | `screens/PhasesScreen.kt` | Curva S contínua e detalhamento das 4 fases + período fértil |
| Meu Corpo / Hormônios | `screens/HormonesAndReportScreen.kt` | Curvas hormonais, exames laboratoriais e exportação PDF/JSON |
| Calendário | `screens/CalendarScreen.kt` | Grade mensal interativa, marcadores de intimidade/fluxo e recomendações por dia |
| Casal / Privacidade | `screens/PrivacyAccountScreen.kt` | Gestão de vínculo, tema escuro, avisos discretos, exportação e exclusão de conta |
| Diário Rápido | `screens/DailyLogScreen.kt` | Registro diário de fluxo, dor, humor, desejo, sintomas, teste LH e notas |
| Intimidade | `screens/IntimacyScreen.kt` | Registro bilateral, proteção, orgasmo isolado (`self-only`) e alerta fértil |
| Permissões do Casal | `screens/CouplePermissionsScreen.kt` | Convite 24h, toggles opt-in por categoria, Modo Pausa e revogação |
| Conexão & Chat | `screens/CoupleConnectionScreen.kt` | Cutucadas visuais e envio de fotos do casal |
| Central de Avisos | `screens/NotificationCenterScreen.kt` | Inbox unificada, filtros `NUDGE_INBOX` e `PHOTO_INBOX` |

---

## 3. Fluxogramas de Domínio e Segurança

### 3.1 Onboarding, Idade 18+ e Consentimento LGPD Art. 11

```mermaid
flowchart TD
    A["Usuário preenche OnboardingScreen"] --> B["Valida BirthDatePickerField (idade >= 18)"]
    B -- "< 18 anos" --> Err18["Bloqueio 403 UNDERAGE_BLOCKED"]
    B -- ">= 18 anos" --> C{"Aceitou termo LGPD Art. 11?"}
    C -- "Não" --> ErrLGPD["Bloqueio 422 LGPD_CONSENT_REQUIRED"]
    C -- "Sim" --> D["POST /api/v1/auth/register<br/>(Argon2id + JWT HS256 24h)"]
    D --> E["PostgreSQL: INSERT users + consents<br/>+ share_permissions (todas FALSE)"]
    E --> F["isAuthenticated = true → AuthenticatedAppShell"]
```

### 3.2 Vínculo do Casal, Permissões Opt-in e Revogação Silenciosa

```mermaid
sequenceDiagram
    participant T as Titular (App)
    participant API as Backend Rust (Axum)
    participant PG as PostgreSQL 17 (RLS)
    participant P as Parceiro (App + SQLCipher)

    T->>API: POST /api/v1/invites (TTL 24h, code_hash SHA-256)
    API-->>T: Código de convite
    P->>API: POST /api/v1/invites/accept
    API->>PG: Cria couple_link ativo (max 1 por conta) + 6 permissões FALSE
    T->>API: PUT /api/v1/links/{id}/permissions {humor: false}
    API->>PG: SET LOCAL app.current_user_id = titular_id
    API->>PG: UPDATE share_permissions (sem gerar notificação)
    P->>API: GET /api/v1/sync/pull?since=T0
    API->>PG: RLS filtra categorias bloqueadas + retorna revoked_categories
    P->>P: Limpa cache local no SQLCipher antes de renderizar
```

### 3.3 Motor de Previsão (`RN01–RN09`) e Sugestões (`RF25–RF28`)

```mermaid
flowchart LR
    Cycles["Histórico de Ciclos<br/>(últimos 6 válidos)"] --> Median["Mediana (fallback 28d)<br/>+ Faixa MAD/IQR"]
    Contra["Contraceptivo Ativo<br/>suprime_ovulacao?"] -- "true" --> HideFert["Oculta ovulação,<br/>janela fértil e alertas"]
    Contra -- "false" --> Fert["Ovulação = prox - 14d<br/>Janela = [ov - 5d, ov + 1d]"]

    Logs["DailyLogEntry<br/>(Vontade, Dor, Humor, Desejo)"] --> P1{"P1: Vontade =<br/>espaço ou carinho?"}
    P1 -- "Sim" --> S1["Sugestão P1 (acolhimento)"]
    P1 -- "Não" --> P2{"P2: Dor >= 6 ou<br/>sobrecarregada?"}
    P2 -- "Sim" --> S2["Sugestão P2 (alívio/conforto)"]
    P2 -- "Não" --> P3{"P3: Desejo alto +<br/>vontade sexo?"}
    P3 -- "Sim" --> S3["Sugestão P3 (conexão íntima)"]
    P3 -- "Não" --> S4["Sugestão P4 (fase hormonal base)"]
```

### 3.4 Cutucadas, Fotos e Central de Notificações (`T16` / `T17`)

```mermaid
flowchart TD
    Send["CoupleConnectionScreen<br/>(Cutucada ou Foto)"] --> APIPost["POST /api/v1/couple/messages"]
    APIPost --> Poll["Sync / Inbox<br/>GET /api/v1/couple/messages"]
    Poll --> Banner["Exibe inAppNotification<br/>(se overlay == null)"]
    Banner -- "Toque" --> Center["NotificationCenterScreen<br/>(NOTIFICATION_CENTER)"]
    Center -- "Filtro Cutucadas" --> NudgeBox["NUDGE_INBOX"]
    Center -- "Filtro Fotos" --> PhotoBox["PHOTO_INBOX"]
```

---

## 4. Contratos HTTP Ativos (`backend/src/routes/mod.rs`)

| Método | Rota | Descrição / Regra |
| :--- | :--- | :--- |
| `GET` | `/` e `/brio-logo.png` | Preview Web e logo estático |
| `GET` | `/health` | Status, `discreet_mode_default` e versão LGPD |
| `POST` | `/api/v1/dev/bootstrap-couple` | Seed de casal dev (bloqueado com `404` se `APP_ENV=production`) |
| `POST` | `/api/v1/onboarding/validate` | Valida elegibilidade 18+ (`403`) e LGPD Art. 11 (`422`) |
| `POST` | `/api/v1/auth/register` | Cadastro Argon2id + JWT HS256 24h |
| `POST` | `/api/v1/auth/login` | Login Argon2id anti-enumeração + Rate Limit (`429`) + JWT 24h |
| `POST` | `/api/v1/invites` | Gera convite único com TTL 24h (`owner_id` sem vínculo ativo) |
| `POST` | `/api/v1/invites/accept` | Aceita convite (18+, sem vínculo ativo, rate-limited) |
| `PUT` | `/api/v1/links/{id}/permissions` | Atualiza permissões opt-in (`owner_id` exclusivo, revogação silenciosa) |
| `PATCH` | `/api/v1/links/{id}/pause` | Ativa/desativa Modo Pausa (`owner_id` exclusivo) |
| `DELETE` | `/api/v1/links/{id}` | Encerra vínculo (`owner_id` ou `partner_id`) |
| `POST` | `/api/v1/sync/push` | Push idempotente (`Idempotency-Key` + `mutation_id`, anti-BOLA) |
| `GET` | `/api/v1/sync/pull` | Delta sync filtrado por RLS e categorias ativas |
| `POST` | `/api/v1/import/history` | Importação idempotente de histórico externo (Flo, Clue, Apple, Maya, CSV/JSON) |
| `POST` | `/api/v1/couple/messages` | Envia cutucada ou foto para o parceiro vinculado |
| `GET` | `/api/v1/couple/messages` | Lista inbox de cutucadas e fotos do casal |
| `GET` | `/api/v1/partner/summary` | Resumo filtrado do parceiro (omite categorias desligadas/pausadas) |
| `GET` | `/api/v1/me` | Perfil autenticado via JWT e RLS |
| `DELETE` | `/api/v1/me` | Exclusão definitiva LGPD em cascata (`delete_my_account_lgpd`) |
| `GET` | `/api/v1/me/export` | Exportação LGPD (`json` ou `pdf` clínico) |

---

## 5. Validação e Gates Locais

```bash
# 1. Validar contrato SDD de qualquer spec
python3 ~/.agents/skills/spec-driven-development/scripts/sdd_gate.py .specs/<slug>

# 2. Testes Backend Rust
cargo test --manifest-path backend/Cargo.toml

# 3. Testes KMP Shared + Compose Desktop
./mobile/gradlew -p mobile :shared:jvmTest :composeApp:desktopTest --no-daemon

# 4. Gate pré-commit
python3 ~/.agents/skills/git-conventional-workflow/scripts/git_guard.py --check-staged
```
