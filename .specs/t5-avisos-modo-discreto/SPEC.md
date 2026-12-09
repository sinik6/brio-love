# SPEC: Fase T5 — Avisos Locais Agendados e Modo Discreto (`t5-avisos-modo-discreto`)

- **Status:** `APPROVED`
- **Data:** `2026-12-09`
- **Arquitetura Alvo:** `Mobile KMP Shared Core (Kotlin Multiplatform)`
- **Referência Pai:** `.specs/mvp-ciclo-a-dois/SPEC.md` (`US05`, `US12`, `RF23`, `RF24`, `RF24.1`, `CA05`, `CA09`)

## 1. Contexto & Objetivo

- **Problema:** Titular e parceiro(a) precisam receber avisos preventivos locais (menstruação prevista, início da TPM, janela fértil, ovulação estimada, atraso e lembrete de registro) sem vazar termos íntimos ou clínicos na tela bloqueada (`Modo Discreto` por padrão) e respeitando estritamente permissões opt-in, Modo Pausa e supressão hormonal.
- **Escopo IN:**
  - Modelos de preferência e agendamento local (`NotificationModels.kt`).
  - Agendador determinístico puro (`DiscreetScheduler.kt`) que transforma `CyclePredictionResult` + `NotificationPreferences` + `NotificationRecipient` em uma lista ordenada de `ScheduledNotification`.
  - Garantia determinística de Modo Discreto (`CA09`), bloqueando termos proibidos na tela bloqueada quando `discreetMode = true` (padrão).
  - Bloqueio automático de avisos de fertilidade sob contraceptivo hormonal supressor (`CA05`) e bloqueio de avisos ao parceiro sem permissão `fases` ou em Modo Pausa (`RF24.1`).
- **Escopo OUT:**
  - Envio remoto FCM/APNs (serviço de infraestrutura de entrega push).

## 2. Modelos de Domínio & Persistência

| Modelo | Campos Principais | Defaults / Constraints | PII / LGPD |
| :--- | :--- | :--- | :--- |
| `NotificationKind` | `MENSTRUATION_UPCOMING`, `PMS_START`, `FERTILE_WINDOW_START`, `OVULATION_UPCOMING`, `CYCLE_DELAY`, `DAILY_LOG_REMINDER` | Enum exaustivo | `Interno` |
| `NotificationPreferences` | `discreetMode`, `enabledKinds`, `menstruationOffsetsDays`, `pmsOffsetDays`, `ovulationOffsetDays`, `delayOffsetDays`, `dailyReminderHour`, `dailyReminderMinute` | `discreetMode = true` (`RF23`), offsets `[3, 1]`, `5`, `1`, `2` | `Preferência Local` |
| `NotificationRecipient` | `Titular` \| `Partner(permissions, isLinkPaused)` | `sealed interface` exaustiva (`RF24.1`) | `Controle Privacidade` |
| `ScheduledNotification` | `id`, `kind`, `scheduledDate`, `hour`, `minute`, `title`, `body`, `isDiscreet` | Título/corpo sem termos sensíveis quando `isDiscreet = true` | `Tela Bloqueada (CA09)` |

- **Migração:** Sem alterações de schema SQL; agendador puro sobre `CyclePredictionResult` e preferências locais.

## 3. Contratos de API & Interfaces

### `DiscreetScheduler.schedule(...)`
- **Assinatura:**
  - `prediction: CyclePredictionResult`
  - `referenceDate: LocalDate`
  - `preferences: NotificationPreferences = NotificationPreferences()`
  - `recipient: NotificationRecipient = NotificationRecipient.Titular`
  - **Retorno:** `List<ScheduledNotification>` ordenado cronologicamente por `scheduledDate` (somente datas `>= referenceDate`).
- **Função auxiliar:** `DiscreetScheduler.containsForbiddenTerms(text: String): Boolean` verifica ausência de `"menstruação"`, `"ovulação"`, `"fértil"`, `"sexo"`, `"orgasmo"` e `"tpm"` (insensível a maiúsculas e acentos).

## 4. Regras de Negócio & Invariantes

