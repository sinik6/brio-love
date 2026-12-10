# SPEC: Motor Estatístico Adaptativo de Ciclo & Dinâmica Hormonal Normalizada

- **Slug:** `t12-adaptive-cycle-hormone-engine`
- **Status:** Draft (Gate 0 — Aguardando aprovação para iniciar dev)
- **Plataformas:** Kotlin Multiplatform (`:shared` + `:composeApp`), Backend Rust (`backend/`) e Preview Web (`backend/web/index.html`)

---

## 1. Contexto & Objetivo

### Problema
Médias aritméticas simples distorcem previsões de ciclo por meses após um único ciclo anômalo (estresse, viagem, contracepção de emergência), e curvas hormonais desenhadas em dias absolutos (`1..28`) ficam desalinhadas quando o ciclo real da usuária tem `24` ou `35` dias.

### Escopo Incluído (`IN`)
Separação explícita em dois motores complementares no `:shared` (e espelhados no Preview Web):
1. **Motor Estatístico Adaptativo de Previsão de Calendário (`CyclePredictionEngine`):**
   - Mediana móvel sobre os últimos **6 ciclos válidos** (após mínimo de 3 ciclos; fallback `28` dias ou valor do onboarding);
   - Filtro de exclusão para ciclos fora de `15..50` dias ou outliers (`|x - média| > 2.5σ`), salvo marcação explícita `"ciclo válido"` pela usuária;
   - Segmentação centrada na **Fase Lútea** ($L = 14$ dias padrão, ou lútea histórica comprovada por TCB):
     - Ovulação estimada: $D_O = C - L$
     - Janela Fértil: $JF = [\max(1, D_O - 5), \min(C, D_O + 1)]$
     - Janela TPM: $TPM = [\max(1, C - 4), C]$
     - Menstruação Prevista: $M_{prev} = [C, C + D_{\text{fluxo\_medio}}]$
   - Refinamento por **Inputs Biomédicos Reais**:
     - Teste de **LH positivo** no dia $D$ fixa ovulação real em $D + 1$ e recalcula a fase lútea histórica do ciclo;
     - **Temperatura Corporal Basal (TCB)** aplica regra *3 acima de 6* ($\Delta \ge 0.3^\circ\text{C}$ sobre a média dos 6 dias anteriores);
     - **Muco Cervical** ("clara de ovo") marca o ápice fértil $[D_O - 2, D_O]$.
2. **Motor Matemático Normalizado de Dinâmica Hormonal (`HormoneDynamicsEngine`):**
   - Normalização temporal em duas subfases ancoradas em $D_O$:
     - Fase Folicular (`1..D_O`): $t_F \in [0.0, 1.0]$
     - Fase Lútea (`D_O+1..C`): $t_L \in [0.0, 1.0]$
   - Cálculo de níveis relativos (`0.0..100.0`) para **Estrogênio (E2)**, **Progesterona (P4)**, **LH** e **FSH**.
3. **Rotulagem Clínica & Supressão Hormonal:**
   - Avisos obrigatórios na UI de curvas hormonais e janela fértil;
   - Supressão automática de ovulação/janela fértil quando `hormonalSuppressed = true`.

### Escopo Excluído (`OUT`)
- Diagnóstico médico automatizado de SOP, endometriose ou anovulação crônica;
- Prescrição de exames, medicamentos ou interpretação diagnóstica de dosagens laboratoriais.

### Impacto Sistêmico
- `:shared`: atualização de `CyclePredictionEngine`, `HormoneReferenceCurve` / `HormoneDynamicsEngine`, suporte a `validOverride` em `CycleRecord` e refinamento biomédico;
- `:composeApp`: integração em `BrioAppController`, `HormoneCurveCanvas`, `HormonesAndReportScreen` e `CalendarScreen` com rotulagem obrigatória;
- `backend/web/index.html`: atualização do motor JS `calculateCycleStats`, `predictCycle` e `getHormoneLevelsForDay(day, prediction)`.

---

## 2. Modelos de Domínio & Persistência

### Estruturas em `:shared` (`com.briolove.shared.prediction` & `com.briolove.shared.hormones`)

