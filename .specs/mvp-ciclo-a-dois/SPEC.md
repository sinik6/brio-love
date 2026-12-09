# SPEC: Ciclo a Dois — App de Ciclo Menstrual para Casais (`mvp-ciclo-a-dois`)

- **Status:** `APPROVED`
- **Data:** `2026-12-08`
- **Versão de Origem:** `0.2 Expandida` (`spec_sdd_app_de_ciclo_menstrual_para_casais_1.md`)
- **Arquitetura Alvo:** `Fullstack Mobile Local-First (Arquitetura Split)` — **Mobile:** Kotlin Multiplatform (KMP) + Compose Multiplatform + SQLDelight com SQLCipher; **Backend:** Rust (`Axum` + `SQLx` + `Tokio`) + PostgreSQL com Row-Level Security (RLS).

## 1. Contexto & Objetivo

- **Problema:** Aplicativos tradicionais de ciclo menstrual tratam o acompanhamento como experiência isolada (sem visão nativa para casais) ou expõem dados íntimos sem granularidade, privacidade visual e acolhimento emocional. O **Ciclo a Dois** (`brio-love`) permite que a **Titular** registre ciclo, sintomas, humor, desejo, vontades e relações com soberania total dos dados, enquanto o **Parceiro(a)** acompanha **estritamente o que ela liberar (opt-in)** e recebe sugestões práticas, acolhedoras e não culpabilizadoras.
- **Escopo IN:**
  - Perfis **Titular** (soberana sobre dados do ciclo, permissões e revogação silenciosa) e **Parceiro(a)** (leitura filtrada por permissão e escrita restrita à própria participação em eventos do casal).
  - Autenticação 18+ com consentimento LGPD destacado (`RF01`), vínculo único por código de uso único válido por 24h (`RF02`), permissões por categoria desligadas por padrão (`RF03`), desvinculação imediata com limpeza de cache (`RF04`) e **Modo Pausa** (`RF04.1`).
  - Registro e calendário cíclico mensal com cor + ícone (`RF05–RF08`), anel do ciclo na tela Hoje (`RF08.1`) e motor determinístico de previsão estatística (`RN01–RN09`) com supressão de janela fértil/ovulação sob contraceptivo hormonal (`RF08`).
  - Diário rápido (`RF09–RF15`): humor (1–5), dores (0–10), sensações, notas privadas por padrão, vontades do dia, desejo sexual e biomarcadores opcionais (temperatura basal, LH, peso, medicamentos).
  - Registro bilateral de relações (`RF16–RF20.1`) sem rankings/metas, com isolamento estrito por participante no campo de orgasmo e alerta educativo neutro de relação desprotegida na janela fértil (`RF18`).
  - Educação hormonal por fase (`RF21, RF22.1`), registro separado de exames laboratoriais (`RF22`), exportação JSON + PDF clínico e exclusão total de conta (`CA10`).
  - Notificações locais com **Modo Discreto por padrão** na tela bloqueada (`RF23–RF24.1`) e motor local de sugestões do dia com precedência de registros diários sobre a fase hormonal (`RF25–RF28`).
  - Operação **100% offline-first** com banco local cifrado via **SQLCipher** e sincronização delta idempotente (`CA04`).
- **Escopo OUT:**
  - Método contraceptivo oficial ou dispositivo médico certificado para evitar gravidez.
  - Diagnóstico clínico, prescrição/dosagem de medicamentos (`RF28`) ou telemedicina.
  - Rede social/comunidade pública, anúncios, venda de dados ou SDKs de rastreamento/analytics de terceiros.
  - Modo gestação e integração com smartwatches (fases futuras pós-v1).

## 2. Modelos de Domínio & Persistência

Todas as entidades sincronizáveis utilizam chaves primárias `UUID v4` geradas no cliente (idempotência offline) e possuem colunas de auditoria de sincronização `created_at TIMESTAMPTZ NOT NULL DEFAULT now()`, `updated_at TIMESTAMPTZ NOT NULL DEFAULT now()` e `deleted_at TIMESTAMPTZ NULL` (soft delete para propagação de revogação/exclusão via sync delta, exceto no expurgo definitivo `DELETE /me`, que executa `HARD DELETE` em cascata).

