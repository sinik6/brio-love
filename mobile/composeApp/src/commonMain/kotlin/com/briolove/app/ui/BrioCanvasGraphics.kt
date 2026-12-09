package com.briolove.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioColors
import com.briolove.shared.cycle.BrioGlyphKey
import com.briolove.shared.cycle.CalendarDayCell
import com.briolove.shared.cycle.CalendarDayMarker
import com.briolove.shared.cycle.ClinicalCycleTaxonomy
import com.briolove.shared.hormones.TypicalHormonePoint
import com.briolove.shared.prediction.CyclePhase
import kotlin.math.PI
import kotlin.math.sin

enum class BrioNavIcon {
    TODAY_RING,
    CALENDAR_GRID,
    DIARY_BOOK,
    COUPLE_LINK,
    MORE_SECTIONS,
}

enum class HormoneSeriesFilter(val labelPtBr: String) {
    ALL("Todos"),
    ESTROGEN("Estrogênio"),
    PROGESTERONE("Progesterona"),
    TESTOSTERONE("Testosterona"),
    LH("LH"),
    FSH("FSH"),
}

/**
 * Feedback tátil estilo iOS usando `graphicsLayer` (nunca altera layout nem causa CLS).
 */
fun Modifier.iosSpringPress(
    interactionSource: MutableInteractionSource? = null,
    pressedScale: Float = 0.96f,
): Modifier = composed {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val isPressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "iosPressScale",
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Pill selecionável estilo iOS / Aura × Flo com ícone vetorial autêntico e transição spring.
 */
@Composable
fun BrioSelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    glyph: BrioGlyphKey? = null,
    selectedAccent: Color = BrioPalette.AccentAmberInk,
    selectedContainer: Color = BrioPalette.BgApricot,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (selected) selectedContainer else MaterialTheme.colorScheme.surface,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pillBg",
    )
    val border by animateColorAsState(
        targetValue = if (selected) selectedAccent else MaterialTheme.colorScheme.outline,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pillBorder",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) selectedAccent else MaterialTheme.colorScheme.onSurface,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pillFg",
    )

    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, border),
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .iosSpringPress(interactionSource)
            .clip(RoundedCornerShape(999.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Checkbox,
                onClick = onClick,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
        ) {
            if (glyph != null) {
                BrioVectorGlyph(
                    key = glyph,
                    tint = fg,
                    size = 16.dp,
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = fg,
            )
        }
    }
}

/**
 * Biblioteca de 18 ícones vetoriais botânicos e clínicos de traço fino (1.5dp, zero emojis — INV-UI-02).
 */
