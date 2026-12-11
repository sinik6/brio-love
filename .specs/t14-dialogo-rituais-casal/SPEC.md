# SPEC: Diálogo Silencioso de Rituais do Casal — Autoria, Limite de Ajuste e Animação de Cancelamento

- **Slug:** `t14-dialogo-rituais-casal`
- **Status:** APPROVED
- **Data:** `2026-12-10`
- **Arquitetura Alvo:** Frontend (Compose Multiplatform `:composeApp` + Preview Web `backend/web/index.html`)
- **Plataformas:** KMP (`:shared` + `:composeApp`) e Web

---

## 1. Contexto & Objetivo

### Problema
A grade "Dicas e rituais para hoje" (4×3) é hoje um seletor individual sem autoria: não distingue quem marcou cada ritual, não permite que o parceiro sugira cuidados à titular de forma sutil, nem deixa transparente quando uma sugestão da titular foi ajustada pelo parceiro. A tela fica "muda" e sem a camada de carinho/gentileza que o app de casal promete.

### Objetivo
Transformar a grade em um **diálogo silencioso e carinhoso** entre Titular e Parceiro, com:
1. **Cores e autoria nos rituais**: rituais marcados pela Titular usam o destaque da fase atual; rituais indicados pelo Parceiro usam a cor dele (azul sereno `#4C8EDB` / âmbar escuro) com um selo discreto "por ele".
2. **Regras de desmarcação visíveis**: o Parceiro pode ajustar até **2 sugestões da Titular por dia** (indicador discreto na tela); a Titular **não pode desmarcar** rituais indicados pelo Parceiro (cadeado + aviso suave "Indicado por ele").
3. **Animação de cancelamento**: ao abrir a tela "Hoje", se existir ritual da Titular cancelado pelo Parceiro, o ícone entra com **tremor horizontal suave + risco/desbotamento gradual + selo "Cancelado por ele"**, sem pop-up.

### Escopo IN
- Modelo de estado local (offline-first) em `:shared`/controller para autoria, cancelamento e limite diário.
- Renderização no Compose (`BotanicalTips4x3Grid`) e Web (`backend/web/index.html`) com cores por autoria, selos, avisos e cadeado.
- Animações de entrada (tremor horizontal + fade/risco) para rituais cancelados, disparadas ao abrir a tela Hoje.
- Contador diário "restam N ajustes" para o parceiro (limite 2).

### Escopo OUT
- Persistência no backend Rust / migrações SQL de rituais por dia.
- Notificações push/sync em tempo real do ajuste.
- Mecânica em outras telas além de Hoje (a tela Calendário mantém o comportamento atual read-only).

### Impacto Sistêmico
- `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/state/BrioAppController.kt`: novo estado e regras.
- `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/screens/TodayScreen.kt`: avisos e passagem de estado para a grade.
- `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/ui/BrioCanvasGraphics.kt`: `BotanicalTips4x3Grid` com autoria/cancelamento/animação.
- `backend/web/index.html`: mesma mecânica no protótipo.
- Testes em `mobile/composeApp/src/desktopTest/...` (controller) e `mobile/shared/src/commonTest/...` (regras puras).

---

## 2. Modelos de Domínio & Persistência

Nova entidade leve (somente em memória no controller, offline-first, sem SQL):

### `RitualMark` — autoria de um ritual num dia

| Campo | Tipo | Regra |
| :--- | :--- | :--- |
| `author` | `String` | `"titular"` \| `"parceiro"` |
| `cancelledByPartner` | `Boolean` | Padrão `false`. `true` quando o parceiro desmarcou uma sugestão da titular. |

### Estrutura no controller
- `ritualAuthors: Map<String, String>` — `ritualId -> "titular" | "parceiro"`. Se ausente, autoria é **nenhuma** (ritual inativo ou preenchido por sugestão de fase).
- `ritualCancelled: Map<String, Boolean>` — `ritualId -> true` quando a titular marcou e o parceiro cancelou.
- `partnerAdjustmentsRemaining: Int` — limite diário restante (inicia em 2 e nunca excede 2). `private set`.

