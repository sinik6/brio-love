# Brio Love — Ciclo a Dois

Documentação técnica e operacional do repositório, organizada sob **Spec-Driven Development (SDD)**.

- **Especificação de Produto (origem):** [spec_sdd_app_de_ciclo_menstrual_para_casais_1.md](./spec_sdd_app_de_ciclo_menstrual_para_casais_1.md)
- **Contrato SDD (Single Source of Truth):** [.specs/mvp-ciclo-a-dois/SPEC.md](./.specs/mvp-ciclo-a-dois/SPEC.md)
- **Grafo de Execução (DAG):** [.specs/mvp-ciclo-a-dois/dag.json](./.specs/mvp-ciclo-a-dois/dag.json)
- **Arquitetura SDD, Fluxo de Telas & Fluxogramas:** [docs/ARCHITECTURE_SDD_FLOWS.md](./docs/ARCHITECTURE_SDD_FLOWS.md)

---

## 1. Arquitetura do Sistema (Split Local-First)

O sistema adota arquitetura **Split**: cliente nativo multiplataforma offline-first em **Kotlin Multiplatform (KMP)** com banco local cifrado via **SQLCipher**, sincronizado com API assíncrona em **Rust (Axum + SQLx)** sobre **PostgreSQL 17 com Row-Level Security (RLS)**.

```mermaid
flowchart LR
    subgraph Client["Mobile App (mobile/ — KMP + Compose)"]
        UI["Compose Multiplatform UI"]
        Domain["Domain Engine (RN01-RN09 / RF25-RF28)"]
        Outbox["Sync Outbox (UUID Idempotent)"]
        Vault["SQLDelight + SQLCipher AES-256"]
        KeyStore["Keystore / Keychain (256-bit Key)"]

        UI --> Domain
        Domain --> Vault
        Domain --> Outbox
        KeyStore -.-> Vault
    end

    subgraph Server["Backend API (backend/ — Rust Axum + Tokio)"]
        Router["Axum Router (TLS 1.2+)"]
        Auth["Auth 18+ / LGPD / JWT Middleware"]
        Sync["Delta Sync & Partner Summary Filter"]
        SQLx["SQLx Pool (SET LOCAL app.current_user_id)"]

        Router --> Auth --> Sync --> SQLx
    end

    subgraph Data["PostgreSQL 17 (docker-compose.yml)"]
        RLS["Row-Level Security Policies (14 Tables)"]
        Triggers["Triggers (Opt-in Default FALSE / LGPD Purge)"]
        RLS --- Triggers
    end

    Outbox -- "POST /api/v1/sync/push" --> Router
    Router -- "GET /api/v1/sync/pull?since=" --> Vault
    SQLx --> RLS
```

---

## 2. Fluxo de Privacidade, Opt-in e Revogação Silenciosa

Todo compartilhamento nasce desligado (`CA02`). A titular controla permissões por categoria (`fases`, `sintomas`, `humor`, `desejo`, `relacoes`, `exames`) e o **Modo Pausa** (`RF04.1`). Revogações não notificam o parceiro e disparam limpeza do cache local no próximo sync (`CA03`).

```mermaid
sequenceDiagram
    participant T as Titular (App)
    participant API as Rust Axum API
    participant PG as PostgreSQL 17 (RLS)
    participant P as Parceiro (App + SQLCipher)

    T->>API: PUT /api/v1/links/{id}/permissions {humor: false}
    API->>PG: SET LOCAL app.current_user_id = titular_id
    API->>PG: UPDATE share_permissions SET liberado = FALSE
    PG-->>API: 200 OK (nenhuma notificacao push gerada)
    API-->>T: 200 OK

    P->>API: GET /api/v1/sync/pull?since=T0
    API->>PG: SET LOCAL app.current_user_id = partner_id
    PG-->>API: RLS bloqueia linhas de humor + flag revoked_categories=["humor"]
    API-->>P: Delta sem registros de humor + revoked_categories=["humor"]
    P->>P: DELETE cache local de humor no SQLCipher antes de renderizar UI
```