| Entidade | Campo | Tipo | Constraints / Índices | PII / LGPD |
| :--- | :--- | :--- | :--- | :--- |
| `users` | `id` | `UUID` | `PK` | `PII (Identificador)` |
| `users` | `nome` | `VARCHAR(120)` | `NOT NULL` | `PII (Art. 5º, I)` |
| `users` | `email` | `VARCHAR(255)` | `UNIQUE NOT NULL` | `PII (Art. 5º, I)` |
| `users` | `nascimento` | `DATE` | `NOT NULL, CHECK (age >= 18)` | `PII (Verificação 18+)` |
| `users` | `perfil` | `ENUM('titular','parceiro')` | `NOT NULL` | `Interno` |
| `consents` | `id` | `UUID` | `PK` | `Auditoria LGPD` |
| `consents` | `user_id` | `UUID` | `FK -> users(id) ON DELETE CASCADE, INDEX` | `Auditoria LGPD` |
| `consents` | `versao` | `VARCHAR(32)` | `NOT NULL` | `Público` |
| `consents` | `escopo` | `VARCHAR(64)` | `NOT NULL` (`saude_vida_sexual_art11`) | `Auditoria LGPD` |
| `consents` | `aceito_em` | `TIMESTAMPTZ` | `NOT NULL` | `Auditoria LGPD` |
| `couple_invites` | `id` | `UUID` | `PK` | `Interno` |
| `couple_invites` | `owner_id` | `UUID` | `FK -> users(id) ON DELETE CASCADE` | `Interno` |
| `couple_invites` | `code_hash` | `CHAR(64)` | `UNIQUE NOT NULL` (SHA-256 do código único) | `Segurança` |
| `couple_invites` | `expires_at` | `TIMESTAMPTZ` | `NOT NULL` (`created_at + 24h`) | `Interno` |
| `couple_invites` | `used_at` | `TIMESTAMPTZ` | `NULL` | `Interno` |
| `couple_links` | `id` | `UUID` | `PK` | `Interno` |
| `couple_links` | `owner_id` | `UUID` | `FK -> users(id) ON DELETE CASCADE` | `PII Relacional` |
| `couple_links` | `partner_id` | `UUID` | `FK -> users(id) ON DELETE CASCADE` | `PII Relacional` |
| `couple_links` | `status` | `ENUM('active','revoked')` | `NOT NULL DEFAULT 'active'` | `Interno` |
| `couple_links` | `paused_at` | `TIMESTAMPTZ` | `NULL` (Modo Pausa `RF04.1`) | `Interno` |
| `share_permissions` | `link_id` | `UUID` | `PK(link_id, categoria), FK -> couple_links(id) ON DELETE CASCADE` | `Controle Privacidade` |
| `share_permissions` | `categoria` | `ENUM('fases','sintomas','humor','desejo','relacoes','exames')` | `PK(link_id, categoria)` | `Controle Privacidade` |
| `share_permissions` | `liberado` | `BOOLEAN` | `NOT NULL DEFAULT FALSE` (`RF03 / CA02`) | `Controle Privacidade` |
| `cycles` | `id` | `UUID` | `PK` | `Sensível Saúde (Art. 11)` |
| `cycles` | `owner_id` | `UUID` | `FK -> users(id) ON DELETE CASCADE` | `Sensível Saúde (Art. 11)` |
| `cycles` | `inicio` | `DATE` | `NOT NULL` | `Sensível Saúde (Art. 11)` |
| `cycles` | `fim` | `DATE` | `NULL, CHECK (fim IS NULL OR fim >= inicio)` | `Sensível Saúde (Art. 11)` |
| `cycles` | `fluxo_medio` | `ENUM('escape','leve','medio','intenso')` | `NULL` | `Sensível Saúde (Art. 11)` |
| `cycles` | `cor` | `VARCHAR(32)` | `NULL` | `Sensível Saúde (Art. 11)` |
| `cycles` | `coagulos` | `BOOLEAN` | `NULL` | `Sensível Saúde (Art. 11)` |
| `contraceptives` | `id` | `UUID` | `PK` | `Sensível Saúde (Art. 11)` |
| `contraceptives` | `owner_id` | `UUID` | `FK -> users(id) ON DELETE CASCADE` | `Sensível Saúde (Art. 11)` |
| `contraceptives` | `tipo` | `VARCHAR(64)` | `NOT NULL` | `Sensível Saúde (Art. 11)` |
| `contraceptives` | `suprime_ovulacao` | `BOOLEAN` | `NOT NULL DEFAULT FALSE` (`RF08 / CA05`) | `Sensível Saúde (Art. 11)` |
| `contraceptives` | `inicio` | `DATE` | `NOT NULL` | `Sensível Saúde (Art. 11)` |
| `contraceptives` | `fim` | `DATE` | `NULL` | `Sensível Saúde (Art. 11)` |
| `daily_logs` | `id` | `UUID` | `PK` | `Sensível Saúde/Sexual` |
| `daily_logs` | `owner_id` | `UUID` | `FK -> users(id) ON DELETE CASCADE, UNIQUE(owner_id, data)` | `Sensível Saúde/Sexual` |
| `daily_logs` | `data` | `DATE` | `NOT NULL` | `Sensível Saúde/Sexual` |
| `daily_logs` | `humor` | `JSONB` | `NOT NULL DEFAULT '[]'` (lista de tags) | `Sensível Saúde` |
| `daily_logs` | `humor_intensidade` | `SMALLINT` | `NULL, CHECK (humor_intensidade BETWEEN 1 AND 5)` | `Sensível Saúde` |
| `daily_logs` | `dores` | `JSONB` | `NOT NULL DEFAULT '{}'` (mapa tipo -> `0..10`) | `Sensível Saúde` |
| `daily_logs` | `sensacoes` | `JSONB` | `NOT NULL DEFAULT '[]'` | `Sensível Saúde` |
| `daily_logs` | `desejo` | `ENUM('sem_desejo','baixo','medio','alto','nao_informar')` | `NULL` | `Sensível Sexual (Art. 11)` |
| `daily_logs` | `vontades` | `JSONB` | `NOT NULL DEFAULT '[]'` | `Sensível Relacional` |
| `daily_logs` | `temp_basal` | `NUMERIC(4,2)` | `NULL` | `Sensível Saúde` |
| `daily_logs` | `teste_lh` | `ENUM('positivo','negativo','indeterminado')` | `NULL` | `Sensível Saúde` |
| `daily_logs` | `peso_kg` | `NUMERIC(5,2)` | `NULL` | `Sensível Saúde` |
| `daily_logs` | `medicamentos` | `JSONB` | `NOT NULL DEFAULT '[]'` | `Sensível Saúde` |
| `private_notes` | `id` | `UUID` | `PK` | `Sensível Saúde` |
| `private_notes` | `owner_id` | `UUID` | `FK -> users(id) ON DELETE CASCADE` | `Sensível Saúde` |
| `private_notes` | `data` | `DATE` | `NOT NULL` | `Sensível Saúde` |
| `private_notes` | `texto` | `TEXT` | `NOT NULL` | `Sensível Saúde` |
| `private_notes` | `compartilhada` | `BOOLEAN` | `NOT NULL DEFAULT FALSE` (`RF12`) | `Controle Privacidade` |
| `intimacy_events` | `id` | `UUID` | `PK` | `Sensível Sexual (Art. 11)` |
| `intimacy_events` | `owner_id` | `UUID` | `FK -> users(id) ON DELETE CASCADE` | `Sensível Sexual (Art. 11)` |
| `intimacy_events` | `data` | `DATE` | `NOT NULL` | `Sensível Sexual (Art. 11)` |
| `intimacy_events` | `hora_opcional` | `TIME` | `NULL` | `Sensível Sexual (Art. 11)` |
| `intimacy_events` | `preservativo` | `ENUM('sim','nao','nao_informar')` | `NOT NULL DEFAULT 'nao_informar'` | `Sensível Sexual (Art. 11)` |
| `intimacy_events` | `metodos` | `JSONB` | `NOT NULL DEFAULT '[]'` | `Sensível Sexual (Art. 11)` |
| `intimacy_participants` | `event_id` | `UUID` | `PK(event_id, user_id), FK -> intimacy_events(id) ON DELETE CASCADE` | `Sensível Sexual (Art. 11)` |
| `intimacy_participants` | `user_id` | `UUID` | `PK(event_id, user_id), FK -> users(id) ON DELETE CASCADE` | `Sensível Sexual (Art. 11)` |
| `intimacy_participants` | `orgasmo` | `ENUM('sim','nao','nao_informar')` | `NOT NULL DEFAULT 'nao_informar'` | `Sensível Sexual (Art. 11)` |
| `intimacy_participants` | `quantidade` | `SMALLINT` | `NULL, CHECK (quantidade IS NULL OR quantidade >= 0)` | `Sensível Sexual (Art. 11)` |
| `lab_results` | `id` | `UUID` | `PK` | `Sensível Saúde (Art. 11)` |
| `lab_results` | `owner_id` | `UUID` | `FK -> users(id) ON DELETE CASCADE` | `Sensível Saúde (Art. 11)` |
| `lab_results` | `hormonio` | `VARCHAR(32)` | `NOT NULL` (`estrogenio`, `progesterona`, `lh`, `fsh`, etc.) | `Sensível Saúde (Art. 11)` |
| `lab_results` | `valor` | `NUMERIC(10,4)` | `NOT NULL` | `Sensível Saúde (Art. 11)` |
| `lab_results` | `unidade` | `VARCHAR(24)` | `NOT NULL` | `Sensível Saúde (Art. 11)` |
| `lab_results` | `referencia` | `VARCHAR(120)` | `NULL` | `Sensível Saúde (Art. 11)` |
| `lab_results` | `data` | `DATE` | `NOT NULL` | `Sensível Saúde (Art. 11)` |
| `suggestion_feedbacks` | `id` | `UUID` | `PK` | `Uso Interno` |
| `suggestion_feedbacks` | `user_id` | `UUID` | `FK -> users(id) ON DELETE CASCADE` | `Uso Interno` |
| `suggestion_feedbacks` | `rule_id` | `VARCHAR(64)` | `NOT NULL` | `Uso Interno` |
| `suggestion_feedbacks` | `ajudou` | `BOOLEAN` | `NOT NULL` | `Uso Interno` |
| `suggestion_feedbacks` | `data` | `DATE` | `NOT NULL` | `Uso Interno` |

