# SPEC: Fases T6 e T7 — Intimidade, Motor de Sugestões, Hormônios e Exportação Clínica (`t6-t7-intimidade-sugestoes-hormonios`)

- **Status:** `APPROVED`
- **Data:** `2026-12-09`
- **Arquitetura Alvo:** `Fullstack Split (KMP Shared Domain + Rust Axum Export Endpoint)`
- **Referência Pai:** `.specs/mvp-ciclo-a-dois/SPEC.md` (`US06–US10`, `RF16–RF22.1`, `RF25–RF28`, `CA06`, `CA07`, `CA08`)

## 1. Contexto & Objetivo

- **Problema:** Após fechar o MVP (`T1`–`T5`), o casal precisa registrar relações bilaterais com respeito absoluto ao isolamento de orgasmo e alerta educativo em janela fértil (`T6`), receber sugestões diárias contextualizadas onde o registro de hoje sobrescreve a fase hormonal (`T7`), visualizar curvas hormonais educativas separadas de exames reais e exportar o relatório clínico/LGPD (`GET /api/v1/me/export`).
- **Escopo IN:**
  - Domínio de intimidade (`IntimacyModelsAndGuard.kt`): `TriChoice`, isolamento de edição por participante (`CA06`), alerta educativo neutro de relação desprotegida na janela fértil (`CA08`), zero rankings/metas (`RF19`).
  - Motor local de sugestões (`SuggestionEngine.kt`): matriz de 4 níveis de prioridade (`RF25–RF26`, `CA07`), reordenação por feedback `ajudou / não ajudou` (`RF27`), proibição de sugerir medicamentos/doses e recomendação médica para dor intensa recorrente (`RF28`).
  - Domínio hormonal e relatório (`HormoneCurvesAndReport.kt`): curva típica rotulada como não medida (`RF21`), exames laboratoriais separados (`RF22`) e estrutura de resumo clínico (`US09`).
  - Endpoint `GET /api/v1/me/export` no backend Rust (`account.rs`) exportando portabilidade LGPD em JSON autenticado via RLS.
- **Escopo OUT:**
  - Prescrição médica, diagnóstico clínico e telemedicina.

## 2. Modelos de Domínio & Persistência

| Modelo / Tabela | Campos Principais | Invariantes | PII / LGPD |
| :--- | :--- | :--- | :--- |
| `IntimacyEventRecord` | `id`, `date`, `condom: TriChoice`, `methods: List<String>` | Nenhum campo obrigatório (`Constituição 7`) | `Sensível Sexual (Art. 11)` |
| `IntimacyParticipantRecord` | `eventId`, `userId`, `orgasm: TriChoice`, `count: Int?` | `count == null || count >= 0`; edição exclusiva do próprio `userId` (`CA06`) | `Sensível Sexual (Art. 11)` |
| `SuggestionItem` | `ruleId`, `priority`, `titularText`, `partnerText`, `requiresMedicalAdvice` | Sem nomes de medicamentos/doses (`RF28`) | `Uso Local` |
| `TypicalHormonePoint` | `cycleDay`, `estrogen`, `progesterone`, `lh`, `fsh` | Sempre rotulado como curva típica não medida (`RF21`) | `Educativo Público` |
| `LabResultRecord` | `id`, `hormone`, `value`, `unit`, `referenceRange`, `date` | Exibido separado da curva típica (`RF22`) | `Sensível Saúde (Art. 11)` |

- **Migração:** Sem novas tabelas; utiliza `intimacy_events`, `intimacy_participants`, `lab_results` e `suggestion_feedbacks` já criadas em `0001_init_schema_and_rls.sql`.

## 3. Contratos de API & Interfaces

### `GET /api/v1/me/export`
- **Auth / RBAC:** `AuthUser` (Bearer HMAC-SHA256 + transação PostgreSQL RLS).
- **Responses:**
  - `200 OK`: `{ "exported_at": "...", "lgpd_portability_version": "1.0.0", "user": {...}, "cycles": [...], "daily_logs": [...], "intimacy_events": [...], "lab_results": [...] }`
  - `401 Unauthorized`: `{ "code": "UNAUTHORIZED" }`

