# SPEC: Rituais Colaborativos do Casal (Indicações, Limite de 2 Ajustes e Animação de Cancelados)

- **Slug:** `t14-couple-rituals-dialogue`
- **Status:** Draft (Gate 0)
- **Plataformas:** Kotlin Multiplatform (`:shared` + `:composeApp`) e Preview Web (`backend/web/index.html`)

---

## 1. Contexto & Objetivo

### Problema
Os 12 rituais diários (`Chá morno`, `Yoga`, `Encontro`, `Sono cedo`, etc.) funcionavam apenas como checklist individual da titular, sem permitir que o parceiro indique cuidados ou ajuste sugestões em um diálogo visual claro.

### Escopo Incluído (`IN`)
- Autoria explícita por ritual no dia (`HER` = marcado pela titular, `PARTNER` = indicado pelo parceiro, `CANCELLED_BY_PARTNER` = sugestão dela desmarcada por ele);
- Destaque visual distinto:
  - Rituais dela na cor da fase atual;
  - Rituais indicados por ele na cor do parceiro (`#4C8EDB`) com indicador discreto de bloqueio (`locked`);
- Na visão do parceiro, faixa informando as sugestões dela no dia e contador visível de ajustes (`restam X de 2`);
- Regras rígidas de alteração:
  - Parceiro pode desmarcar até **2** sugestões dela por dia;
  - Titular **não** pode desmarcar rituais indicados pelo parceiro;
- Animação automática ao abrir a tela **Hoje** sempre que houver rituais cancelados pelo parceiro (tremor suave horizontal + risco/desbotamento + selo `"Cancelado"`).

### Escopo Excluído (`OUT`)
- Notificações push remotas por cada toque individual nos rituais.

---

## 2. Modelos de Domínio & Persistência

| Entidade / Campo | Tipo | Regra | Descrição |
| :--- | :--- | :--- | :--- |
| `CoupleRitualState.herSelected` | `Set<String>` | `NOT NULL` | Rituais marcados pela titular |
| `CoupleRitualState.partnerSelected` | `Set<String>` | `NOT NULL` | Rituais indicados pelo parceiro |
| `CoupleRitualState.cancelledByPartner` | `Set<String>` | `NOT NULL` | Sugestões dela desmarcadas por ele (`size <= 2`) |
| `CoupleRitualState.maxPartnerCancellations` | `Int` | `= 2` | Limite diário de desmarcações pelo parceiro |

---

## 3. Contratos de API & Interfaces

```kotlin
object CoupleRitualPolicy {
    const val MAX_PARTNER_CANCELLATIONS = 2

    fun toggleByTitular(state: CoupleRitualState, ritualId: String): CoupleRitualActionResult
    fun toggleByPartner(state: CoupleRitualState, ritualId: String): CoupleRitualActionResult
}
```

---

## 4. Regras de Negócio & Invariantes

1. Titular tentando remover um ritual presente em `partnerSelected` é bloqueada e recebe aviso claro (`blockedReason = "Indicado pelo parceiro"`).
2. Parceiro tentando desmarcar uma sugestão da titular quando `cancelledByPartner.size >= 2` é bloqueado e recebe aviso (`blockedReason = "Limite de 2 ajustes por dia atingido"`).
3. Quando a titular re-seleciona um ritual previamente cancelado, ele sai de `cancelledByPartner` e volta para `herSelected`.
4. Sempre que a tela **Hoje** é aberta com `cancelledByPartner.isNotEmpty()`, a UI dispara a animação de destaque dos itens cancelados.

---

## 5. Conformidade LGPD & Segurança (Uso Pessoal do Casal)

- Estado de rituais compartilhado apenas entre o casal autenticado, sem exposição pública ou logs com detalhes pessoais.

---

## 6. Edge Cases & Modos de Falha

- **Parceiro desmarca 2, depois re-marca 1:** `cancelledByPartner` reduz para `1`, liberando 1 ajuste restante.
- **Nenhum ritual cancelado ao abrir a tela:** Nenhuma animação de cancelamento é disparada.

---

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

### `AC-01` — Limite de 2 Desmarcações pelo Parceiro
- **Dado** que a titular marcou 3 rituais (`Yoga`, `Chá morno`, `Encontro`)
- **Quando** o parceiro desmarca `Yoga` e `Chá morno`, e tenta desmarcar `Encontro`
- **Então** os 2 primeiros entram em `cancelledByPartner` (`remainingCancellations == 0`) e o 3º é bloqueado
- **Teste alvo:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/rituals/CoupleRitualPolicyTest.kt`

### `AC-02` — Bloqueio de Remoção pela Titular
- **Dado** que o parceiro indicou `Magnésio`
- **Quando** a titular tenta desmarcar `Magnésio`
- **Então** `Magnésio` permanece em `partnerSelected` e a ação retorna bloqueio informativo
- **Teste alvo:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/rituals/CoupleRitualPolicyTest.kt`
