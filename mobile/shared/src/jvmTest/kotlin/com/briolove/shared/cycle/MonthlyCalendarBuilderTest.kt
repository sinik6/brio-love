package com.briolove.shared.cycle

import com.briolove.shared.prediction.ContraceptiveRecord
import com.briolove.shared.prediction.CyclePhase
import com.briolove.shared.prediction.CyclePredictor
import com.briolove.shared.prediction.CycleRecord
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MonthlyCalendarBuilderTest {

    @Test
    fun acT301_buildsDecember2026WithAccessibleColorAndIconMarkers() {
        val cycles = listOf(
            CycleRecord(startDate = LocalDate(2026, 10, 6), endDate = LocalDate(2026, 10, 10)),
            CycleRecord(startDate = LocalDate(2026, 11, 3), endDate = LocalDate(2026, 11, 7)),
            CycleRecord(startDate = LocalDate(2026, 12, 1), endDate = LocalDate(2026, 12, 5)),
        )
        val today = LocalDate(2026, 12, 8)
        val prediction = CyclePredictor.predict(cycles = cycles, referenceDate = today)

        val grid = MonthlyCalendarBuilder.buildMonth(
            year = 2026,
            monthNumber = 12,
            cycles = cycles,
            prediction = prediction,
            loggedDates = setOf(today),
            intimacyDates = setOf(LocalDate(2026, 12, 14)),
            today = today,
        )

        assertEquals(31, grid.days.size)
        // RF06 / WCAG AA: cada tipo de marcador tem cor E ícone definidos
        CalendarDayMarker.entries.forEach { marker ->
            assertTrue(marker.colorToken.isNotBlank())
            assertTrue(marker.iconName.isNotBlank())
        }

        val day1 = grid.days.first { it.date == LocalDate(2026, 12, 1) }
        assertTrue(CalendarDayMarker.LOGGED_MENSTRUATION in day1.markers)

        val day10 = grid.days.first { it.date == LocalDate(2026, 12, 10) }
        val day15 = grid.days.first { it.date == LocalDate(2026, 12, 15) }
        val day16 = grid.days.first { it.date == LocalDate(2026, 12, 16) }
        assertTrue(CalendarDayMarker.FERTILE_WINDOW in day10.markers)
        assertTrue(CalendarDayMarker.FERTILE_WINDOW in day15.markers)
        assertTrue(CalendarDayMarker.ESTIMATED_OVULATION in day15.markers)
        assertTrue(CalendarDayMarker.FERTILE_WINDOW in day16.markers)

        // RF20.1: marcador discreto de relação
        val day14 = grid.days.first { it.date == LocalDate(2026, 12, 14) }
        assertTrue(CalendarDayMarker.INTIMACY_DISCREET in day14.markers)

        val day24 = grid.days.first { it.date == LocalDate(2026, 12, 24) }
        assertTrue(CalendarDayMarker.PMS_WINDOW in day24.markers)

        val day29 = grid.days.first { it.date == LocalDate(2026, 12, 29) }
        assertTrue(CalendarDayMarker.PREDICTED_MENSTRUATION in day29.markers)

        val day8 = grid.days.first { it.date == today }
        assertTrue(day8.isToday)
        assertTrue(day8.hasDailyLog)

        // RF08.1 + RF22.1: visão em anel da tela Hoje com cartão educativo por fase
        val ring = MonthlyCalendarBuilder.buildCycleRingState(prediction)
        assertEquals(8, ring.cycleDay)
        assertEquals(CyclePhase.FOLLICULAR, ring.phase)
        assertEquals(21, ring.daysUntilNextMenstruation)
        assertTrue(ring.phaseEducationalTitle.isNotBlank())
        assertTrue(ring.phaseEducationalSummary.isNotBlank())
    }

    @Test
    fun acT302_hormonalContraceptiveRemovesAllFertilityMarkersFromCalendar() {
        val cycles = listOf(
            CycleRecord(startDate = LocalDate(2026, 11, 3)),
            CycleRecord(startDate = LocalDate(2026, 12, 1)),
        )
        val contraceptives = listOf(
            ContraceptiveRecord(
                type = "Pilula combinada",
                suppressesOvulation = true,
                startDate = LocalDate(2026, 1, 1),
            ),
        )
        val today = LocalDate(2026, 12, 8)
        val prediction = CyclePredictor.predict(
            cycles = cycles,
            referenceDate = today,
            contraceptives = contraceptives,
        )

        val grid = MonthlyCalendarBuilder.buildMonth(
            year = 2026,
            monthNumber = 12,
            cycles = cycles,
            prediction = prediction,
            loggedDates = emptySet(),
            intimacyDates = emptySet(),
            today = today,
        )

        val anyFertile = grid.days.any {
            CalendarDayMarker.FERTILE_WINDOW in it.markers ||
                CalendarDayMarker.ESTIMATED_OVULATION in it.markers
        }
        assertFalse(anyFertile)
    }
}