@Composable
fun BrioVectorGlyph(
    key: BrioGlyphKey,
    tint: Color,
    size: Dp = 18.dp,
    contentDesc: String? = null,
    modifier: Modifier = Modifier,
) {
    val semanticsMod = if (contentDesc != null) {
        Modifier.semantics { contentDescription = contentDesc }
    } else {
        Modifier
    }
    Canvas(
        modifier = modifier
            .size(size)
            .then(semanticsMod),
    ) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(
            width = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        when (key) {
            BrioGlyphKey.DROPLET -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f)
                    cubicTo(w * 0.80f, h * 0.45f, w * 0.82f, h * 0.78f, w * 0.50f, h * 0.88f)
                    cubicTo(w * 0.18f, h * 0.78f, w * 0.20f, h * 0.45f, w * 0.50f, h * 0.12f)
                    close()
                }
                drawPath(p, tint, style = stroke)
            }
            BrioGlyphKey.SPARKLE -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.10f)
                    quadraticTo(w * 0.53f, h * 0.47f, w * 0.90f, h * 0.50f)
                    quadraticTo(w * 0.53f, h * 0.53f, w * 0.50f, h * 0.90f)
                    quadraticTo(w * 0.47f, h * 0.53f, w * 0.10f, h * 0.50f)
                    quadraticTo(w * 0.47f, h * 0.47f, w * 0.50f, h * 0.10f)
                    close()
                }
                drawPath(p, tint, style = stroke)
            }
            BrioGlyphKey.LOTUS -> {
                val centerPetal = Path().apply {
                    moveTo(w * 0.50f, h * 0.18f)
                    cubicTo(w * 0.68f, h * 0.40f, w * 0.66f, h * 0.70f, w * 0.50f, h * 0.82f)
                    cubicTo(w * 0.34f, h * 0.70f, w * 0.32f, h * 0.40f, w * 0.50f, h * 0.18f)
                }
                val sidePetals = Path().apply {
                    moveTo(w * 0.50f, h * 0.82f)
                    cubicTo(w * 0.22f, h * 0.78f, w * 0.12f, h * 0.52f, w * 0.20f, h * 0.36f)
                    cubicTo(w * 0.32f, h * 0.42f, w * 0.42f, h * 0.60f, w * 0.50f, h * 0.82f)
                    moveTo(w * 0.50f, h * 0.82f)
                    cubicTo(w * 0.78f, h * 0.78f, w * 0.88f, h * 0.52f, w * 0.80f, h * 0.36f)
                    cubicTo(w * 0.68f, h * 0.42f, w * 0.58f, h * 0.60f, w * 0.50f, h * 0.82f)
                }
                drawPath(centerPetal, tint, style = stroke)
                drawPath(sidePetals, tint, style = stroke)
            }
            BrioGlyphKey.SUN -> {
                drawCircle(tint, radius = w * 0.22f, style = stroke)
                val rays = listOf(
                    Offset(0.50f, 0.10f) to Offset(0.50f, 0.20f),
                    Offset(0.50f, 0.80f) to Offset(0.50f, 0.90f),
                    Offset(0.10f, 0.50f) to Offset(0.20f, 0.50f),
                    Offset(0.80f, 0.50f) to Offset(0.90f, 0.50f),
                    Offset(0.22f, 0.22f) to Offset(0.29f, 0.29f),
                    Offset(0.71f, 0.71f) to Offset(0.78f, 0.78f),
                    Offset(0.78f, 0.22f) to Offset(0.71f, 0.29f),
                    Offset(0.29f, 0.71f) to Offset(0.22f, 0.78f),
                )
                rays.forEach { (a, b) ->
                    drawLine(tint, Offset(w * a.x, h * a.y), Offset(w * b.x, h * b.y), stroke.width, StrokeCap.Round)
                }
            }
            BrioGlyphKey.FEATHER -> {
                val p = Path().apply {
                    moveTo(w * 0.20f, h * 0.82f)
                    lineTo(w * 0.78f, h * 0.22f)
                    moveTo(w * 0.32f, h * 0.70f)
                    cubicTo(w * 0.26f, h * 0.42f, w * 0.52f, h * 0.16f, w * 0.82f, h * 0.18f)
                    cubicTo(w * 0.84f, h * 0.48f, w * 0.58f, h * 0.74f, w * 0.32f, h * 0.70f)
                }
                drawPath(p, tint, style = stroke)
            }
            BrioGlyphKey.MOON -> {
                val p = Path().apply {
                    moveTo(w * 0.68f, h * 0.18f)
                    cubicTo(w * 0.36f, h * 0.20f, w * 0.18f, h * 0.52f, w * 0.36f, h * 0.76f)
                    cubicTo(w * 0.52f, h * 0.92f, w * 0.78f, h * 0.84f, w * 0.84f, h * 0.66f)
                    cubicTo(w * 0.62f, h * 0.70f, w * 0.46f, h * 0.52f, w * 0.52f, h * 0.32f)
                    cubicTo(w * 0.55f, h * 0.24f, w * 0.61f, h * 0.20f, w * 0.68f, h * 0.18f)
                }
                drawPath(p, tint, style = stroke)
            }
            BrioGlyphKey.WAVE -> {
                val p = Path().apply {
                    moveTo(w * 0.12f, h * 0.40f)
                    cubicTo(w * 0.30f, h * 0.20f, w * 0.45f, h * 0.60f, w * 0.62f, h * 0.40f)
                    cubicTo(w * 0.74f, h * 0.26f, w * 0.82f, h * 0.44f, w * 0.88f, h * 0.38f)
                    moveTo(w * 0.12f, h * 0.66f)
                    cubicTo(w * 0.30f, h * 0.46f, w * 0.45f, h * 0.86f, w * 0.62f, h * 0.66f)
                    cubicTo(w * 0.74f, h * 0.52f, w * 0.82f, h * 0.70f, w * 0.88f, h * 0.64f)
                }
                drawPath(p, tint, style = stroke)
            }
            BrioGlyphKey.BOLT -> {
                val p = Path().apply {
                    moveTo(w * 0.56f, h * 0.12f)
                    lineTo(w * 0.26f, h * 0.52f)
                    lineTo(w * 0.50f, h * 0.52f)
                    lineTo(w * 0.42f, h * 0.88f)
                    lineTo(w * 0.74f, h * 0.46f)
                    lineTo(w * 0.50f, h * 0.46f)
                    close()
                }
                drawPath(p, tint, style = stroke)
            }
            BrioGlyphKey.CLOUD -> {
                val p = Path().apply {
                    moveTo(w * 0.28f, h * 0.74f)
                    lineTo(w * 0.74f, h * 0.74f)
                    cubicTo(w * 0.88f, h * 0.74f, w * 0.90f, h * 0.52f, w * 0.76f, h * 0.48f)
                    cubicTo(w * 0.74f, h * 0.26f, w * 0.44f, h * 0.22f, w * 0.36f, h * 0.42f)
                    cubicTo(w * 0.16f, h * 0.42f, w * 0.12f, h * 0.74f, w * 0.28f, h * 0.74f)
                }
                drawPath(p, tint, style = stroke)
            }
            BrioGlyphKey.HEART_PULSE -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.84f)
                    cubicTo(w * 0.16f, h * 0.60f, w * 0.12f, h * 0.30f, w * 0.32f, h * 0.22f)
                    cubicTo(w * 0.42f, h * 0.18f, w * 0.50f, h * 0.28f, w * 0.50f, h * 0.34f)
                    cubicTo(w * 0.50f, h * 0.28f, w * 0.58f, h * 0.18f, w * 0.68f, h * 0.22f)
                    cubicTo(w * 0.88f, h * 0.30f, w * 0.84f, h * 0.60f, w * 0.50f, h * 0.84f)
                }
                drawPath(p, tint, style = stroke)
            }
            BrioGlyphKey.FLAME -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f)
                    cubicTo(w * 0.76f, h * 0.36f, w * 0.82f, h * 0.66f, w * 0.64f, h * 0.84f)
                    cubicTo(w * 0.54f, h * 0.90f, w * 0.38f, h * 0.88f, w * 0.30f, h * 0.78f)
                    cubicTo(w * 0.18f, h * 0.62f, w * 0.28f, h * 0.40f, w * 0.50f, h * 0.12f)
                }
                drawPath(p, tint, style = stroke)
            }
            BrioGlyphKey.SHIELD_SPACE -> {
                drawCircle(
                    color = tint,
                    radius = w * 0.36f,
                    style = Stroke(
                        width = stroke.width,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                    ),
                )
                drawCircle(color = tint, radius = w * 0.12f, style = stroke)
            }
            BrioGlyphKey.TEACUP -> {
                val cup = Path().apply {
                    moveTo(w * 0.20f, h * 0.44f)
                    lineTo(w * 0.70f, h * 0.44f)
                    cubicTo(w * 0.70f, h * 0.74f, w * 0.58f, h * 0.82f, w * 0.45f, h * 0.82f)
                    cubicTo(w * 0.32f, h * 0.82f, w * 0.20f, h * 0.74f, w * 0.20f, h * 0.44f)
                    moveTo(w * 0.70f, h * 0.50f)
                    cubicTo(w * 0.86f, h * 0.50f, w * 0.86f, h * 0.70f, w * 0.68f, h * 0.70f)
                }
                drawPath(cup, tint, style = stroke)
                drawLine(tint, Offset(w * 0.36f, h * 0.20f), Offset(w * 0.36f, h * 0.32f), stroke.width, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.54f, h * 0.18f), Offset(w * 0.54f, h * 0.32f), stroke.width, StrokeCap.Round)
            }
            BrioGlyphKey.COCOA -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.20f, h * 0.16f),
                    size = Size(w * 0.60f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.50f, h * 0.18f), Offset(w * 0.50f, h * 0.82f), stroke.width)
                drawLine(tint, Offset(w * 0.22f, h * 0.50f), Offset(w * 0.78f, h * 0.50f), stroke.width)
            }
            BrioGlyphKey.LEAF -> {
                val p = Path().apply {
                    moveTo(w * 0.20f, h * 0.80f)
                    cubicTo(w * 0.20f, h * 0.36f, w * 0.50f, h * 0.18f, w * 0.82f, h * 0.18f)
                    cubicTo(w * 0.82f, h * 0.54f, w * 0.60f, h * 0.80f, w * 0.20f, h * 0.80f)
                    moveTo(w * 0.20f, h * 0.80f)
                    lineTo(w * 0.62f, h * 0.38f)
                }
                drawPath(p, tint, style = stroke)
            }
            BrioGlyphKey.THERMO -> {
                drawLine(tint, Offset(w * 0.50f, h * 0.16f), Offset(w * 0.50f, h * 0.62f), stroke.width * 1.4f, StrokeCap.Round)
                drawCircle(tint, radius = w * 0.17f, center = Offset(w * 0.50f, h * 0.74f), style = stroke)
            }
            BrioGlyphKey.CHAT_HEART -> {
                val bubble = Path().apply {
                    moveTo(w * 0.22f, h * 0.22f)
                    lineTo(w * 0.78f, h * 0.22f)
                    cubicTo(w * 0.86f, h * 0.22f, w * 0.88f, h * 0.30f, w * 0.88f, h * 0.48f)
                    cubicTo(w * 0.88f, h * 0.66f, w * 0.84f, h * 0.72f, w * 0.74f, h * 0.72f)
                    lineTo(w * 0.42f, h * 0.72f)
                    lineTo(w * 0.24f, h * 0.86f)
                    lineTo(w * 0.26f, h * 0.72f)
                    cubicTo(w * 0.16f, h * 0.72f, w * 0.14f, h * 0.64f, w * 0.14f, h * 0.48f)
                    cubicTo(w * 0.14f, h * 0.30f, w * 0.16f, h * 0.22f, w * 0.22f, h * 0.22f)
                }
                drawPath(bubble, tint, style = stroke)
            }
            BrioGlyphKey.HOME_CARE -> {
                val house = Path().apply {
                    moveTo(w * 0.16f, h * 0.48f)
                    lineTo(w * 0.50f, h * 0.18f)
                    lineTo(w * 0.84f, h * 0.48f)
                    moveTo(w * 0.26f, h * 0.44f)
                    lineTo(w * 0.26f, h * 0.82f)
                    lineTo(w * 0.74f, h * 0.82f)
                    lineTo(w * 0.74f, h * 0.44f)
                }
                drawPath(house, tint, style = stroke)
            }
        }
    }
}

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
        val stroke = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height

        when (icon) {
            BrioNavIcon.TODAY_RING -> {
                drawCircle(color = tint.copy(alpha = 0.25f), radius = w * 0.40f, style = stroke)
                drawArc(
                    color = tint,
                    startAngle = -90f,
                    sweepAngle = 240f,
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
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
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
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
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
 * Tira semanal de 7 dias estilo Flo + Aura (Artboard 01) com diferenciação acessível por anel/ponto.
 */
@Composable
fun FloWeekStrip(
    weekCells: List<CalendarDayCell>,
    onSelectCell: (CalendarDayCell) -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalBrioColors.current
    val dayLetters = listOf("S", "T", "Q", "Q", "S", "S", "D")

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            weekCells.forEachIndexed { idx, cell ->
                val isMenstrual = CalendarDayMarker.LOGGED_MENSTRUATION in cell.markers ||
                    CalendarDayMarker.PREDICTED_MENSTRUATION in cell.markers
                val isFertile = CalendarDayMarker.FERTILE_WINDOW in cell.markers ||
                    CalendarDayMarker.ESTIMATED_OVULATION in cell.markers
                val interaction = remember { MutableInteractionSource() }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .iosSpringPress(interaction)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = { onSelectCell(cell) },
                        ),
                ) {
                    Text(
                        text = if (cell.isToday) "Hoje" else dayLetters[idx % 7],
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (cell.isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (cell.isToday) semantic.menstrualAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .background(
                                color = when {
                                    cell.isToday -> BrioPalette.AccentCoral
                                    isMenstrual -> semantic.menstrualContainer
                                    isFertile -> semantic.fertileContainer
                                    else -> Color.Transparent
                                },
                                shape = CircleShape,
                            ),
                    ) {
                        if (isFertile && !cell.isToday) {
                            Canvas(modifier = Modifier.size(34.dp)) {
                                drawCircle(
                                    color = semantic.fertileAccent,
                                    style = Stroke(
                                        width = 1.5.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f),
                                    ),
                                )
                            }
                        }
                        Text(
                            text = cell.date.dayOfMonth.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (cell.isToday) Color.White else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    if (isMenstrual) {
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height(2.5.dp)
                                .background(semantic.menstrualAccent, RoundedCornerShape(99.dp)),
                        )
                    } else {
                        Spacer(modifier = Modifier.height(2.5.dp))
                    }
                }
            }
        }
    }
}