- **Índices Compostos e Parciais:**
  - `idx_couple_links_one_active_owner`: `UNIQUE (owner_id) WHERE status = 'active' AND deleted_at IS NULL` (`RF02`: máximo 1 vínculo ativo por conta).
  - `idx_couple_links_one_active_partner`: `UNIQUE (partner_id) WHERE status = 'active' AND deleted_at IS NULL`.
  - `idx_cycles_owner_inicio`: `(owner_id, inicio DESC) WHERE deleted_at IS NULL`.
  - `idx_daily_logs_owner_data`: `(owner_id, data DESC) WHERE deleted_at IS NULL`.
  - `idx_sync_delta_*`: `(owner_id, updated_at)` em todas as tabelas sincronizáveis para `GET /sync/pull?since=`.
- **Persistência Local e Migração:**
  - No dispositivo móvel, o banco SQLite é cifrado integralmente com **SQLCipher (AES-256-CBC / HMAC-SHA512)** cuja chave de 256 bits é gerada via CSPRNG e armazenada exclusivamente no Keystore (Android) / Keychain (iOS).
  - Migrações SQL numeradas, aditivas e idempotentes tanto no servidor Postgres quanto no banco local cifrado.

## 3. Contratos de API & Interfaces

Todos os endpoints exigem `Authorization: Bearer <jwt>` e TLS 1.2+. Mutações aceitam `Idempotency-Key: <uuid-v4>`.