---

## 3. Modelo de Dados e Classificação LGPD

Todas as entidades sincronizáveis utilizam `UUID v4` gerado no cliente e colunas `created_at`, `updated_at` e `deleted_at` (soft delete para propagação de exclusão; `DELETE /me` executa hard delete em cascata).

```mermaid
erDiagram
    USERS ||--o{ CONSENTS : "aceita (Art. 11)"
    USERS ||--o{ COUPLE_INVITES : "gera (24h)"
    USERS ||--o| COUPLE_LINKS : "owner_id (max 1 ativo)"
    USERS ||--o| COUPLE_LINKS : "partner_id (max 1 ativo)"
    COUPLE_LINKS ||--|{ SHARE_PERMISSIONS : "6 categorias (default FALSE)"
    USERS ||--o{ CYCLES : "registra"
    USERS ||--o{ CONTRACEPTIVES : "informa"
    USERS ||--o{ DAILY_LOGS : "registra"
    USERS ||--o{ PRIVATE_NOTES : "escreve (privada default)"
    USERS ||--o{ INTIMACY_EVENTS : "registra"
    INTIMACY_EVENTS ||--o{ INTIMACY_PARTICIPANTS : "participa (self-only write)"
    USERS ||--o{ LAB_RESULTS : "anexa"
    USERS ||--o{ SUGGESTION_FEEDBACKS : "avalia"
    USERS ||--o{ SYNC_MUTATIONS : "idempotencia"
```

| Tabela | Classificação LGPD | Regra de Acesso (PostgreSQL RLS) |
| :--- | :--- | :--- |
| `users` | PII (`Art. 5º, I`) + `CHECK (age >= 18)` | Somente `app_current_user_id() = id` |
| `consents` | Auditoria (`Art. 11, I`) | Somente `app_current_user_id() = user_id` |
| `couple_invites` | Segurança (`code_hash` SHA-256, TTL 24h) | Somente `owner_id` |
| `couple_links` | PII Relacional (`1` ativo por conta) | `SELECT/DELETE` casal; `UPDATE` (`paused_at`) somente `owner_id` |
| `share_permissions` | Controle de Privacidade (`default FALSE`) | `SELECT` casal; escrita exclusiva `owner_id` |
| `cycles` / `contraceptives` | Sensível Saúde (`Art. 11`) | `owner_id` full; parceiro `SELECT` apenas com `fases = TRUE` |
| `daily_logs` | Sensível Saúde/Sexual (`Art. 11`) | `owner_id` full; parceiro lê somente via filtro por coluna no servidor |
| `private_notes` | Sensível Saúde (`Art. 11`) | `owner_id` full; parceiro `SELECT` apenas se `compartilhada = TRUE` e `sintomas = TRUE` |
| `intimacy_events` | Sensível Sexual (`Art. 11`) | `owner_id` full; parceiro `SELECT` apenas com `relacoes = TRUE` |
| `intimacy_participants` | Sensível Sexual (`Art. 11`) | Escrita estrita `app_current_user_id() = user_id` (`CA06` anti-BOLA) |
| `lab_results` | Sensível Saúde (`Art. 11`) | `owner_id` full; parceiro `SELECT` apenas com `exames = TRUE` |
| `suggestion_feedbacks` | Uso Interno | Somente `user_id` |
| `sync_mutations` | Controle de Idempotência (`CA04`) | Somente `user_id` |

---

## 4. Fluxo SDD (Spec-Driven Development)

Nenhuma alteração de código de produção avança sem contrato validado no Gate 0.

```mermaid
flowchart TD
    G0["Gate 0: SPEC.md + dag.json"] --> ValG0{"sdd_gate.py == 0"}
    ValG0 -- "Falha" --> G0
    ValG0 -- "OK" --> P1["Fase 1: TDD-Red (Testes a partir de AC-01..AC-10)"]
    P1 --> P2["Fase 2: Build Paralelo (owned_files disjuntos)"]
    P2 --> P3["Fase 3: TDD-Green (cargo test + gradlew jvmTest)"]
    P3 --> P4["Fase 4: Auditoria Zero-Trust (LGPD / OWASP / RLS)"]
    P4 --> P5["Fase 5: git_guard.py + Conventional Commits"]
```

