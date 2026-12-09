package com.briolove.shared.prediction

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class CyclePredictorTest {

    @Test
    fun ac01_standard28DayMedianPredictsMenstruationOvulationAndFertileWindow() {
        // CA01: Ciclo mediano de 28 dias, último início em 01/12/2026
        val cycles = listOf(
            CycleRecord(startDate = LocalDate(2026, 9, 8)),
            CycleRecord(startDate = LocalDate(2026, 10, 6)),  // 28 dias
            CycleRecord(startDate = LocalDate(2026, 11, 3)),  // 28 dias
            CycleRecord(startDate = LocalDate(2026, 12, 1)),  // 28 dias
        )

        val result = CyclePredictor.predict(
            cycles = cycles,
            referenceDate = LocalDate(2026, 12, 5),
        )

        assertEquals(28, result.medianCycleLengthDays)
        assertEquals(LocalDate(2026, 12, 29), result.nextMenstruationDate)
        assertEquals(LocalDate(2026, 12, 24), result.pmsStartDate)
        assertFalse(result.isIrregular)
        assertEquals(PredictionConfidence.MEDIUM, result.confidence)

        val fertility = assertIs<FertilityForecast.Visible>(result.fertility)
        assertEquals(LocalDate(2026, 12, 15), fertility.estimatedOvulation)
        assertEquals(LocalDate(2026, 12, 10), fertility.fertileWindowStart)
        assertEquals(LocalDate(2026, 12, 16), fertility.fertileWindowEnd)
        assertEquals(OvulationEstimateSource.STATISTICAL_LUTEAL, fertility.source)
        assertTrue(fertility.disclaimer.contains("não", ignoreCase = true))
    }

    @Test
    fun rn02_usesFallback28DaysAndLowConfidenceWhenNoCompletedHistory() {
        val cycles = listOf(
            CycleRecord(startDate = LocalDate(2026, 12, 1)),
        )

        val result = CyclePredictor.predict(
            cycles = cycles,
            referenceDate = LocalDate(2026, 12, 1),
        )

        assertEquals(28, result.medianCycleLengthDays)
        assertEquals(LocalDate(2026, 12, 29), result.nextMenstruationDate)
        assertEquals(PredictionConfidence.LOW, result.confidence)
        assertEquals(1, result.currentCycleDay)
        assertEquals(CyclePhase.MENSTRUAL, result.currentPhase)
    }

    @Test
    fun rn02_rn09_computesMedianAndMadVariationOverLastSixValidCycles() {
        // 7 ciclos concluídos (o mais antigo de 40 dias deve ficar fora da janela dos últimos 6)
        // Últimos 6 intervalos: 27, 29, 28, 30, 28, 29 -> ordenados: [27, 28, 28, 29, 29, 30]
        // Mediana = round(28.5) = 29; desvios abs de 29: [0, 0, 1, 1, 1, 2] -> MAD = 1
        val cycles = listOf(
            CycleRecord(startDate = LocalDate(2026, 5, 1)),
            CycleRecord(startDate = LocalDate(2026, 6, 10)), // 40d (fora dos últimos 6)
            CycleRecord(startDate = LocalDate(2026, 7, 7)),  // 27d
            CycleRecord(startDate = LocalDate(2026, 8, 5)),  // 29d
            CycleRecord(startDate = LocalDate(2026, 9, 2)),  // 28d
            CycleRecord(startDate = LocalDate(2026, 10, 2)), // 30d
            CycleRecord(startDate = LocalDate(2026, 10, 30)),// 28d
            CycleRecord(startDate = LocalDate(2026, 11, 28)),// 29d
        )

        val result = CyclePredictor.predict(
            cycles = cycles,
            referenceDate = LocalDate(2026, 12, 8),
        )

        assertEquals(29, result.medianCycleLengthDays)
        assertEquals(1, result.variationMarginDays)
        assertEquals(LocalDate(2026, 12, 27), result.nextMenstruationDate)
        assertEquals(LocalDate(2026, 12, 26), result.nextMenstruationRangeStart)
        assertEquals(LocalDate(2026, 12, 28), result.nextMenstruationRangeEnd)
        assertEquals(PredictionConfidence.HIGH, result.confidence)
        assertFalse(result.isIrregular)
    }

    @Test
    fun rn07_rn08_flagsIrregularVariationOver7DaysAndOutOfRangeCyclesWithoutDiscarding() {
        // Intervalos: 19 dias (< 21), 28 dias, 38 dias (> 35) -> amplitude = 19 (> 7)
        val cycles = listOf(
            CycleRecord(startDate = LocalDate(2026, 9, 1)),
            CycleRecord(startDate = LocalDate(2026, 9, 20)),  // 19d
            CycleRecord(startDate = LocalDate(2026, 10, 18)), // 28d
            CycleRecord(startDate = LocalDate(2026, 11, 25)), // 38d
        )

        val result = CyclePredictor.predict(
            cycles = cycles,
            referenceDate = LocalDate(2026, 12, 1),
        )

        assertTrue(result.isIrregular)
        assertEquals(PredictionConfidence.LOW, result.confidence)
        assertTrue(result.variationMarginDays >= 9)
        assertEquals(listOf(19, 38), result.medicalReviewFlaggedCycles)
        assertEquals(28, result.medianCycleLengthDays)
    }

    @Test
    fun rn06_refinesOvulationWithPositiveLhTestAndIndicatesSource() {
        val cycles = listOf(
            CycleRecord(startDate = LocalDate(2026, 11, 3)),
            CycleRecord(startDate = LocalDate(2026, 12, 1)),
        )

        val result = CyclePredictor.predict(
            cycles = cycles,
            referenceDate = LocalDate(2026, 12, 14),
            biomarkers = listOf(BiomarkerSignal.LhPositive(date = LocalDate(2026, 12, 12))),
        )

        val fertility = assertIs<FertilityForecast.Visible>(result.fertility)
        assertEquals(LocalDate(2026, 12, 13), fertility.estimatedOvulation)
        assertEquals(LocalDate(2026, 12, 8), fertility.fertileWindowStart)
        assertEquals(LocalDate(2026, 12, 14), fertility.fertileWindowEnd)
        assertEquals(OvulationEstimateSource.LH_TEST, fertility.source)
    }
}