### `POST /api/v1/invites`
- **Auth / RBAC:** `Authenticated` (`perfil = titular`, sem vínculo ativo).
- **Request JSON:** `{}`
- **Responses:**
  - `201 Created`: `{ "invite_id": "uuid", "code": "A9K3-7P2M", "expires_at": "2026-12-09T20:49:00Z" }`
  - `409 Conflict`: `{ "code": "ACTIVE_LINK_EXISTS", "detail": "Conta já possui vínculo ativo." }`

### `POST /api/v1/invites/accept`
- **Auth / RBAC:** `Authenticated` (usuário maior de 18 anos sem vínculo ativo; `user.id != owner_id`).
- **Rate Limit:** Máx. 5 tentativas inválidas / 15 min por IP e `user_id`.
- **Request JSON:** `{ "code": "A9K3-7P2M" }`
- **Responses:**
  - `201 Created`: `{ "link_id": "uuid", "status": "active", "permissions": { "fases": false, "sintomas": false, "humor": false, "desejo": false, "relacoes": false, "exames": false } }`
  - `400/410 Gone`: `{ "code": "INVITE_INVALID_OR_EXPIRED" }`
  - `409 Conflict`: `{ "code": "ACTIVE_LINK_EXISTS" }`

### `PUT /api/v1/links/{id}/permissions`
- **Auth / RBAC:** Exclusivo `owner_id` (Titular) do vínculo `{id}`.
- **Request JSON:**
```json
{
  "fases": true,
  "sintomas": false,
  "humor": false,
  "desejo": false,
  "relacoes": true,
  "exames": false
}
```
- **Responses:**
  - `200 OK`: `{ "link_id": "uuid", "updated_at": "2026-12-08T21:00:00Z", "permissions": { "fases": true, "sintomas": false, "humor": false, "desejo": false, "relacoes": true, "exames": false } }`
  - `403 Forbidden`: `{ "code": "OWNER_ONLY" }` (sem emitir notificação push de revogação ao parceiro — Constituição Regra 1).

