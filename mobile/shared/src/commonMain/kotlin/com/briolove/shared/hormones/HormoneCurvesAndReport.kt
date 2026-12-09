package com.briolove.shared.hormones

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

/** Ponto educativo da curva hormonal típica (RF21: valores relativos 0..100, não medidos). */
@Serializable
data class TypicalHormonePoint(
    val cycleDay: Int,
    val estrogen: Int,
    val progesterone: Int,
    val lh: Int,
    val fsh: Int,
    val testosterone: Int = 25,
)

@Serializable
data class HormoneCurveDataset(
    val disclaimerLabel: String,
    val isMeasuredData: Boolean,
    val points: List<TypicalHormonePoint>,
)

/** RF22: Exame laboratorial real digitado pela titular, exibido separado da curva típica. */
@Serializable
data class LabResultRecord(
    val id: String,
    val hormone: String,
    val value: Double,
    val unit: String,
    val labReference: String? = null,
    val date: LocalDate,
)

object HormoneReferenceCurve {
    const val TYPICAL_CURVE_LABEL: String =
        "Curva hormonal típica educativa (não medida em laboratório)"

    fun typical28DayCurve(): HormoneCurveDataset = HormoneCurveDataset(
        disclaimerLabel = TYPICAL_CURVE_LABEL,
        isMeasuredData = false,
        points = listOf(
            TypicalHormonePoint(cycleDay = 1, estrogen = 15, progesterone = 8, lh = 12, fsh = 35, testosterone = 22),
            TypicalHormonePoint(cycleDay = 3, estrogen = 19, progesterone = 8, lh = 13, fsh = 42, testosterone = 24),
            TypicalHormonePoint(cycleDay = 5, estrogen = 26, progesterone = 8, lh = 14, fsh = 46, testosterone = 26),
            TypicalHormonePoint(cycleDay = 8, estrogen = 44, progesterone = 9, lh = 17, fsh = 36, testosterone = 34),
            TypicalHormonePoint(cycleDay = 10, estrogen = 66, progesterone = 10, lh = 22, fsh = 30, testosterone = 44),
            TypicalHormonePoint(cycleDay = 12, estrogen = 88, progesterone = 11, lh = 46, fsh = 38, testosterone = 56),
            TypicalHormonePoint(cycleDay = 13, estrogen = 96, progesterone = 13, lh = 86, fsh = 55, testosterone = 68),
            TypicalHormonePoint(cycleDay = 14, estrogen = 82, progesterone = 18, lh = 100, fsh = 62, testosterone = 74),
            TypicalHormonePoint(cycleDay = 16, estrogen = 48, progesterone = 38, lh = 22, fsh = 26, testosterone = 46),
            TypicalHormonePoint(cycleDay = 18, estrogen = 56, progesterone = 66, lh = 15, fsh = 20, testosterone = 34),
            TypicalHormonePoint(cycleDay = 21, estrogen = 68, progesterone = 95, lh = 12, fsh = 15, testosterone = 30),
            TypicalHormonePoint(cycleDay = 24, estrogen = 52, progesterone = 74, lh = 12, fsh = 17, testosterone = 26),
            TypicalHormonePoint(cycleDay = 26, estrogen = 34, progesterone = 42, lh = 12, fsh = 22, testosterone = 23),
            TypicalHormonePoint(cycleDay = 28, estrogen = 18, progesterone = 14, lh = 12, fsh = 31, testosterone = 21),
        ),
    )

    /** Interpola níveis relativos (0..100) para qualquer dia normalizado ao arco de 28 dias. */
    fun interpolateDay(cycleDay: Int, medianLengthDays: Int = 28): TypicalHormonePoint {
        val pts = typical28DayCurve().points
        val safeLen = medianLengthDays.coerceAtLeast(21)
        val normalized = if (cycleDay <= 1) {
            1f
        } else {
            (1f + ((cycleDay - 1).toFloat() / (safeLen - 1).toFloat()) * 27f).coerceIn(1f, 28f)
        }
        val lower = pts.lastOrNull { it.cycleDay <= normalized } ?: pts.first()
        val upper = pts.firstOrNull { it.cycleDay >= normalized } ?: pts.last()
        if (lower.cycleDay == upper.cycleDay) {
            return lower.copy(cycleDay = cycleDay)
        }
        val t = (normalized - lower.cycleDay) / (upper.cycleDay - lower.cycleDay).toFloat()
        fun lerp(a: Int, b: Int): Int = (a + (b - a) * t).roundToInt().coerceIn(0, 100)
        return TypicalHormonePoint(
            cycleDay = cycleDay,
            estrogen = lerp(lower.estrogen, upper.estrogen),
            progesterone = lerp(lower.progesterone, upper.progesterone),
            lh = lerp(lower.lh, upper.lh),
            fsh = lerp(lower.fsh, upper.fsh),
            testosterone = lerp(lower.testosterone, upper.testosterone),
        )
    }
}