### Interfaces Kotlin KMP
- `IntimacyPolicy.evaluateFertileUnprotectedAlert(eventDate, condom, prediction) -> FertileUnprotectedAlert?`
- `SuggestionEngine.evaluate(phase, dailyLog, feedbackScores, recurrentSeverePainDays) -> List<SuggestionItem>`
- `HormoneReferenceCurve.typical28DayCurve() -> HormoneCurveDataset`

## 4. Regras de Negócio & Invariantes

- `INV-T6-01` (**Alerta Fértil Neutro — RF18, CA08**): Disparado somente quando `condom == TriChoice.NAO`, `prediction.fertility is FertilityForecast.Visible` e `eventDate in fertileWindowStart..fertileWindowEnd`. Sob contraceptivo supressor (`CA05`), jamais dispara.
- `INV-T6-02` (**Isolamento de Orgasmo — RF17, CA06**): `IntimacyPolicy.canEditParticipant(actorId, targetId)` exige igualdade estrita; sem rankings ou placares (`RF19`).
- `INV-T7-01` (**Precedência de Sugestões — RF25, CA07**): `P1` (vontades de hoje: `espaco`, `carinho`/`conversa`) > `P2` (dor `>= 6`, humor `sobrecarregada`/`ansiosa`) > `P3` (desejo `alto` + `sexo`) > `P4` (fase hormonal base).
- `INV-T7-02` (**Feedback e Segurança Clínica — RF27, RF28**): Feedback positivo eleva e negativo reduz o desempate dentro da mesma prioridade; proibido sugerir medicamentos/doses; dor intensa recorrente gera recomendação neutra de avaliação médica.
- `INV-T7-03` (**Separação Curva Típica vs. Exames — RF21, RF22**): A curva educativa sempre exibe rótulo explícito de **curva típica, não medida**, nunca misturada aos pontos reais de `LabResultRecord`.

## 5. Conformidade LGPD & Segurança (Zero-Trust)

- `GET /api/v1/me/export` executa dentro de `begin_rls_tx(user_id)` garantindo que o usuário exporta estritamente os próprios dados (`LGPD Art. 18, V` — portabilidade).
- Alertas de relação desprotegida adotam linguagem neutra, informativa e não culpabilizadora (`Constituição Regra 9`).

## 6. Edge Cases & Modos de Falha

- `EC-T6-01`: Relação sem preservativo fora da janela fértil -> não exibe alerta de contracepção de emergência.
- `EC-T7-01`: Titular na fase ovulatória com `vontades = ["espaco"]` e `dores = {"cabeca": 7}` -> sugestões de `P1` e `P2` vêm primeiro, sobrescrevendo a fase ovulatória (`CA07`).
- `EC-T7-02`: `dailyLog == null` -> motor retorna apenas a sugestão base da fase (`P4`).

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

### `AC-T6-01`: Alerta fértil neutro para relação sem preservativo na janela fértil (`CA08`)
- **Test Target:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/t6t7/IntimacyAndSuggestionsTest.kt`
- **Dado** a titular na janela fértil (`2026-12-14`) sem contraceptivo hormonal supressor
- **Quando** registrar uma relação com `condom = TriChoice.NAO`
- **Então** o sistema retorna alerta informativo neutro sobre possibilidade de gravidez e orientação sobre contracepção de emergência

### `AC-T7-01`: Precedência de vontade e dor do dia sobre a fase ovulatória (`CA07`)
- **Test Target:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/t6t7/IntimacyAndSuggestionsTest.kt`
- **Dado** a titular na fase ovulatória que registrou hoje `vontades = ["espaco"]` e `dores = {"cabeca": 7}`
- **Quando** o motor de sugestões avaliar o dia
- **Então** as primeiras sugestões são respeito ao espaço (`P1`) e acolhimento para dor forte (`P2`), sobrescrevendo sugestões padrão da fase ovulatória, sem recomendar medicamentos

### `AC-T7-02`: Curva hormonal típica separada de exames reais e portabilidade `GET /api/v1/me/export` (`RF21`, `RF22`, `US09`)
- **Test Target:** `backend/tests/t4_couple_sync_rls_test.rs`
- **Dado** uma titular autenticada com registros sincronizados
- **Quando** chamar `GET /api/v1/me/export`
- **Então** a API retorna `200 OK` com o pacote JSON de portabilidade LGPD contendo exclusivamente os registros da titular
