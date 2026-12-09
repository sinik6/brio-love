# SPEC: Fase T4 — Casal, Permissões Opt-in, Sync Delta e Exclusão LGPD (`t4-casal-permissoes-sync`)

- **Status:** `APPROVED`
- **Data:** `2026-12-08`
- **Arquitetura Alvo:** `Backend Rust (Axum + Tokio + SQLx + PostgreSQL 17 RLS)`
- **Referência Pai:** `.specs/mvp-ciclo-a-dois/SPEC.md` (`US04`, `RF02–RF04.1`, `CA02`, `CA03`, `CA04`, `CA06`, `CA10`)

## 1. Contexto & Objetivo

- **Problema:** O backend precisa expor os contratos REST de vínculo de casal (convite único 24h), controle granular de permissões por categoria (todas desligadas por padrão), Modo Pausa temporário, sincronização delta offline-first idempotente, resumo do parceiro filtrado no servidor e exclusão definitiva de conta conforme LGPD.
- **Escopo IN:**
  - Extrator autenticado Bearer (HMAC-SHA256) e contexto transacional `SET LOCAL app.current_user_id` para enforçar PostgreSQL RLS.
  - Endpoints `POST /api/v1/invites`, `POST /api/v1/invites/accept`, `PUT /api/v1/links/{id}/permissions`, `PATCH /api/v1/links/{id}/pause`, `DELETE /api/v1/links/{id}`, `POST /api/v1/sync/push`, `GET /api/v1/sync/pull`, `GET /api/v1/partner/summary` e `DELETE /api/v1/me`.
  - Testes de integração reais contra PostgreSQL 17 validando `CA02`, `CA03`, `CA04`, `CA06` e `CA10`.
- **Escopo OUT:**
  - Envio de push remoto FCM/APNs (Fase T5) e renderização de PDF clínico (Fase T7).

## 2. Modelos de Domínio & Persistência

Opera diretamente sobre as tabelas criadas na migration `backend/migrations/0001_init_schema_and_rls.sql`:

| Tabela | Operações T4 | Regras / Constraints | PII / LGPD |
| :--- | :--- | :--- | :--- |
| `couple_invites` | `INSERT` (`code_hash` SHA-256, TTL 24h), `UPDATE used_at` | Uso único, expiração 24h | `Segurança` |
| `couple_links` | `INSERT` (`status='active'`), `UPDATE paused_at`, `UPDATE status='revoked'` | Máx. 1 vínculo ativo por usuário (`RF02`) | `PII Relacional` |
| `share_permissions` | Auto-init `FALSE` via trigger; `UPDATE liberado` pela titular | 6 categorias exaustivas (`RF03`, `CA02`) | `Controle Privacidade` |
| `sync_mutations` | `INSERT ... ON CONFLICT DO NOTHING` por `mutation_id` | Idempotência estrita (`CA04`) | `Controle Sync` |
| `cycles`, `daily_logs`, `intimacy_events`, `intimacy_participants` | `UPSERT` via `/sync/push`; leitura filtrada via `/partner/summary` e `/sync/pull` | Anti-BOLA `user_id == auth_user` em `intimacy_participants` (`CA06`) | `Sensível Saúde/Sexual (Art. 11)` |

- **Migração:** Nenhuma alteração destrutiva; usa integralmente `0001_init_schema_and_rls.sql`.

## 3. Contratos de API & Interfaces

### `POST /api/v1/invites` e `POST /api/v1/invites/accept`
- **Auth:** Bearer token válido.
- `POST /invites` -> `201 Created`: `{ "invite_id": "uuid", "code": "XXXX-XXXX", "expires_at": "..." }` (`409` se já houver vínculo ativo).
- `POST /invites/accept` (`{ "code": "XXXX-XXXX" }`) -> `201 Created`: `{ "link_id": "uuid", "status": "active", "permissions": { "fases": false, "sintomas": false, "humor": false, "desejo": false, "relacoes": false, "exames": false } }` (`410` expirado/inválido, `409` vínculo ativo).

### `PUT /api/v1/links/{id}/permissions`, `PATCH /api/v1/links/{id}/pause` e `DELETE /api/v1/links/{id}`
- `PUT /permissions`: exclusivo `owner_id` (`403` para parceiro); atualiza categorias e retorna permissões atualizadas sem notificar parceiro.
- `PATCH /pause`: exclusivo `owner_id` (`403` para parceiro); `{ "paused": true | false }`.
- `DELETE /links/{id}`: `owner_id` ou `partner_id`; revoga vínculo (`status='revoked'`, `deleted_at=now()`).

