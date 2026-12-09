package com.briolove.shared.hormones

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

/** Ponto educativo da curva hormonal típica (RF21: valores relativos 0..100, não medidos). */
@Serializable
data class TypicalHormonePoint(
    val cycleDay: Int,
    val estrogen: Int,
    val progesterone: Int,
    val lh: Int,
    val fsh: Int,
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
            TypicalHormonePoint(cycleDay = 1, estrogen = 15, progesterone = 8, lh = 12, fsh = 35),
            TypicalHormonePoint(cycleDay = 5, estrogen = 25, progesterone = 8, lh = 14, fsh = 45),
            TypicalHormonePoint(cycleDay = 10, estrogen = 65, progesterone = 10, lh = 22, fsh = 30),
            TypicalHormonePoint(cycleDay = 13, estrogen = 95, progesterone = 12, lh = 85, fsh = 55),
            TypicalHormonePoint(cycleDay = 14, estrogen = 80, progesterone = 18, lh = 100, fsh = 60),
            TypicalHormonePoint(cycleDay = 18, estrogen = 55, progesterone = 65, lh = 15, fsh = 20),
            TypicalHormonePoint(cycleDay = 21, estrogen = 65, progesterone = 95, lh = 12, fsh = 15),
            TypicalHormonePoint(cycleDay = 25, estrogen = 45, progesterone = 60, lh = 12, fsh = 18),
            TypicalHormonePoint(cycleDay = 28, estrogen = 20, progesterone = 15, lh = 12, fsh = 30),
        ),
    )
}