---

## 5. Regras de Domínio e Constituição

### Constituição (Invariantes Inegociáveis)
1. **Soberania:** dados do ciclo pertencem à titular; compartilhamento opt-in por categoria e revogável silenciosamente.
2. **Transparência clínica:** previsões são estimativas estatísticas; o app não é método contraceptivo.
3. **LGPD Art. 11:** consentimento específico e destacado para saúde e vida sexual; exportação (`JSON`/`PDF`) e exclusão definitiva (`DELETE /me`).
4. **Zero rastreamento:** sem anúncios, venda de dados ou SDKs de tracking.
5. **Offline-first:** operação local completa com SQLCipher AES-256 e sync idempotente (LWW com autoridade da titular).
6. **Faixa etária:** restrito a maiores de 18 anos (`AgeGate` no cliente, backend e `CHECK` no Postgres).
7. **Sem obrigatoriedade:** nenhum registro diário ou sexual é obrigatório.
8. **Modo Discreto padrão:** notificações na tela bloqueada não exibem termos íntimos/clínicos (`CA09`).
9. **Linguagem neutra:** sem rankings, metas ou cobranças entre o casal (`RF19`, `RF20`).

### Motor de Previsão (`RN01–RN09`) e Sugestões (`RF25–RF28`)
- **Mediana (`RN02`):** últimos 6 ciclos válidos (fallback: valor informado ou `28` dias).
- **Próxima menstruação (`RN03`, `RN09`):** `ultimo_inicio + mediana`, com faixa `+-N` dias via MAD/IQR.
- **Ovulação e janela fértil (`RN04`, `RN05`):** `ovulacao = proxima_menstruacao - 14d`; `janela_fertil = [ovulacao - 5d, ovulacao + 1d]`.
- **Supressão hormonal (`RF08`, `CA05`):** contraceptivo ativo com `suprime_ovulacao = true` oculta ovulação, janela fértil e alertas de fertilidade.
- **Precedência de sugestões (`RF25`, `CA07`):** `P1` Vontade do dia (`espaço`, `carinho`) > `P2` Dor `>= 6` / humor `sobrecarregada` > `P3` Desejo `alto` + vontade `sexo` > `P4` Fase hormonal base. Nunca sugere medicamentos ou doses (`RF28`).

---

## 6. Contratos HTTP (`backend/`)

| Método | Rota | Autorização / Regra | Critério |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | Público (status, modo discreto e versão LGPD) | `T1` |
| `POST` | `/api/v1/onboarding/validate` | Valida 18+ (`403`) e LGPD Art. 11 (`422`) | `RF01` |
| `POST` | `/api/v1/auth/register` | Cadastro real 18+ + LGPD Art. 11 + hash Argon2id + JWT 24h | `RF01` |
| `POST` | `/api/v1/auth/login` | Login Argon2id anti-enumeração + Rate Limit (`429`) + JWT 24h | `RF01` |
| `GET` | `/api/v1/me` | Perfil autenticado via JWT RFC 7519 e PostgreSQL RLS | `RF01` |
| `POST` | `/api/v1/invites` | `titular` sem vínculo ativo; código único 24h | `RF02` |
| `POST` | `/api/v1/invites/accept` | 18+, sem vínculo ativo, rate-limited | `CA02` |
| `PUT` | `/api/v1/links/{id}/permissions` | Exclusivo `owner_id`; revogação silenciosa | `CA03` |
| `PATCH` | `/api/v1/links/{id}/pause` | Exclusivo `owner_id` (Modo Pausa) | `RF04.1` |
| `DELETE` | `/api/v1/links/{id}` | `owner_id` ou `partner_id`; limpa cache local | `RF04` |
| `POST` | `/api/v1/sync/push` | `Idempotency-Key` + `mutation_id`; anti-BOLA | `CA04`, `CA06` |
| `GET` | `/api/v1/sync/pull?since=` | Delta filtrado por RLS e categorias ativas | `CA03`, `CA04` |
| `POST` | `/api/v1/import/history` | Importação idempotente de histórico (Flo, Clue, Apple, Maya, CSV/JSON) | `T11` |
| `POST` / `GET` | `/api/v1/couple/messages` | Cutucadas visuais e fotos entre o casal vinculado | `T16` |
| `GET` | `/api/v1/partner/summary` | `partner_id`; omite categorias desligadas/pausadas | `CA02`, `CA07` |
| `GET` | `/api/v1/me/export` | Portabilidade LGPD (`json` / `pdf` clínico) | `US09` |
| `DELETE` | `/api/v1/me` | Hard delete atômico em cascata (`delete_my_account_lgpd`) | `CA10` |

