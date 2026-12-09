package com.briolove.shared.cycle

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
enum class FlowLevel(val dbValue: String) {
    ESCAPE("escape"),
    LEVE("leve"),
    MEDIO("medio"),
    INTENSO("intenso"),
}

@Serializable
enum class DesireLevel(val dbValue: String) {
    SEM_DESEJO("sem_desejo"),
    BAIXO("baixo"),
    MEDIO("medio"),
    ALTO("alto"),
    NAO_INFORMAR("nao_informar");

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
