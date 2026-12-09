package com.briolove.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.briolove.app.theme.LocalBrioColors
import com.briolove.shared.cycle.CalendarDayMarker
import com.briolove.shared.hormones.TypicalHormonePoint
import com.briolove.shared.prediction.CyclePhase

enum class BrioNavIcon {
    TODAY_RING,
    CALENDAR_GRID,
    DIARY_BOOK,
    COUPLE_LINK,
    MORE_SECTIONS,
}

/**
 * Ícones de navegação 100% vetoriais desenhados em Canvas (zero emojis como ícone).
 */
@Composable
fun BrioNavGlyph(
    icon: BrioNavIcon,
    tint: Color,
    contentDesc: String,
    size: Dp = 22.dp,
) {
    Canvas(
        modifier = Modifier
            .size(size)
            .semantics { contentDescription = contentDesc },
    ) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        val w = this.size.width
        val h = this.size.height

        when (icon) {
            BrioNavIcon.TODAY_RING -> {
                drawCircle(color = tint.copy(alpha = 0.28f), radius = w * 0.40f, style = stroke)
                drawArc(
                    color = tint,
                    startAngle = -90f,
                    sweepAngle = 235f,
                    useCenter = false,
                    topLeft = Offset(w * 0.10f, h * 0.10f),
                    size = Size(w * 0.80f, h * 0.80f),
                    style = stroke,
                )
            }
            BrioNavIcon.CALENDAR_GRID -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.12f, h * 0.18f),
                    size = Size(w * 0.76f, h * 0.70f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.12f, h * 0.38f), Offset(w * 0.88f, h * 0.38f), stroke.width)
                drawCircle(tint, radius = 1.8.dp.toPx(), center = Offset(w * 0.36f, h * 0.58f))
                drawCircle(tint, radius = 1.8.dp.toPx(), center = Offset(w * 0.64f, h * 0.58f))
            }
            BrioNavIcon.DIARY_BOOK -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.18f, h * 0.12f),
                    size = Size(w * 0.64f, h * 0.76f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.32f, h * 0.36f), Offset(w * 0.68f, h * 0.36f), stroke.width)
                drawLine(tint, Offset(w * 0.32f, h * 0.54f), Offset(w * 0.68f, h * 0.54f), stroke.width)
            }
            BrioNavIcon.COUPLE_LINK -> {
                drawCircle(color = tint, radius = w * 0.25f, center = Offset(w * 0.38f, h * 0.50f), style = stroke)
                drawCircle(color = tint, radius = w * 0.25f, center = Offset(w * 0.62f, h * 0.50f), style = stroke)
            }
            BrioNavIcon.MORE_SECTIONS -> {
                drawLine(tint, Offset(w * 0.18f, h * 0.28f), Offset(w * 0.82f, h * 0.28f), stroke.width)
                drawLine(tint, Offset(w * 0.18f, h * 0.50f), Offset(w * 0.82f, h * 0.50f), stroke.width)
                drawLine(tint, Offset(w * 0.18f, h * 0.72f), Offset(w * 0.82f, h * 0.72f), stroke.width)
            }
        }
    }
}

/**
 * RF06 / WCAG 2.2 AA: glifos geométricos distintos para cada marcador do calendário.
 * Combina forma + cor + contentDescription para nunca depender só de cor.
 */