---

## 7. Estrutura do Repositório

```text
brio-love/
├── .specs/
│   ├── mvp-ciclo-a-dois/           # Contrato técnico base (Seções 1 a 7 + Gherkin + dag.json)
│   └── t3..t17-*/                  # Specs incrementais SDD (ciclo, casal, auth, import, dark mode, chat, avisos)
├── backend/                        # API Rust (Axum + Tokio + SQLx)
│   ├── Cargo.toml
│   ├── migrations/
│   │   └── 0001_init_schema_and_rls.sql
│   └── src/
│       ├── main.rs                 # Bootstrap, Pool Postgres e aplicação de migrations
│       ├── lib.rs
│       ├── config.rs
│       ├── domain/
│       │   ├── age_gate.rs         # Verificação 18+
│       │   └── lgpd.rs             # Consentimento Art. 11 e ShareCategory
│       └── routes/
│           └── mod.rs              # Rotas HTTP e testes de integração
├── mobile/                         # App Kotlin Multiplatform (KMP + SQLDelight/SQLCipher)
│   ├── settings.gradle.kts
│   ├── build.gradle.kts
│   ├── gradle/libs.versions.toml
│   ├── shared/                     # Núcleo de domínio multiplataforma
│   │   ├── build.gradle.kts
│   │   └── src/
│   │       ├── commonMain/
│   │       │   ├── kotlin/com/briolove/shared/domain/
│   │       │   │   ├── AgeGate.kt
│   │       │   │   └── SharePermissions.kt
│   │       │   ├── kotlin/com/briolove/shared/cycle/   # Taxonomia clínica + calendário
│   │       │   └── sqldelight/com/briolove/shared/db/
│   │       │       └── BrioDatabase.sq
│   │       ├── commonTest/kotlin/com/briolove/shared/domain/
│   │       │   └── AgeGateAndPermissionsTest.kt
│   │       └── jvmTest/kotlin/com/briolove/shared/db/
│   │           └── BrioDatabaseTest.kt
│   └── composeApp/                 # Cliente Compose Multiplatform (Android + Desktop)
│       ├── build.gradle.kts
│       └── src/
│           ├── commonMain/
│           │   ├── composeResources/font/        # Cormorant Garamond + Plus Jakarta Sans (TTF embutidos)
│           │   └── kotlin/com/briolove/app/
│           │       ├── BrioComposeApp.kt         # Shell de navegação (sem Scaffold M3)
│           │       ├── theme/BrioTheme.kt        # BrioPalette (tokens Aura × Flo) + fontes
│           │       ├── ui/AuraDesign.kt          # Primitivas: top bar, pills, slider, ícones
│           │       ├── ui/AuraHomeComponents.kt  # Hoje: top bar, IA, humor, nav 5 abas
│           │       ├── ui/BrioCanvasGraphics.kt  # Week strip, onda, grade 4×3, splines
│           │       ├── screens/                  # 11 telas/overlays (Today, Phases, Calendar, DailyLog, Onboarding, etc.)
│           │       └── state/BrioAppController.kt
│           ├── androidMain/                      # Entrypoint Android (APK + BackHandler)
│           └── desktopMain/                      # Entrypoint Desktop (390×844, resizable=false)
├── design-system/                 # Design System Aura × Flo (fonte autoritativa)
│   ├── aura-flo/                  #   HTML de referência + screenshot + README de tokens
│   └── ciclo-a-dois/              #   MASTER.md + tokens.json (W3C DTCG)
├── docs/                          # Arquitetura SDD, fluxo de telas, fluxogramas e auditoria LGPD/OWASP
├── docker-compose.yml              # PostgreSQL 17 isolado (127.0.0.1:5439)
├── .env.example                    # Template de ambiente local (sem segredos)
├── .editorconfig
├── .gitattributes
├── .gitignore
└── spec_sdd_app_de_ciclo_menstrual_para_casais_1.md
```

