package com.briolove.shared.t6t7

import com.briolove.shared.cycle.ClinicalCycleTaxonomy
import com.briolove.shared.cycle.DailyLogEntry
import com.briolove.shared.cycle.DesireLevel
import com.briolove.shared.hormones.HormoneReferenceCurve
import com.briolove.shared.prediction.CyclePhase
import com.briolove.shared.suggestions.SuggestionEngine
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ClinicalTaxonomyAndHormonesTest {

    @Test
    fun taxonomyCoversAllFourPhasesAndExpandedCatalog() {
        CyclePhase.entries.forEach { phase ->
            val profile = ClinicalCycleTaxonomy.profileFor(phase)
            assertTrue(profile.hormoneHeadlinePtBr.isNotBlank())
            assertTrue(profile.neuroAndMoodPtBr.isNotBlank())
            assertTrue(profile.libidoDynamicsPtBr.isNotBlank())
            assertTrue(profile.referenceVisualUrl.startsWith("https://"))
        }
        assertTrue(ClinicalCycleTaxonomy.moodOptions.size >= 20)
        assertTrue(ClinicalCycleTaxonomy.symptomOptions.size >= 20)
        assertTrue(ClinicalCycleTaxonomy.wishOptions.size >= 20)
        assertEquals(4, ClinicalCycleTaxonomy.painScales.size)
    }

    @Test
    fun hormoneInterpolationReflectsOvulatoryLhTestosteroneAndLutealProgesteronePeaks() {
        val menstrual = HormoneReferenceCurve.interpolateDay(cycleDay = 2)
        val ovulatory = HormoneReferenceCurve.interpolateDay(cycleDay = 14)
        val midLuteal = HormoneReferenceCurve.interpolateDay(cycleDay = 21)

        assertTrue(ovulatory.lh > menstrual.lh)
        assertTrue(ovulatory.testosterone > menstrual.testosterone)
        assertTrue(midLuteal.progesterone > ovulatory.progesterone)
    }

    @Test
    fun suggestionEngineHandlesResponsiveLibidoPracticalCareAndNoSexAffection() {
        val log = DailyLogEntry(
            id = "log-tax-1",
            date = LocalDate(2026, 12, 20),
            moods = listOf("vulneravel", "impaciente"),
            sensations = listOf("nevoa_mental", "apetite_elevado"),
            desire = DesireLevel.BAIXO,
            wishes = listOf("afeto_sem_sexo", "dividir_tarefas", "doce"),
        )
        val items = SuggestionEngine.evaluate(
            phase = CyclePhase.LUTEAL,
            dailyLog = log,
        )
        val ids = items.map { it.ruleId }
        assertTrue("wish_affection" in ids)
        assertTrue("wish_practical_care" in ids)
        assertTrue("desire_responsive" in ids)
        assertTrue("craving_metabolic" in ids)
        assertEquals(1, items.first().priority)
    }
}
