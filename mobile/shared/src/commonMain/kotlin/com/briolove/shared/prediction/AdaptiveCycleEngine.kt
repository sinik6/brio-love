package com.briolove.shared.prediction

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

enum class BiomedicalSignalSource {
    LH_SURGE,
    BBT_SHIFT,
    CERVICAL_MUCUS,
}

data class HistoricalCycleSample(
    val id: String,
    val lengthDays: Int,
    val isValidOverride: Boolean = false,
)

data class DailyBiomedicalSignal(
    val cycleDay: Int,
    val lhPositive: Boolean = false,
    val basalTempCelsius: Double? = null,
    val eggWhiteMucus: Boolean = false,
)

data class CycleStats(
    val medianLength: Int,
    val regular: Boolean,
    val stdDeviation: Double,
    val estimatedLutealLength: Int = 14,
    val excludedOutlierCycleIds: List<String> = emptyList(),
)

data class AdaptiveCyclePrediction(
    val ovulationDay: Int,
    val fertileWindow: IntRange,
    val tpmWindow: IntRange,
    val menstruationPredicted: IntRange,
    val cycleLength: Int,
    val biomedicalOverrideSource: BiomedicalSignalSource? = null,
    val suppressedByContraceptive: Boolean = false,
)

data class HormoneLevels(
    val estrogen: Double,
    val progesterone: Double,
    val lh: Double,
    val fsh: Double,
)

/**
 * Motor Estatístico Adaptativo de Previsão de Calendário & Motor Matemático
 * Normalizado de Dinâmica Hormonal (`t12-adaptive-cycle-hormone-engine`).
 */
object AdaptiveCycleEngine {

    const val HORMONE_DISCLAIMER =
        "Curva biológica típica estimada, não baseada em exames de sangue"

    const val FERTILITY_DISCLAIMER =
        "O app estima a janela fértil para conhecimento do casal. Não use como método contraceptivo para evitar gravidez"

    fun calculateCycleStats(
        historicalLengths: List<HistoricalCycleSample>,
        onboardingDefaultLength: Int = 28,
        estimatedLutealLength: Int = 14,
    ): CycleStats {
        val fallback = onboardingDefaultLength.coerceIn(15, 50)
        val clampedLuteal = estimatedLutealLength.coerceIn(12, 16)
        if (historicalLengths.isEmpty()) {
            return CycleStats(
                medianLength = fallback,
                regular = true,
                stdDeviation = 0.0,
                estimatedLutealLength = clampedLuteal,
            )
        }

        val excluded = mutableListOf<String>()
        val inRange = historicalLengths.filter { sample ->
            val ok = sample.lengthDays in 15..50
            if (!ok) excluded += sample.id
            ok
        }

        if (inRange.isEmpty()) {
            return CycleStats(
                medianLength = fallback,
                regular = true,
                stdDeviation = 0.0,
                estimatedLutealLength = clampedLuteal,
                excludedOutlierCycleIds = excluded,
            )
        }

        val recent = inRange.takeLast(6)
        val mean = recent.map { it.lengthDays }.average()
        val variance = recent.sumOf { (it.lengthDays - mean).pow(2) } / recent.size
        val rawStdDev = sqrt(variance)

        // Filtro > 2.5σ (somente quando há dispersão não nula), salvo isValidOverride = true
        val valid = recent.filter { sample ->
            if (sample.isValidOverride || rawStdDev <= 0.0) {
                true
            } else {
                // Calcula média/desvio sem o candidato para evitar que o próprio outlier mascare o desvio
                val others = recent.filter { it.id != sample.id }
                val refMean = if (others.isNotEmpty()) others.map { it.lengthDays }.average() else mean
                val refStd = if (others.size >= 2) {
                    sqrt(others.sumOf { (it.lengthDays - refMean).pow(2) } / others.size).coerceAtLeast(1.0)
                } else {
                    rawStdDev.coerceAtLeast(1.0)
                }
                val isOutlier = abs(sample.lengthDays - refMean) > 2.5 * refStd
                if (isOutlier) excluded += sample.id
                !isOutlier
            }
        }

        val effective = if (valid.size >= 3) valid else if (valid.isNotEmpty()) valid else recent
        val median = if (effective.size < 3 && historicalLengths.size < 3) {
            fallback
        } else {
            val sorted = effective.map { it.lengthDays }.sorted()
            if (sorted.size % 2 == 1) {
                sorted[sorted.size / 2]
            } else {
                (sorted[sorted.size / 2 - 1] + sorted[sorted.size / 2]) / 2
            }
        }

        val effMean = effective.map { it.lengthDays }.average()
        val effStd = sqrt(effective.sumOf { (it.lengthDays - effMean).pow(2) } / effective.size)
        val regular = effStd <= 7.0 && median in 21..35

        return CycleStats(
            medianLength = median,
            regular = regular,
            stdDeviation = effStd,
            estimatedLutealLength = clampedLuteal,
            excludedOutlierCycleIds = excluded.distinct(),
        )
    }