### `PATCH /api/v1/links/{id}/pause` e `DELETE /api/v1/links/{id}`
- **Auth / RBAC:**
  - `PATCH /pause`: Exclusivo `owner_id` (`{ "paused": true | false }`). Quando `paused = true`, o parceiro deixa de receber atualizações em tempo real/resumos ativos sem desfazer o vínculo (`RF04.1`).
  - `DELETE /links/{id}`: Permitido para `owner_id` **ou** `partner_id` (`RF04`). Marca vínculo como `revoked` e dispara flag `wipe_partner_cache: true` na próxima sincronização do parceiro.

### `POST /api/v1/sync/push` e `GET /api/v1/sync/pull?since=<iso8601>`
- **Auth / RBAC:** `Authenticated`.
- **Idempotência:** Header `Idempotency-Key` + `mutation_id` (UUID v4) por operação da fila offline.
- **Request JSON (`POST /sync/push`):**
```json
{
  "mutations": [
    {
      "mutation_id": "uuid",
      "entity": "daily_logs",
      "entity_id": "uuid",
      "operation": "upsert",
      "client_updated_at": "2026-12-08T21:05:00Z",
      "payload": {
        "data": "2026-12-08",
        "humor": ["sensivel"],
        "humor_intensidade": 4,
        "dores": { "colica": 7 },
        "vontades": ["espaco"]
      }
    }
  ]
}
```
- **Regras de Autorização no Sync:**
  - `Parceiro` **jamais** pode fazer push em `cycles`, `daily_logs`, `private_notes`, `lab_results` ou `contraceptives` da titular (`403 Forbidden`).
  - Em `intimacy_participants`, qualquer tentativa de `user_id != jwt.sub` retorna `403 Forbidden` (`CA06`).
  - Em `GET /sync/pull`, se o solicitante for `parceiro`, o servidor filtra em nível de linha/coluna (RLS) **apenas** as categorias atualmente com `liberado = true` e `paused_at IS NULL`, retornando `revoked_categories: [...]` ou `link_revoked: true` para expurgo imediato do SQLCipher local do parceiro (`CA03`).

### `GET /api/v1/partner/summary`
- **Auth / RBAC:** `Authenticated` (`partner_id` de um `couple_link` ativo).
- **Responses:**
  - `200 OK`: Retorna somente os blocos permitidos pelas chaves ativas em `share_permissions` e as sugestões calculadas para o parceiro; campos de categorias desligadas são omitidos (nunca enviados nem como valor real mascarado no cliente). Se `paused_at != null` ou todas as permissões `false`, retorna estado neutro sem dados clínicos (`CA02`).

### `GET /api/v1/me/export` e `DELETE /api/v1/me`
- **Auth / RBAC:** `Authenticated`.
- **`GET /me/export?format=json|pdf`:** Exporta portabilidade LGPD em JSON completo ou relatório clínico PDF para consulta ginecológica (`US09`).
- **`DELETE /me`:** Executa exclusão irreversível em transação atômica de `users`, `consents`, `couple_links`, `cycles`, `daily_logs`, `private_notes`, `intimacy_events`, `intimacy_participants`, `lab_results`, `contraceptives` e invalida tokens ativos (`CA10`).

## 4. Regras de Negócio & Invariantes

