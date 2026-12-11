package com.briolove.shared.prediction

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AdaptiveCycleEngineTest {

    @Test
    fun ac01_filtersOutlierAndComputesRobustMedian() {
        val samples = listOf(27, 28, 29, 48, 28, 27).mapIndexed { idx, len ->
            HistoricalCycleSample(id = "c$idx", lengthDays = len)
        }
        val stats = AdaptiveCycleEngine.calculateCycleStats(samples)

        assertEquals(28, stats.medianLength)
        assertTrue("c3" in stats.excludedOutlierCycleIds)
        assertTrue(stats.regular)
    }

    @Test
    fun ac02_lutealCenteredSegmentation() {
        val stats = CycleStats(medianLength = 32, regular = true, stdDeviation = 1.0, estimatedLutealLength = 14)
        val pred = AdaptiveCycleEngine.predictCycle(stats)

        assertEquals(18, pred.ovulationDay)
        assertEquals(13..19, pred.fertileWindow)
        assertEquals(28..32, pred.tpmWindow)
        assertEquals(32..36, pred.menstruationPredicted)
    }

    @Test
    fun ac03_normalizedHormonePeaksForShortAndLongCycles() {
        val shortPred = AdaptiveCycleEngine.predictCycle(CycleStats(24, true, 0.5, 14))
        val longPred = AdaptiveCycleEngine.predictCycle(CycleStats(34, true, 0.5, 14))

        val shortPreOv = AdaptiveCycleEngine.getHormoneLevelsForDay(shortPred.ovulationDay - 1, shortPred)
        val longPreOv = AdaptiveCycleEngine.getHormoneLevelsForDay(longPred.ovulationDay - 1, longPred)
        assertTrue(shortPreOv.estrogen > 70.0 && longPreOv.estrogen > 70.0)
        assertTrue(shortPreOv.lh > 30.0 && longPreOv.lh > 30.0)

        val shortMidLuteal = AdaptiveCycleEngine.getHormoneLevelsForDay(shortPred.ovulationDay + 7, shortPred)
        val longMidLuteal = AdaptiveCycleEngine.getHormoneLevelsForDay(longPred.ovulationDay + 7, longPred)
        assertTrue(shortMidLuteal.progesterone > 85.0 && longMidLuteal.progesterone > 85.0)
    }

    @Test
    fun ac04_biomedicalSignalsOverrideEstimatedOvulation() {
        val stats = CycleStats(28, true, 0.5, 14)
        val lhPred = AdaptiveCycleEngine.predictCycle(
            stats = stats,
            biomedicalSignals = listOf(DailyBiomedicalSignal(cycleDay = 15, lhPositive = true)),
        )
        assertEquals(16, lhPred.ovulationDay)
        assertEquals(BiomedicalSignalSource.LH_SURGE, lhPred.biomedicalOverrideSource)

        val bbtSignals = (11..16).map { d -> DailyBiomedicalSignal(cycleDay = d, basalTempCelsius = 36.2) } +
            (17..19).map { d -> DailyBiomedicalSignal(cycleDay = d, basalTempCelsius = 36.55) }
        val bbtPred = AdaptiveCycleEngine.predictCycle(stats = stats, biomedicalSignals = bbtSignals)
        assertEquals(16, bbtPred.ovulationDay)
        assertEquals(BiomedicalSignalSource.BBT_SHIFT, bbtPred.biomedicalOverrideSource)
    }

    @Test
    fun ac05_contraceptiveSuppressionHidesOvulationAndFertileWindow() {
        val pred = AdaptiveCycleEngine.predictCycle(
            stats = CycleStats(28, true, 0.0),
            hormonalSuppressed = true,
        )
        assertTrue(pred.suppressedByContraceptive)
        assertEquals(0, pred.ovulationDay)
        assertTrue(pred.fertileWindow.isEmpty())
        assertFalse(AdaptiveCycleEngine.HORMONE_DISCLAIMER.isBlank())
    }
}
