# SPEC: Fase T3 — Ciclo, Calendário Acessível e Diário Offline-First (`t3-ciclo-calendario-diario`)

- **Status:** `APPROVED`
- **Data:** `2026-12-08`
- **Arquitetura Alvo:** `Mobile KMP Shared Core (Kotlin Multiplatform + SQLDelight/SQLCipher)`
- **Referência Pai:** `.specs/mvp-ciclo-a-dois/SPEC.md` (`US01`, `US02`, `US03`, `RF05–RF15`, `RF20.1`, `CA01`, `CA04`, `CA05`)

## 1. Contexto & Objetivo

- **Problema:** Após a base T1 (schema local e LGPD) e o motor de previsão T2 (`CyclePredictor`), a titular precisa registrar início/fim e fluxo da menstruação (`US01`), visualizar o calendário mensal acessível com cor + ícone (`US02`) e a visão em anel da tela Hoje (`RF08.1`), além de registrar humor, dores, sensações, desejo, vontades e notas privadas em poucos toques com persistência offline-first (`US03`, `CA04`).
- **Escopo IN:**
  - Queries SQLDelight em `BrioDatabase.sq` para CRUD local de `local_cycles`, `local_contraceptives`, `local_daily_logs`, `local_private_notes` e enfileiramento atômico em `local_sync_outbox`.
  - Construtor determinístico de calendário mensal (`MonthlyCalendarBuilder`) com marcações que sempre combinam **token de cor + ícone acessível** (`RF06` / WCAG AA) e respeitam supressão hormonal (`CA05`).
  - Estado da tela Hoje em anel (`CycleRingUiState`, `RF08.1`) com cartões educativos por fase (`RF22.1`).
  - Repositório transacional (`CycleAndDiaryRepository`) com recálculo imediato ao editar datas passadas (`RF07`), validação de faixas (`humor_intensidade 1..5`, `dores 0..10`), notas privadas por padrão (`RF12`) e fila offline idempotente (`CA04`).
- **Escopo OUT:**
  - Endpoints remotos de sincronização e permissões do casal (Fase T4).
  - Agendamento de notificações locais (Fase T5).

## 2. Modelos de Domínio & Persistência

Reutiliza as tabelas cifradas em `mobile/shared/src/commonMain/sqldelight/com/briolove/shared/db/BrioDatabase.sq`:

| Entidade | Operações SQLDelight (T3) | Constraints / Invariantes | PII / LGPD |
| :--- | :--- | :--- | :--- |
| `local_cycles` | `upsertCycle`, `selectActiveCyclesByOwner`, `softDeleteCycle` | `fim IS NULL OR fim >= inicio` | `Sensível Saúde (Art. 11)` |
| `local_contraceptives` | `upsertContraceptive`, `selectActiveContraceptivesByOwner` | `suprime_ovulacao` boolean (`0/1`) | `Sensível Saúde (Art. 11)` |
| `local_daily_logs` | `upsertDailyLog`, `selectDailyLogByOwnerAndDate`, `selectDailyLogsInRange` | `humor_intensidade IN 1..5`, `dores` mapa `0..10` | `Sensível Saúde/Sexual` |
| `local_private_notes` | `insertPrivateNote`, `selectPrivateNotesByDate` | `compartilhada` padrão `0` (`FALSE`, `RF12`) | `Sensível Saúde (Art. 11)` |
| `local_sync_outbox` | `enqueueSyncMutation`, `selectPendingSyncMutations` | `mutation_id` UUID v4 único (`CA04`) | `Fila Local Cifrada` |

- **Migração:** Aditiva apenas em nível de queries SQLDelight; schema base já criado na Fase T1.

## 3. Contratos de API & Interfaces

### Interface Kotlin `CycleAndDiaryRepository`
- `logOrUpdateCycle(ownerId, cycleId, startDate, endDate, flowLevel, color, clots, referenceDate, mutationId) -> CyclePredictionResult`
  - Persiste ciclo + enfileira mutação `upsert` em `local_sync_outbox` na mesma transação e retorna a previsão recalculada (`RF07`).
- `saveDailyLog(ownerId, entry, mutationId) -> DailyLogEntry`
  - Valida `humorIntensidade in 1..5` e todas as dores em `0..10`; faz upsert por `(ownerId, date)` e enfileira mutação `upsert` em `local_sync_outbox`.
- `savePrivateNote(ownerId, noteId, date, text, shared = false, mutationId) -> PrivateNoteEntry`
  - Persiste nota com `shared = false` por padrão (`RF12`) e enfileira mutação.

### Interface Kotlin `MonthlyCalendarBuilder`
- `buildMonth(year, month, cycles, prediction, loggedDates, intimacyDates, today) -> MonthlyCalendarGrid`
- `buildCycleRingState(prediction) -> CycleRingUiState`

## 4. Regras de Negócio & Invariantes