- `INV-01` (**Soberania e Opt-in Silencioso — Constituição 1, RF03, CA02, CA03**): Todas as 6 categorias de compartilhamento nascem `false`. Revogar uma permissão ou ativar o Modo Pausa (`RF04.1`) bloqueia acesso na API imediatamente, apaga o cache local do parceiro no próximo sync e **nunca** dispara notificação informando que uma permissão foi removida.
- `INV-02` (**Cálculo Estatístico de Ciclo — RN01 a RN09**):
  - `RN01`: Duração de um ciclo $i$ = `inicio[i+1] - inicio[i]` em dias (do 1º dia de uma menstruação até a véspera da próxima).
  - `RN02`: Ciclo base = **mediana** dos últimos até 6 ciclos válidos concluídos. Sem histórico concluído, usa duração informada no onboarding ou `28` dias.
  - `RN03 / RN09`: `proxima_menstruacao = ultimo_inicio + mediana`. A margem $\pm N$ dias exibida usa o Desvio Absoluto Mediano (`MAD`) ou `IQR` dos últimos 6 ciclos válidos (mínimo $\pm 1$ dia quando há variação).
  - `RN04`: `ovulacao_estimada = proxima_menstruacao - 14 dias`.
  - `RN05`: `janela_fertil = [ovulacao_estimada - 5 dias, ovulacao_estimada + 1 dia]` (7 dias inclusivos).
  - `RN06`: Registro de `teste_lh = positivo` ou mudança bifásica de `temp_basal` refina a data estimada de ovulação do ciclo corrente e expõe o rótulo da fonte utilizada.
  - `RN07`: Histórico `< 3` ciclos concluídos recebe `confianca = baixa`; amplitude de variação `> 7` dias marca `ciclo_irregular = true` e amplia a faixa visual.
  - `RN08`: Ciclos `< 21` ou `> 35` dias geram sinalização educativa para conversa médica, mas não são descartados automaticamente sem confirmação da titular.
- `INV-03` (**Supressão Hormonal — RF08, CA05**): Se houver `contraceptives` ativo na data alvo com `suprime_ovulacao = true` (`inicio <= data` e `(fim IS NULL OR fim >= data)`), o motor omite `ovulacao_estimada` e `janela_fertil` do calendário, da tela Hoje e da agenda de notificações.
- `INV-04` (**Isolamento Bilateral em Relações — RF17, RF19, CA06**): Em `intimacy_participants`, cada membro do casal só cria/atualiza o registro onde `user_id == auth.uid()`. É proibida qualquer agregação de ranking, meta, streak ou placar sexual.
- `INV-05` (**Precedência do Motor de Sugestões — RF25 a RF28, CA07**): A avaliação local ordena regras por prioridade estrita:
  1. **Prioridade 1 (Máxima):** Vontades explícitas registradas hoje (ex.: `espaco` -> sugerir não insistir; `carinho/conversa` -> sugerir escuta ativa).
  2. **Prioridade 2 (Alta):** Dor intensa hoje (`>= 6` em cólica/lombar/cabeça) ou humor `sobrecarregada/ansiosa`.
  3. **Prioridade 3 (Média):** Desejo `alto` combinado com vontade `sexo`.
  4. **Prioridade 4 (Base):** Tendência da fase hormonal ativa quando não há sinais conflitantes hoje.
  - Feedback `ajudou / nao_ajudou` reordena desempates dentro da mesma prioridade (`RF27`). **Proibido** sugerir fármacos ou posologia; dor intensa (`>= 8` ou `>= 6` recorrente em múltiplos ciclos) adiciona recomendação neutra de avaliação médica (`RF28`).
- `INV-06` (**Modo Discreto e Privacidade Visual — Constituição 8, RF23, RF24.1, CA09**): Por padrão, nenhuma notificação contém os termos `menstruação`, `ovulação`, `fértil`, `sexo`, `orgasmo` ou `TPM`. Notificações ao parceiro só disparam se o vínculo estiver ativo, `paused_at IS NULL` e a categoria correspondente estiver `liberado = true`.

## 5. Conformidade LGPD & Segurança (Zero-Trust)

- **Dados Pessoais / Sensíveis (PII/PHI):**
  - `users.nome`, `users.email`, `users.nascimento`: Dados pessoais (`LGPD Art. 5º, I`).
  - `cycles`, `contraceptives`, `daily_logs`, `private_notes`, `intimacy_events`, `intimacy_participants`, `lab_results`: **Dados pessoais sensíveis referentes à saúde e à vida sexual (`LGPD Art. 5º, II e Art. 11`)**.
