package com.briolove.shared.cycle

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
enum class FlowLevel(
    val dbValue: String,
    val labelPtBr: String,
    val glyph: BrioGlyphKey,
) {
    ESCAPE("escape", "Escape / Spotting", BrioGlyphKey.FEATHER),
    LEVE("leve", "Fluxo leve", BrioGlyphKey.DROPLET),
    MEDIO("medio", "Fluxo moderado", BrioGlyphKey.DROPLET),
    INTENSO("intenso", "Fluxo intenso", BrioGlyphKey.WAVE),
}

@Serializable
enum class DesireLevel(
    val dbValue: String,
    val labelPtBr: String,
    val subtitlePtBr: String,
    val glyph: BrioGlyphKey,
) {
    SEM_DESEJO("sem_desejo", "Sem desejo hoje", "Foco em descanso e autocuidado", BrioGlyphKey.MOON),
    BAIXO("baixo", "Baixa / Receptiva", "Desperta com calma, segurança e carinho", BrioGlyphKey.FEATHER),
    MEDIO("medio", "Moderada", "Aberta a conexão no próprio ritmo", BrioGlyphKey.HEART_PULSE),
    ALTO("alto", "Alta / Espontânea", "Desejo físico e sensorial em destaque", BrioGlyphKey.FLAME),
    NAO_INFORMAR("nao_informar", "Prefiro não informar", "Mantido privado", BrioGlyphKey.SHIELD_SPACE);

    companion object {
        fun fromDb(value: String?): DesireLevel? =
            entries.firstOrNull { it.dbValue == value }
    }
}

@Serializable
enum class LhTestResult(val dbValue: String) {
    POSITIVO("positivo"),
    NEGATIVO("negativo"),
    INDETERMINADO("indeterminado");

    companion object {
        fun fromDb(value: String?): LhTestResult? =
            entries.firstOrNull { it.dbValue == value }
    }
}

@Serializable
data class DailyLogEntry(
    val id: String,
    val date: LocalDate,
    val moods: List<String> = emptyList(),
    val moodIntensity: Int? = null,
    val pains: Map<String, Int> = emptyMap(),
    val sensations: List<String> = emptyList(),
    val desire: DesireLevel? = null,
    val wishes: List<String> = emptyList(),
    val basalTempCelsius: Double? = null,
    val lhTest: LhTestResult? = null,
    val weightKg: Double? = null,
    val medications: List<String> = emptyList(),
) {
    fun validate() {
        if (moodIntensity != null && moodIntensity !in 1..5) {
            throw IllegalArgumentException(
                "Intensidade do humor deve estar entre 1 e 5 (RF09).",
            )
        }
        pains.forEach { (painKey, intensity) ->
            if (intensity !in 0..10) {
                throw IllegalArgumentException(
                    "Intensidade de dor para '$painKey' deve estar entre 0 e 10 (RF10).",
                )
            }
        }
    }
}

@Serializable
data class PrivateNoteEntry(
    val id: String,
    val date: LocalDate,
    val text: String,
    val shared: Boolean = false,
)