/**
 * Onda senoidal orgânica de progresso do ciclo (assinatura visual Aura × Flo Hybrid).
 */
@Composable
fun AuraSineWaveBar(
    cycleDay: Int,
    medianLength: Int,
    phase: CyclePhase,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalBrioColors.current
    val activeColor = when (phase) {
        CyclePhase.MENSTRUAL -> semantic.menstrualAccent
        CyclePhase.FOLLICULAR -> BrioPalette.AccentAmber
        CyclePhase.OVULATORY -> semantic.fertileAccent
        CyclePhase.LUTEAL -> BrioPalette.AccentAmberInk
    }
    val trackColor = MaterialTheme.colorScheme.outline
    val targetFraction = (cycleDay.toFloat() / medianLength.coerceAtLeast(1).toFloat()).coerceIn(0.04f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "sineWaveProgress",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .semantics {
                contentDescription = "Onda de progresso do ciclo no dia $cycleDay de $medianLength"
            },
    ) {
        val w = size.width
        val midY = size.height / 2f
        val pad = 10.dp.toPx()
        val usableW = (w - 2 * pad).coerceAtLeast(1f)
        val amp = 6.dp.toPx()
        val cycles = 3.2f

        fun waveY(normX: Float): Float =
            midY + sin(normX * cycles * 2.0 * PI).toFloat() * amp

        val fullPath = Path()
        val activePath = Path()
        val steps = 80
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val x = pad + t * usableW
            val y = waveY(t)
            if (i == 0) fullPath.moveTo(x, y) else fullPath.lineTo(x, y)
            if (t <= animatedFraction) {
                if (i == 0) activePath.moveTo(x, y) else activePath.lineTo(x, y)
            }
        }

        drawPath(
            path = fullPath,
            color = trackColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )
        drawPath(
            path = activePath,
            color = activeColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
        )

        val thumbX = pad + animatedFraction * usableW
        val thumbY = waveY(animatedFraction)
        drawCircle(color = activeColor.copy(alpha = 0.24f), radius = 9.dp.toPx(), center = Offset(thumbX, thumbY))
        drawCircle(color = activeColor, radius = 5.dp.toPx(), center = Offset(thumbX, thumbY))
    }
}

