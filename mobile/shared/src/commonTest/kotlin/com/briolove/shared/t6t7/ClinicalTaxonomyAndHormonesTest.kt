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

    @Test
    fun dualLabelTaxonomyPreservesCuteCoupleNamesAndFixesConfusingOnesWithClinicalFallback() {
        // Patrimônio afetivo preservado (INV-08.A)
        assertEquals("Chamego sem expectativa sexual", ClinicalCycleTaxonomy.wishLabel("afeto_sem_sexo"))
        assertEquals("Carinho sem pressa", ClinicalCycleTaxonomy.wishLabel("carinho"))
        assertEquals("Abraço longo e seguro", ClinicalCycleTaxonomy.wishLabel("abraco_longo"))
        assertEquals("Chocolatinho", ClinicalCycleTaxonomy.wishLabel("doce"))
        assertEquals("Salgadinho crocante", ClinicalCycleTaxonomy.wishLabel("salgado"))
        assertEquals("Carente de afeto", ClinicalCycleTaxonomy.moodLabel("carente"))
        assertEquals("Sono gostoso", ClinicalCycleTaxonomy.symptomLabel("sono_reparador"))
        assertEquals("Pele viçosa (glow)", ClinicalCycleTaxonomy.symptomLabel("pele_radiante"))
        assertEquals("Fisgada ovulatória", ClinicalCycleTaxonomy.symptomLabel("dor_ovulatoria"))

        // Nomes fofos lapidados com clareza + termo clínico para PDF médico (INV-08.B)
        assertEquals("Corpo inchadinho", ClinicalCycleTaxonomy.symptomLabel("inchaco"))
        assertEquals("Inchaço / Retenção hídrica", ClinicalCycleTaxonomy.clinicalSymptomLabel("inchaco"))

        assertEquals("Pele sensível (acne)", ClinicalCycleTaxonomy.symptomLabel("acne"))
        assertEquals("Acne / Oleosidade", ClinicalCycleTaxonomy.clinicalSymptomLabel("acne"))

        assertEquals("Preguicinha e cansaço", ClinicalCycleTaxonomy.symptomLabel("cansaco"))
        assertEquals("Fadiga / Cansaço", ClinicalCycleTaxonomy.clinicalSymptomLabel("cansaco"))

        assertEquals("Intestino preguiçoso", ClinicalCycleTaxonomy.symptomLabel("constipacao"))
        assertEquals("Constipação intestinal", ClinicalCycleTaxonomy.clinicalSymptomLabel("constipacao"))

        assertEquals("Barriga sensível (solta)", ClinicalCycleTaxonomy.symptomLabel("intestino_solto"))
        assertEquals("Trânsito intestinal acelerado", ClinicalCycleTaxonomy.clinicalSymptomLabel("intestino_solto"))

        assertEquals("Fominha a mais", ClinicalCycleTaxonomy.symptomLabel("apetite_elevado"))
        assertEquals("Apetite aumentado", ClinicalCycleTaxonomy.clinicalSymptomLabel("apetite_elevado"))

        assertEquals("Enjoadinha / Estômago sensível", ClinicalCycleTaxonomy.symptomLabel("nausea"))
        assertEquals("Náusea / Enjoo", ClinicalCycleTaxonomy.clinicalSymptomLabel("nausea"))

        assertEquals("Sono picado ou leve", ClinicalCycleTaxonomy.symptomLabel("insonia"))
        assertEquals("Insônia / Sono fragmentado", ClinicalCycleTaxonomy.clinicalSymptomLabel("insonia"))

        assertEquals("Filminho e ninho em casa", ClinicalCycleTaxonomy.wishLabel("filme_ninho"))

        val safadaSpec = ClinicalCycleTaxonomy.symptomOptions.first { it.key == "safada" }
        assertEquals("Fogosinha / No clima", safadaSpec.labelPtBr)
        assertEquals("Libido elevada", ClinicalCycleTaxonomy.clinicalSymptomLabel("safada"))
        assertTrue(safadaSpec.group != com.briolove.shared.cycle.SymptomGroup.CORPO_ENERGIA)
    }
}
