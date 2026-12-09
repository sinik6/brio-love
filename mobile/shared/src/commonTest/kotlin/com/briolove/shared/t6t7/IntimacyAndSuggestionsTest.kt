package com.briolove.shared.t6t7

import com.briolove.shared.cycle.DailyLogEntry
import com.briolove.shared.hormones.HormoneReferenceCurve
import com.briolove.shared.intimacy.IntimacyPolicy
import com.briolove.shared.intimacy.TriChoice
import com.briolove.shared.prediction.ContraceptiveRecord
import com.briolove.shared.prediction.CyclePhase
import com.briolove.shared.prediction.CyclePredictor
import com.briolove.shared.prediction.CycleRecord
import com.briolove.shared.suggestions.SuggestionEngine
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IntimacyAndSuggestionsTest {

    private val baseCycles = listOf(
        CycleRecord(startDate = LocalDate(2026, 11, 3)),
        CycleRecord(startDate = LocalDate(2026, 12, 1)),
    )

    @Test
    fun ac06_participantEditStrictlyEnforcesSelfOwnership() {
        assertTrue(IntimacyPolicy.canEditParticipant("user-a", "user-a"))
        assertFalse(IntimacyPolicy.canEditParticipant("user-b", "user-a"))
    }

    @Test
    fun ac08_unprotectedIntercourseInFertileWindowTriggersNeutralAlert() {
        val prediction = CyclePredictor.predict(
            cycles = baseCycles,
            referenceDate = LocalDate(2026, 12, 14),
        )

        val alert = IntimacyPolicy.evaluateFertileUnprotectedAlert(
            eventDate = LocalDate(2026, 12, 14),
            condom = TriChoice.NAO,
            prediction = prediction,
        )
        assertNotNull(alert)
        assertTrue(alert.isNeutralEducational)
        assertTrue(alert.message.contains("contracepção de emergência", ignoreCase = true))

        // Com preservativo -> sem alerta
        assertNull(
            IntimacyPolicy.evaluateFertileUnprotectedAlert(
                eventDate = LocalDate(2026, 12, 14),
                condom = TriChoice.SIM,
                prediction = prediction,
            ),
        )

        // Sob contraceptivo hormonal supressor (CA05) -> sem alerta
        val suppressedPrediction = CyclePredictor.predict(
            cycles = baseCycles,
            referenceDate = LocalDate(2026, 12, 14),
            contraceptives = listOf(
                ContraceptiveRecord(
                    type = "Pilula combinada",
                    suppressesOvulation = true,
                    startDate = LocalDate(2026, 1, 1),
                ),
            ),
        )
        assertNull(
            IntimacyPolicy.evaluateFertileUnprotectedAlert(
                eventDate = LocalDate(2026, 12, 14),
                condom = TriChoice.NAO,
                prediction = suppressedPrediction,
            ),
        )
    }

    @Test
    fun ac07_dailyWishAndPainOverrideOvulatoryPhaseAndRespectFeedbackAndNoMedication() {
        val todayLog = DailyLogEntry(
            id = "log-1",
            date = LocalDate(2026, 12, 14),
            pains = mapOf("cabeca" to 7),
            wishes = listOf("espaco"),
        )

        val suggestions = SuggestionEngine.evaluate(
            phase = CyclePhase.OVULATORY,
            dailyLog = todayLog,
            recurrentSeverePainDays = 3,
        )

        // CA07: P1 (espaço) e P2 (dor forte) vêm antes da P4 (fase ovulatória)
        assertEquals("wish_space", suggestions[0].ruleId)
        assertEquals(1, suggestions[0].priority)
        assertEquals("pain_high", suggestions[1].ruleId)
        assertEquals(2, suggestions[1].priority)
        assertTrue(suggestions[1].requiresMedicalAdvice)
        assertEquals("phase_ovulatory", suggestions.last().ruleId)

        // RF28: nenhuma sugestão recomenda medicamentos ou doses
        val forbiddenDrugTerms = listOf("ibuprofeno", "dipirona", "paracetamol", "mg", "comprimido")
        suggestions.forEach { item ->
            val combined = "${item.titularText} ${item.partnerText}".lowercase()
            forbiddenDrugTerms.forEach { drug ->
                assertFalse(combined.contains(drug), "Sugestão não deve citar medicamento: $drug")
            }
        }

        // RF27: feedback positivo promove desempate dentro da mesma prioridade
        val tieLog = DailyLogEntry(
            id = "log-2",
            date = LocalDate(2026, 12, 14),
            wishes = listOf("espaco", "carinho"),
        )
        val reranked = SuggestionEngine.evaluate(
            phase = CyclePhase.FOLLICULAR,
            dailyLog = tieLog,
            feedbackScores = mapOf("wish_affection" to 5, "wish_space" to -1),
        )
        assertEquals("wish_affection", reranked[0].ruleId)
    }

    @Test
    fun rf21_typicalHormoneCurveExplicitlyLabeledAsNonMeasured() {
        val curve = HormoneReferenceCurve.typical28DayCurve()
        assertFalse(curve.isMeasuredData)
        assertTrue(curve.disclaimerLabel.contains("não medida", ignoreCase = true))
        assertTrue(curve.points.size >= 8)
    }
}