/**
 * Linha do tempo das 4 fases em Curva-S com modos Creme Editorial e Musgo Noturno (#3B3F2D — Artboards 02 e 03).
 */
@Composable
fun PhaseSCurveTimelineCard(
    activePhase: CyclePhase,
    expandedPhase: CyclePhase,
    mossMode: Boolean,
    onToggleMossMode: () -> Unit,
    onSelectPhase: (CyclePhase) -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerBg by animateColorAsState(
        targetValue = if (mossMode) BrioPalette.BgMoss else MaterialTheme.colorScheme.surface,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "sCurveBg",
    )
    val primaryInk = if (mossMode) BrioPalette.BgIvory else MaterialTheme.colorScheme.onSurface
    val mutedInk = if (mossMode) BrioPalette.BgIvory.copy(alpha = 0.76f) else MaterialTheme.colorScheme.onSurfaceVariant
    val borderColor = if (mossMode) BrioPalette.BgMossDeep else MaterialTheme.colorScheme.outline

    Surface(
        color = containerBg,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Jornada das 4 fases e hormônios",
                        style = MaterialTheme.typography.titleMedium,
                        color = primaryInk,
                    )
                    Text(
                        text = "Toque em qualquer fase para explorar neuroquímica, sintomas e libido.",
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedInk,
                    )
                }
                BrioSelectablePill(
                    label = if (mossMode) "Creme" else "Musgo",
                    selected = mossMode,
                    onClick = onToggleMossMode,
                    glyph = BrioGlyphKey.LEAF,
                    selectedAccent = BrioPalette.NightAmber,
                    selectedContainer = BrioPalette.BgMossDeep,
                )
            }

            // Curva-S horizontal suave conectando os 4 nós de fase
            val phases = CyclePhase.entries
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
            ) {
                val w = size.width
                val h = size.height
                val xs = listOf(w * 0.11f, w * 0.37f, w * 0.63f, w * 0.89f)
                val ys = listOf(h * 0.66f, h * 0.28f, h * 0.68f, h * 0.32f)

                val sPath = Path().apply {
                    moveTo(xs[0], ys[0])
                    cubicTo((xs[0] + xs[1]) / 2f, ys[0], (xs[0] + xs[1]) / 2f, ys[1], xs[1], ys[1])
                    cubicTo((xs[1] + xs[2]) / 2f, ys[1], (xs[1] + xs[2]) / 2f, ys[2], xs[2], ys[2])
                    cubicTo((xs[2] + xs[3]) / 2f, ys[2], (xs[2] + xs[3]) / 2f, ys[3], xs[3], ys[3])
                }
                drawPath(
                    path = sPath,
                    color = if (mossMode) BrioPalette.NightAmber.copy(alpha = 0.55f) else BrioPalette.AccentAmber.copy(alpha = 0.55f),
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
                )

                phases.forEachIndexed { i, ph ->
                    val nodeColor = when (ph) {
                        CyclePhase.MENSTRUAL -> BrioPalette.AccentCoral
                        CyclePhase.FOLLICULAR -> BrioPalette.AccentAmber
                        CyclePhase.OVULATORY -> BrioPalette.AccentTeal
                        CyclePhase.LUTEAL -> if (mossMode) BrioPalette.NightAmber else BrioPalette.BgMoss
                    }
                    if (ph == expandedPhase || ph == activePhase) {
                        drawCircle(nodeColor.copy(alpha = 0.28f), radius = 12.dp.toPx(), center = Offset(xs[i], ys[i]))
                    }
                    drawCircle(nodeColor, radius = if (ph == expandedPhase) 7.dp.toPx() else 5.dp.toPx(), center = Offset(xs[i], ys[i]))
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                phases.forEach { ph ->
                    val selected = ph == expandedPhase
                    val isCurrent = ph == activePhase
                    val shortTitle = when (ph) {
                        CyclePhase.MENSTRUAL -> "Menstrual"
                        CyclePhase.FOLLICULAR -> "Folicular"
                        CyclePhase.OVULATORY -> "Ovulatória"
                        CyclePhase.LUTEAL -> "Lútea/TPM"
                    }
                    Surface(
                        color = when {
                            selected && mossMode -> BrioPalette.BgMossDeep
                            selected -> BrioPalette.BgApricot
                            else -> Color.Transparent
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (selected || isCurrent) 1.5.dp else 1.dp,
                            color = when {
                                selected && mossMode -> BrioPalette.NightAmber
                                selected -> BrioPalette.AccentAmberInk
                                isCurrent -> BrioPalette.AccentCoral
                                else -> mutedInk.copy(alpha = 0.35f)
                            },
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .iosSpringPress()
                            .clickable { onSelectPhase(ph) },
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
                            Text(
                                text = shortTitle,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (selected || isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = primaryInk,
                            )
                        }
                    }
                }
            }

            val profile = ClinicalCycleTaxonomy.profileFor(expandedPhase)
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "${profile.titlePtBr} · ${profile.typicalDaysLabel}",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (mossMode) BrioPalette.NightAmber else BrioPalette.AccentAmberInk,
                        )
                        Text(
                            text = profile.seasonArchetypePtBr,
                            style = MaterialTheme.typography.bodySmall,
                            color = mutedInk,
                        )
                    }

                    PhaseInsightRow(BrioGlyphKey.SPARKLE, "Hormônios", profile.hormoneHeadlinePtBr, primaryInk, mutedInk)
                    PhaseInsightRow(BrioGlyphKey.LOTUS, "Humor e cérebro", profile.neuroAndMoodPtBr, primaryInk, mutedInk)
                    PhaseInsightRow(BrioGlyphKey.DROPLET, "Corpo e sinais", profile.bodyAndCervicalSignalsPtBr, primaryInk, mutedInk)
                    PhaseInsightRow(BrioGlyphKey.FLAME, "Dinâmica da libido", profile.libidoDynamicsPtBr, primaryInk, mutedInk)
                    PhaseInsightRow(BrioGlyphKey.COCOA, "Nutrição e movimento", profile.nutritionAndMovementPtBr, primaryInk, mutedInk)
                    PhaseInsightRow(BrioGlyphKey.CHAT_HEART, "Como apoiar a dois", profile.partnerActionGuidePtBr, primaryInk, mutedInk)
                }
            }
        }
    }
}

