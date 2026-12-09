# SPEC: Backend de Produção — Auth Argon2id/JWT, Rate Limit e Relatório PDF Clínico (`t9-production-auth-ratelimit-pdf`)

- **Status:** `APPROVED`
- **Data:** `2026-12-09`
- **Arquitetura Alvo:** `Backend Rust (Axum + Tokio + SQLx + Argon2id + JWT HS256 + PostgreSQL 17 RLS)`
- **Referência Pai:** `.specs/mvp-ciclo-a-dois/SPEC.md` (`RF01`, `RF02`, `US09`, `US10`, `CA04`, `CA10`)

## 1. Contexto & Objetivo

- **Problema:** Para operar em produção pública sem depender de endpoints de bootstrap local, o backend precisa prover cadastro e login reais com hash de senha **Argon2id**, tokens **JWT RFC 7519 com expiração (`exp`)**, proteção anti-brute-force (**rate limiting `429`**) nas rotas sensíveis, suporte completo a todas as entidades sincronizáveis no `/sync/push` e exportação real em **PDF clínico (`application/pdf`)** além de JSON em `GET /api/v1/me/export`.
- **Escopo IN:**
  - `POST /api/v1/auth/register` (validação 18+, consentimento LGPD Art. 11 atômico em `consents`, hash Argon2id e emissão de JWT HS256 com TTL de 24h).
  - `POST /api/v1/auth/login` (verificação Argon2id anti-enumeração + JWT HS256).
  - `GET /api/v1/me` (perfil autenticado via RLS).
  - Rate limiter sliding-window em memória (`5` tentativas / `15` min -> `429 Too Many Requests`) aplicado a `POST /api/v1/auth/login` e `POST /api/v1/invites/accept`.
  - Gerador determinístico de relatório clínico PDF 1.4 (`GET /api/v1/me/export?format=pdf`, `Content-Type: application/pdf`).
  - Extensão de `POST /api/v1/sync/push` para suportar também `contraceptives`, `private_notes` e `lab_results`.
- **Escopo OUT:**
  - Integração com SDKs proprietários externos de OAuth Apple/Google (exige credenciais de conta developer nas lojas).

## 2. Modelos de Domínio & Persistência

Opera sobre as tabelas existentes em `0001_init_schema_and_rls.sql`:

| Tabela | Operações | Regras / Segurança | PII / LGPD |
| :--- | :--- | :--- | :--- |
| `users` | `INSERT` (`register`), `SELECT` (`login`, `GET /me`) | `email` lowercase `UNIQUE`, `password_hash` Argon2id (`$argon2id$...`), `age >= 18` | `PII (Art. 5º, I)` |
| `consents` | `INSERT` na mesma transação do `register` | `versao = 1.0.0`, `escopo = saude_vida_sexual_art11` | `Auditoria LGPD (Art. 11)` |
| `contraceptives`, `private_notes`, `lab_results` | `UPSERT` idempotente em `/sync/push` | Vinculado a `owner_id = auth_user` sob RLS | `Sensível Saúde (Art. 11)` |

- **Migração:** Sem novas migrações; `users.password_hash` e demais tabelas já existem em `0001_init_schema_and_rls.sql`.

## 3. Contratos de API & Interfaces

### `POST /api/v1/auth/register`
- **Auth:** Público.
- **Request JSON:**
```json
{
  "nome": "Ana Silva",
  "email": "ana@exemplo.com",
  "password": "senha-forte-min-8-chars",
  "birth_date": "1996-05-10",
  "perfil": "titular",
  "lgpd_consent_accepted": true
}
```
- **Responses:**
  - `201 Created`: `{ "user": { "id": "uuid", "nome": "Ana Silva", "email": "ana@exemplo.com", "perfil": "titular" }, "access_token": "<jwt>", "expires_in_seconds": 86400 }`
  - `403 Forbidden`: `{ "code": "UNDERAGE_BLOCKED" }`
  - `409 Conflict`: `{ "code": "EMAIL_ALREADY_REGISTERED" }`
  - `422 Unprocessable Entity`: `{ "code": "LGPD_CONSENT_REQUIRED" | "WEAK_PASSWORD" | "INVALID_EMAIL" }`

