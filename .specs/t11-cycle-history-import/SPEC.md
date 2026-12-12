# SPEC: Importação de Histórico de Ciclo (Flo, Clue, Apple Saúde, Maya e CSV/JSON)

- **Slug:** `t11-cycle-history-import`
- **Status:** PARTIAL (parser local, persistência, endpoint e testes implementados; fluxo de seleção/preview na UI pendente)
- **Plataformas:** Kotlin Multiplatform (`:shared` + `:composeApp`), Backend Rust (`backend/`) e Preview Web (`backend/web/index.html`)

---

## 1. Contexto & Objetivo

### Problema
Usuárias que migram de outros aplicativos de acompanhamento menstrual — como **Flo** (exportação JSON/ZIP de privacidade), **Clue** (CSV/JSON), **Maya / Period Tracker** (CSV), **Apple Saúde** (XML/CSV) e **Samsung Health** (CSV) — perdem meses ou anos de histórico de menstruações, sintomas, humor, libido e relações íntimas. Sem esse histórico, o motor de previsão estatística (`RN01–RN09`) inicia com dados insuficientes, reduzindo a precisão da janela fértil, ovulação e próxima menstruação.

### Escopo Incluído (`IN`)
- Parser local-first em Kotlin Multiplatform (`:shared`) para importação de arquivos:
  - **Flo JSON / ZIP** (estrutura de exportação oficial: `cycles`, `point_events` / `daily_events`, `symptoms`, `moods`, `sex` / `intimacy`, `notes`);
  - **Clue JSON / CSV** (eventos diários, fluxo `period`, `pain`, `mood`, `sex`, `energy`);
  - **Apple Saúde / Samsung Health / Maya / Period Tracker CSV** (colunas de data de início/fim de fluxo menstrual, intensidade e sintomas);
  - **CSV / JSON Genérico** (`date,flow,moods,symptoms,desire,sex,orgasms,note`);
- Guia rápido na UI (*"Como exportar do Flo, Clue ou outro app"*) com passo a passo resumido;
- Tela/modal de **Pré-visualização e Confirmação** antes da gravação (contagem de ciclos, registros diários, datas de relação, conflitos com datas já existentes e opção de política de merge);
- Mapeamento determinístico de taxonomia externa -> `ClinicalCycleTaxonomy` (incluindo `"horny"`/`"high_libido"` -> `safada`/`DesireLevel.ALTO`, cólica, inchaço, humor, fluxo);
- Persistência local atômica no SQLDelight/SQLCipher + enfileiramento idempotente na outbox (`sync_mutations`) para sincronização delta com o backend Rust/PostgreSQL;
- Recálculo automático do motor de previsão (`CyclePredictionEngine`) após importação.

### Escopo Excluído (`OUT`)
- Conexão direta via OAuth/API privada de servidores do Flo ou Clue (não existe API pública oficial);
- Importação automática contínua via Apple HealthKit / Google Health Connect (pode ser especificada em spec futura);
- Importação de dados do parceiro (apenas a titular importa seu próprio histórico).

### Impacto Sistêmico
- `:shared`: novo módulo `com.briolove.shared.importer` (`CycleHistoryImporter`, `ImportFormatDetector`, `ExternalTaxonomyMapper`, `ImportPreviewSummary`, `ImportMergePolicy`) e método em `CycleAndDiaryRepository`;
- `:composeApp`: entrada na tela de Conta/Privacidade e modal/fluxo de importação com seletor de arquivo (`FilePicker`), resumo prévio e feedback;
- `backend/`: endpoint opcional `POST /api/v1/import/history` para importação em lote autenticada ou uso da fila padrão `POST /api/v1/sync/push` já existente (preferencial: local-first via outbox);
- `backend/web/index.html`: fluxo interativo de importação via `<input type="file" accept=".json,.csv">` no painel de Ajustes.