- `INV-T5-01` (**Modo Discreto Padrão — Constituição 8, RF23, CA09**): `NotificationPreferences.discreetMode` nasce `true`. Quando ativo, nenhum `title` ou `body` pode conter termos sensíveis (`menstruação`, `ovulação`, `fértil`, `sexo`, `orgasmo`, `TPM`).
- `INV-T5-02` (**Supressão Hormonal — RF08, CA05**): Se `prediction.fertility` for `FertilityForecast.SuppressedByContraceptive`, avisos de `FERTILE_WINDOW_START` e `OVULATION_UPCOMING` jamais são agendados.
- `INV-T5-03` (**Permissão do Parceiro e Modo Pausa — RF24.1, RF04.1**): Para `NotificationRecipient.Partner`, se `isLinkPaused == true` ou `permissions[ShareCategory.FASES] != true`, nenhum aviso de ciclo é agendado; `DAILY_LOG_REMINDER` nunca é agendado para o parceiro.
- `INV-T5-04` (**Configuração Individual — RF24**): Cada usuário escolhe quais `NotificationKind` ativar e seus respectivos offsets/horários.
- `INV-T5-05` (**Linguagem Não Culpabilizadora — Constituição 9**): Todo texto padrão adota tom neutro, acolhedor e informativo.

## 5. Conformidade LGPD & Segurança (Zero-Trust)

- **Privacidade Visual na Tela Bloqueada:** Como notificações do sistema operacional são visíveis sem desbloqueio do aparelho, o texto padrão não revela condição clínica nem vida sexual (`LGPD Art. 11` + `Constituição 8`).
- **Zero Payload Sensível em Push:** O mesmo contrato de texto discreto aplica-se integralmente a notificações locais e futuras notificações push.

## 6. Edge Cases & Modos de Falha

- `EC-T5-01`: Datas de aviso já passadas (`scheduledDate < referenceDate`) -> filtradas e não agendadas.
- `EC-T5-02`: Parceiro com `fases = false` e `humor = true` -> não recebe avisos de menstruação, TPM, janela fértil, ovulação ou atraso.
- `EC-T5-03`: Titular com contraceptivo hormonal supressor e todos os avisos habilitados -> recebe avisos de menstruação/TPM/lembrete, mas zero avisos de fertilidade/ovulação.

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

### `AC-T5-01`: Agendamento padrão com Modo Discreto na tela bloqueada (`US05`, `CA09`, `RF23`)
- **Test Target:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/notifications/DiscreetCopyTest.kt`
- **Dado** uma previsão padrão de 28 dias (último início `2026-12-01`) e `NotificationPreferences` com padrão `discreetMode = true`
- **Quando** o agendador gerar os avisos a partir de `2026-12-08`
- **Então** são agendados avisos de janela fértil (`10/12`), ovulação (`14/12`), TPM (`24/12`), menstruação (`26/12` e `28/12`) e atraso (`31/12`), e nenhum título ou corpo contém `"menstruação"`, `"ovulação"`, `"fértil"`, `"sexo"`, `"orgasmo"` ou `"TPM"`

### `AC-T5-02`: Supressão hormonal bloqueia avisos de fertilidade e ovulação (`CA05`)
- **Test Target:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/notifications/DiscreetCopyTest.kt`
- **Dado** uma previsão com `FertilityForecast.SuppressedByContraceptive`
- **Quando** o agendador gerar os avisos locais
- **Então** nenhum aviso `FERTILE_WINDOW_START` ou `OVULATION_UPCOMING` é retornado

### `AC-T5-03`: Parceiro só recebe avisos se categoria `fases` estiver liberada e vínculo não pausado (`RF24.1`)
- **Test Target:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/notifications/DiscreetCopyTest.kt`
- **Dado** um `NotificationRecipient.Partner` com `fases = false` ou `isLinkPaused = true`
- **Quando** o agendador gerar os avisos para o parceiro
- **Então** a lista retornada é vazia; quando `fases = true` e `isLinkPaused = false`, recebe apenas os avisos de ciclo discretos (sem lembrete de diário da titular)
