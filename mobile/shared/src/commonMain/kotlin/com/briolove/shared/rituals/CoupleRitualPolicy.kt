package com.briolove.shared.rituals

data class CoupleRitualState(
    val herSelected: Set<String> = emptySet(),
    val partnerSelected: Set<String> = emptySet(),
    val cancelledByPartner: Set<String> = emptySet(),
) {
    val remainingPartnerCancellations: Int
        get() = (CoupleRitualPolicy.MAX_PARTNER_CANCELLATIONS - cancelledByPartner.size).coerceAtLeast(0)
}

data class CoupleRitualActionResult(
    val state: CoupleRitualState,
    val blockedReason: String? = null,
)

/**
 * Política de diálogo colaborativo nos rituais do casal (`t14-couple-rituals-dialogue`).
 */
object CoupleRitualPolicy {
    const val MAX_PARTNER_CANCELLATIONS: Int = 2

    fun toggleByTitular(state: CoupleRitualState, ritualId: String): CoupleRitualActionResult {
        if (ritualId in state.partnerSelected) {
            return CoupleRitualActionResult(
                state = state,
                blockedReason = "Indicado pelo parceiro — não pode ser desmarcado",
            )
        }
        return if (ritualId in state.herSelected) {
            CoupleRitualActionResult(
                state = state.copy(herSelected = state.herSelected - ritualId),
            )
        } else {
            CoupleRitualActionResult(
                state = state.copy(
                    herSelected = state.herSelected + ritualId,
                    cancelledByPartner = state.cancelledByPartner - ritualId,
                ),
            )
        }
    }

    fun toggleByPartner(state: CoupleRitualState, ritualId: String): CoupleRitualActionResult {
        return when {
            // Se já foi indicado por ele, ele mesmo pode desmarcar sua própria indicação
            ritualId in state.partnerSelected -> CoupleRitualActionResult(
                state = state.copy(partnerSelected = state.partnerSelected - ritualId),
            )
            // Se foi sugestão dela, ele pode desmarcar até 2 por dia
            ritualId in state.herSelected -> {
                if (state.cancelledByPartner.size >= MAX_PARTNER_CANCELLATIONS) {
                    CoupleRitualActionResult(
                        state = state,
                        blockedReason = "Você já ajustou o máximo de 2 sugestões dela hoje.",
                    )
                } else {
                    CoupleRitualActionResult(
                        state = state.copy(
                            herSelected = state.herSelected - ritualId,
                            cancelledByPartner = state.cancelledByPartner + ritualId,
                        ),
                    )
                }
            }
            // Se estava cancelado por ele e ele volta atrás, restaura como sugestão dela
            ritualId in state.cancelledByPartner -> CoupleRitualActionResult(
                state = state.copy(
                    herSelected = state.herSelected + ritualId,
                    cancelledByPartner = state.cancelledByPartner - ritualId,
                ),
            )
            // Caso contrário, ele indica um novo ritual para ela (destacado na cor dele)
            else -> CoupleRitualActionResult(
                state = state.copy(partnerSelected = state.partnerSelected + ritualId),
            )
        }
    }
}