### Estado de entrega
O parser local, persistência atômica, trilha de auditoria local, endpoint autenticado e testes de contrato foram implementados. O endpoint recebe registros normalizados, enquanto o arquivo original permanece no dispositivo. A interface de seleção do arquivo e confirmação não está implementada; até sua entrega, não anunciar importação disponível na tela de Conta. A cobertura atual de formatos limita-se a estruturas JSON reconhecidas pelo detector e CSV suportado pelo parser; ZIP, XML e formatos proprietários não são aceitos diretamente.

---

## 2. Modelos de Domínio & Persistência

### Entidades em `:shared` (`com.briolove.shared.importer`)

| Tipo / Campo | Tipo Kotlin | Obrigatório | Descrição |
| :--- | :--- | :--- | :--- |
| `ImportSourceFormat` | `enum` | `NOT NULL` | `FLO_JSON`, `CLUE_JSON`, `APPLE_HEALTH_CSV`, `GENERIC_CSV` |
| `ImportMergePolicy` | `enum` | `NOT NULL` | `SKIP_EXISTING` (default), `OVERWRITE_EXISTING` |
| `ImportPreviewSummary.sourceFormat` | `ImportSourceFormat` | `NOT NULL` | Formato detectado automaticamente |
| `ImportPreviewSummary.cyclesFound` | `Int` | `NOT NULL` | Quantidade de ciclos menstruais detectados (`>= 0`) |
| `ImportPreviewSummary.dailyLogsFound` | `Int` | `NOT NULL` | Quantidade de registros diários detectados (`>= 0`) |
| `ImportPreviewSummary.intimacyEventsFound` | `Int` | `NOT NULL` | Quantidade de eventos de relação detectados (`>= 0`) |
| `ImportPreviewSummary.conflictingDates` | `List<LocalDate>` | `NOT NULL` | Datas que já possuem registro local |
| `ImportPreviewSummary.warnings` | `List<String>` | `NOT NULL` | Linhas/campos ignorados por formato inválido |
| `ImportExecutionResult.importedCycles` | `Int` | `NOT NULL` | Ciclos gravados |
| `ImportExecutionResult.importedLogs` | `Int` | `NOT NULL` | Diários gravados |
| `ImportExecutionResult.importedIntimacy` | `Int` | `NOT NULL` | Relações gravadas |
| `ImportExecutionResult.skippedDates` | `Int` | `NOT NULL` | Datas puladas pela política `SKIP_EXISTING` |

### Persistência Local & Backend (`PostgreSQL 17 + SQLite/SQLDelight`)
- Não exige criação de novas tabelas no PostgreSQL: os registros importados são gravados nas tabelas já existentes (`cycles`, `daily_logs`, `private_notes`, `intimacy_events`, `intimacy_participants`) com `UUID v4` determinístico por `(owner_id, source_format, date)` para garantir idempotência (`UNIQUE (owner_id, date)` / `sync_mutations`).
- Nova coluna opcional ou registro de auditoria local `import_batches` (SQLDelight local):
  - `id TEXT PRIMARY KEY NOT NULL`
  - `owner_id TEXT NOT NULL`
  - `source_format TEXT NOT NULL CHECK (source_format IN ('FLO_JSON','CLUE_JSON','APPLE_HEALTH_CSV','GENERIC_CSV'))`
  - `imported_at TEXT NOT NULL`
  - `cycles_count INTEGER NOT NULL DEFAULT 0`
  - `logs_count INTEGER NOT NULL DEFAULT 0`

---

## 3. Contratos de API & Interfaces

### 3.1 Contrato Kotlin (`:shared`)
```kotlin
interface CycleHistoryImporter {
    fun parseAndPreview(
        ownerId: String,
        fileName: String,
        rawContent: String,
        existingCycleDates: Set<LocalDate>,
        existingLogDates: Set<LocalDate>,
    ): ParsedImportBundle

    fun commitImport(
        ownerId: String,
        bundle: ParsedImportBundle,
        policy: ImportMergePolicy,
    ): ImportExecutionResult
}
```

