package com.briolove.shared.prediction

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Motor estatístico puro e determinístico de previsão de ciclo menstrual.
 * Implementa estritamente RN01-RN09, RF08, RF08.1, CA01 e CA05 de SPEC.md.
 */
object CyclePredictor {
    const val DEFAULT_CYCLE_LENGTH_DAYS: Int = 28
    const val DEFAULT_MENSTRUATION_DURATION_DAYS: Int = 5
    const val MAX_HISTORY_CYCLES: Int = 6
    const val LUTEAL_PHASE_DAYS: Int = 14
    const val FERTILE_DAYS_BEFORE_OVULATION: Int = 5
    const val FERTILE_DAYS_AFTER_OVULATION: Int = 1
    const val PMS_DAYS_BEFORE_MENSTRUATION: Int = 5
    const val IRREGULAR_SPREAD_THRESHOLD_DAYS: Int = 7
    const val MIN_TYPICAL_CYCLE_DAYS: Int = 21
    const val MAX_TYPICAL_CYCLE_DAYS: Int = 35

    const val FERTILITY_DISCLAIMER: String =
        "Previsão estatística estimada. Este aplicativo não deve ser usado como método contraceptivo para evitar gravidez."

    fun predict(
        cycles: List<CycleRecord>,
        referenceDate: LocalDate,
        contraceptives: List<ContraceptiveRecord> = emptyList(),
        biomarkers: List<BiomarkerSignal> = emptyList(),
        fallbackCycleLengthDays: Int = DEFAULT_CYCLE_LENGTH_DAYS,
    ): CyclePredictionResult {
        require(cycles.isNotEmpty()) {
            "Ao menos um ciclo registrado é necessário para calcular previsões."
        }
        require(fallbackCycleLengthDays in 15..60) {
            "Duração base do ciclo fora do intervalo aceitável."
        }

        val sortedCycles = cycles.sortedBy { it.startDate }
        val latestCycle = sortedCycles.last()

        // RN01: Duração do ciclo = 1º dia de uma menstruação até a véspera da próxima
        val allCompletedLengths = buildList {
            for (i in 0 until sortedCycles.lastIndex) {
                val days = sortedCycles[i].startDate.daysUntil(sortedCycles[i + 1].startDate)
                if (days > 0) add(days)
            }
        }

        // RN08: Ciclos fora de 21..35 dias são sinalizados para conversa médica sem descarte automático
        val medicalReviewFlagged = allCompletedLengths.filter {
            it < MIN_TYPICAL_CYCLE_DAYS || it > MAX_TYPICAL_CYCLE_DAYS
        }

        // RN02: Mediana dos últimos até 6 ciclos válidos
        val recentLengths = allCompletedLengths.takeLast(MAX_HISTORY_CYCLES)
        val medianLength = if (recentLengths.isEmpty()) {
            fallbackCycleLengthDays
        } else {
            medianInt(recentLengths)
        }

        // RN07 e RN09: Amplitude de variação e MAD (Desvio Absoluto Mediano)
        val spread = if (recentLengths.size >= 2) {
            recentLengths.max() - recentLengths.min()
        } else {
            0
        }
        val isIrregular = spread > IRREGULAR_SPREAD_THRESHOLD_DAYS

        val mad = if (recentLengths.size >= 2) {
            val absDeviations = recentLengths.map { abs(it - medianLength) }
            val rawMad = medianInt(absDeviations)
            if (spread > 0) max(1, rawMad) else 0
        } else {
            0
        }

        val variationMargin = if (isIrregular) {
            max(mad, ceil(spread / 2.0).toInt())
        } else {
            mad
        }

        // RN07: Menos de 3 ciclos ou irregular -> confiança baixa
        val confidence = when {
            recentLengths.size < 3 || isIrregular -> PredictionConfidence.LOW
            recentLengths.size < MAX_HISTORY_CYCLES -> PredictionConfidence.MEDIUM
            else -> PredictionConfidence.HIGH
        }

        // RN03: Próxima menstruação = último início + mediana
        val nextMenstruation = latestCycle.startDate.plus(medianLength, DateTimeUnit.DAY)
        val rangeStart = nextMenstruation.minus(variationMargin, DateTimeUnit.DAY)
        val rangeEnd = nextMenstruation.plus(variationMargin, DateTimeUnit.DAY)
        val pmsStart = nextMenstruation.minus(PMS_DAYS_BEFORE_MENSTRUATION, DateTimeUnit.DAY)

        // RF08 / CA05: Contraceptivo hormonal supressor oculta ovulação e janela fértil
        val suppressingContraceptive = contraceptives.firstOrNull {
            it.suppressesOvulation && it.isActiveOn(referenceDate)
        }

        val fertility: FertilityForecast = if (suppressingContraceptive != null) {
            FertilityForecast.SuppressedByContraceptive(
                contraceptiveType = suppressingContraceptive.type,
            )
        } else {
            val (ovulationDate, source) = estimateOvulation(
                latestCycleStart = latestCycle.startDate,
                nextMenstruation = nextMenstruation,
                biomarkers = biomarkers,
            )
            // RN05: Janela fértil = ovulação - 5 dias até ovulação + 1 dia
            FertilityForecast.Visible(
                estimatedOvulation = ovulationDate,
                fertileWindowStart = ovulationDate.minus(
                    FERTILE_DAYS_BEFORE_OVULATION,
                    DateTimeUnit.DAY,
                ),
                fertileWindowEnd = ovulationDate.plus(
                    FERTILE_DAYS_AFTER_OVULATION,
                    DateTimeUnit.DAY,
                ),
                source = source,
                disclaimer = FERTILITY_DISCLAIMER,
            )
        }

        val currentCycleDay = max(1, latestCycle.startDate.daysUntil(referenceDate) + 1)
        val daysUntilNext = referenceDate.daysUntil(nextMenstruation)
        val currentPhase = resolvePhase(
            latestCycle = latestCycle,
            referenceDate = referenceDate,
            fertility = fertility,
        )

        return CyclePredictionResult(
            medianCycleLengthDays = medianLength,
            variationMarginDays = variationMargin,
            nextMenstruationDate = nextMenstruation,
            nextMenstruationRangeStart = rangeStart,
            nextMenstruationRangeEnd = rangeEnd,
            pmsStartDate = pmsStart,
            fertility = fertility,
            confidence = confidence,
            isIrregular = isIrregular,
            medicalReviewFlaggedCycles = medicalReviewFlagged,
            currentCycleDay = currentCycleDay,
            currentPhase = currentPhase,
            daysUntilNextMenstruation = daysUntilNext,
        )
    }