- **Base Legal (`LGPD Art. 11, I`):** Consentimento específico e destacado, registrado de forma auditável em `consents` antes de qualquer coleta de dados de ciclo/saúde, restrito a maiores de 18 anos (`Constituição Regra 6`).
- **Criptografia, Logs e Zero-Tracking:**
  - Em trânsito: TLS 1.2+ obrigatório.
  - Em repouso no cliente: Banco local cifrado via **SQLCipher** + bloqueio opcional por PIN/biometria (`Seção 7`).
  - Em logs/telemetria: **Proibido** registrar payloads ou campos clínicos/sexuais em logs de servidor ou crash reports (apenas IDs técnicos opacos de correlação e códigos de erro). Zero SDKs de anúncios ou trackers de terceiros (`Constituição Regra 4`).
- **Mitigação OWASP (Anti-BOLA/IDOR, RLS e Rate Limit):**
  - Políticas **Row-Level Security (RLS)** no Postgres garantem que `SELECT/UPDATE/DELETE` em dados da titular exigem `auth.uid() = owner_id`, liberando leitura parcial ao `partner_id` exclusivamente via views/queries parametrizadas que cruzam `couple_links(status='active', paused_at IS NULL)` e `share_permissions(liberado=true)`.
  - Escrita em `intimacy_participants` validada por constraint/RLS `auth.uid() = user_id` (`CA06`).
  - Código de convite entropia >= 40 bits, armazenado apenas como hash SHA-256 (`code_hash`), uso único, TTL de 24h e rate limit anti-brute-force.

## 6. Edge Cases & Modos de Falha

- `EC-01` (**Conflito Offline & Sincronização Idempotente — CA04**): Se o cliente reenviar o mesmo `mutation_id` após timeout de rede, o servidor reconhece a chave idempotente e retorna `200 OK` sem duplicar linhas. Em edições concorrentes offline, aplica-se *Last-Write-Wins (LWW)* por entidade/campo mantendo a **Titular como autoridade absoluta** sobre dados do ciclo e permissões.
- `EC-02` (**Revogação Concorrente com App do Parceiro Offline — CA03**): Se a titular desligar `humor` enquanto o parceiro está offline, a API cessa imediatamente qualquer retorno de `humor`, e assim que o dispositivo do parceiro reconectar e executar `GET /sync/pull`, o delta `revoked_categories: ["humor"]` executa `DELETE FROM daily_mood_cache` no SQLCipher local antes de renderizar a UI.
- `EC-03` (**Ciclos Irregulares, Extremos ou Sem Histórico — RN02, RN07, RN08**): Com 0 ciclos anteriores, usa 28 dias (ou valor declarado) com selo de `baixa confiança`. Ciclos de 18 ou 42 dias disparam alerta informativo não alarmista sugerindo conversa com ginecologista sem corromper nem apagar o registro.
- `EC-04` (**Tentativa de Uso por Menores de 18 Anos — Constituição 6, RF01**): No onboarding, data de nascimento indicando idade `< 18` anos bloqueia criação de conta antes de persistir qualquer dado sensível.
- `EC-05` (**Edição Retroativa de Menstruação Passada — RF07**): Ao alterar `inicio` ou `fim` de um ciclo passado, o motor recalcula atomicamente mediana, MAD/IQR, próxima menstruação, janela fértil e reagenda notificações locais pendentes.

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

### `AC-01`: Previsão estatística padrão de 28 dias (`CA01`)
- **Test Target:** `test/domain/prediction/cycle_predictor_test.dart`
- **Dado** um histórico com ciclo mediano de `28` dias, sem contraceptivo supressor e último início de menstruação em `2026-12-01`
- **Quando** o motor de previsão calcular o calendário do ciclo
- **Então** a próxima menstruação prevista deve ser `2026-12-29`, a ovulação estimada deve ser `2026-12-15` e a janela fértil deve cobrir de `2026-12-10` a `2026-12-16`

### `AC-02`: Privacidade padrão opt-in ao vincular parceiro (`CA02`)
- **Test Target:** `test/features/couple/default_permissions_test.dart`
- **Dado** um parceiro recém-vinculado via código válido de 24h a uma titular que já possui registros de ciclo, humor e relações
- **Quando** o parceiro consultar `GET /api/v1/partner/summary` ou abrir a tela inicial
- **Então** todas as 6 categorias de permissão estão desligadas (`false`) e nenhum dado clínico, emocional ou sexual da titular é retornado

