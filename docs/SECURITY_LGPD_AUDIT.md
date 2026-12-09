# Auditoria Zero-Trust, OWASP e LGPD — Fase T8 (`v0.1.0-beta`)

Relatório técnico objetivo de verificação das garantias de segurança, privacidade e critérios de aceite (`CA01`–`CA10`) para o fechamento da fase **T8**.

---

## 1. Matriz de Verificação dos Critérios de Aceite (`CA01`–`CA10`)

| Critério | Escopo | Evidência Automatizada | Status |
| :--- | :--- | :--- | :--- |
| `CA01` | Previsão 28d (menstruação `29/12`, ovulação `15/12`, fértil `10–16/12`) | `CyclePredictorTest.kt` + `MonthlyCalendarBuilderTest.kt` | Passou |
| `CA02` | Privacidade padrão opt-in (6 categorias `false` ao aceitar convite) | `t4_couple_sync_rls_test.rs` + trigger Postgres | Passou |
| `CA03` | Revogação silenciosa de categoria e limpeza via `revoked_categories` | `t4_couple_sync_rls_test.rs` (`partner_notified: false`) | Passou |
| `CA04` | Persistência offline e sync idempotente por `mutation_id` sem duplicar | `CycleAndDiaryRepositoryTest.kt` + `t4_couple_sync_rls_test.rs` | Passou |
| `CA05` | Contraceptivo hormonal supressor oculta fertilidade, calendário e avisos | `HormonalSuppressionTest.kt`, `MonthlyCalendarBuilderTest.kt`, `DiscreetCopyTest.kt` | Passou |
| `CA06` | Anti-BOLA em `intimacy_participants` (`403 Forbidden` para `user_id` alheio) | `t4_couple_sync_rls_test.rs` + `IntimacyAndSuggestionsTest.kt` | Passou |
| `CA07` | Precedência de vontade e dor do dia sobre fase ovulatória (`RF25–RF28`) | `IntimacyAndSuggestionsTest.kt` | Passou |
| `CA08` | Alerta educativo neutro em relação sem preservativo na janela fértil | `IntimacyAndSuggestionsTest.kt` | Passou |
| `CA09` | Notificações discretas na tela bloqueada sem termos sensíveis por padrão | `DiscreetCopyTest.kt` (`containsForbiddenTerms == false`) | Passou |
| `CA10` | Exclusão definitiva LGPD (`DELETE /api/v1/me` -> hard delete em cascata) | `t4_couple_sync_rls_test.rs` (`delete_my_account_lgpd()`) | Passou |

---

## 2. Conformidade LGPD (Lei 13.709/2018)

- **Art. 5º, II e Art. 11 (Dados Sensíveis de Saúde e Vida Sexual):**
  - Consentimento específico e destacado exigido antes de criação de conta (`AgeGate 18+` + `POST /api/v1/onboarding/validate` + tabela `consents`).
  - Banco local SQLDelight estruturado para cifra AES-256 via SQLCipher; chave fora do código-fonte.
  - Zero SDKs de anúncios, trackers ou venda de dados.
- **Art. 18 (Direitos do Titular):**
  - Portabilidade em JSON autenticada via RLS: `GET /api/v1/me/export`.
  - Eliminação definitiva de dados pessoais e vínculos: `DELETE /api/v1/me`.
  - Revogação de compartilhamento granular e silenciosa (`PUT /api/v1/links/{id}/permissions`, `PATCH /api/v1/links/{id}/pause`, `DELETE /api/v1/links/{id}`).

---

## 3. Hardening OWASP e Infraestrutura

- **Broken Object Level Authorization (BOLA/IDOR):**
  - Row-Level Security (RLS) habilitado em **14/14 tabelas** no PostgreSQL 17 (`0001_init_schema_and_rls.sql`), alimentado por `SET LOCAL app.current_user_id` por transação no Axum.
  - Verificação explícita de ownership em `PUT /permissions`, `PATCH /pause` e `POST /sync/push` (`intimacy_participants`).
- **Segurança de Transporte e Containers (`infra_lint.py` = `0` bloqueios):**
  - `backend/Dockerfile`: multi-stage (`rust:1.88-slim-bookworm` -> `debian:bookworm-slim`), execução non-root (`appuser`, UID `10001`), `HEALTHCHECK` ativo, zero segredos em `ENV`/`ARG`.
  - `docker-compose.yml`: PostgreSQL 17 vinculado exclusivamente a `127.0.0.1:5439`, `no-new-privileges:true`, `pids_limit: 256`, `mem_limit: 512m` e rotação de logs.
  - `infra/Caddyfile`: TLS 1.2+/1.3 com HSTS, `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy`, `Permissions-Policy` e `CSP`.
- **Restrição de Produção:**
  - O endpoint auxiliar `POST /api/v1/dev/bootstrap-couple` retorna `404` automaticamente quando `APP_ENV=production`.

---

## 4. Pendências Regulatórias e Clínicas Pré-Loja (Seção 11 da Spec)

Estes itens dependem de revisão humana/jurídica antes da publicação pública nas lojas:
1. Revisão clínica por ginecologista das curvas educativas, alertas e matriz de sugestões.
2. Validação jurídica de termos/política de privacidade, Google Play Health Guidelines, Apple HealthKit Guidelines e enquadramento Anvisa.
3. Provisão de certificados de produção (TLS, chaves de assinatura Android/iOS, FCM/APNs sem payload sensível).