### `POST /api/v1/sync/push`, `GET /api/v1/sync/pull`, `GET /api/v1/partner/summary` e `DELETE /api/v1/me`
- `POST /sync/push`: processa lote de `mutations`, deduplica por `mutation_id` (`CA04`) e retorna `403` se tentar escrever `intimacy_participants` de outro `user_id` (`CA06`).
- `GET /partner/summary` e `GET /sync/pull`: retorna apenas blocos de categorias com `liberado = true` e `paused_at IS NULL`, listando `revoked_categories` e `link_revoked` para limpeza do cache local (`CA02`, `CA03`).
- `DELETE /me`: invoca `public.delete_my_account_lgpd()` e retorna `204 No Content` (`CA10`).

## 4. Regras de Negócio & Invariantes

- `INV-T4-01`: Toda conta pode manter no máximo 1 `couple_link` ativo (`RF02`).
- `INV-T4-02`: Ao aceitar convite, todas as 6 categorias nascem `false` (`CA02`).
- `INV-T4-03`: Desligar categoria ou ativar Modo Pausa bloqueia leitura imediatamente no servidor e devolve `revoked_categories` no sync sem emitir alerta ao parceiro (`CA03`, `RF04.1`).
- `INV-T4-04`: Reenvio do mesmo `mutation_id` em `/sync/push` é idempotente e não duplica registros (`CA04`).
- `INV-T4-05`: Em `intimacy_participants`, `payload.user_id != auth_user_id` é sempre recusado com `403 Forbidden` (`CA06`).
- `INV-T4-06`: `DELETE /me` remove irreversivelmente usuário, registros sensíveis, consentimentos e vínculos (`CA10`).

## 5. Conformidade LGPD & Segurança (Zero-Trust)

- **Tokens e Hashes:** Códigos de convite nunca são armazenados em texto claro (apenas SHA-256 em `code_hash`); tokens Bearer assinados com HMAC-SHA256.
- **Anti-BOLA/IDOR:** Toda operação em dados sensíveis executa `SET LOCAL app.current_user_id` dentro de transação Postgres, combinando RLS no banco com validação explícita de ownership na camada Axum.
- **Zero Logs Sensíveis:** Logs estruturados registram apenas códigos HTTP e IDs técnicos opacos, nunca sintomas, humor ou dados sexuais.

## 6. Edge Cases & Modos de Falha

- `EC-T4-01`: Parceiro tentando chamar `PUT /permissions` ou `PATCH /pause` -> `403 Forbidden`.
- `EC-T4-02`: Reutilização de código de convite já aceito ou expirado -> `410 Gone`.
- `EC-T4-03`: Titular tentando aceitar o próprio convite -> `400 Bad Request`.
- `EC-T4-04`: `mutation_id` repetido em `/sync/push` -> `200 OK` com contagem `duplicates_ignored` sem duplicar dados.

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

### `AC-T4-01`: Vínculo por convite 24h com privacidade padrão tudo desligado (`CA02`)
- **Test Target:** `backend/tests/t4_couple_sync_rls_test.rs`
- **Dado** uma titular com registros de ciclo e humor que gera um convite 24h
- **Quando** um parceiro aceitar o convite e consultar `GET /api/v1/partner/summary`
- **Então** todas as 6 categorias retornam `false` e nenhum dado da titular é exposto

### `AC-T4-02`: Revogação silenciosa de categoria e Modo Pausa (`CA03`, `RF04.1`)
- **Test Target:** `backend/tests/t4_couple_sync_rls_test.rs`
- **Dado** que a titular liberou `humor`, o parceiro visualizou o humor e em seguida a titular desligou `humor` (ou ativou Modo Pausa)
- **Quando** o parceiro consultar `GET /api/v1/partner/summary` ou `GET /api/v1/sync/pull`
- **Então** o histórico de humor desaparece da resposta e `humor` aparece em `revoked_categories`

### `AC-T4-03`: Idempotência de sync offline e anti-BOLA em orgasmo (`CA04`, `CA06`)
- **Test Target:** `backend/tests/t4_couple_sync_rls_test.rs`
- **Dado** um lote enviado duas vezes com o mesmo `mutation_id` e uma tentativa de alterar `intimacy_participants` de outro `user_id`
- **Quando** `POST /api/v1/sync/push` processar as requisições
- **Então** o reenvio idempotente não duplica linhas e a tentativa de edição de orgasmo alheio retorna `403 Forbidden`

### `AC-T4-04`: Exclusão definitiva de conta e vínculo (`CA10` / LGPD)
- **Test Target:** `backend/tests/t4_couple_sync_rls_test.rs`
- **Dado** uma titular com registros e vínculo ativo
- **Quando** chamar `DELETE /api/v1/me`
- **Então** a API retorna `204 No Content` e todos os registros e vínculos da titular são removidos definitivamente do PostgreSQL