### Invariantes
- `INV-01`: Um ritual com autoria `parceiro` **nunca** pode ser desmarcado pela titular (`toggle` é bloqueado).
- `INV-02`: O parceiro só pode desmarcar rituais com autoria `titular`; cada desmarcação consome `partnerAdjustmentsRemaining`, que nunca fica negativo.
- `INV-03`: Rituais com autoria `nenhuma` podem ser marcados/desmarcados livremente por qualquer papel (comportamento legado).
- `INV-04`: A cor do parceiro é a âmbar escura/azul sereno (token fixo, independe da fase).
- `INV-05`: A animação de cancelamento é exibida apenas na abertura da tela Hoje quando existe ao menos um ritual com `cancelledByPartner == true`.

---

## 3. Contratos de API & Interfaces

Não há API REST nova. Interfaces públicas:

### `BrioAppController` (Compose)
```kotlin
val ritualAuthors: Map<String, String>            // ritualId -> "titular" | "parceiro"
val ritualCancelled: Map<String, Boolean>         // ritualId -> true (cancelado pelo parceiro)
var partnerAdjustmentsRemaining: Int               // 0..2, private set

fun toggleRitualFor(role: String, ritualId: String, active: Boolean): Boolean
```

### `BotanicalTips4x3Grid` (Compose)
```kotlin
fun BotanicalTips4x3Grid(
    activeTips: Set<String>,
    onToggleTip: (String) -> Unit,
    modifier: Modifier = Modifier,
    ritualAuthors: Map<String, String> = emptyMap(),
    ritualCancelled: Map<String, Boolean> = emptyMap(),
    currentRole: String = "titular",
    partnerAdjustmentsRemaining: Int? = null,     // só parceiro
    celebrateEntranceOnOpen: Boolean = false,      // anima cancelados ao abrir a tela
    lockOwnedByPartner: Boolean = true,
)
```

### Web (`backend/web/index.html`)
```js
state.proto.ritualAuthors = {};      // tipId -> 'titular' | 'parceiro'
state.proto.ritualCancelled = {};    // tipId -> true
state.proto.partnerAdjustRemaining = 2;
```

---

## 4. Regras de Negócio & Invariantes

1. `toggleRitualFor(role, id, active)`:
   - Se `role == "titular"` e o ritual tem autoria `parceiro` → **bloqueado** (retorna `false`, banner suave).
   - Se `role == "parceiro"` e o ritual tem autoria `titular` e `active == false`:
     - Se `partnerAdjustmentsRemaining <= 0` → bloqueado (retorna `false`).
     - Senão consome 1 ajuste, marca `ritualCancelled[id] = true`.
   - Se `role == "parceiro"` e o ritual tem autoria `titular` e `active == true` (re-marcar):
     - Devolve 1 ajuste (se `ritualCancelled[id] == true`), limpa `ritualCancelled[id]`.
   - Autoria `nenhuma` → livre.
2. Quando o parceiro **marca** um ritual inativo (autoria nenhuma), ele vira autoria `parceiro` (sugestão dele).
3. Quando a titular **marca** um ritual inativo, vira autoria `titular` (sugestão dela).
4. Desmarcar um ritual próprio (mesma autoria) é sempre livre e não gera selo.
5. `celebrateEntranceOnOpen` é `true` apenas na primeira composição da tela Hoje com `ritualCancelled` não-vazio; após a animação, a flag é consumida.
6. O texto do aviso ao parceiro é "Ela sugeriu hoje: ..." listando os rituais ativos com autoria `titular`.
7. O contador exibido ao parceiro é "Você pode ajustar até 2 sugestões dela hoje (restam N)".

---

## 5. Conformidade LGPD & Segurança (Zero-Trust)