    fun predictCycle(
        stats: CycleStats,
        averageFlowDays: Int = 4,
        biomedicalSignals: List<DailyBiomedicalSignal> = emptyList(),
        hormonalSuppressed: Boolean = false,
    ): AdaptiveCyclePrediction {
        val cycleLength = stats.medianLength.coerceIn(15, 50)
        val lutealLength = stats.estimatedLutealLength.coerceIn(12, 16)
        var ovulation = max(1, cycleLength - lutealLength)
        var source: BiomedicalSignalSource? = null

        val sortedSignals = biomedicalSignals.sortedBy { it.cycleDay }

        // 1) LH Positivo -> ovulação em D + 1
        val lhPos = sortedSignals.firstOrNull { it.lhPositive }
        if (lhPos != null) {
            ovulation = min(cycleLength, lhPos.cycleDay + 1)
            source = BiomedicalSignalSource.LH_SURGE
        } else {
            // 2) Regra TCB 3 acima de 6 (+0.3°C acima da média dos 6 dias anteriores)
            val bbtSignals = sortedSignals.filter { it.basalTempCelsius != null }
            for (i in 6..(bbtSignals.size - 3)) {
                val baseAvg = bbtSignals.subList(i - 6, i).mapNotNull { it.basalTempCelsius }.average()
                val high3 = (0..2).all { offset ->
                    (bbtSignals[i + offset].basalTempCelsius ?: 0.0) >= baseAvg + 0.3
                }
                if (high3) {
                    ovulation = max(1, bbtSignals[i].cycleDay - 1)
                    source = BiomedicalSignalSource.BBT_SHIFT
                    break
                }
            }
        }

        var fertileStart = max(1, ovulation - 5)
        var fertileEnd = min(cycleLength, ovulation + 1)

        // 3) Muco clara de ovo garante inclusão na janela fértil
        val mucusDays = sortedSignals.filter { it.eggWhiteMucus }.map { it.cycleDay }
        if (mucusDays.isNotEmpty()) {
            fertileStart = min(fertileStart, mucusDays.min())
            fertileEnd = max(fertileEnd, min(cycleLength, mucusDays.max()))
            if (source == null) source = BiomedicalSignalSource.CERVICAL_MUCUS
        }

        val tpmStart = max(1, cycleLength - 4)
        val tpmEnd = cycleLength
        val flowEnd = cycleLength + averageFlowDays.coerceIn(1, 8)

        return AdaptiveCyclePrediction(
            ovulationDay = if (hormonalSuppressed) 0 else ovulation,
            fertileWindow = if (hormonalSuppressed) IntRange.EMPTY else fertileStart..fertileEnd,
            tpmWindow = tpmStart..tpmEnd,
            menstruationPredicted = cycleLength..flowEnd,
            cycleLength = cycleLength,
            biomedicalOverrideSource = if (hormonalSuppressed) null else source,
            suppressedByContraceptive = hormonalSuppressed,
        )
    }

    fun getHormoneLevelsForDay(day: Int, prediction: AdaptiveCyclePrediction): HormoneLevels {
        val totalDays = prediction.cycleLength.coerceAtLeast(15).toDouble()
        val ovulationDay = if (prediction.ovulationDay > 0) {
            prediction.ovulationDay.toDouble()
        } else {
            max(1.0, totalDays - 14.0)
        }
        val d = day.toDouble().coerceIn(1.0, totalDays)

        val isFollicular = d <= ovulationDay
        val estrogen: Double
        val progesterone: Double
        val lh: Double
        val fsh: Double

        if (isFollicular) {
            val t = (d - 1.0) / max(1.0, ovulationDay - 1.0)
            estrogen = if (t < 0.92) {
                15.0 + 85.0 * t.pow(3.5)
            } else {
                100.0 - 40.0 * ((t - 0.92) / 0.08).pow(2)
            }
            progesterone = 2.0 + 3.0 * t.pow(2)
            val lhSigma = 0.04
            lh = 6.0 + 94.0 * exp(-0.5 * ((t - 0.95) / lhSigma).pow(2))
            val earlyFsh = 18.0 * exp(-0.5 * ((t - 0.05) / 0.1).pow(2))
            val surgeFsh = 35.0 * exp(-0.5 * ((t - 0.95) / 0.05).pow(2))
            fsh = 12.0 + earlyFsh + surgeFsh
        } else {
            val lutealDays = max(1.0, totalDays - ovulationDay)
            val t = (d - ovulationDay) / lutealDays
            val midLutealEstrogen = 30.0 + 32.0 * exp(-0.5 * ((t - 0.45) / 0.18).pow(2))
            estrogen = if (t > 0.8) {
                midLutealEstrogen * (1.0 - ((t - 0.8) / 0.2).pow(2)).coerceAtLeast(0.15)
            } else {
                midLutealEstrogen
            }
            val peakP4 = 100.0 * exp(-0.5 * ((t - 0.5) / 0.2).pow(2))
            progesterone = if (t > 0.75) {
                max(2.0, peakP4 * (1.0 - ((t - 0.75) / 0.25).pow(1.5)))
            } else {
                max(3.0, peakP4)
            }
            lh = 5.0 + 2.0 * (1.0 - t)
            fsh = 8.0 + 3.0 * (1.0 - t)
        }

        return HormoneLevels(
            estrogen = estrogen.coerceIn(0.0, 100.0),
            progesterone = progesterone.coerceIn(0.0, 100.0),
            lh = lh.coerceIn(0.0, 100.0),
            fsh = fsh.coerceIn(0.0, 100.0),
        )
    }
}