### `POST /api/v1/auth/login`
- **Auth:** Público (Rate Limit: máx. 5 falhas / 15 min por e-mail).
- **Request JSON:** `{ "email": "ana@exemplo.com", "password": "..." }`
- **Responses:**
  - `200 OK`: `{ "user": {...}, "access_token": "<jwt>", "expires_in_seconds": 86400 }`
  - `401 Unauthorized`: `{ "code": "INVALID_CREDENTIALS" }`
  - `429 Too Many Requests`: `{ "code": "RATE_LIMIT_EXCEEDED" }`

### `GET /api/v1/me` e `GET /api/v1/me/export?format=json|pdf`
- **Auth:** Bearer JWT válido e não expirado.
- `GET /me/export?format=json` (default): `200 OK` (`application/json`).
- `GET /me/export?format=pdf`: `200 OK` (`application/pdf`, `Content-Disposition: attachment; filename="relatorio-clinico-ciclo-a-dois.pdf"`), iniciando com assinatura `%PDF-1.4`.

## 4. Regras de Negócio & Invariantes

- `INV-T9-01` (**Atomicidade de Cadastro + Consentimento LGPD**): Nenhuma linha em `users` é criada sem o respectivo registro em `consents` na mesma transação.
- `INV-T9-02` (**Hash de Senha Memory-Hard**): Senhas nunca trafegam para logs nem são salvas sem hash Argon2id com salt aleatório CSPRNG.
- `INV-T9-03` (**Expiração Estrita de JWT**): Tokens com `exp < now()` são rejeitados com `401 Unauthorized`.
- `INV-T9-04` (**Anti-Brute-Force `429`**): Exceder 5 tentativas inválidas em 15 minutos bloqueia novas tentativas com `429 Too Many Requests` em `/auth/login` e `/invites/accept`.
- `INV-T9-05` (**Relatório Clínico PDF Válido**): `format=pdf` gera binário PDF 1.4 autocontido contendo resumo clínico para consulta ginecológica (`US09`) sem expor dados de terceiros.

## 5. Conformidade LGPD & Segurança (Zero-Trust)

- **Anti-Enumeração:** `POST /api/v1/auth/login` retorna mensagem idêntica `INVALID_CREDENTIALS` para e-mail inexistente ou senha incorreta.
- **RLS na Leitura do Próprio Perfil/Relatório:** `GET /me` e `GET /me/export` rodam sempre sob `begin_rls_tx(user_id)`.

## 6. Edge Cases & Modos de Falha

- `EC-T9-01`: Senha `< 8` caracteres -> `422 WEAK_PASSWORD`.
- `EC-T9-02`: Token JWT expirado ou assinado com chave incorreta -> `401 UNAUTHORIZED`.
- `EC-T9-03`: 6ª tentativa consecutiva de código de convite inválido -> `429 RATE_LIMIT_EXCEEDED`.

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

### `AC-T9-01`: Cadastro real com Argon2id, consentimento LGPD, login JWT e rejeição de token expirado
- **Test Target:** `backend/tests/t9_production_auth_pdf_test.rs`
- **Dado** uma nova usuária maior de 18 anos com consentimento LGPD aceito
- **Quando** registrar via `POST /api/v1/auth/register` e autenticar via `POST /api/v1/auth/login`
- **Então** o hash salvo no banco é Argon2id, o login retorna JWT válido aceito em `GET /api/v1/me` e um JWT expirado é recusado com `401 Unauthorized`

### `AC-T9-02`: Rate limit bloqueia força bruta em login e convite com `429 Too Many Requests`
- **Test Target:** `backend/tests/t9_production_auth_pdf_test.rs`
- **Dado** 5 tentativas consecutivas de login com senha incorreta para o mesmo e-mail
- **Quando** uma 6ª tentativa for enviada dentro da janela de 15 minutos
- **Então** a API responde com `429 Too Many Requests` (`RATE_LIMIT_EXCEEDED`)

### `AC-T9-03`: Exportação de relatório clínico em PDF válido (`%PDF-1.4`)
- **Test Target:** `backend/tests/t9_production_auth_pdf_test.rs`
- **Dado** uma titular autenticada com ciclos, diário e exames laboratoriais sincronizados
- **Quando** chamar `GET /api/v1/me/export?format=pdf`
- **Então** a API retorna `200 OK` com `content-type: application/pdf` e corpo iniciando com `%PDF-1.4` e encerrando com `%%EOF`