- **Dados pessoais / sensíveis (PII/PHI):** Nenhum dado pessoal novo. Rituais são escolhas estilísticas de autocuidado do casal; nenhum campo PII.
- **Base legal:** N/A (dados de configuração de UI local).
- **Escopo de autorização:** A regra de "não desmarcar o ritual do outro" é uma invariante de domínio, não um controle de autorização. O acesso ao app continua protegido por autenticação local + consentimento LGPD existente.
- **Anti-BOLA/IDOR:** Não há endpoints novos; toda a mecânica é client-side local.
- **Logs:** Nenhum dado clínico novo em logs.

---

## 6. Edge Cases & Modos de Falha

- `EC-01` (Limite do parceiro): Ao tentar cancelar a 3ª sugestão da titular, o toggle é bloqueado, o selo "restam 0" permanece e um aviso suave é exibido.
- `EC-02` (Re-marcar sugestão cancelada): O parceiro re-marca um ritual cancelado → `partnerAdjustmentsRemaining` volta a +1, `ritualCancelled` limpo, selo removido.
- `EC-03` (Titular toca em ritual do parceiro): Bloqueio com aviso suave "Indicado por ele"; estado não muda.
- `EC-04` (Animação repetida): A animação dispara apenas uma vez por abertura da tela (flag consumida), evitando tremor repetido a cada recomposição.
- `EC-05` (Estado vazio): Sem rituais ativos, a grade permanece com o placeholder de sugestão de fase; nenhum selo/aviso é exibido.
- `EC-06` (Mudança de papel): Ao alternar para a visão de parceiro, o aviso "Ela sugeriu hoje" e o contador refletem o estado atual; a titular nunca vê o contador.

---

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

### `AC-01` — Parceiro pode desmarcar sugestões da titular (limite 2)
- **Test Target:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/BrioAppControllerTest.kt` (novo teste dedicado)
- **Dado** um ritual com autoria `titular` e `partnerAdjustmentsRemaining == 2`
- **Quando** o parceiro desmarca 2 sugestões diferentes
- **Então** `ritualCancelled` marca ambos, `partnerAdjustmentsRemaining == 0`, e a 3ª desmarcação retorna `false` (bloqueada)

### `AC-02` — Titular não pode desmarcar ritual indicado pelo parceiro
- **Test Target:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/BrioAppControllerTest.kt`
- **Dado** um ritual com autoria `parceiro` ativo
- **Quando** a titular tenta desmarcá-lo via `toggleRitualFor("titular", id, false)`
- **Então** o retorno é `false`, `ritualAuthors`/`activeTips` não mudam e nenhum selo de cancelamento é criado

### `AC-03` — Re-marcar sugestão cancelada devolve o ajuste
- **Test Target:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/BrioAppControllerTest.kt`
- **Dado** um ritual da titular cancelado pelo parceiro (`ritualCancelled[id] == true`, restantes `0`)
- **Quando** o parceiro re-marca esse ritual
- **Então** `ritualCancelled[id]` é removido e `partnerAdjustmentsRemaining` volta a `1`

### `AC-04` — Animação de cancelamento ao abrir a tela (semântica de flag)
- **Test Target:** teste de composição/screenshot em `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/TodayScreenshotTest.kt`
- **Dado** um ritual da titular cancelado pelo parceiro
- **Quando** a tela Hoje abre (primeira composição)
- **Então** `celebrateEntranceOnOpen` é `true` na primeira renderização e a flag é consumida para recomposições seguintes

### `AC-05` — Web: mesma mecânica com aviso e contador
- **Test Target:** inspeção manual/QA do protótipo `backend/web/index.html`
- **Dado** o protótipo com `partnerRole == true`
- **Quando** o parceiro desmarca sugestões da titular
- **Então** a grade exibe selo "por ele"/"Cancelado por ele", aviso "Ela sugeriu hoje: ..." e contador "restam N", e a titular vê cadeado nos rituais do parceiro