@Composable
private fun PhaseInsightRow(
    glyph: BrioGlyphKey,
    title: String,
    body: String,
    primaryInk: Color,
    mutedInk: Color,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth(),
    ) {
        BrioVectorGlyph(
            key = glyph,
            tint = primaryInk,
            size = 17.dp,
            modifier = Modifier.padding(top = 2.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge, color = primaryInk)
            Text(text = body, style = MaterialTheme.typography.bodySmall, color = mutedInk)
        }
    }
}

/**
 * RF08.1: Orb / Anel estilo Aura × Flo com física spring iOS (sem loop infinito decorativo).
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
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    val activeColor = when (phase) {
        CyclePhase.MENSTRUAL -> semantic.menstrualAccent
        CyclePhase.FOLLICULAR -> semantic.pmsAccent
        CyclePhase.OVULATORY -> semantic.fertileAccent
        CyclePhase.LUTEAL -> semantic.ovulationAccent
    }
    val targetProgress = (cycleDay.toFloat() / medianLength.coerceAtLeast(1).toFloat()).coerceIn(0.05f, 1f)

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "cycleRingProgress",
    )

    val glowAlpha by animateFloatAsState(
        targetValue = if (phase == CyclePhase.OVULATORY) 0.50f else 0.34f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "orbGlowAlpha",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(224.dp)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        semantic.ambientGlowCenter.copy(alpha = glowAlpha),
                        Color.Transparent,
                    ),
                ),
            )
            .semantics {
                contentDescription = "Anel do ciclo: dia $cycleDay de $medianLength, $phaseLabel"
            },
    ) {
        Canvas(modifier = Modifier.size(192.dp)) {
            val strokeWidth = 14.dp.toPx()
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
                sweepAngle = 360f * animatedProgress,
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
 * RF21: Curva hormonal fisiológica suavizada por spline cúbica (Estrogênio #EE5A28,
 * Progesterona #D8902E, Testosterona #2B55D4, LH e FSH) com isolamento interativo e marcador do dia.
 */
