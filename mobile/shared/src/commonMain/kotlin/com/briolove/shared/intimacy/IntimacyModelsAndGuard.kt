package com.briolove.shared.intimacy

import com.briolove.shared.prediction.CyclePredictionResult
import com.briolove.shared.prediction.FertilityForecast
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
enum class TriChoice(val dbValue: String) {
    SIM("sim"),
    NAO("nao"),
    NAO_INFORMAR("nao_informar"),
}

@Serializable
data class IntimacyEventRecord(
    val id: String,
    val ownerId: String,
    val date: LocalDate,
    val optionalTime: String? = null,
    val condom: TriChoice = TriChoice.NAO_INFORMAR,
    val methods: List<String> = emptyList(),
)

@Serializable
data class IntimacyParticipantRecord(
    val eventId: String,
    val userId: String,
    val orgasm: TriChoice = TriChoice.NAO_INFORMAR,
    val count: Int? = null,
) {
    init {
        require(count == null || count >= 0) {
            "Quantidade de orgasmos não pode ser negativa."
        }
    }
}

data class FertileUnprotectedAlert(
    val title: String,
    val message: String,
    val isNeutralEducational: Boolean = true,
)

/**
 * Regras de negócio da Fase T6 (RF16-RF20, CA06, CA08).
 * Sem rankings, sem metas e sem cobrança entre o casal.
 */
object IntimacyPolicy {
    /** CA06 / RF17: Cada pessoa edita estritamente o próprio registro de orgasmo. */
    fun canEditParticipant(actorUserId: String, participantUserId: String): Boolean =
        actorUserId == participantUserId

    /**
     * RF18 / CA08: Relação sem preservativo dentro da janela fértil (sem contraceptivo
     * hormonal supressor) exibe alerta informativo neutro sobre gravidez e orientação
     * médica para contracepção de emergência.
     */
    fun evaluateFertileUnprotectedAlert(
        eventDate: LocalDate,
        condom: TriChoice,
        prediction: CyclePredictionResult,
    ): FertileUnprotectedAlert? {
        if (condom != TriChoice.NAO) return null
        val fertility = prediction.fertility as? FertilityForecast.Visible ?: return null

        val inFertileWindow =
            eventDate >= fertility.fertileWindowStart && eventDate <= fertility.fertileWindowEnd
        if (!inFertileWindow) return null

        return FertileUnprotectedAlert(
            title = "Informação sobre janela fértil",
            message = "Este registro ocorreu na janela fértil estimada sem preservativo. Há possibilidade de gravidez; se desejarem, procurem orientação médica ou farmacêutica sobre contracepção de emergência.",
        )
    }
}