### 3.2 Endpoint Backend Opcional (Fallback Web/Batch)
- **Endpoint:** `POST /api/v1/import/history`
- **Auth:** Bearer JWT obrigatório (`role = titular`); bloqueado (`403`) para `role = parceiro`.
- **Headers:** `Idempotency-Key: <uuid-v4>` obrigatório.
- **Request Body (`application/json`):**
```json
{
  "source_format": "FLO_JSON",
  "merge_policy": "SKIP_EXISTING",
  "cycles": [
    { "start_date": "2026-10-02", "end_date": "2026-10-06", "flow_level": "MEDIO" }
  ],
  "daily_logs": [
    {
      "date": "2026-10-02",
      "moods": ["sensivel"],
      "sensations": ["colica", "cansaco"],
      "desire": "BAIXO"
    }
  ],
  "intimacy_events": [
    { "date": "2026-10-14", "condom": "NAO_INFORMAR", "self_orgasm_count": 3 }
  ]
}
```
- **Responses:**
  - `200 OK`: `{ "imported_cycles": 1, "imported_logs": 1, "imported_intimacy": 1, "skipped_dates": 0 }`
  - `400 Bad Request`: JSON/CSV malformado ou `source_format` desconhecido
  - `401 Unauthorized`: token ausente ou inválido
  - `403 Forbidden`: parceiro tentando importar dados na conta da titular
  - `409 Conflict`: `Idempotency-Key` reutilizada com payload divergente
  - `422 Unprocessable Entity`: datas futuras (`date > today`) ou intervalo de ciclo inválido (`end_date < start_date`)

---

## 4. Regras de Negócio & Invariantes

1. **Processamento 100% Local Antes da Confirmação:** O parsing e a detecção de formato ocorrem localmente no dispositivo antes de qualquer envio ao servidor.
2. **Atomicidade Transacional:** A gravação no banco local (`commitImport`) e no endpoint `POST /api/v1/import/history` ocorre dentro de transação única (`BEGIN ... COMMIT`); em caso de erro em qualquer registro, nenhuma alteração parcial é persistida.
3. **Política de Conflito Padrão (`SKIP_EXISTING`):** Datas que já possuem registro criado manualmente pela usuária nunca são sobrescritas por padrão; a usuária pode optar explicitamente por `OVERWRITE_EXISTING` na pré-visualização.
4. **Preservação de Privacidade no Compartilhamento:** Dados importados herdam estritamente as permissões atuais da titular (`share_permissions`), mantendo `private_notes` importadas como `compartilhada = false` por padrão.
5. **Recálculo Imediato:** Após o commit da importação, `CyclePredictionEngine` recalcula duração média do ciclo, fase atual, próxima menstruação e janela fértil.
6. **Bloqueio de Papel (`Self-Only`):** Apenas a conta titular pode importar histórico (`403` para parceiro).

---

## 5. Conformidade LGPD & Segurança (Uso Pessoal do Casal)

- **Escopo Pessoal & Privacidade:** Uso exclusivo do casal, sem fins comerciais. Dados importados permanecem sob controle direto da titular, com compartilhamento desligado por padrão (`share_permissions`) e notas privadas mantidas ocultas (`compartilhada = false`).
- **Armazenamento & Transporte:**
  - Arquivo bruto selecionado nunca é enviado ao backend nem salvo em disco temporário não cifrado; apenas os registros normalizados trafegam via TLS 1.2+ quando a sincronização estiver ativa.
  - Em repouso no cliente, registros importados ficam protegidos no SQLCipher AES-256; no PostgreSQL, ficam protegidos por Row-Level Security (`owner_id = app_current_user_id()`).
- **Política de Logs:** Não registrar conteúdo do arquivo importado, notas textuais ou sintomas em logs (apenas contagens agregadas em debug).
- **Controle de Acesso:** O `owner_id` é sempre extraído da sessão autenticada, ignorando qualquer `user_id` eventual no arquivo exportado.
- **Limite de Payload:** Tamanho máximo de arquivo aceito: `10 MB` (rejeição imediata antes do parse para evitar excesso de memória).