@Composable
fun CalendarMarkerGlyph(
    marker: CalendarDayMarker,
    size: Dp = 10.dp,
) {
    val colors = LocalBrioColors.current
    val tint = when (marker) {
        CalendarDayMarker.LOGGED_MENSTRUATION,
        CalendarDayMarker.PREDICTED_MENSTRUATION,
        -> colors.menstrualAccent
        CalendarDayMarker.FERTILE_WINDOW -> colors.fertileAccent
        CalendarDayMarker.ESTIMATED_OVULATION -> colors.ovulationAccent
        CalendarDayMarker.PMS_WINDOW -> colors.pmsAccent
        CalendarDayMarker.INTIMACY_DISCREET -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Canvas(
        modifier = Modifier
            .size(size)
            .semantics { contentDescription = marker.accessibilityLabelPtBr },
    ) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)

        when (marker) {
            CalendarDayMarker.LOGGED_MENSTRUATION -> {
                drawCircle(color = tint, radius = w * 0.42f)
            }
            CalendarDayMarker.PREDICTED_MENSTRUATION -> {
                drawCircle(color = tint, radius = w * 0.40f, style = stroke)
            }
            CalendarDayMarker.FERTILE_WINDOW -> {
                val diamond = Path().apply {
                    moveTo(w * 0.5f, 0f)
                    lineTo(w, h * 0.5f)
                    lineTo(w * 0.5f, h)
                    lineTo(0f, h * 0.5f)
                    close()
                }
                drawPath(diamond, color = tint)
            }
            CalendarDayMarker.ESTIMATED_OVULATION -> {
                drawCircle(color = tint, radius = w * 0.44f, style = stroke)
                drawCircle(color = tint, radius = w * 0.20f)
            }
            CalendarDayMarker.PMS_WINDOW -> {
                val triangle = Path().apply {
                    moveTo(w * 0.5f, h * 0.1f)
                    lineTo(w * 0.9f, h * 0.9f)
                    lineTo(w * 0.1f, h * 0.9f)
                    close()
                }
                drawPath(triangle, color = tint)
            }
            CalendarDayMarker.INTIMACY_DISCREET -> {
                drawLine(tint, Offset(w * 0.5f, h * 0.15f), Offset(w * 0.5f, h * 0.85f), stroke.width)
                drawLine(tint, Offset(w * 0.15f, h * 0.5f), Offset(w * 0.85f, h * 0.5f), stroke.width)
            }
        }
    }
}

/**
 * RF08.1: Anel vetorial do ciclo na tela Hoje.
 */
@Composable
fun CycleRingCanvas(
    cycleDay: Int,
    medianLength: Int,
    phase: CyclePhase,
    phaseLabel: String,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalBrioColors.current
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val activeColor = when (phase) {
        CyclePhase.MENSTRUAL -> semantic.menstrualAccent
        CyclePhase.FOLLICULAR -> semantic.fertileAccent
        CyclePhase.OVULATORY -> semantic.ovulationAccent
        CyclePhase.LUTEAL -> semantic.pmsAccent
    }
    val progress = (cycleDay.toFloat() / medianLength.coerceAtLeast(1).toFloat()).coerceIn(0.04f, 1f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(210.dp)
            .semantics {
                contentDescription = "Anel do ciclo: dia $cycleDay de $medianLength, $phaseLabel"
            },
    ) {
        Canvas(modifier = Modifier.size(200.dp)) {
            val strokeWidth = 15.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth),
            )
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Dia do ciclo",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Dia $cycleDay",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = phaseLabel,
                style = MaterialTheme.typography.titleSmall,
                color = activeColor,
            )
        }
    }
}

/**
 * RF21: Gráfico vetorial da curva hormonal típica educativa (usa cor + tracejado distinto por hormônio).
 */
@Composable
fun HormoneCurveCanvas(
    points: List<TypicalHormonePoint>,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalBrioColors.current
    val gridColor = semantic.subtleBorder

    Canvas(
        modifier = modifier.semantics {
            contentDescription =
                "Gráfico educativo de curvas típicas não medidas de estrogênio, progesterona, LH e FSH ao longo de 28 dias."
        },
    ) {
        if (points.size < 2) return@Canvas
        val w = size.width
        val h = size.height
        val pad = 12.dp.toPx()

        for (step in 1..3) {
            val y = pad + ((h - 2 * pad) * step / 4f)
            drawLine(gridColor, Offset(pad, y), Offset(w - pad, y), 1.dp.toPx())
        }

        fun drawSeries(
            selector: (TypicalHormonePoint) -> Int,
            color: Color,
            dashed: Boolean,
        ) {
            val path = Path()
            points.forEachIndexed { index, pt ->
                val x = pad + ((pt.cycleDay - 1) / 27f) * (w - 2 * pad)
                val y = (h - pad) - (selector(pt).coerceIn(0, 100) / 100f) * (h - 2 * pad)
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(
                    width = 2.4.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f) else null,
                ),
            )
        }

        drawSeries({ it.estrogen }, semantic.menstrualAccent, dashed = false)
        drawSeries({ it.progesterone }, semantic.pmsAccent, dashed = true)
        drawSeries({ it.lh }, semantic.ovulationAccent, dashed = false)
        drawSeries({ it.fsh }, semantic.fertileAccent, dashed = true)
    }
}
