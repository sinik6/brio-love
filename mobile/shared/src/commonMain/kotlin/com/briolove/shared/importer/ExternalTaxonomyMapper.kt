package com.briolove.shared.importer

import com.briolove.shared.cycle.DesireLevel
import com.briolove.shared.cycle.FlowLevel

/**
 * Mapeamento determinístico de taxonomia externa (Flo JSON / CSV) para as chaves
 * internas do `ClinicalCycleTaxonomy`.
 */
object ExternalTaxonomyMapper {

    private val moodMap: Map<String, String> = mapOf(
        "calm" to "calma",
        "calma" to "calma",
        "happy" to "feliz",
        "feliz" to "feliz",
        "energetic" to "energizada",
        "energizada" to "energizada",
        "sensitive" to "sensivel",
        "sensivel" to "sensivel",
        "sensível" to "sensivel",
        "anxious" to "ansiosa",
        "ansiosa" to "ansiosa",
        "sad" to "triste",
        "triste" to "triste",
        "irritated" to "irritada",
        "irritada" to "irritada",
        "tired" to "cansada",
        "fatigue" to "cansada",
        "cansada" to "cansada",
        "horny" to "safada",
        "frisky" to "safada",
        "high_sex_drive" to "safada",
        "safada" to "safada",
    )

    private val symptomMap: Map<String, String> = mapOf(
        "cramps" to "colica",
        "cramp" to "colica",
        "abdominal_cramps" to "colica",
        "colica" to "colica",
        "cólica" to "colica",
        "bloating" to "inchaco",
        "bloated" to "inchaco",
        "inchaco" to "inchaco",
        "inchaço" to "inchaco",
        "headache" to "dor_cabeca",
        "migraine" to "dor_cabeca",
        "dor_cabeca" to "dor_cabeca",
        "fatigue" to "cansaco",
        "tired" to "cansaco",
        "cansaco" to "cansaco",
        "cansaço" to "cansaco",
        "tender_breasts" to "terna",
        "breast_tenderness" to "terna",
        "terna" to "terna",
        "horny" to "safada",
        "high_libido" to "safada",
        "high_sex_drive" to "safada",
        "safada" to "safada",
    )

    fun mapMood(raw: String): String? = moodMap[normalize(raw)]

    fun mapSymptom(raw: String): String? = symptomMap[normalize(raw)]

    fun mapFlow(raw: String?): FlowLevel? = when (normalize(raw.orEmpty()).removePrefix("hkcategoryvaluemenstrualflow")) {
        "light", "spotting", "leve" -> FlowLevel.LEVE
        "medium", "moderate", "medio", "médio" -> FlowLevel.MEDIO
        "heavy", "intense", "intenso", "forte" -> FlowLevel.INTENSO
        else -> null
    }

    fun mapDesire(raw: String?): DesireLevel? = when (normalize(raw.orEmpty())) {
        "low", "baixa", "baixo" -> DesireLevel.BAIXO
        "medium", "moderate", "media", "média", "medio", "médio" -> DesireLevel.MEDIO
        "high", "alta", "alto", "horny", "safada", "high_sex_drive" -> DesireLevel.ALTO
        else -> null
    }

    private fun normalize(value: String): String =
        value.trim().lowercase().replace(' ', '_').replace('-', '_')
}