---

## 8. Execução Local e Validação

### Pré-requisitos
- Rust (`rustc` / `cargo` + `sqlx-cli`)
- JDK 21 + Android SDK (para targets Android no KMP)
- Docker + Docker Compose
- `psql` (`postgresql-client`) e `sqlcipher`

### Subir a base local (PostgreSQL 17 + Backend Rust)
```bash
cp .env.example .env
docker compose up -d --wait
cargo run --manifest-path backend/Cargo.toml
```

Verificação rápida:
```bash
curl -sSf http://127.0.0.1:8090/health
```

O Android Emulator usa `http://10.0.2.2:8090` por padrão para acessar o backend do host. Para apontar um build a um backend remoto, informe uma URL HTTPS alcançável pelos dois dispositivos:
```bash
./mobile/gradlew -p mobile -PbrioApiUrl=https://api.seu-dominio.example :composeApp:assembleRelease
```
Cutucadas e fotos são sincronizadas pela API enquanto o app está ativo. Push garantido com o app encerrado depende de configurar FCM/APNs para o projeto.

### Executar testes e gates SDD
```bash
# Testes do backend Rust (domínio + rotas)
cargo test --manifest-path backend/Cargo.toml

# Testes do core Kotlin Multiplatform + SQLDelight + Compose Multiplatform (9 telas + overlays)
./mobile/gradlew -p mobile :shared:jvmTest :composeApp:desktopTest --no-daemon

# Abrir o app nativo Compose Multiplatform Desktop (WSLg / Linux / macOS / Windows)
./mobile/gradlew -p mobile :composeApp:run

# Renderizar todas as telas em 390×844 (@2x, headless) para comparação com os artboards
ANDROID_HOME=$HOME/Android/Sdk ./mobile/gradlew -p mobile \
  :composeApp:desktopTest --tests "com.briolove.app.AllScreensScreenshotTest" --no-daemon -q
#   saída: /tmp/opencode/s_*.png

# Gerar o APK Android nativo (mobile/composeApp/build/outputs/apk/debug/composeApp-debug.apk)
./mobile/gradlew -p mobile :composeApp:assembleDebug --no-daemon

# Gate determinístico SDD (SPEC.md + dag.json)
python3 ~/.agents/skills/spec-driven-development/scripts/sdd_gate.py .specs/mvp-ciclo-a-dois

# Gate de pré-commit (bloqueio de secrets e Conventional Commits)
python3 ~/.agents/skills/git-conventional-workflow/scripts/git_guard.py --check-staged
```

---

## 9. Roadmap de Entregas