@Composable
fun HormoneCurveCanvas(
    points: List<TypicalHormonePoint>,
    activeDay: Int = 14,
    filter: HormoneSeriesFilter = HormoneSeriesFilter.ALL,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalBrioColors.current
    val gridColor = semantic.subtleBorder
    val markerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)

    Canvas(
        modifier = modifier.semantics {
            contentDescription =
                "Gráfico educativo de curvas típicas não medidas de estrogênio, progesterona, testosterona, LH e FSH ao longo de 28 dias. Dia selecionado: $activeDay."
        },
    ) {
        if (points.size < 2) return@Canvas
        val w = size.width
        val h = size.height
        val pad = 14.dp.toPx()
        val usableW = (w - 2 * pad).coerceAtLeast(1f)
        val usableH = (h - 2 * pad).coerceAtLeast(1f)

        for (step in 1..3) {
            val y = pad + (usableH * step / 4f)
            drawLine(gridColor, Offset(pad, y), Offset(w - pad, y), 1.dp.toPx())
        }

        val clampedDay = activeDay.coerceIn(1, 28)
        val markerX = pad + ((clampedDay - 1) / 27f) * usableW
        drawLine(
            color = markerColor,
            start = Offset(markerX, pad * 0.6f),
            end = Offset(markerX, h - pad * 0.6f),
            strokeWidth = 1.4.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
        )

        fun drawSmoothSeries(
            seriesFilter: HormoneSeriesFilter,
            selector: (TypicalHormonePoint) -> Int,
            color: Color,
            dashed: Boolean,
        ) {
            val isFocused = filter == HormoneSeriesFilter.ALL || filter == seriesFilter
            val alpha = if (isFocused) 1f else 0.16f
            val coords = points.map { pt ->
                val x = pad + ((pt.cycleDay - 1) / 27f) * usableW
                val y = (h - pad) - (selector(pt).coerceIn(0, 100) / 100f) * usableH
                Offset(x, y)
            }

            val path = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 0 until coords.lastIndex) {
                    val p0 = coords[(i - 1).coerceAtLeast(0)]
                    val p1 = coords[i]
                    val p2 = coords[i + 1]
                    val p3 = coords[(i + 2).coerceAtMost(coords.lastIndex)]
                    val c1x = p1.x + (p2.x - p0.x) / 6f
                    val c1y = (p1.y + (p2.y - p0.y) / 6f).coerceIn(pad * 0.4f, h - pad * 0.4f)
                    val c2x = p2.x - (p3.x - p1.x) / 6f
                    val c2y = (p2.y - (p3.y - p1.y) / 6f).coerceIn(pad * 0.4f, h - pad * 0.4f)
                    cubicTo(c1x, c1y, c2x, c2y, p2.x, p2.y)
                }
            }

            drawPath(
                path = path,
                color = color.copy(alpha = alpha),
                style = Stroke(
                    width = if (filter == seriesFilter) 3.4.dp.toPx() else 2.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(11f, 7f), 0f) else null,
                ),
            )

            if (isFocused) {
                val lower = points.lastOrNull { it.cycleDay <= clampedDay } ?: points.first()
                val upper = points.firstOrNull { it.cycleDay >= clampedDay } ?: points.last()
                val v = if (lower.cycleDay == upper.cycleDay) {
                    selector(lower).toFloat()
                } else {
                    val t = (clampedDay - lower.cycleDay).toFloat() / (upper.cycleDay - lower.cycleDay).toFloat()
                    selector(lower) + (selector(upper) - selector(lower)) * t
                }
                val dotY = (h - pad) - (v.coerceIn(0f, 100f) / 100f) * usableH
                drawCircle(color.copy(alpha = 0.25f), radius = 7.dp.toPx(), center = Offset(markerX, dotY))
                drawCircle(color, radius = 4.dp.toPx(), center = Offset(markerX, dotY))
            }
        }

        drawSmoothSeries(HormoneSeriesFilter.ESTROGEN, { it.estrogen }, BrioPalette.HormoneEstrogen, dashed = false)
        drawSmoothSeries(HormoneSeriesFilter.PROGESTERONE, { it.progesterone }, BrioPalette.HormoneProgesterone, dashed = true)
        drawSmoothSeries(HormoneSeriesFilter.TESTOSTERONE, { it.testosterone }, BrioPalette.HormoneTestosterone, dashed = false)
        drawSmoothSeries(HormoneSeriesFilter.LH, { it.lh }, BrioPalette.AccentCoralInk, dashed = false)
        drawSmoothSeries(HormoneSeriesFilter.FSH, { it.fsh }, BrioPalette.AccentTealInk, dashed = true)
    }
}