| Entidade / Campo | Tipo Kotlin | Regra / Restrição | Descrição |
| :--- | :--- | :--- | :--- |
| `CycleRecord.isValidOverride` | `Boolean` | `NOT NULL DEFAULT false` | Permite usuária incluir ciclo fora de `2.5σ` no cálculo |
| `CycleStats.medianLength` | `Int` | `15..50` | Mediana móvel dos últimos até 6 ciclos válidos |
| `CycleStats.regular` | `Boolean` | `NOT NULL` | `stdDeviation <= 7.0 && medianLength in 21..35` |
| `CycleStats.stdDeviation` | `Double` | `>= 0.0` | Desvio padrão amostral dos ciclos filtrados |
| `CycleStats.estimatedLutealLength` | `Int` | `12..16` (default `14`) | Duração da fase lútea (ajustada por histórico de TCB/LH) |
| `CycleStats.excludedOutlierCycleIds` | `List<String>` | `NOT NULL` | IDs de ciclos ignorados por filtro de faixa/outlier |
| `CyclePrediction.ovulationDay` | `Int` | `>= 1` | $D_O = \max(1, C - L)$ ou $D_{LH+} + 1$ |
| `CyclePrediction.fertileWindow` | `IntRange` | `NOT NULL` | $[\max(1, D_O - 5), \min(C, D_O + 1)]$ |
| `CyclePrediction.tpmWindow` | `IntRange` | `NOT NULL` | $[\max(1, C - 4), C]$ |
| `CyclePrediction.menstruationPredicted` | `IntRange` | `NOT NULL` | $[C, C + D_{\text{fluxo\_medio}}]$ |
| `CyclePrediction.biomedicalOverrideSource` | `BiomedicalSignalSource?` | `NULLABLE` | `LH_SURGE`, `BBT_SHIFT`, `CERVICAL_MUCUS`, `null` |
| `HormoneLevels.estrogen` | `Double` | `0.0..100.0` | Nível relativo de E2 no dia normalizado |
| `HormoneLevels.progesterone` | `Double` | `0.0..100.0` | Nível relativo de P4 no dia normalizado |
| `HormoneLevels.lh` | `Double` | `0.0..100.0` | Nível relativo de LH no dia normalizado |
| `HormoneLevels.fsh` | `Double` | `0.0..100.0` | Nível relativo de FSH no dia normalizado |

### Persistência Local & PostgreSQL
- Tabela `cycles` (SQLDelight + PostgreSQL):
  - `is_valid_override BOOLEAN NOT NULL DEFAULT FALSE` (migração aditiva zero-downtime `ALTER TABLE public.cycles ADD COLUMN IF NOT EXISTS is_valid_override BOOLEAN NOT NULL DEFAULT FALSE;`).

---

## 3. Contratos de API & Interfaces

### 3.1 Interface do Motor Estatístico & Hormonal (`:shared`)
```kotlin
interface AdaptiveCycleEngine {
    fun calculateCycleStats(
        historicalLengths: List<HistoricalCycleSample>,
        onboardingDefaultLength: Int = 28,
    ): CycleStats

    fun predictCycle(
        stats: CycleStats,
        averageFlowDays: Int = 5,
        biomedicalSignals: List<DailyBiomedicalSignal> = emptyList(),
        hormonalSuppressed: Boolean = false,
    ): CyclePrediction

    fun getHormoneLevelsForDay(
        day: Int,
        prediction: CyclePrediction,
    ): HormoneLevels
}
```

### 3.2 Contrato de UI & Rotulagem Obrigatória
- **Tela de Hormônios (`HormonesAndReportScreen` / Preview Web):** exibir sempre o texto literal:
  `"Curva biológica típica estimada, não baseada em exames de sangue"`
- **Topo da Janela Fértil (`TodayScreen` / `CalendarScreen` / Preview Web):** exibir sempre:
  `"O app estima a janela fértil para conhecimento do casal. Não use como método contraceptivo para evitar gravidez"`

### 3.3 Sincronização Backend (`POST /api/v1/sync/push`, `GET /api/v1/partner/summary`)
- **Auth:** Bearer JWT obrigatório (`titular` grava; `parceiro` lê apenas se `share_permissions.fases == true`).
- **Payloads de Erro:** `400` payload inválido, `401` não autenticado, `403` acesso negado por permissão/papel, `422` `cycleLength` fora dos limites suportados.

---

## 4. Regras de Negócio & Invariantes

1. **Janela Deslizante & Mínimo de Histórico (`RN01–RN03`):**
   - Com `< 3` ciclos válidos, usar `onboardingDefaultLength` (default `28`) marcando confiança inicial;
   - Com `>= 3` ciclos válidos, selecionar no máximo os **6 ciclos válidos mais recentes**.
2. **Filtro de Outliers (`RN03`):**
   - Excluir ciclos fora de `15..50` dias;
   - Excluir ciclos com desvio `> 2.5 * stdDev`, exceto quando `isValidOverride == true`.
3. **Lútea Estável & Ovulação (`RN04–RN06`):**
   - Se houver **LH Positivo** no dia $D$ do ciclo ativo, fixar $D_O = D + 1$ e recalcular retrospectivamente o comprimento lúteo $L = C - D_O$ (limitado a `10..18` dias para proteção contra ruído);
   - Se houver **TCB** com 3 medições consecutivas $\ge \text{média}(6 \text{ anteriores}) + 0.3^\circ\text{C}$ iniciando no dia $D_T$, fixar $D_O = D_T - 1$;
   - Se houver **muco clara de ovo**, ajustar a janela fértil para garantir inclusão de $[D_O - 2, D_O]$.
4. **Supressão sob Contraceptivo (`CA05`):**
   - Quando `hormonalSuppressed == true`, `ovulationDay`, `fertileWindow` e sinais de pico ovulatório ficam ocultos na UI e no resumo do parceiro.
