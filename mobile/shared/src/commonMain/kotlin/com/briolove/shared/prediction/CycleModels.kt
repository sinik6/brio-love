package com.briolove.shared.prediction

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class CycleRecord(
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
)

@Serializable
data class ContraceptiveRecord(
    val type: String,
    val suppressesOvulation: Boolean,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
) {
    fun isActiveOn(date: LocalDate): Boolean =
        date >= startDate && (endDate == null || date <= endDate)
}

/** Sinais opcionais que refinam a estimativa de ovulação no ciclo atual (RN06). */
sealed interface BiomarkerSignal {
    val date: LocalDate

    data class LhPositive(override val date: LocalDate) : BiomarkerSignal
    data class BbtShift(override val date: LocalDate) : BiomarkerSignal
}

enum class PredictionConfidence {
    LOW,
    MEDIUM,
    HIGH,
}

enum class OvulationEstimateSource {
    STATISTICAL_LUTEAL,
    LH_TEST,
    BASAL_BODY_TEMPERATURE,
}

enum class CyclePhase {
    MENSTRUAL,
    FOLLICULAR,
    OVULATORY,
    LUTEAL,
}

/**
 * Representação exaustiva em tempo de compilação para RF08 / CA05:
 * sob contraceptivo hormonal supressor, ovulação e janela fértil jamais são expostas.
 */
sealed interface FertilityForecast {
    data class Visible(
        val estimatedOvulation: LocalDate,
        val fertileWindowStart: LocalDate,
        val fertileWindowEnd: LocalDate,
        val source: OvulationEstimateSource,
        val disclaimer: String,
    ) : FertilityForecast

    data class SuppressedByContraceptive(
        val contraceptiveType: String,
    ) : FertilityForecast
}

data class CyclePredictionResult(
    val medianCycleLengthDays: Int,
    val variationMarginDays: Int,
    val nextMenstruationDate: LocalDate,
    val nextMenstruationRangeStart: LocalDate,
    val nextMenstruationRangeEnd: LocalDate,
    val pmsStartDate: LocalDate,
    val fertility: FertilityForecast,
    val confidence: PredictionConfidence,
    val isIrregular: Boolean,
    val medicalReviewFlaggedCycles: List<Int>,
    val currentCycleDay: Int,
    val currentPhase: CyclePhase,
    val daysUntilNextMenstruation: Int,
)
