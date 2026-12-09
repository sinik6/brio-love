package com.briolove.shared.cycle

import com.briolove.shared.prediction.CyclePhase
import com.briolove.shared.prediction.CyclePredictionResult
import com.briolove.shared.prediction.CyclePredictor
import com.briolove.shared.prediction.CycleRecord
import com.briolove.shared.prediction.FertilityForecast
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/**
 * Constrói a grade mensal acessível (RF06, RF20.1, CA05) e o estado do anel da tela Hoje (RF08.1, RF22.1).
 */
object MonthlyCalendarBuilder {

    fun buildMonth(
        year: Int,
        monthNumber: Int,
        cycles: List<CycleRecord>,
        prediction: CyclePredictionResult,
        loggedDates: Set<LocalDate>,
        intimacyDates: Set<LocalDate>,
        today: LocalDate,
    ): MonthlyCalendarGrid {
        require(monthNumber in 1..12) { "Mês inválido: $monthNumber" }

        val firstDay = LocalDate(year, Month(monthNumber), 1)
        val nextMonthFirst = firstDay.plus(1, DateTimeUnit.MONTH)
        val lastDay = nextMonthFirst.minus(1, DateTimeUnit.DAY)

        val loggedMenstruationDays = buildSet {
            cycles.forEach { cycle ->
                val end = cycle.endDate ?: cycle.startDate.plus(
                    CyclePredictor.DEFAULT_MENSTRUATION_DURATION_DAYS - 1,
                    DateTimeUnit.DAY,
                )
                var cursor = cycle.startDate
                while (cursor <= end) {
                    add(cursor)
                    cursor = cursor.plus(1, DateTimeUnit.DAY)
                }
            }
        }

        val predictedMenstruationDays = buildSet {
            var cursor = prediction.nextMenstruationDate
            val predictedEnd = prediction.nextMenstruationDate.plus(
                CyclePredictor.DEFAULT_MENSTRUATION_DURATION_DAYS - 1,
                DateTimeUnit.DAY,
            )
            while (cursor <= predictedEnd) {
                add(cursor)
                cursor = cursor.plus(1, DateTimeUnit.DAY)
            }
        }

        val pmsDays = buildSet {
            var cursor = prediction.pmsStartDate
            val pmsEnd = prediction.nextMenstruationDate.minus(1, DateTimeUnit.DAY)
            while (cursor <= pmsEnd) {
                add(cursor)
                cursor = cursor.plus(1, DateTimeUnit.DAY)
            }
        }

        val fertileDays = buildSet {
            val fertility = prediction.fertility
            if (fertility is FertilityForecast.Visible) {
                var cursor = fertility.fertileWindowStart
                while (cursor <= fertility.fertileWindowEnd) {
                    add(cursor)
                    cursor = cursor.plus(1, DateTimeUnit.DAY)
                }
            }
        }

        val ovulationDay: LocalDate? = when (val fertility = prediction.fertility) {
            is FertilityForecast.Visible -> fertility.estimatedOvulation
            is FertilityForecast.SuppressedByContraceptive -> null
        }

        val cells = buildList {
            var cursor = firstDay
            while (cursor <= lastDay) {
                val markers = buildSet {
                    if (cursor in loggedMenstruationDays) add(CalendarDayMarker.LOGGED_MENSTRUATION)
                    if (cursor in predictedMenstruationDays) add(CalendarDayMarker.PREDICTED_MENSTRUATION)
                    if (cursor in fertileDays) add(CalendarDayMarker.FERTILE_WINDOW)
                    if (ovulationDay != null && cursor == ovulationDay) {
                        add(CalendarDayMarker.ESTIMATED_OVULATION)
                    }
                    if (cursor in pmsDays) add(CalendarDayMarker.PMS_WINDOW)
                    if (cursor in intimacyDates) add(CalendarDayMarker.INTIMACY_DISCREET)
                }
                add(
                    CalendarDayCell(
                        date = cursor,
                        markers = markers,
                        hasDailyLog = cursor in loggedDates,
                        isToday = cursor == today,
                    ),
                )
                cursor = cursor.plus(1, DateTimeUnit.DAY)
            }
        }

        return MonthlyCalendarGrid(
            year = year,
            monthNumber = monthNumber,
            days = cells,
            predictionSummary = prediction,
        )
    }

    /** RF08.1 + RF22.1: Cartão educativo por fase (curva hormonal típica, tom acolhedor). */
    fun buildCycleRingState(prediction: CyclePredictionResult): CycleRingUiState {
        val (title, summary) = when (prediction.currentPhase) {
            CyclePhase.MENSTRUAL ->
                "Fase Menstrual" to
                    "Estrogênio e progesterona baixos: priorize descanso, conforto térmico e menor exigência física."
            CyclePhase.FOLLICULAR ->
                "Fase Folicular" to
                    "Estrogênio em ascensão: tendência a mais energia, clareza mental e disposição."
            CyclePhase.OVULATORY ->
                "Fase Ovulatória" to
                    "Pico de estrogênio e LH: possível aumento de libido, sociabilidade e energia."
            CyclePhase.LUTEAL ->
                "Fase Lútea (e TPM)" to
                    "Progesterona alta seguida de queda hormonal: possível sensibilidade emocional, inchaço e necessidade de acolhimento."
        }

        return CycleRingUiState(
            cycleDay = prediction.currentCycleDay,
            phase = prediction.currentPhase,
            daysUntilNextMenstruation = prediction.daysUntilNextMenstruation,
            phaseEducationalTitle = title,
            phaseEducationalSummary = summary,
            confidence = prediction.confidence,
            isIrregular = prediction.isIrregular,
            hasMedicalReviewFlag = prediction.medicalReviewFlaggedCycles.isNotEmpty(),
        )
    }
}