- `INV-T3-01` (**Acessibilidade WCAG AA — RF06**): Todo `CalendarDayMarker` expõe simultaneamente `colorToken` e `iconName` não vazios; nenhuma informação do calendário depende apenas de cor.
- `INV-T3-02` (**Recálculo Retroativo — RF07**): Qualquer edição de `startDate` ou `endDate` de um ciclo passado recalcula imediatamente mediana, MAD, próxima menstruação, ovulação e janela fértil.
- `INV-T3-03` (**Supressão Hormonal no Calendário — RF08 / CA05**): Quando `prediction.fertility` for `FertilityForecast.SuppressedByContraceptive`, nenhuma célula do mês contém `FERTILE_WINDOW` ou `ESTIMATED_OVULATION`.
- `INV-T3-04` (**Validação de Diário — RF09, RF10**): `humorIntensidade`, quando informada, deve estar em `1..5`; cada dor registrada em `dores` deve estar em `0..10`; qualquer campo permanece opcional (`Constituição Regra 7`).
- `INV-T3-05` (**Privacidade de Notas — RF12**): `savePrivateNote` persiste `compartilhada = false` por padrão, exigindo opt-in explícito por nota.
- `INV-T3-06` (**Atomicidade Offline — CA04**): Toda escrita em `local_cycles`, `local_daily_logs` ou `local_private_notes` grava a mutação correspondente em `local_sync_outbox` dentro da mesma transação SQLDelight.

## 5. Conformidade LGPD & Segurança (Zero-Trust)

- **Dados Sensíveis (`LGPD Art. 5º, II e Art. 11`):** Ciclos, fluxo, humor, dores, sensações, desejo, vontades e notas livres permanecem exclusivamente no banco local cifrado via SQLCipher.
- **Privacidade Visual (`RF20.1`):** No calendário mensal, dias com relação exibem apenas o marcador discreto `INTIMACY_DISCREET` (`heart_subtle`), sem expor detalhes de proteção na grade mensal.
- **Zero Logs Sensíveis:** Exceções de validação informam apenas o campo e intervalo permitido, jamais o conteúdo textual de notas ou sintomas.

## 6. Edge Cases & Modos de Falha

- `EC-T3-01`: `endDate < startDate` em `logOrUpdateCycle` -> lança `IllegalArgumentException` antes de tocar o banco.
- `EC-T3-02`: `humorIntensidade` fora de `1..5` ou dor fora de `0..10` -> lança `IllegalArgumentException` sem gravar linha nem outbox.
- `EC-T3-03`: Texto de nota em branco -> lança `IllegalArgumentException`.
- `EC-T3-04`: Mês com transição de ano (ex.: dezembro para janeiro) -> marcações previstas que caem no mês seguinte não poluem o mês anterior e aparecem corretamente ao abrir janeiro.

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

### `AC-T3-01`: Calendário mensal acessível com cor + ícone e datas corretas (`US02`, `CA01`, `RF06`)
- **Test Target:** `mobile/shared/src/jvmTest/kotlin/com/briolove/shared/cycle/MonthlyCalendarBuilderTest.kt`
- **Dado** um ciclo com último início em `2026-12-01` e mediana de `28` dias sem contraceptivo supressor
- **Quando** o calendário mensal de dezembro de `2026` for construído
- **Então** `2026-12-01` possui marcador `LOGGED_MENSTRUATION`, `2026-12-10..2026-12-16` possuem `FERTILE_WINDOW`, `2026-12-15` possui `ESTIMATED_OVULATION`, `2026-12-24..2026-12-28` possuem `PMS_WINDOW`, `2026-12-29` possui `PREDICTED_MENSTRUATION`, e todos os marcadores possuem cor e ícone definidos

### `AC-T3-02`: Supressão hormonal remove marcações férteis do calendário (`CA05`, `RF08`)
- **Test Target:** `mobile/shared/src/jvmTest/kotlin/com/briolove/shared/cycle/MonthlyCalendarBuilderTest.kt`
- **Dado** um contraceptivo hormonal vigente com `suprime_ovulacao = true`
- **Quando** o calendário mensal for construído
- **Então** nenhum dia do mês exibe `FERTILE_WINDOW` nem `ESTIMATED_OVULATION`

### `AC-T3-03`: Registro e edição retroativa de ciclo recalculam previsões e enfileiram sync (`US01`, `RF07`, `CA04`)
- **Test Target:** `mobile/shared/src/jvmTest/kotlin/com/briolove/shared/cycle/CycleAndDiaryRepositoryTest.kt`
- **Dado** um histórico salvo localmente no SQLDelight
- **Quando** a titular registrar um ciclo e posteriormente editar a data de início de um ciclo passado
- **Então** a próxima menstruação prevista é recalculada imediatamente e cada mutação gera exatamente 1 entrada idempotente em `local_sync_outbox`

### `AC-T3-04`: Diário rápido valida faixas, protege notas privadas por padrão e enfileira sync (`US03`, `RF09–RF12`, `CA04`)
- **Test Target:** `mobile/shared/src/jvmTest/kotlin/com/briolove/shared/cycle/CycleAndDiaryRepositoryTest.kt`
- **Dado** uma titular autenticada offline
- **Quando** salvar humor `1..5`, dores `0..10`, vontades e uma nota livre sem marcar compartilhamento
- **Então** o registro diário é salvo, a nota nasce com `compartilhada = false`, entradas fora da faixa (`humor 6` ou `dor 11`) são recusadas e as mutações válidas entram em `local_sync_outbox`
