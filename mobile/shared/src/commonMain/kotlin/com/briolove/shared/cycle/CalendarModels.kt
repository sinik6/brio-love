package com.briolove.shared.cycle

import com.briolove.shared.prediction.CyclePhase
import com.briolove.shared.prediction.CyclePredictionResult
import com.briolove.shared.prediction.PredictionConfidence
import kotlinx.datetime.LocalDate

/**
 * RF06 + WCAG AA: toda marcação do calendário combina token de cor E ícone.
 * Nenhuma informação depende apenas de cor.
 */
enum class CalendarDayMarker(
    val colorToken: String,
    val iconName: String,
    val accessibilityLabelPtBr: String,
) {
    LOGGED_MENSTRUATION(
        colorToken = "menstrual_crimson",
        iconName = "drop_filled",
        accessibilityLabelPtBr = "Menstruação registrada",
    ),
    PREDICTED_MENSTRUATION(
        colorToken = "menstrual_soft",
        iconName = "drop_outlined",
        accessibilityLabelPtBr = "Menstruação prevista",
    ),
    FERTILE_WINDOW(
        colorToken = "fertile_teal",
        iconName = "leaf_outlined",
        accessibilityLabelPtBr = "Janela fértil estimada",
    ),
    ESTIMATED_OVULATION(
        colorToken = "ovulation_emerald",
        iconName = "sparkle_circle",
        accessibilityLabelPtBr = "Ovulação estimada",
    ),
    PMS_WINDOW(
        colorToken = "pms_amber",
        iconName = "cloud_soft",
        accessibilityLabelPtBr = "Fase pré-menstrual (TPM)",
    ),
    INTIMACY_DISCREET(
        colorToken = "intimacy_rose",
        iconName = "heart_subtle",
        accessibilityLabelPtBr = "Registro íntimo",
    ),
}

data class CalendarDayCell(
    val date: LocalDate,
    val markers: Set<CalendarDayMarker>,
    val hasDailyLog: Boolean,
    val isToday: Boolean,
)

data class MonthlyCalendarGrid(
    val year: Int,
    val monthNumber: Int,
    val days: List<CalendarDayCell>,
    val predictionSummary: CyclePredictionResult,
)

/** RF08.1 + RF22.1: Estado do anel do ciclo na tela Hoje com cartão educativo por fase. */
data class CycleRingUiState(
    val cycleDay: Int,
    val phase: CyclePhase,
    val daysUntilNextMenstruation: Int,
    val phaseEducationalTitle: String,
    val phaseEducationalSummary: String,
    val confidence: PredictionConfidence,
    val isIrregular: Boolean,
    val hasMedicalReviewFlag: Boolean,
)