| Fase | Escopo | Critérios de Aceite | Status |
| :--- | :--- | :--- | :--- |
| **T1 Base** *(MVP)* | Repo SDD, Postgres 17 + RLS, API Rust, KMP + SQLDelight, 18+ e LGPD | Login/Auth base, schema e RLS ativos | Concluído |
| **T2 Previsão** *(MVP)* | Motor estatístico puro (`RN01–RN09`) e supressão hormonal (`RF08`) | `AC-01`, `AC-05` | Concluído |
| **T3 Ciclo** *(MVP)* | Telas Hoje (anel), Calendário (cor + ícone) e Diário rápido | `US01–US03` | Concluído (Core KMP) |
| **T4 Casal** *(MVP)* | Convite 24h, permissões opt-in, Modo Pausa, sync delta e `partner/summary` | `AC-02`, `AC-03`, `AC-04` | Concluído |
| **T5 Avisos** *(MVP)* | Notificações locais agendadas e Modo Discreto na tela bloqueada | `US05`, `AC-09` | Concluído |
| **T6 Intimidade** | Relações bilaterais, isolamento de orgasmo e alerta fértil | `AC-06`, `AC-08` | Concluído |
| **T7 Extras** | Motor de sugestões do dia, curvas hormonais vs. exames e PDF clínico | `US08–US12`, `AC-07` | Concluído |
| **T8 Lançamento** | Auditoria Zero-Trust/LGPD, `DELETE /me`, container hardening e beta | `AC-10` | Concluído |
| **T9 Redesign** | App 100% idêntico à referência **Aura × Flo** (tokens estritos, 6 artboards, fontes embutidas, zero Material 3) | 9 pontos de auditoria Hoje + screenshots headless | Concluído |
| **T10 Experiência & Calendário** | Paleta adaptativa por fase, tipografia uniforme (`Plus Jakarta Sans`), animações suaves, coração de intimidade, check-in menstrual e calendário interativo com humor/libido/sensações + recomendações por dia | Compose Desktop/KMP + Web Studio (`http://127.0.0.1:8090/`) | Concluído |
| **T11 Importação de Histórico** | Parser e endpoint idempotente para histórico de Flo, Clue, Apple Saúde, Maya e CSV/JSON | `t11-cycle-history-import` | Parcial (Backend/Parser ok; UI pendente) |
| **T12–T14 Evoluções Planejadas** | Motor adaptativo, avatares modulares Open Peeps e diálogo silencioso de rituais do casal | `t12..t14` | Draft / Approved |
| **T15 Tema Noturno** | Modo escuro Aura (`darkThemeEnabled`) com contraste WCAG AA | `t15-dark-mode` | Concluído |
| **T16 Cutucadas & Fotos** | Envio e sincronização de cutucadas visuais e fotos do casal (`POST/GET /api/v1/couple/messages`) | `t16-couple-nudges-chat` | Parcial (In-app ok; push remoto futuro) |
| **T17 Central de Notificações** | Inbox interna (`NotificationCenterScreen`), filtros `NUDGE_INBOX` / `PHOTO_INBOX` e banner in-app | `t17-in-app-notification-center` | Em implementação |

### Detalhes da Atualização Visual & Interativa (T10)
- **Tipografia Uniforme (`Plus Jakarta Sans`)**: unificada em `BrioTheme.kt` (Compose) e `backend/web/index.html` (CSS `--font-ui` / `--font-editorial`), eliminando misturas serif/sans-serif e fallbacks.
- **Paleta Adaptativa por Fase**: Menstruação (rosa `#E05D86`), Fase Folicular (laranja salmão `#E57F54`), Período Fértil (vermelho rosado `#D94A6A`), Ovulação (azul `#4C8EDB`) e Fase Lútea (rosa malva `#D47686`), acompanhando o fundo ambiente e os componentes.
- **Animações Suaves e Elegantes**: curvas cúbicas `cubic-bezier(0.22, 1, 0.36, 1)` desaceleradas para o card principal (`GoldenPhaseHeroWidget`), curva S contínua da tela **Fases**, gráficos hormonais (`HormoneCurveCanvas` / `HormoneSpline`), toggles animados e check-in menstrual (`1s` após abertura).
- **Indicador de Intimidade**: coração nos dias com registro de relação sexual com gotículas sutis em branco; pulsa suavemente quando há 2+ orgasmos.
- **Calendário Interativo**: seleção de qualquer dia com registro direto de menstruação, humor, sensações/sintomas (incluindo `safada`), libido, relação íntima e **Recomendações para o Dia** dinâmicas (baseadas no `SuggestionEngine` e rituais botânicos).
- **Uso Pessoal (Casal)**: interface limpa de siglas corporativas/comerciais (`LGPD`, `Art. 11`, planos pagos) mantendo a privacidade local-first e o atalho de cutucar/enviar indiretas ao parceiro no ícone de notificação.
