package com.briolove.shared.prediction

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class HormonalSuppressionTest {

    @Test
    fun ac05_hormonalContraceptiveSuppressesOvulationAndFertileWindow() {
        val cycles = listOf(
            CycleRecord(startDate = LocalDate(2026, 11, 3)),
            CycleRecord(startDate = LocalDate(2026, 12, 1)),
        )
        val contraceptives = listOf(
            ContraceptiveRecord(
                type = "Pilula combinada",
                suppressesOvulation = true,
                startDate = LocalDate(2026, 6, 1),
                endDate = null,
            ),
        )

        val result = CyclePredictor.predict(
            cycles = cycles,
            referenceDate = LocalDate(2026, 12, 12),
            contraceptives = contraceptives,
        )

        val suppressed = assertIs<FertilityForecast.SuppressedByContraceptive>(result.fertility)
        assertEquals("Pilula combinada", suppressed.contraceptiveType)
        // Menstruação prevista (sangramento de privação) ainda pode ser exibida
        assertEquals(LocalDate(2026, 12, 29), result.nextMenstruationDate)
    }

    @Test
    fun nonSuppressingContraceptiveKeepsFertilityForecastVisible() {
        val cycles = listOf(
            CycleRecord(startDate = LocalDate(2026, 11, 3)),
            CycleRecord(startDate = LocalDate(2026, 12, 1)),
        )
        val contraceptives = listOf(
            ContraceptiveRecord(
                type = "DIU de cobre",
                suppressesOvulation = false,
                startDate = LocalDate(2025, 1, 10),
                endDate = null,
            ),
        )

        val result = CyclePredictor.predict(
            cycles = cycles,
            referenceDate = LocalDate(2026, 12, 12),
            contraceptives = contraceptives,
        )

        assertIs<FertilityForecast.Visible>(result.fertility)
    }

    @Test
    fun endedHormonalContraceptiveDoesNotSuppressCurrentCycle() {
        val cycles = listOf(
            CycleRecord(startDate = LocalDate(2026, 11, 3)),
            CycleRecord(startDate = LocalDate(2026, 12, 1)),
        )
        val contraceptives = listOf(
            ContraceptiveRecord(
                type = "Anel vaginal",
                suppressesOvulation = true,
                startDate = LocalDate(2025, 1, 1),
                endDate = LocalDate(2026, 10, 15),
            ),
        )

        val result = CyclePredictor.predict(
            cycles = cycles,
            referenceDate = LocalDate(2026, 12, 12),
            contraceptives = contraceptives,
        )

        assertIs<FertilityForecast.Visible>(result.fertility)
    }
}