---

## 6. Edge Cases & Modos de Falha

- **Arquivo vazio ou formato não suportado (`.pdf`, `.xlsx`, JSON sem chaves reconhecidas):** Exibir mensagem clara *"Formato não reconhecido. Selecione um JSON exportado do Flo ou CSV válido."* sem alterar dados locais.
- **Exportação Flo com múltiplas datas no mesmo ciclo ou dias fora de ordem:** Agrupar dias menstruais consecutivos (diferença `<= 2 dias`) em um único `CycleRecord(startDate, endDate)`.
- **Datas futuras no arquivo exportado:** Ignorar entradas com `date > today` e listar aviso no `warnings` do preview.
- **Sintomas/humores desconhecidos no mapeamento:** Preservar em `warnings` ou ignorar graciosamente sem falhar a importação inteira.
- **Reimportação do mesmo arquivo (Retry / Duplo clique):** Idempotência por `(owner_id, date)` + `Idempotency-Key` garante que nenhum registro seja duplicado.
- **Arquivo acima de 10 MB:** Abortar leitura com erro `413` / aviso de limite antes do parsing.

---

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

### `AC-01` — Detecção e Pré-visualização de Exportação Flo JSON
- **Dado** um arquivo JSON válido no formato exportado pelo Flo contendo 3 ciclos menstruais, 12 registros de sintomas/humor e 4 eventos de relação
- **Quando** `CycleHistoryImporter.parseAndPreview` é executado
- **Então** retorna `sourceFormat = FLO_JSON`, `cyclesFound = 3`, `dailyLogsFound = 12`, `intimacyEventsFound = 4` e agrupa dias consecutivos de fluxo em ciclos contínuos
- **Teste alvo:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/importer/CycleHistoryImporterTest.kt`

### `AC-02` — Mapeamento de Taxonomia Externa & CSV Genérico/Clue
- **Dado** um arquivo CSV contendo cabeçalho `date,flow,moods,symptoms,desire,sex,orgasms` com valores como `cramps`, `bloating`, `horny`, `high`, `3`
- **Quando** o parser converte os registros
- **Então** mapeia corretamente para `colica`, `inchaco`, `safada`, `DesireLevel.ALTO` e `orgasmCount = 3`
- **Teste alvo:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/importer/CycleHistoryImporterTest.kt`

### `AC-03` — Política de Merge (`SKIP_EXISTING` vs `OVERWRITE_EXISTING`) e Idempotência
- **Dado** que o Dia `2026-12-02` já possui um registro local manual
- **Quando** o mesmo arquivo é importado com `SKIP_EXISTING` e depois reimportado novamente
- **Então** o registro manual do Dia `2026-12-02` é preservado (`skippedDates >= 1`) e nenhuma duplicata é criada no SQLite/PostgreSQL
- **Teste alvo:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/importer/CycleHistoryImporterTest.kt`

### `AC-04` — Bloqueio de Parceiro (`403 Forbidden`) e Validação de Datas Futuras (`422`)
- **Dado** uma requisição `POST /api/v1/import/history` enviada com token de parceiro, ou payload contendo `date > today`
- **Quando** a API processa a requisição
- **Então** retorna `403` para parceiro e `422` para datas futuras sem gravar nenhuma linha no PostgreSQL
- **Teste alvo:** `backend/tests/t11_history_import_test.rs`

### `AC-05` — Recálculo Automático da Previsão Pós-Importação
- **Dado** uma conta sem histórico prévio cuja previsão padrão assumia ciclo de 28 dias
- **Quando** são importados 6 ciclos históricos de 31 dias do Flo
- **Então** `CyclePredictionEngine` atualiza a média do ciclo para 31 dias e reflete a nova previsão no Calendário e no card Hoje
- **Teste alvo:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/importer/CycleHistoryImporterTest.kt`