### `AC-03`: Revogação silenciosa com limpeza local e remota (`CA03`)
- **Test Target:** `test/features/sync/permission_revocation_wipe_test.dart`
- **Dado** que a categoria `humor` estava liberada e sincronizada no aparelho do parceiro e a titular desligou a permissão `humor`
- **Quando** o aparelho do parceiro executar a sincronização (`GET /api/v1/sync/pull`)
- **Então** a API não retorna registros de humor, o banco SQLCipher local do parceiro apaga todo o histórico de humor em cache e nenhuma notificação de revogação é enviada ao parceiro

### `AC-04`: Persistência offline cifrada e sync idempotente sem duplicação (`CA04`)
- **Test Target:** `test/features/sync/offline_queue_idempotency_test.dart`
- **Dado** o aparelho sem conexão com a internet
- **Quando** a titular salvar um registro diário e posteriormente a conexão for restabelecida (mesmo com retry de rede do mesmo `mutation_id`)
- **Então** o registro aparece imediatamente na interface local cifrada e sincroniza com o servidor uma única vez sem duplicação

### `AC-05`: Supressão de ovulação e janela fértil por contraceptivo hormonal (`CA05`)
- **Test Target:** `test/domain/prediction/hormonal_suppression_test.dart`
- **Dado** que a titular cadastrou um método contraceptivo vigente com `suprime_ovulacao = true`
- **Quando** o calendário mensal e a agenda de avisos forem gerados
- **Então** nenhuma marcação visual nem notificação de ovulação ou janela fértil é exibida ou agendada

### `AC-06`: Bloqueio anti-BOLA na edição de orgasmo alheio (`CA06`)
- **Test Target:** `test/features/intimacy/participant_isolation_test.dart`
- **Dado** um `intimacy_event` registrado para o casal contendo participações da titular e do parceiro
- **Quando** um dos usuários enviar mutação tentando criar ou editar o campo `orgasmo` ou `quantidade` com `user_id` pertencente ao outro membro do casal
- **Então** a API e a política RLS recusam a operação com `403 Forbidden` mantendo o dado original intacto

### `AC-07`: Precedência de vontade e dor do dia sobre a fase hormonal (`CA07`)
- **Test Target:** `test/domain/suggestions/suggestion_engine_precedence_test.dart`
- **Dado** que a titular está na fase ovulatória (tendência base de alta energia), mas registrou hoje `vontades = ["espaco"]` e `dores = {"cabeca": 7}` com categorias liberadas ao parceiro
- **Quando** o motor de sugestões carregar as recomendações na tela do parceiro
- **Então** as sugestões de Prioridade 1 e 2 (respeitar o pedido de espaço e oferecer acolhimento prático para dor forte) sobrescrevem as sugestões padrão da fase ovulatória

### `AC-08`: Alerta informativo neutro de relação desprotegida na janela fértil (`CA08`)
- **Test Target:** `test/features/intimacy/fertile_unprotected_alert_test.dart`
- **Dado** que a titular está em dia pertencente à janela fértil estimada e não utiliza contraceptivo hormonal supressor
- **Quando** registrar um `intimacy_event` com `preservativo = "nao"`
- **Então** o aplicativo exibe um alerta informativo neutro sobre possibilidade de gravidez e busca por orientação médica sobre contracepção de emergência, respeitando as permissões de visibilidade

### `AC-09`: Notificação discreta na tela bloqueada por padrão (`CA09`)
- **Test Target:** `test/features/notifications/discreet_notification_copy_test.dart`
- **Dado** que o Modo Discreto está ativo por padrão na conta
- **Quando** qualquer aviso agendado (menstruação prevista, TPM, janela fértil, ovulação ou atraso) for disparado
- **Então** o título e o corpo exibidos na tela bloqueada utilizam mensagens neutras e não contêm os termos `"menstruação"`, `"ovulação"`, `"fértil"`, `"sexo"` ou `"TPM"`

### `AC-10`: Exclusão total e irreversível de conta e vínculo (`CA10` / LGPD)
- **Test Target:** `test/features/account/lgpd_account_deletion_test.dart`
- **Dado** uma titular autenticada com histórico de ciclos, diário, exames e vínculo ativo com parceiro
- **Quando** solicitar e confirmar `DELETE /api/v1/me`
- **Então** todos os registros remotos da titular, o vínculo do casal e o banco SQLCipher local são removidos definitivamente, e o parceiro perde todo o acesso e cache na sincronização