    private fun estimateOvulation(
        latestCycleStart: LocalDate,
        nextMenstruation: LocalDate,
        biomarkers: List<BiomarkerSignal>,
    ): Pair<LocalDate, OvulationEstimateSource> {
        val currentCycleSignals = biomarkers
            .filter { it.date >= latestCycleStart && it.date <= nextMenstruation }
            .sortedByDescending { it.date }

        val lhSignal = currentCycleSignals.filterIsInstance<BiomarkerSignal.LhPositive>().firstOrNull()
        if (lhSignal != null) {
            return lhSignal.date.plus(1, DateTimeUnit.DAY) to OvulationEstimateSource.LH_TEST
        }

        val bbtSignal = currentCycleSignals.filterIsInstance<BiomarkerSignal.BbtShift>().firstOrNull()
        if (bbtSignal != null) {
            return bbtSignal.date.minus(1, DateTimeUnit.DAY) to OvulationEstimateSource.BASAL_BODY_TEMPERATURE
        }

        // RN04: Ovulação estimada = próxima menstruação - 14 dias
        return nextMenstruation.minus(LUTEAL_PHASE_DAYS, DateTimeUnit.DAY) to
            OvulationEstimateSource.STATISTICAL_LUTEAL
    }

    private fun resolvePhase(
        latestCycle: CycleRecord,
        referenceDate: LocalDate,
        fertility: FertilityForecast,
    ): CyclePhase {
        val menstrualEnd = latestCycle.endDate
            ?: latestCycle.startDate.plus(DEFAULT_MENSTRUATION_DURATION_DAYS - 1, DateTimeUnit.DAY)

        if (referenceDate in latestCycle.startDate..menstrualEnd) {
            return CyclePhase.MENSTRUAL
        }

        return when (fertility) {
            is FertilityForecast.SuppressedByContraceptive -> {
                val daysSinceStart = latestCycle.startDate.daysUntil(referenceDate)
                if (daysSinceStart < 14) CyclePhase.FOLLICULAR else CyclePhase.LUTEAL
            }
            is FertilityForecast.Visible -> when {
                referenceDate < fertility.fertileWindowStart -> CyclePhase.FOLLICULAR
                referenceDate <= fertility.fertileWindowEnd -> CyclePhase.OVULATORY
                else -> CyclePhase.LUTEAL
            }
        }
    }

    private fun medianInt(values: List<Int>): Int {
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 1) {
            sorted[mid]
        } else {
            ((sorted[mid - 1] + sorted[mid]) / 2.0).roundToInt()
        }
    }
}