5. **Normalização Hormonal (`RF21`):**
   - $t_F = \frac{d - 1}{\max(1, D_O - 1)}$ para $d \le D_O$;
   - $t_L = \frac{d - D_O}{\max(1, C - D_O)}$ para $d > D_O$;
   - Todos os 4 hormônios retornam valores limitados em `[0.0, 100.0]`.

---

## 5. Conformidade LGPD & Segurança (Uso Pessoal do Casal)

- **Privacidade do Casal:** Uso estritamente pessoal do casal, sem fins comerciais. Compartilhamento entre titular e parceiro nasce desligado (`default = FALSE`) para todas as categorias (`fases`, `sintomas`, `humor`, `desejo`, `relacoes`, `exames`) e pode ser pausado ou revogado a qualquer momento.
- **Criptografia & Isolamento:**
  - Cálculos estatísticos e curvas hormonais rodam **100% localmente** no cliente (`:shared`), sem envio de dados a terceiros;
  - Persistência protegida por SQLCipher AES-256 no cliente e PostgreSQL RLS (`app_current_user_id()`) no servidor;
  - Nenhuma métrica individual (TCB, LH, muco) é gravada em logs.

---

## 6. Edge Cases & Modos de Falha

- **Histórico vazio ou todos os ciclos fora de `15..50` dias:** Retornar `CycleStats(medianLength = onboardingDefaultLength, regular = true, stdDeviation = 0.0)` sem divisão por zero.
- **Ciclos idênticos (ex.: `[28, 28, 28, 28]`):** `stdDev = 0.0` — o filtro de `2.5 * stdDev` não pode descartar ciclos válidos quando `stdDev == 0.0`.
- **Ciclo muito curto (`15` dias) ou muito longo (`50` dias):** Garantir `ovulationDay >= 1`, `fertileWindow` dentro de `1..cycleLength` e denominador `max(1.0, ...)` evitando `NaN`/`Infinity` nas equações hormonais.
- **Múltiplos testes de LH positivos no mesmo ciclo:** Considerar o primeiro pico válido próximo à janela esperada ou o último pico positivo antes da elevação térmica.
- **Modo Offline / Sem Backend:** Todo o cálculo de previsão e curvas hormonais funciona offline sem dependência de rede.

---

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

### `AC-01` — Mediana Robusta & Filtro de Outliers (6 Ciclos)
- **Dado** o histórico `[27, 28, 29, 48, 28, 27]` (com um outlier de `48` dias causado por estresse)
- **Quando** `calculateCycleStats` é executado
- **Então** o outlier `48` é filtrado/ignorado no cálculo principal e `medianLength` retorna `28` (em vez da média distorcida `31.1`)
- **Teste alvo:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/prediction/AdaptiveCycleEngineTest.kt`

### `AC-02` — Segmentação Centrada na Fase Lútea ($C = 32$, $L = 14$)
- **Dado** um ciclo com mediana de `32` dias e fase lútea estimada de `14` dias
- **Quando** `predictCycle` é executado
- **Então** `ovulationDay == 18`, `fertileWindow == 13..19`, `tpmWindow == 28..32` e `menstruationPredicted == 32..36`
- **Teste alvo:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/prediction/AdaptiveCycleEngineTest.kt`

### `AC-03` — Curvas Hormonais Normalizadas ($t_F$ e $t_L$)
- **Dado** dois ciclos de durações distintas (`24` dias e `34` dias)
- **Quando** `getHormoneLevelsForDay` é avaliado no dia $D_O - 1$ (pico pré-ovulatório) e em $D_O + \lfloor L/2 \rfloor$ (meio da fase lútea)
- **Então** em ambos os ciclos o pico de **Estrogênio** e **LH** ocorre próximo a $t_F \approx 0.95$ e o pico de **Progesterona** ocorre próximo a $t_L \approx 0.50$, sempre dentro de `[0.0, 100.0]` sem `NaN`
- **Teste alvo:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/hormones/HormoneDynamicsEngineTest.kt`

### `AC-04` — Refinamento Biomédico (LH Positivo & Regra TCB 3-acima-de-6)
- **Dado** uma previsão estatística inicial de ovulação no Dia `14`, com registro de teste **LH Positivo** no Dia `15` (ou alta térmica de `+0.35°C` por 3 dias a partir do Dia `17`)
- **Quando** `predictCycle` processa os sinais biomédicos
- **Então** `ovulationDay` é atualizado para o Dia `16` e `biomedicalOverrideSource` reflete o sinal real
- **Teste alvo:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/prediction/AdaptiveCycleEngineTest.kt`

### `AC-05` — Rotulagem Clínica Obrigatória & Supressão Contraceptiva (`CA05`)
- **Dado** a tela de Hormônios e a tela de Calendário/Hoje com `hormonalSuppressed = true`
- **Quando** a UI é renderizada no Compose e no Preview Web
- **Então** exibe os avisos obrigatórios de curva estimada / método não contraceptivo e oculta ovulação e janela fértil quando suprimida
- **Teste alvo:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/AdaptiveEngineUiTest.kt`
