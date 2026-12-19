package com.briolove.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioColors
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioSurfaces
import com.briolove.app.theme.LocalBrioUi
import com.briolove.shared.cycle.BrioGlyphKey
import com.briolove.shared.cycle.CalendarDayCell
import com.briolove.shared.cycle.CalendarDayMarker
import com.briolove.shared.cycle.ClinicalCycleTaxonomy
import com.briolove.shared.cycle.MoodOptionSpec
import com.briolove.shared.cycle.SymptomOptionSpec
import com.briolove.shared.hormones.TypicalHormonePoint
import com.briolove.shared.prediction.CyclePhase
import kotlinx.datetime.LocalDate
import kotlin.math.PI

enum class BrioNavIcon {
    TODAY_RING,
    CALENDAR_GRID,
    DIARY_BOOK,
    COUPLE_LINK,
    MORE_SECTIONS,
}

enum class HormoneSeriesFilter(val labelPtBr: String) {
    ALL("todos"),
    ESTROGEN("estrogênio"),
    PROGESTERONE("progesterona"),
    TESTOSTERONE("testosterona"),
    LH("LH"),
    FSH("FSH"),
}

data class BotanicalDailyTip(
    val id: String,
    val glyph: BrioGlyphKey,
    val haloStyle: Boolean = false,
)

val AURA_DAILY_TIPS_12: List<BotanicalDailyTip> = listOf(
    BotanicalDailyTip("Chá morno", BrioGlyphKey.TEACUP),
    BotanicalDailyTip("Abacate", BrioGlyphKey.LEAF),
    BotanicalDailyTip("Ômega 3", BrioGlyphKey.WAVE),
    BotanicalDailyTip("Movimento", BrioGlyphKey.SUN),
    BotanicalDailyTip("Yoga", BrioGlyphKey.LOTUS),
    BotanicalDailyTip("Alongar", BrioGlyphKey.FEATHER),
    BotanicalDailyTip("Magnésio", BrioGlyphKey.COCOA),
    BotanicalDailyTip("Hidratar", BrioGlyphKey.DROPLET),
    BotanicalDailyTip("Autocuidado", BrioGlyphKey.SPARKLE),
    BotanicalDailyTip("Caminhada", BrioGlyphKey.SUN),
    BotanicalDailyTip("Encontro", BrioGlyphKey.HEART_PULSE, haloStyle = true),
    BotanicalDailyTip("Sono cedo", BrioGlyphKey.MOON),
)

/**
 * Feedback tátil estilo iOS usando `graphicsLayer` (sem layout shift).
 */
fun Modifier.iosSpringPress(
    interactionSource: MutableInteractionSource? = null,
    pressedScale: Float = 0.96f,
): Modifier = composed {
    var pointerPressed by remember { mutableStateOf(false) }
    val sourcePressed = interactionSource?.collectIsPressedAsState()?.value ?: false
    val isPressed = sourcePressed || pointerPressed
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "iosPressScale",
    )
    val trackModifier = if (interactionSource == null) {
        Modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                    pointerPressed = event.changes.any { it.pressed }
                }
            }
        }
    } else {
        Modifier
    }
    this
        .then(trackModifier)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
}

/**
 * Pill selecionável estilo iOS / Aura × Flo com ícone vetorial de traço fino (1.5dp).
 */
@Composable
fun BrioSelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    glyph: BrioGlyphKey? = null,
    selectedAccent: Color = LocalBrioPhaseColors.current.primary,
    selectedContainer: Color = LocalBrioPhaseColors.current.container,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val surfaces = LocalBrioSurfaces.current
    val phase = LocalBrioPhaseColors.current
    val bg by animateColorAsState(
        targetValue = if (selected) selectedContainer else surfaces.surfaceCard,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pillBg",
    )
    val border by animateColorAsState(
        targetValue = if (selected) selectedAccent else surfaces.borderHairline,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pillBorder",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) (if (surfaces.isDark) phase.ink else selectedAccent) else surfaces.inkPrimary,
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
                fontFamily = com.briolove.app.theme.LocalBrioUi.current,
                fontSize = 11.5.sp,
                lineHeight = 14.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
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
    strokeWidth: Dp = 1.5.dp,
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
            width = strokeWidth.toPx(),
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
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height

        when (icon) {
            BrioNavIcon.TODAY_RING -> {
                val house = Path().apply {
                    moveTo(w * 0.15f, h * 0.46f)
                    lineTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.85f, h * 0.46f)
                    lineTo(w * 0.85f, h * 0.84f)
                    lineTo(w * 0.15f, h * 0.84f)
                    close()
                }
                drawPath(house, tint, style = stroke)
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
            }
            BrioNavIcon.DIARY_BOOK -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.18f, h * 0.12f),
                    size = Size(w * 0.64f, h * 0.76f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.68f, h * 0.38f), stroke.width)
                drawLine(tint, Offset(w * 0.32f, h * 0.56f), Offset(w * 0.62f, h * 0.56f), stroke.width)
            }
            BrioNavIcon.COUPLE_LINK -> {
                drawCircle(color = tint, radius = w * 0.24f, center = Offset(w * 0.38f, h * 0.50f), style = stroke)
                drawCircle(color = tint, radius = w * 0.24f, center = Offset(w * 0.62f, h * 0.50f), style = stroke)
            }
            BrioNavIcon.MORE_SECTIONS -> {
                val wave = Path().apply {
                    moveTo(w * 0.15f, h * 0.58f)
                    cubicTo(w * 0.32f, h * 0.24f, w * 0.48f, h * 0.24f, w * 0.60f, h * 0.58f)
                    cubicTo(w * 0.70f, h * 0.82f, w * 0.80f, h * 0.74f, w * 0.86f, h * 0.38f)
                }
                drawPath(wave, tint, style = stroke)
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
        CalendarDayMarker.INTIMACY_DISCREET -> BrioPalette.InkMuted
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
            CalendarDayMarker.LOGGED_MENSTRUATION -> drawCircle(color = tint, radius = w * 0.42f)
            CalendarDayMarker.PREDICTED_MENSTRUATION -> drawCircle(color = tint, radius = w * 0.40f, style = stroke)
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
 * Faixa semanal de 7 dias 1:1 com Artboard 01 de `design-system/aura-flo/aura_flo_design_system_h_brido_1.html`:
 * - Linha de letras dos dias (S T Q Q S S D) 10.sp Medium InkMuted, paddingBottom 6.dp
 * - Dia ativo com círculo branco elevado + sombra quente
 * - Fértil com anel pontilhado turquesa (1.2dp, dash 5/4)
 * - Menstruação com número coral + traço inferior coral 2dp
 */
@Composable
fun FloWeekStrip(
    weekCells: List<CalendarDayCell>,
    onSelectCell: (CalendarDayCell) -> Unit,
    selectedDate: LocalDate? = null,
    modifier: Modifier = Modifier,
) {
    val dayLetters = listOf("S", "T", "Q", "Q", "S", "S", "D")
    val ui = LocalBrioUi.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 14.dp, top = 2.dp, bottom = 8.dp),
    ) {
        dayLetters.forEachIndexed { idx, letter ->
            val cell = weekCells.getOrNull(idx)
            val isMenstrual = cell != null && (
                CalendarDayMarker.LOGGED_MENSTRUATION in cell.markers ||
                    CalendarDayMarker.PREDICTED_MENSTRUATION in cell.markers
                )
            val isOvulation = cell != null && CalendarDayMarker.ESTIMATED_OVULATION in cell.markers
            val isFertile = cell != null && (
                CalendarDayMarker.FERTILE_WINDOW in cell.markers || isOvulation
                )
            val fertileRingColor = if (isOvulation) BrioPalette.PhaseOvulatory else BrioPalette.PhaseFertile
            val isToday = if (selectedDate != null) cell?.date == selectedDate else cell?.isToday == true
            val interaction = remember { MutableInteractionSource() }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (cell != null) {
                            Modifier
                                .iosSpringPress(interaction)
                                .clickable(
                                    interactionSource = interaction,
                                    indication = null,
                                    onClick = { onSelectCell(cell) },
                                )
                        } else {
                            Modifier
                        },
                    ),
            ) {
                Text(
                    text = letter,
                    fontFamily = ui,
                    fontSize = 11.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrioPalette.InkMuted,
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(30.dp),
                ) {
                    if (isToday) {
                        val todaySurfaces = LocalBrioSurfaces.current
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .shadow(
                                    elevation = 3.dp,
                                    shape = CircleShape,
                                    ambientColor = todaySurfaces.shadowAmbient,
                                    spotColor = todaySurfaces.shadowSpot,
                                )
                                .background(todaySurfaces.surfaceElevated, CircleShape)
                                .border(1.dp, todaySurfaces.borderHairline, CircleShape),
                        )
                    }
                    if (isFertile) {
                        Canvas(modifier = Modifier.size(30.dp)) {
                            drawCircle(
                                color = fertileRingColor,
                                style = Stroke(
                                    width = 1.6.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.4f, 3.4f), 0f),
                                ),
                            )
                        }
                    }
                    Text(
                        text = cell?.date?.dayOfMonth?.toString().orEmpty(),
                        fontFamily = ui,
                        fontSize = 13.sp,
                        lineHeight = 16.sp,
                        fontWeight = if (isToday || isFertile || isMenstrual) FontWeight.Bold else FontWeight.SemiBold,
                        color = when {
                            isToday -> BrioPalette.PhaseFollicular
                            isOvulation -> BrioPalette.PhaseOvulatory
                            isFertile -> BrioPalette.PhaseFertile
                            isMenstrual -> BrioPalette.PhaseMenstrual
                            else -> BrioPalette.InkDark
                        },
                    )
                }

                if (isMenstrual) {
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(2.dp)
                            .background(BrioPalette.AccentCoral, RoundedCornerShape(2.dp)),
                    )
                } else {
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }
    }
}

/**
 * Hero editorial: título serif da fase (38sp Medium, #C88233), subtítulo do ciclo,
 * onda orgânica S (~76% largura = 295dp, 40dp altura) com:
 * - Trilha inativa: #FFFFFF@0.85, 5dp
 * - Segmento ativo: gradiente #E5A44E → #CD7B24, 5.5dp
 * - Thumb: glow 15dp #C87D28@0.22, círculo branco 8.5dp, borda #D2832C 2.2dp
 * Pill de registro: 31dp altura, branco@0.92, borda 0.8dp #EFE2D0
 */
@Composable
fun EditorialAuraWaveHero(
    title: String,
    subtitle: String,
    accent: Color,
    progress: Float,
    ctaLabel: String,
    onCtaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val serif = LocalBrioSerif.current
    val targetPct = progress.coerceIn(0.02f, 1f)
    val heroEnterAnim = remember { Animatable(0f) }
    val animatedPctAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        heroEnterAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1050, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
        )
    }
    LaunchedEffect(targetPct) {
        animatedPctAnim.animateTo(
            targetValue = targetPct,
            animationSpec = tween(durationMillis = 1400, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
        )
    }
    val heroEnter = heroEnterAnim.value
    val animatedPct = animatedPctAnim.value
    val infiniteTransition = rememberInfiniteTransition(label = "auraWaveBreath")
    val breath by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 8.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                alpha = heroEnter
                translationY = (1f - heroEnter) * 10.dp.toPx()
            },
        ) {
            Text(
                text = title,
                fontFamily = serif,
                fontSize = 36.sp,
                lineHeight = 38.sp,
                letterSpacing = (-0.36).sp,
                fontWeight = FontWeight.SemiBold,
                color = accent,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            Text(
                text = subtitle,
                fontFamily = LocalBrioUi.current,
                fontSize = 11.5.sp,
                lineHeight = 15.sp,
                fontWeight = FontWeight.Medium,
                color = BrioPalette.InkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 3.dp),
            )
        }

        // Curva orgânica abstrata e autêntica (ribbons harmônicos + nodos de fase + pérola solar)
        Canvas(
            modifier = Modifier
                .padding(top = 10.dp, bottom = 8.dp)
                .width(288.dp)
                .height(58.dp)
                .semantics { contentDescription = "Curva abstrata de progresso da fase do ciclo" },
        ) {
            val w = size.width
            val h = size.height
            val padX = 16.dp.toPx()
            val spanX = w - padX * 2f

            fun px(t: Float) = padX + spanX * t
            fun py(n: Float) = h * n

            // Trajetória principal assimétrica (fluxo orgânico de maré hormonal)
            val mainPath = Path().apply {
                moveTo(px(0f), py(0.64f))
                cubicTo(
                    px(0.16f), py(0.18f),
                    px(0.32f), py(0.24f),
                    px(0.46f), py(0.52f),
                )
                cubicTo(
                    px(0.62f), py(0.84f),
                    px(0.80f), py(0.66f),
                    px(1f), py(0.26f),
                )
            }

            // Filamento harmônico superior (eco etéreo com respiração contínua)
            val sway = (breath - 0.5f) * 0.06f
            val upperEcho = Path().apply {
                moveTo(px(0.02f), py(0.42f + sway))
                cubicTo(
                    px(0.22f), py(0.76f - sway),
                    px(0.44f), py(0.14f + sway),
                    px(0.68f), py(0.40f - sway),
                )
                cubicTo(
                    px(0.84f), py(0.58f + sway),
                    px(0.92f), py(0.20f - sway),
                    px(0.98f), py(0.36f + sway),
                )
            }

            // Filamento harmônico inferior (contraponto orgânico)
            val lowerEcho = Path().apply {
                moveTo(px(0.04f), py(0.76f - sway))
                cubicTo(
                    px(0.26f), py(0.42f + sway),
                    px(0.52f), py(0.88f - sway),
                    px(0.74f), py(0.50f + sway),
                )
                cubicTo(
                    px(0.86f), py(0.30f - sway),
                    px(0.94f), py(0.54f + sway),
                    px(0.99f), py(0.46f - sway),
                )
            }

            val measure = PathMeasure()
            measure.setPath(mainPath, false)
            val length = measure.length
            val stop = (length * animatedPct).coerceIn(0f, length)
            val thumb = measure.getPosition(stop)

            // Aura difusa atrás do ponto atual (pulsa suavemente)
            val auraRadius = (24f + breath * 8f).dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.18f + breath * 0.08f), accent.copy(alpha = 0.08f), Color.Transparent),
                    center = thumb,
                    radius = auraRadius,
                ),
                radius = auraRadius,
                center = thumb,
            )

            // Filamentos harmônicos translúcidos (desenrolam suavemente na entrada)
            val upperMeasure = PathMeasure().apply { setPath(upperEcho, false) }
            val drawnUpper = Path()
            upperMeasure.getSegment(0f, upperMeasure.length * heroEnter, drawnUpper, true)
            drawPath(
                path = drawnUpper,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        BrioPalette.WaveTrack.copy(alpha = 0.45f),
                        accent.copy(alpha = 0.24f),
                        BrioPalette.WaveTrack.copy(alpha = 0.35f),
                    ),
                ),
                style = Stroke(width = 1.15.dp.toPx(), cap = StrokeCap.Round),
            )
            val lowerMeasure = PathMeasure().apply { setPath(lowerEcho, false) }
            val drawnLower = Path()
            lowerMeasure.getSegment(0f, lowerMeasure.length * heroEnter, drawnLower, true)
            drawPath(
                path = drawnLower,
                color = BrioPalette.WaveTrack.copy(alpha = 0.72f),
                style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round),
            )

            // Trilha base refinada (desenrola suavemente na entrada)
            val drawnTrack = Path()
            measure.getSegment(0f, length * heroEnter, drawnTrack, true)
            drawPath(
                path = drawnTrack,
                color = BrioPalette.WaveTrack,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            )

            // 4 marcos sutis de fase ao longo da curva
            listOf(0.0f, 0.28f, 0.54f, 0.80f).forEach { frac ->
                val anchor = measure.getPosition(length * frac)
                val passed = length * frac <= stop
                drawCircle(
                    color = if (passed) accent.copy(alpha = 0.55f) else BrioPalette.WaveTrack,
                    radius = 2.2.dp.toPx(),
                    center = anchor,
                )
            }

            // Segmento ativo com gradiente orgânico e filamento de brilho interno
            if (stop > 0.5f) {
                val active = Path()
                measure.getSegment(0f, stop, active, true)
                drawPath(
                    path = active,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.58f),
                            accent,
                            Color(0xFFE5A44E), // color-allow: gradiente decorativo do arco
                        ),
                    ),
                    style = Stroke(width = 4.6.dp.toPx(), cap = StrokeCap.Round),
                )
                drawPath(
                    path = active,
                    color = Color.White.copy(alpha = 0.40f), // color-allow: brilho especular do arco
                    style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Pérola celestial (thumb)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x3D8A663A), Color.Transparent), // color-allow: halo do thumb
                    center = Offset(thumb.x, thumb.y + 2.5.dp.toPx()),
                    radius = 17.dp.toPx(),
                ),
                radius = 17.dp.toPx(),
                center = Offset(thumb.x, thumb.y + 2.5.dp.toPx()),
            )
            drawCircle(
                color = accent.copy(alpha = 0.36f),
                radius = 12.dp.toPx(),
                center = thumb,
                style = Stroke(width = 1.1.dp.toPx()),
            )
            drawCircle(color = Color.White, radius = 8.dp.toPx(), center = thumb) // color-allow: pérola do arco
            drawCircle(
                color = accent,
                radius = 8.dp.toPx(),
                center = thumb,
                style = Stroke(width = 2.dp.toPx()),
            )
            drawCircle(color = accent, radius = 2.4.dp.toPx(), center = thumb)
        }

        // CTA pill — CSS .hero-cta-pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .height(34.dp)
                .shadow(
                    elevation = 3.dp,
                    shape = RoundedCornerShape(999.dp),
                    clip = false,
                    ambientColor = BrioPalette.WarmShadow,
                    spotColor = BrioPalette.WarmShadow,
                )
                .clip(RoundedCornerShape(999.dp))
                .background(LocalBrioSurfaces.current.surfaceCard.copy(alpha = 0.90f))
                .border(1.dp, BrioPalette.CtaPillBorder, RoundedCornerShape(999.dp))
                .iosSpringPress()
                .clickable(onClick = onCtaClick)
                .padding(horizontal = 14.dp),
        ) {
            Text(
                text = ctaLabel,
                fontFamily = LocalBrioUi.current,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = BrioPalette.InkDark,
            )
        }
    }
}

/**
 * Widget Hero inspirado no design Golden Hour adaptado às cores da fase atual:
 * - Shell externo profundo derivado da fase com borda luminosa suave
 * - Card interno em gradiente luminoso da fase com curvas abstratas sutis
 * - Dia do ciclo em destaque (sem símbolo de grau ou temperatura basal)
 * - Telemetria 2×2 do ciclo: Estrogênio, Progesterona, Energia e Libido
 * - Onda S orgânica animada integrada
 * - Dock semanal de 7 dias dentro do shell para alternar o dia/fase na tela
 */
@Composable
fun GoldenPhaseHeroWidget(
    phaseTitle: String,
    cycleDay: Int,
    totalDays: Int,
    nextCycleInDays: Int,
    estrogenPct: Int,
    progesteronePct: Int,
    energyPct: Int,
    libidoLabel: String,
    weekCells: List<CalendarDayCell>,
    selectedDate: LocalDate,
    onSelectCell: (CalendarDayCell) -> Unit,
    ctaLabel: String,
    onCtaClick: () -> Unit,
    intimacyDates: Set<LocalDate> = emptySet(),
    orgasmCounts: Map<LocalDate, Int> = emptyMap(),
    modifier: Modifier = Modifier,
) {
    val ui = LocalBrioUi.current
    val surfaces = LocalBrioSurfaces.current
    val phaseColors = LocalBrioPhaseColors.current
    val baseAccent = phaseColors.primary

    // Paleta integrada ao modo claro e escuro preservando a identidade das 5 fases
    val shellTop = if (surfaces.isDark) {
        lerp(surfaces.surfaceCard, phaseColors.container, 0.55f)
    } else {
        lerp(surfaces.surfaceCard, phaseColors.container, 0.45f)
    }
    val shellBot = phaseColors.container
    val cardStop1 = if (surfaces.isDark) lerp(surfaces.surfaceElevated, phaseColors.bg, 0.65f) else surfaces.surfaceCard
    val cardStop2 = lerp(cardStop1, phaseColors.container, 0.55f)
    val cardStop3 = lerp(phaseColors.container, phaseColors.softAccent, if (surfaces.isDark) 0.10f else 0.16f)
    val cardStop4 = lerp(phaseColors.container, phaseColors.softAccent, if (surfaces.isDark) 0.18f else 0.24f)

    val progress = ((cycleDay - 1).toFloat() / (totalDays - 1).coerceAtLeast(1).toFloat()).coerceIn(0.02f, 1f)
    val heroEnterAnim = remember { Animatable(0f) }
    val animatedPctAnim = remember { Animatable(0f) }
    val silkEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    LaunchedEffect(Unit) {
        heroEnterAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1650, easing = silkEase),
        )
    }
    LaunchedEffect(progress) {
        animatedPctAnim.animateTo(
            targetValue = progress,
            animationSpec = tween(durationMillis = 1950, easing = silkEase),
        )
    }
    val heroEnter = heroEnterAnim.value
    val animatedPct = animatedPctAnim.value
    val infiniteTransition = rememberInfiniteTransition(label = "goldenHeroBreath")
    val breath by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp),
    ) {
        // Shell externo suave da fase
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(26.dp),
                    clip = false,
                    ambientColor = BrioPalette.WarmShadow,
                    spotColor = BrioPalette.WarmShadow,
                )
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.verticalGradient(listOf(shellTop, shellBot)))
                .border(1.dp, phaseColors.softAccent.copy(alpha = 0.22f), RoundedCornerShape(26.dp))
                .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 12.dp),
        ) {
            // Card interno luminoso suave no estilo Aura × Flo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(cardStop1, cardStop2, cardStop3, cardStop4),
                        ),
                    )
                    .border(1.dp, phaseColors.softAccent.copy(alpha = 0.26f), RoundedCornerShape(20.dp)),
            ) {
                // Curvas abstratas sutis animadas no fundo do card interno (desenrolam na entrada + fluidez contínua)
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    val sway = (breath - 0.5f) * h * 0.065f

                    val ribbon1 = Path().apply {
                        moveTo(-w * 0.06f, h * 0.72f + sway)
                        cubicTo(w * 0.24f, h * 0.22f - sway, w * 0.62f, h * 0.94f + sway, w * 1.06f, h * 0.36f - sway)
                    }
                    val m1 = PathMeasure().apply { setPath(ribbon1, false) }
                    val d1 = Path()
                    m1.getSegment(0f, m1.length * heroEnter, d1, true)
                    drawPath(
                        path = d1,
                        color = phaseColors.softAccent.copy(alpha = 0.22f),
                        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
                    )

                    val ribbon2 = Path().apply {
                        moveTo(-w * 0.06f, h * 0.86f - sway)
                        cubicTo(w * 0.28f, h * 0.40f + sway, w * 0.68f, h * 1.04f - sway, w * 1.06f, h * 0.54f + sway)
                    }
                    val m2 = PathMeasure().apply { setPath(ribbon2, false) }
                    val d2 = Path()
                    m2.getSegment(0f, m2.length * heroEnter, d2, true)
                    drawPath(
                        path = d2,
                        color = if (surfaces.isDark) surfaces.inkPrimary.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.75f), // color-allow: ribbon sutil do hero
                        style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round),
                    )

                    val ribbon3 = Path().apply {
                        moveTo(w * 0.12f, -h * 0.05f - sway * 0.6f)
                        cubicTo(w * 0.42f, h * 0.36f + sway, w * 0.74f, h * 0.08f - sway, w * 1.05f, h * 0.28f + sway)
                    }
                    val m3 = PathMeasure().apply { setPath(ribbon3, false) }
                    val d3 = Path()
                    m3.getSegment(0f, m3.length * heroEnter, d3, true)
                    drawPath(
                        path = d3,
                        color = phaseColors.softAccent.copy(alpha = 0.14f),
                        style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 15.dp, vertical = 14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = heroEnter
                                translationY = (1f - heroEnter) * 10.dp.toPx()
                            },
                    ) {
                        // Coluna esquerda: Kicker da fase + Dia do ciclo em destaque
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Canvas(modifier = Modifier.size(12.dp)) {
                                    drawCircle(
                                        color = baseAccent,
                                        radius = 3.dp.toPx(),
                                        center = center,
                                    )
                                    drawCircle(
                                        color = baseAccent.copy(alpha = 0.38f),
                                        radius = 5.4.dp.toPx(),
                                        center = center,
                                        style = Stroke(width = 1.1.dp.toPx()),
                                    )
                                }
                                Text(
                                    text = phaseTitle,
                                    fontFamily = ui,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = phaseColors.ink,
                                    maxLines = 1,
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.Bottom,
                                modifier = Modifier.padding(top = 2.dp, bottom = 2.dp),
                            ) {
                                Text(
                                    text = "$cycleDay",
                                    fontFamily = ui,
                                    fontSize = 48.sp,
                                    lineHeight = 50.sp,
                                    fontWeight = FontWeight.Light,
                                    letterSpacing = (-1.8).sp,
                                    color = baseAccent,
                                )
                                Text(
                                    text = "º dia",
                                    fontFamily = ui,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = phaseColors.ink.copy(alpha = 0.78f),
                                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
                                )
                            }

                            Text(
                                text = "Dia $cycleDay de $totalDays · Próx. em ${nextCycleInDays}d",
                                fontFamily = ui,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = BrioPalette.InkMuted,
                                maxLines = 1,
                            )
                        }

                        // Coluna direita: Telemetria 2×2 do ciclo
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1.08f)
                                .padding(start = 8.dp, top = 2.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                HeroStatCell("Estrogênio", "$estrogenPct%", Modifier.weight(1f))
                                HeroStatCell("Progesterona", "$progesteronePct%", Modifier.weight(1f))
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                HeroStatCell("Energia", "$energyPct%", Modifier.weight(1f))
                                HeroStatCell("Libido", libidoLabel, Modifier.weight(1f))
                            }
                        }
                    }

                    // Onda S orgânica abstrata animada integrada dentro do card
                    Canvas(
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .fillMaxWidth()
                            .height(40.dp)
                            .semantics { contentDescription = "Onda de progresso da fase" },
                    ) {
                        val w = size.width
                        val h = size.height
                        val padX = 10.dp.toPx()
                        val spanX = w - padX * 2f
                        fun px(t: Float) = padX + spanX * t
                        fun py(n: Float) = h * n
                        val waveSway = (breath - 0.5f) * 0.12f

                        // Filamentos harmônicos do S (respiram e se desenrolam na entrada)
                        val echoUpper = Path().apply {
                            moveTo(px(0.02f), py(0.38f + waveSway))
                            cubicTo(px(0.30f), py(0.84f - waveSway), px(0.66f), py(0.14f + waveSway), px(0.98f), py(0.56f - waveSway))
                        }
                        val echoMeasure = PathMeasure().apply { setPath(echoUpper, false) }
                        val drawnEcho = Path()
                        echoMeasure.getSegment(0f, echoMeasure.length * heroEnter, drawnEcho, true)
                        drawPath(
                            path = drawnEcho,
                            color = baseAccent.copy(alpha = 0.20f),
                            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
                        )

                        val echoLower = Path().apply {
                            moveTo(px(0.04f), py(0.76f - waveSway))
                            cubicTo(px(0.34f), py(0.32f + waveSway), px(0.70f), py(0.88f - waveSway), px(0.96f), py(0.30f + waveSway))
                        }
                        val echoLowerMeasure = PathMeasure().apply { setPath(echoLower, false) }
                        val drawnEchoLower = Path()
                        echoLowerMeasure.getSegment(0f, echoLowerMeasure.length * heroEnter, drawnEchoLower, true)
                        drawPath(
                            path = drawnEchoLower,
                            color = if (surfaces.isDark) surfaces.inkPrimary.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.65f), // color-allow: eco sutil da onda
                            style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round),
                        )

                        val wavePath = Path().apply {
                            moveTo(px(0f), py(0.56f))
                            cubicTo(px(0.28f), py(0.10f), px(0.64f), py(0.92f), px(1f), py(0.36f))
                        }

                        val measure = PathMeasure().apply { setPath(wavePath, false) }
                        val len = measure.length
                        val drawnTrack = Path()
                        measure.getSegment(0f, len * heroEnter, drawnTrack, true)
                        drawPath(
                            path = drawnTrack,
                            color = baseAccent.copy(alpha = 0.22f),
                            style = Stroke(width = 3.8.dp.toPx(), cap = StrokeCap.Round),
                        )

                        val stop = (len * animatedPct).coerceIn(0f, len)
                        if (stop > 0.5f) {
                            val active = Path()
                            measure.getSegment(0f, stop, active, true)
                            drawPath(
                                path = active,
                                color = baseAccent,
                                style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round),
                            )
                        }

                        val thumb = measure.getPosition(stop)
                        val haloR = (11f + breath * 3f).dp.toPx()
                        drawCircle(
                            color = baseAccent.copy(alpha = 0.20f),
                            radius = haloR,
                            center = thumb,
                        )
                        drawCircle(color = if (surfaces.isDark) surfaces.inkPrimary else surfaces.surfaceCard, radius = 6.5.dp.toPx(), center = thumb)
                        drawCircle(
                            color = baseAccent,
                            radius = 6.5.dp.toPx(),
                            center = thumb,
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                }
            }

            // Dock semanal de 7 dias dentro do shell (estilo claro integrado)
            val dows = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, start = 2.dp, end = 2.dp),
            ) {
                dows.forEachIndexed { idx, dow ->
                    val cell = weekCells.getOrNull(idx)
                    val isSelected = cell?.date == selectedDate
                    val isMenstrual = cell != null && (
                        CalendarDayMarker.LOGGED_MENSTRUATION in cell.markers ||
                            CalendarDayMarker.PREDICTED_MENSTRUATION in cell.markers
                        )
                    val isOvulation = cell != null && CalendarDayMarker.ESTIMATED_OVULATION in cell.markers
                    val isFertile = cell != null && (CalendarDayMarker.FERTILE_WINDOW in cell.markers || isOvulation)
                    val interaction = remember { MutableInteractionSource() }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .background(surfaces.surfaceElevated.copy(alpha = if (surfaces.isDark) 0.92f else 0.90f), RoundedCornerShape(12.dp))
                                        .border(1.dp, phaseColors.softAccent.copy(alpha = 0.36f), RoundedCornerShape(12.dp))
                                } else {
                                    Modifier
                                },
                            )
                            .then(
                                if (cell != null) {
                                    Modifier
                                        .iosSpringPress(interaction)
                                        .clickable(
                                            interactionSource = interaction,
                                            indication = null,
                                            onClick = { onSelectCell(cell) },
                                        )
                                } else {
                                    Modifier
                                },
                            )
                            .padding(vertical = 6.dp, horizontal = 2.dp),
                    ) {
                        Text(
                            text = cell?.date?.dayOfMonth?.toString().orEmpty(),
                            fontFamily = ui,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isSelected) phaseColors.ink else BrioPalette.InkDark,
                        )

                        // Indicador sutil da fase do dia (ou coração quando houve sexo)
                        val hasSex = cell != null && (
                            cell.date in intimacyDates || CalendarDayMarker.INTIMACY_DISCREET in cell.markers
                            )
                        val orgasmCount = cell?.let { orgasmCounts[it.date] ?: 0 } ?: 0
                        if (hasSex) {
                            IntimacyHeartIndicator(
                                hasMultiOrgasm = orgasmCount > 1,
                                hasOverTwoOrgasms = orgasmCount > 2,
                                size = 14.dp,
                                tint = BrioPalette.PhaseMenstrual,
                            )
                        } else {
                            Canvas(modifier = Modifier.size(12.dp)) {
                                when {
                                    isOvulation -> {
                                        drawCircle(
                                            color = BrioPalette.PhaseOvulatory,
                                            radius = 4.2.dp.toPx(),
                                            style = Stroke(width = 1.6.dp.toPx()),
                                        )
                                        drawCircle(color = BrioPalette.PhaseOvulatory, radius = 1.8.dp.toPx())
                                    }
                                    isFertile -> {
                                        drawCircle(
                                            color = BrioPalette.PhaseFertile,
                                            radius = 4.2.dp.toPx(),
                                            style = Stroke(
                                                width = 1.5.dp.toPx(),
                                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 2.5f), 0f),
                                            ),
                                        )
                                    }
                                    isMenstrual -> {
                                        drawCircle(color = BrioPalette.PhaseMenstrual, radius = 3.2.dp.toPx())
                                    }
                                    else -> {
                                        drawCircle(
                                            color = if (isSelected) baseAccent else BrioPalette.InkMuted.copy(alpha = 0.32f),
                                            radius = if (isSelected) 3.dp.toPx() else 2.2.dp.toPx(),
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = dow,
                            fontFamily = ui,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) phaseColors.ink else BrioPalette.InkMuted,
                        )
                    }
                }
            }
        }

        // CTA Pill compacto abaixo do widget
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .padding(top = 10.dp)
                .height(34.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(999.dp),
                    clip = false,
                    ambientColor = BrioPalette.WarmShadow,
                    spotColor = BrioPalette.WarmShadow,
                )
                .clip(RoundedCornerShape(999.dp))
                .background(BrioPalette.SurfaceCard)
                .border(1.dp, phaseColors.softAccent.copy(alpha = 0.28f), RoundedCornerShape(999.dp))
                .iosSpringPress()
                .clickable(onClick = onCtaClick)
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = ctaLabel,
                fontFamily = ui,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = BrioPalette.InkDark,
            )
        }
    }
}

/**
 * Indicador de coração para dias com relação sexual registrada.
 * Sempre deixa escorrer gotículas brancas sutis (como suor) quando houve sexo;
 * quando `hasMultiOrgasm` é true (> 1 orgasmo), o coração pulsa suavemente;
 * quando `hasOverTwoOrgasms` é true (> 2 orgasmos), anima gotículas brancas viscosas no lobo direito e na ponta inferior.
 */
@Composable
fun IntimacyHeartIndicator(
    hasMultiOrgasm: Boolean,
    hasOverTwoOrgasms: Boolean = false,
    size: Dp = 14.dp,
    tint: Color = BrioPalette.PhaseMenstrual,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "intimacyHeart")
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "heartPulse",
    )
    val drip by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "whiteViscousDrip",
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val scale = if (hasMultiOrgasm || hasOverTwoOrgasms) pulse else 1f
        val cx = w * 0.5f
        val cy = h * 0.42f
        val hs = (w * 0.33f) * scale

        if (hasMultiOrgasm || hasOverTwoOrgasms) {
            drawCircle(
                color = tint.copy(alpha = 0.16f),
                radius = w * 0.43f * scale,
                center = Offset(cx, cy),
            )
        }

        val heart = Path().apply {
            moveTo(cx, cy + hs * 0.85f)
            cubicTo(cx - hs * 1.25f, cy + hs * 0.05f, cx - hs * 0.95f, cy - hs * 1.0f, cx, cy - hs * 0.32f)
            cubicTo(cx + hs * 0.95f, cy - hs * 1.0f, cx + hs * 1.25f, cy + hs * 0.05f, cx, cy + hs * 0.85f)
            close()
        }
        drawPath(
            path = heart,
            brush = Brush.radialGradient(
                colors = listOf(tint.copy(alpha = 0.88f), tint, Color(0xFFB3284F)), // color-allow: gota ilustrativa
                center = Offset(cx - hs * 0.25f, cy - hs * 0.35f),
                radius = hs * 1.8f,
            ),
        )

        // Somente quando houve mais de 2 orgasmos: animação inspirada no GIF (escorrendo no lobo superior direito e na ponta)
        if (hasOverTwoOrgasms) {
            // 1) Gota viscosa deslizando pelo lobo superior direito
            val rightProgress = ((drip - 0.12f) / 0.88f).coerceIn(0f, 1f)
            if (rightProgress > 0f) {
                val startX = cx + hs * 0.46f
                val startY = cy - hs * 0.62f
                val endY = startY + rightProgress * (hs * 1.15f)
                val trailAlpha = (1f - (rightProgress * 0.35f)).coerceIn(0f, 0.94f)
                val rightDrip = Path().apply {
                    moveTo(startX - hs * 0.18f, startY)
                    quadraticTo(startX + hs * 0.18f, startY - hs * 0.08f, startX + hs * 0.24f, startY + hs * 0.12f)
                    cubicTo(
                        startX + hs * 0.26f,
                        (startY + endY) * 0.5f,
                        startX + hs * 0.16f,
                        endY,
                        startX + hs * 0.04f,
                        endY,
                    )
                    cubicTo(
                        startX - hs * 0.08f,
                        endY,
                        startX - hs * 0.05f,
                        (startY + endY) * 0.55f,
                        startX - hs * 0.18f,
                        startY,
                    )
                    close()
                }
                drawPath(rightDrip, color = Color(0xFFFDFBFB).copy(alpha = trailAlpha)) // color-allow: brilho ilustrativo
            }

            // 2) Poça branca na ponta inferior que alonga e pinga
            val tipY = cy + hs * 0.82f
            val stretch = kotlin.math.sin(drip * kotlin.math.PI).toFloat().coerceAtLeast(0f)
            val tipPool = Path().apply {
                moveTo(cx - hs * 0.36f, tipY - hs * 0.24f)
                quadraticTo(cx, tipY - hs * 0.02f, cx + hs * 0.36f, tipY - hs * 0.24f)
                cubicTo(
                    cx + hs * 0.24f,
                    tipY + hs * 0.08f,
                    cx + hs * 0.12f,
                    tipY + hs * (0.28f + stretch * 0.55f),
                    cx,
                    tipY + hs * (0.30f + stretch * 0.62f),
                )
                cubicTo(
                    cx - hs * 0.12f,
                    tipY + hs * (0.28f + stretch * 0.55f),
                    cx - hs * 0.24f,
                    tipY + hs * 0.08f,
                    cx - hs * 0.36f,
                    tipY - hs * 0.24f,
                )
                close()
            }
            drawPath(tipPool, color = Color(0xFFFAF7F8).copy(alpha = 0.92f)) // color-allow: brilho ilustrativo
        }
    }
}

@Composable
private fun HeroStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val ui = LocalBrioUi.current
    Column(modifier = modifier) {
        Text(
            text = label,
            fontFamily = ui,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = BrioPalette.InkMuted,
            maxLines = 1,
        )
        Text(
            text = value,
            fontFamily = ui,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = BrioPalette.InkDark,
            maxLines = 1,
        )
    }
}

/** Ícone de dica botânica exclusivo (traço fino 1.4dp, 24×24 normalizado). */
@Composable
fun AuraTipGlyph(
    id: String,
    tint: Color,
    size: Dp = 20.dp,
) {
    Canvas(modifier = Modifier.size(size)) {
        val w = size.toPx()
        val h = size.toPx()
        val s = w / 24f
        fun pt(x: Float, y: Float) = Offset(x * s, y * s)
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val p = Path()

        when (id) {
            "Chá morno" -> {
                p.moveTo(5f * s, 8f * s)
                p.lineTo(15f * s, 8f * s)
                p.lineTo(15f * s, 14f * s)
                p.quadraticTo(15f * s, 18f * s, 11f * s, 18f * s)
                p.lineTo(9f * s, 18f * s)
                p.quadraticTo(5f * s, 18f * s, 5f * s, 14f * s)
                p.close()
                p.moveTo(15f * s, 9f * s)
                p.lineTo(17.5f * s, 9f * s)
                p.quadraticTo(19.5f * s, 9f * s, 19.5f * s, 11f * s)
                p.quadraticTo(19.5f * s, 13f * s, 17.5f * s, 13f * s)
                p.lineTo(15f * s, 13f * s)
                drawPath(p, tint, style = stroke)
                drawLine(tint, pt(4f, 20f), pt(16f, 20f), stroke.width, StrokeCap.Round)
            }
            "Abacate" -> {
                p.moveTo(12f * s, 3f * s)
                p.cubicTo(8.5f * s, 3f * s, 6f * s, 9f * s, 6f * s, 14f * s)
                p.cubicTo(6f * s, 17.3f * s, 8.7f * s, 20f * s, 12f * s, 20f * s)
                p.cubicTo(15.3f * s, 20f * s, 18f * s, 17.3f * s, 18f * s, 14f * s)
                p.cubicTo(18f * s, 9f * s, 15.5f * s, 3f * s, 12f * s, 3f * s)
                p.close()
                drawPath(p, tint, style = stroke)
                drawCircle(tint, radius = 2.6f * s, center = pt(12f, 14.5f), style = stroke)
            }
            "Ômega 3" -> {
                p.moveTo(3f * s, 12f * s)
                p.cubicTo(6.5f * s, 7.5f * s, 12.5f * s, 7.5f * s, 17f * s, 12f * s)
                p.cubicTo(12.5f * s, 16.5f * s, 6.5f * s, 16.5f * s, 3f * s, 12f * s)
                p.close()
                p.moveTo(17f * s, 12f * s)
                p.lineTo(21f * s, 9f * s)
                p.lineTo(21f * s, 15f * s)
                p.close()
                drawPath(p, tint, style = stroke)
                drawCircle(tint, radius = 0.8f * s, center = pt(7.5f, 11.5f))
            }
            "Movimento" -> {
                drawCircle(tint, radius = 8f * s, center = pt(12f, 12f), style = stroke)
                p.moveTo(5.5f * s, 7.5f * s)
                p.quadraticTo(12f * s, 10f * s, 18.5f * s, 7.5f * s)
                p.moveTo(5.5f * s, 16.5f * s)
                p.quadraticTo(12f * s, 14f * s, 18.5f * s, 16.5f * s)
                p.moveTo(12f * s, 4f * s)
                p.lineTo(12f * s, 20f * s)
                drawPath(p, tint, style = stroke)
            }
            "Yoga" -> {
                drawCircle(tint, radius = 1.8f * s, center = pt(12f, 5.5f), style = stroke)
                p.moveTo(6f * s, 19f * s)
                p.lineTo(10f * s, 14f * s)
                p.lineTo(12f * s, 10f * s)
                p.lineTo(14f * s, 14f * s)
                p.lineTo(18f * s, 19f * s)
                p.moveTo(8f * s, 11f * s)
                p.lineTo(12f * s, 10f * s)
                p.lineTo(16f * s, 11f * s)
                drawPath(p, tint, style = stroke)
            }
            "Alongar" -> {
                drawCircle(tint, radius = 1.6f * s, center = pt(12f, 5f), style = stroke)
                p.moveTo(7f * s, 9f * s)
                p.quadraticTo(12f * s, 11f * s, 17f * s, 9f * s)
                p.moveTo(12f * s, 10f * s)
                p.lineTo(12f * s, 15f * s)
                p.lineTo(9f * s, 20f * s)
                p.moveTo(12f * s, 15f * s)
                p.lineTo(15f * s, 20f * s)
                drawPath(p, tint, style = stroke)
            }
            "Magnésio" -> {
                rotate(degrees = -35f, pivot = pt(12f, 12f)) {
                    drawRoundRect(
                        color = tint,
                        topLeft = pt(5f, 9f),
                        size = Size(14f * s, 6f * s),
                        cornerRadius = CornerRadius(3f * s, 3f * s),
                        style = stroke,
                    )
                    drawLine(tint, pt(9.5f, 9.5f), pt(14.5f, 14.5f), stroke.width, StrokeCap.Round)
                }
            }
            "Hidratar" -> {
                p.moveTo(12f * s, 3.5f * s)
                p.cubicTo(16f * s, 8.8f * s, 17.8f * s, 12.2f * s, 17.8f * s, 15.2f * s)
                p.cubicTo(17.8f * s, 18.4f * s, 15.2f * s, 21f * s, 12f * s, 21f * s)
                p.cubicTo(8.8f * s, 21f * s, 6.2f * s, 18.4f * s, 6.2f * s, 15.2f * s)
                p.cubicTo(6.2f * s, 12.2f * s, 8f * s, 8.8f * s, 12f * s, 3.5f * s)
                p.close()
                drawPath(p, tint, style = stroke)
            }
            "Autocuidado" -> {
                drawRoundRect(
                    color = tint,
                    topLeft = pt(6f, 7f),
                    size = Size(12f * s, 12f * s),
                    cornerRadius = CornerRadius(4f * s, 4f * s),
                    style = stroke,
                )
                p.moveTo(9f * s, 7f * s)
                p.lineTo(9f * s, 5f * s)
                p.lineTo(15f * s, 5f * s)
                p.lineTo(15f * s, 7f * s)
                p.moveTo(10f * s, 15.5f * s)
                p.cubicTo(11f * s, 16.3f * s, 13f * s, 16.3f * s, 14f * s, 15.5f * s)
                drawPath(p, tint, style = stroke)
                drawLine(tint, pt(9.5f, 12f), pt(11f, 12f), stroke.width, StrokeCap.Round)
                drawLine(tint, pt(13f, 12f), pt(14.5f, 12f), stroke.width, StrokeCap.Round)
            }
            "Caminhada" -> {
                drawCircle(tint, radius = 1.6f * s, center = pt(13f, 5f), style = stroke)
                p.moveTo(10f * s, 19f * s)
                p.lineTo(12f * s, 14f * s)
                p.lineTo(14f * s, 10f * s)
                p.lineTo(11f * s, 9f * s)
                p.lineTo(9f * s, 12f * s)
                p.moveTo(14f * s, 14f * s)
                p.lineTo(16.5f * s, 19f * s)
                drawPath(p, tint, style = stroke)
            }
            "Encontro" -> {
                p.moveTo(12f * s, 19f * s)
                p.cubicTo(7f * s, 15.2f * s, 5.5f * s, 11.5f * s, 7.5f * s, 9.2f * s)
                p.cubicTo(9f * s, 7.5f * s, 11f * s, 8.3f * s, 12f * s, 9.8f * s)
                p.cubicTo(13f * s, 8.3f * s, 15f * s, 7.5f * s, 16.5f * s, 9.2f * s)
                p.cubicTo(18.5f * s, 11.5f * s, 17f * s, 15.2f * s, 12f * s, 19f * s)
                p.close()
                drawPath(p, tint, style = stroke)
            }
            "Sono cedo" -> {
                p.moveTo(18f * s, 14.5f * s)
                p.cubicTo(16.5f * s, 16.8f * s, 14.1f * s, 17.9f * s, 11.7f * s, 17.4f * s)
                p.cubicTo(8.3f * s, 16.7f * s, 6.1f * s, 13.3f * s, 6.8f * s, 9.9f * s)
                p.cubicTo(7.3f * s, 7.5f * s, 8.9f * s, 5.6f * s, 11.1f * s, 4.7f * s)
                p.cubicTo(8.1f * s, 12.1f * s, 11.9f * s, 16.2f * s, 18f * s, 14.5f * s)
                p.close()
                drawPath(p, tint, style = stroke)
            }
            else -> {
                drawCircle(tint, radius = 7f * s, center = pt(12f, 12f), style = stroke)
            }
        }
    }
}

/**
 * Grade 4×3 "Dicas para hoje" — CSS .tips-grid / .tip-item
 * - Círculo 40dp, ícone 20dp stroke 1.4
 * - Ativo âmbar: bg #D88B30, ícone branco, sombra 0 6px 16px rgba(216,139,48,.35)
 * - Halo (Encontro): bg rgba(242,206,160,.42) + anel 0 0 0 4px rgba(242,206,160,.18)
 * - Label 10sp/500 muted; ativo âmbar 700
 *
 * T14 — Diálogo silencioso do casal:
 * - Autoria: "titular" usa a cor da fase; "parceiro" usa azul sereno #4C8EDB com selo "por ele".
 * - Cancelamento: ritual da titular desmarcado pelo parceiro ganha tremor horizontal + desbotamento
 *   e selo "Cancelado por ele"; a titular vê cadeado ao tocar num ritual indicado pelo parceiro.
 * - Contador de ajustes (restam N) exibido apenas na visão do parceiro.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BotanicalTips4x3Grid(
    activeTips: Set<String>,
    onToggleTip: (String) -> Unit,
    modifier: Modifier = Modifier,
    ritualAuthors: Map<String, String> = emptyMap(),
    ritualCancelled: Map<String, Boolean> = emptyMap(),
    currentRole: String = "titular",
    partnerAdjustmentsRemaining: Int? = null,
    celebrateEntranceOnOpen: Boolean = false,
    lockOwnedByPartner: Boolean = true,
) {
    val ui = LocalBrioUi.current
    val phaseColors = LocalBrioPhaseColors.current

    // Cor do parceiro — azul sereno / âmbar escuro (independente da fase)
    val partnerAccent = BrioPalette.AccentTeal
    val partnerInk = BrioPalette.AccentTealInk

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth(),
    ) {
        // Aviso do diálogo para a visão do parceiro (T14)
        if (currentRole == "parceiro") {
            val herSuggestions = activeTips.filter { ritualAuthors[it] == "titular" }
            if (herSuggestions.isNotEmpty() || partnerAdjustmentsRemaining != null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                ) {
                    if (herSuggestions.isNotEmpty()) {
                        Text(
                            text = "Sugestões de carinho hoje: ${herSuggestions.joinToString(" · ")}",
                            fontFamily = ui,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = partnerInk,
                            textAlign = TextAlign.Center,
                        )
                    }
                    if (partnerAdjustmentsRemaining != null) {
                        Text(
                            text = "Você pode ajustar com carinho até 2 dicas hoje (restam $partnerAdjustmentsRemaining)",
                            fontFamily = ui,
                            fontSize = 11.sp,
                            lineHeight = 12.sp,
                            color = BrioPalette.InkMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
        }

        AuraKicker(
            text = "Dicas e rituais para hoje",
            modifier = Modifier.padding(bottom = 10.dp),
        )

        val tipRows = AURA_DAILY_TIPS_12.chunked(4)
        tipRows.forEachIndexed { rowIndex, rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = if (rowIndex < tipRows.lastIndex) 10.dp else 0.dp),
            ) {
                rowItems.forEach { item ->
                    val isSelected = item.id in activeTips
                    val isHalo = isSelected && item.haloStyle
                    val isAmber = isSelected && !item.haloStyle
                    val author = ritualAuthors[item.id]
                    val isPartnerAuthored = author == "parceiro"
                    val isCancelled = ritualCancelled[item.id] == true
                    // Ritual ativo indicado pelo parceiro: cor dele + selo "por ele"
                    val isPartnerHighlighted = isSelected && isPartnerAuthored
                    // Titular não pode remover ritual do parceiro
                    val isLockedForTitular = lockOwnedByPartner && isPartnerAuthored && currentRole == "titular"
                    val interaction = remember { MutableInteractionSource() }

                    // Animação de entrada para rituais cancelados (tremor + desbotamento)
                    var celebrate by remember(item.id, celebrateEntranceOnOpen) { mutableStateOf(celebrateEntranceOnOpen && isCancelled) }
                    val enterProgress = remember { Animatable(1f) }
                    val shakeOffset = remember { Animatable(0f) }
                    LaunchedEffect(celebrate, item.id) {
                        if (celebrate) {
                            enterProgress.snapTo(1f)
                            enterProgress.animateTo(0f, animationSpec = tween(340))
                            shakeOffset.animateTo(8f, animationSpec = tween(70))
                            shakeOffset.animateTo(-8f, animationSpec = tween(70))
                            shakeOffset.animateTo(5f, animationSpec = tween(70))
                            shakeOffset.animateTo(0f, animationSpec = tween(90))
                            celebrate = false
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .iosSpringPress(interaction)
                            .graphicsLayer {
                                translationX = shakeOffset.value
                                alpha = 0.55f + 0.45f * enterProgress.value
                            }
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                onClick = {
                                    // Titular tocando num ritual do parceiro: aviso suave (sem pop-up)
                                    if (isLockedForTitular) {
                                        onToggleTip(item.id)
                                        return@clickable
                                    }
                                    onToggleTip(item.id)
                                },
                            )
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                    ) {
                        // CSS .tip-icon-circle: 40px; halo usa box-shadow 0 0 0 4px (sem layout)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .then(
                                    if (isHalo) {
                                        Modifier.drawBehind {
                                            drawCircle(
                                                color = BrioPalette.TipHaloRing,
                                                radius = 24.dp.toPx(),
                                            )
                                        }
                                    } else {
                                        Modifier
                                    },
                                )
                                .then(
                                    when {
                                        isPartnerHighlighted -> Modifier
                                            .background(partnerAccent.copy(alpha = 0.13f), CircleShape)
                                            .border(1.dp, partnerAccent.copy(alpha = 0.38f), CircleShape)
                                        isAmber -> Modifier
                                            .background(phaseColors.softAccent.copy(alpha = 0.14f), CircleShape)
                                            .border(1.dp, phaseColors.softAccent.copy(alpha = 0.34f), CircleShape)
                                        isHalo -> Modifier
                                            .background(phaseColors.container.copy(alpha = 0.72f), CircleShape)
                                            .border(1.dp, phaseColors.softAccent.copy(alpha = 0.20f), CircleShape)
                                        else -> Modifier
                                    },
                                ),
                        ) {
                            AuraTipGlyph(
                                id = item.id,
                                tint = when {
                                    isPartnerHighlighted -> partnerInk
                                    isAmber -> phaseColors.ink
                                    else -> BrioPalette.InkDark
                                },
                                size = 20.dp,
                            )
                            // Selo "por ele" — discreto, canto inferior direito
                            if (isPartnerHighlighted) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(13.dp)
                                        .background(partnerAccent, CircleShape),
                                ) {
                                    Text(
                                        text = "♥",
                                        fontFamily = ui,
                                        fontSize = 7.5.sp,
                                        color = LocalBrioPhaseColors.current.onPrimary,
                                        maxLines = 1,
                                    )
                                }
                            }
                            // Cadeado para a titular tocar sem remover
                            if (isLockedForTitular) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(14.dp)
                                        .background(LocalBrioSurfaces.current.surfaceElevated.copy(alpha = 0.88f), CircleShape)
                                        .border(0.5.dp, partnerAccent.copy(alpha = 0.4f), CircleShape),
                                ) {
                                    AuraTipGlyph(
                                        id = "Magnésio",
                                        tint = partnerInk,
                                        size = 8.dp,
                                    )
                                }
                            }
                        }
                        // Selo "ajustado com carinho" — desbotamento + selo discreto
                        if (isCancelled) {
                            Text(
                                text = "ajustado com carinho",
                                fontFamily = ui,
                                fontSize = 7.5.sp,
                                lineHeight = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = partnerInk.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                        }
                        Text(
                            text = item.id,
                            fontFamily = ui,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = when {
                                isPartnerHighlighted -> FontWeight.SemiBold
                                isAmber -> FontWeight.SemiBold
                                else -> FontWeight.Medium
                            },
                            color = when {
                                isPartnerHighlighted -> partnerInk
                                isAmber -> phaseColors.ink
                                else -> BrioPalette.InkMuted
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Ícone de emoji/expressão de humor em traço fino editorial (1.4dp, 24×24 normalizado),
 * no mesmo estilo visual dos ícones de dicas (`AuraTipGlyph`).
 */
@Composable
fun AuraMoodEmojiGlyph(
    moodKey: String,
    tint: Color,
    size: Dp = 20.dp,
) {
    Canvas(modifier = Modifier.size(size)) {
        val w = size.toPx()
        val h = size.toPx()
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun x(v: Float) = w * (v / 24f)
        fun y(v: Float) = h * (v / 24f)

        // Contorno circular suave do rosto
        drawCircle(
            color = tint,
            radius = x(9.2f),
            center = Offset(x(12f), y(12f)),
            style = stroke,
        )

        when (moodKey) {
            "calma" -> {
                // Olhos fechados serenos + sorriso leve
                drawPath(
                    Path().apply {
                        moveTo(x(7.4f), y(10.5f)); quadraticTo(x(9f), y(12f), x(10.5f), y(10.5f))
                        moveTo(x(13.5f), y(10.5f)); quadraticTo(x(15f), y(12f), x(16.6f), y(10.5f))
                    },
                    tint,
                    style = stroke,
                )
                drawPath(
                    Path().apply { moveTo(x(9.2f), y(15.2f)); quadraticTo(x(12f), y(17.2f), x(14.8f), y(15.2f)) },
                    tint,
                    style = stroke,
                )
            }
            "feliz" -> {
                // Olhos alegres em arco + sorriso amplo
                drawPath(
                    Path().apply {
                        moveTo(x(7.5f), y(10.8f)); quadraticTo(x(9f), y(8.8f), x(10.5f), y(10.8f))
                        moveTo(x(13.5f), y(10.8f)); quadraticTo(x(15f), y(8.8f), x(16.5f), y(10.8f))
                        moveTo(x(8f), y(14.5f)); quadraticTo(x(12f), y(18.2f), x(16f), y(14.5f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "sociavel" -> {
                // Olhos abertos alegres + sorriso aberto em D
                drawCircle(tint, radius = x(0.95f), center = Offset(x(9f), y(10.2f)))
                drawCircle(tint, radius = x(0.95f), center = Offset(x(15f), y(10.2f)))
                drawPath(
                    Path().apply {
                        moveTo(x(8.2f), y(14.2f))
                        lineTo(x(15.8f), y(14.2f))
                        quadraticTo(x(12f), y(19f), x(8.2f), y(14.2f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "grata" -> {
                // Coraçõezinhos nos olhos + sorriso sereno
                drawPath(
                    Path().apply {
                        moveTo(x(9f), y(11.4f))
                        cubicTo(x(7.5f), y(10.2f), x(7.7f), y(8.6f), x(9f), y(9.6f))
                        cubicTo(x(10.3f), y(8.6f), x(10.5f), y(10.2f), x(9f), y(11.4f))
                        moveTo(x(15f), y(11.4f))
                        cubicTo(x(13.5f), y(10.2f), x(13.7f), y(8.6f), x(15f), y(9.6f))
                        cubicTo(x(16.3f), y(8.6f), x(16.5f), y(10.2f), x(15f), y(11.4f))
                    },
                    tint,
                    style = stroke,
                )
                drawPath(
                    Path().apply { moveTo(x(8.8f), y(15f)); quadraticTo(x(12f), y(17.6f), x(15.2f), y(15f)) },
                    tint,
                    style = stroke,
                )
            }
            "carente" -> {
                // Olhos ternos + coraçãozinho flutuante na bochecha + sorriso suave
                drawCircle(tint, radius = x(0.95f), center = Offset(x(8.8f), y(10.2f)))
                drawCircle(tint, radius = x(0.95f), center = Offset(x(15.2f), y(10.2f)))
                drawPath(
                    Path().apply {
                        moveTo(x(9.2f), y(14.8f)); quadraticTo(x(12f), y(16.8f), x(14.8f), y(14.8f))
                        moveTo(x(17.2f), y(14.6f))
                        cubicTo(x(16.3f), y(13.8f), x(16.4f), y(12.8f), x(17.2f), y(13.4f))
                        cubicTo(x(18f), y(12.8f), x(18.1f), y(13.8f), x(17.2f), y(14.6f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "confiante" -> {
                // Óculos escuros estilosos + meio sorriso
                drawPath(
                    Path().apply {
                        moveTo(x(6.8f), y(9.5f)); lineTo(x(10.8f), y(9.5f)); lineTo(x(10.4f), y(12f)); lineTo(x(7.2f), y(12f)); close()
                        moveTo(x(13.2f), y(9.5f)); lineTo(x(17.2f), y(9.5f)); lineTo(x(16.8f), y(12f)); lineTo(x(13.6f), y(12f)); close()
                        moveTo(x(10.8f), y(10.1f)); lineTo(x(13.2f), y(10.1f))
                        moveTo(x(9f), y(15.4f)); quadraticTo(x(12.5f), y(17f), x(15.2f), y(14.3f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "focada" -> {
                // Sobrancelhas retas concentradas + boca reta firme
                drawPath(
                    Path().apply {
                        moveTo(x(7.2f), y(9.2f)); lineTo(x(10.8f), y(9.6f))
                        moveTo(x(16.8f), y(9.2f)); lineTo(x(13.2f), y(9.6f))
                        moveTo(x(9.4f), y(15.4f)); lineTo(x(14.6f), y(15.4f))
                    },
                    tint,
                    style = stroke,
                )
                drawCircle(tint, radius = x(0.9f), center = Offset(x(9f), y(11.3f)))
                drawCircle(tint, radius = x(0.9f), center = Offset(x(15f), y(11.3f)))
            }
            "energizada" -> {
                // Estrelinhas nos olhos + sorriso radiante
                drawPath(
                    Path().apply {
                        moveTo(x(9f), y(8.4f)); lineTo(x(9f), y(11.6f))
                        moveTo(x(7.4f), y(10f)); lineTo(x(10.6f), y(10f))
                        moveTo(x(15f), y(8.4f)); lineTo(x(15f), y(11.6f))
                        moveTo(x(13.4f), y(10f)); lineTo(x(16.6f), y(10f))
                        moveTo(x(8.2f), y(14.4f)); quadraticTo(x(12f), y(18f), x(15.8f), y(14.4f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "criativa" -> {
                // Piscadinha inspirada + brilho na lateral + sorriso leve
                drawPath(
                    Path().apply {
                        moveTo(x(7.4f), y(10.2f)); quadraticTo(x(9f), y(8.6f), x(10.6f), y(10.2f))
                        moveTo(x(9f), y(14.8f)); quadraticTo(x(12f), y(17.2f), x(15f), y(14.8f))
                        moveTo(x(17.5f), y(6.2f)); lineTo(x(17.5f), y(8.4f))
                        moveTo(x(16.4f), y(7.3f)); lineTo(x(18.6f), y(7.3f))
                    },
                    tint,
                    style = stroke,
                )
                drawCircle(tint, radius = x(0.95f), center = Offset(x(15f), y(10.3f)))
            }
            "empolgada" -> {
                // Olhos em arco para cima + boca aberta animada
                drawPath(
                    Path().apply {
                        moveTo(x(7.4f), y(10.6f)); quadraticTo(x(9f), y(8.2f), x(10.6f), y(10.6f))
                        moveTo(x(13.4f), y(10.6f)); quadraticTo(x(15f), y(8.2f), x(16.6f), y(10.6f))
                        moveTo(x(8.6f), y(14f)); lineTo(x(15.4f), y(14f))
                        quadraticTo(x(12f), y(18.8f), x(8.6f), y(14f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "sensivel" -> {
                // Olhos grandes suaves + gotinha de emoção + boca delicada
                drawCircle(tint, radius = x(1f), center = Offset(x(9f), y(10.4f)))
                drawCircle(tint, radius = x(1f), center = Offset(x(15f), y(10.4f)))
                drawPath(
                    Path().apply {
                        moveTo(x(7.4f), y(8.4f)); quadraticTo(x(8.8f), y(7.6f), x(10.2f), y(8.2f))
                        moveTo(x(16.6f), y(8.4f)); quadraticTo(x(15.2f), y(7.6f), x(13.8f), y(8.2f))
                        moveTo(x(9.4f), y(16f)); quadraticTo(x(12f), y(14.6f), x(14.6f), y(16f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "emotiva" -> {
                // Olhos marejados (círculo com brilho) + lágrimazinha + sorriso emocionado
                drawCircle(tint, radius = x(1.2f), center = Offset(x(9f), y(10.2f)), style = stroke)
                drawCircle(tint, radius = x(1.2f), center = Offset(x(15f), y(10.2f)), style = stroke)
                drawPath(
                    Path().apply {
                        moveTo(x(15.8f), y(12.2f)); lineTo(x(16.2f), y(13.8f))
                        moveTo(x(9.2f), y(15f)); quadraticTo(x(12f), y(16.8f), x(14.8f), y(15f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "vulneravel" -> {
                // Olhos baixos + sobrancelhas caídas + boca pequena curvada
                drawPath(
                    Path().apply {
                        moveTo(x(7.4f), y(10.4f)); quadraticTo(x(9f), y(11.6f), x(10.4f), y(10.4f))
                        moveTo(x(13.6f), y(10.4f)); quadraticTo(x(15f), y(11.6f), x(16.6f), y(10.4f))
                        moveTo(x(9.8f), y(15.8f)); quadraticTo(x(12f), y(14.4f), x(14.2f), y(15.8f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "introspectiva" -> {
                // Olhar para cima pensativo + mãozinha/traço no queixo
                drawCircle(tint, radius = x(0.95f), center = Offset(x(9.4f), y(9.6f)))
                drawCircle(tint, radius = x(0.95f), center = Offset(x(15.2f), y(9.6f)))
                drawPath(
                    Path().apply {
                        moveTo(x(9.4f), y(15.2f)); quadraticTo(x(12f), y(15.6f), x(14.4f), y(14.8f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "nostalgica" -> {
                // Olhos suaves inclinados + meio sorriso melancólico
                drawPath(
                    Path().apply {
                        moveTo(x(7.5f), y(10.2f)); quadraticTo(x(9f), y(9.4f), x(10.4f), y(10.2f))
                        moveTo(x(13.6f), y(10.2f)); quadraticTo(x(15f), y(9.4f), x(16.5f), y(10.2f))
                        moveTo(x(9.2f), y(15.4f)); quadraticTo(x(12f), y(16.4f), x(14.6f), y(14.8f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "irritada" -> {
                // Sobrancelhas franzidas + boca tensa invertida
                drawPath(
                    Path().apply {
                        moveTo(x(7.4f), y(8.4f)); lineTo(x(10.6f), y(9.8f))
                        moveTo(x(16.6f), y(8.4f)); lineTo(x(13.4f), y(9.8f))
                    },
                    tint,
                    style = stroke,
                )
                drawCircle(tint, radius = x(0.85f), center = Offset(x(9f), y(11.3f)))
                drawCircle(tint, radius = x(0.85f), center = Offset(x(15f), y(11.3f)))
                drawPath(
                    Path().apply { moveTo(x(9f), y(16.2f)); quadraticTo(x(12f), y(14.5f), x(15f), y(16.2f)) },
                    tint,
                    style = stroke,
                )
            }
            "impaciente" -> {
                // Sobrancelhas inclinadas + sopro de ar lateral
                drawPath(
                    Path().apply {
                        moveTo(x(7.4f), y(8.8f)); lineTo(x(10.6f), y(9.8f))
                        moveTo(x(16.6f), y(8.8f)); lineTo(x(13.4f), y(9.8f))
                        moveTo(x(10f), y(15.4f)); lineTo(x(14.6f), y(15.4f))
                        moveTo(x(15.2f), y(15.4f)); quadraticTo(x(17f), y(15.2f), x(17.8f), y(14.2f))
                    },
                    tint,
                    style = stroke,
                )
                drawCircle(tint, radius = x(0.85f), center = Offset(x(9f), y(11.2f)))
                drawCircle(tint, radius = x(0.85f), center = Offset(x(15f), y(11.2f)))
            }
            "ansiosa" -> {
                // Olhos arregalados + boca ondulada + gotinha de suor
                drawCircle(tint, radius = x(1.2f), center = Offset(x(8.8f), y(10.2f)), style = stroke)
                drawCircle(tint, radius = x(1.2f), center = Offset(x(15.2f), y(10.2f)), style = stroke)
                drawPath(
                    Path().apply {
                        moveTo(x(8f), y(15.6f))
                        quadraticTo(x(9.5f), y(14.4f), x(11f), y(15.6f))
                        quadraticTo(x(12.5f), y(16.8f), x(14f), y(15.6f))
                        quadraticTo(x(15f), y(14.8f), x(16f), y(15.6f))
                        moveTo(x(17.6f), y(7.6f)); lineTo(x(18.2f), y(9.4f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "sobrecarregada" -> {
                // Olhos em X / tontura + boca em O
                drawPath(
                    Path().apply {
                        moveTo(x(7.8f), y(9.2f)); lineTo(x(10.2f), y(11.6f))
                        moveTo(x(10.2f), y(9.2f)); lineTo(x(7.8f), y(11.6f))
                        moveTo(x(13.8f), y(9.2f)); lineTo(x(16.2f), y(11.6f))
                        moveTo(x(16.2f), y(9.2f)); lineTo(x(13.8f), y(11.6f))
                    },
                    tint,
                    style = stroke,
                )
                drawCircle(tint, radius = x(1.5f), center = Offset(x(12f), y(15.6f)), style = stroke)
            }
            "triste" -> {
                // Olhos caídos + lágrima + arco invertido
                drawCircle(tint, radius = x(0.9f), center = Offset(x(9f), y(10.8f)))
                drawCircle(tint, radius = x(0.9f), center = Offset(x(15f), y(10.8f)))
                drawPath(
                    Path().apply {
                        moveTo(x(8.6f), y(12.2f)); lineTo(x(8.4f), y(13.9f))
                        moveTo(x(8.8f), y(16.4f)); quadraticTo(x(12f), y(13.8f), x(15.2f), y(16.4f))
                    },
                    tint,
                    style = stroke,
                )
            }
            else -> {
                // Desmotivada: olhos semicerrados retos + boca reta caída
                drawPath(
                    Path().apply {
                        moveTo(x(7.5f), y(10.5f)); lineTo(x(10.5f), y(10.5f))
                        moveTo(x(13.5f), y(10.5f)); lineTo(x(16.5f), y(10.5f))
                        moveTo(x(9.2f), y(15.6f)); quadraticTo(x(12f), y(14.8f), x(14.8f), y(15.8f))
                    },
                    tint,
                    style = stroke,
                )
            }
        }
    }
}

/**
 * Grade de 4 colunas para seleção de humor com ícones de emoji em traço fino (mesmo estilo
 * de `BotanicalTips4x3Grid`, sem o card redondo branco).
 */
@Composable
fun MoodEmoji4ColumnGrid(
    options: List<MoodOptionSpec>,
    selectedKeys: Collection<String>,
    onToggle: (String) -> Unit,
    accent: Color = BrioPalette.AccentAmber,
    modifier: Modifier = Modifier,
) {
    val ui = LocalBrioUi.current
    val phaseColors = LocalBrioPhaseColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth(),
    ) {
        val rows = options.chunked(4)
        rows.forEachIndexed { rowIndex, rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = if (rowIndex < rows.lastIndex) 8.dp else 0.dp),
            ) {
                rowItems.forEach { opt ->
                    val isSelected = opt.key in selectedKeys
                    val interaction = remember { MutableInteractionSource() }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .iosSpringPress(interaction)
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                role = Role.Checkbox,
                                onClick = { onToggle(opt.key) },
                            )
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .then(
                                    if (isSelected) {
                                        Modifier
                                            .background(accent.copy(alpha = 0.14f), CircleShape)
                                            .border(1.dp, accent.copy(alpha = 0.34f), CircleShape)
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            AuraMoodEmojiGlyph(
                                moodKey = opt.key,
                                tint = if (isSelected) accent else BrioPalette.InkDark,
                                size = 21.dp,
                            )
                        }
                        Text(
                            text = opt.labelPtBr,
                            fontFamily = ui,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) BrioPalette.InkDark else BrioPalette.InkMuted, // accent puro ficava abaixo de 4.5:1
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                        )
                    }
                }
                repeat(4 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Ícone de emoji/expressão para sintomas em traço fino editorial (1.4dp, 24×24),
 * incluindo o sintoma "safada" com chifrinhos travessos, piscadinha e sorriso malicioso.
 */
@Composable
fun AuraSymptomEmojiGlyph(
    symptomKey: String,
    tint: Color,
    size: Dp = 20.dp,
) {
    Canvas(modifier = Modifier.size(size)) {
        val w = size.toPx()
        val h = size.toPx()
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun x(v: Float) = w * (v / 24f)
        fun y(v: Float) = h * (v / 24f)

        // Contorno do rosto
        drawCircle(
            color = tint,
            radius = x(8.6f),
            center = Offset(x(12f), y(12.6f)),
            style = stroke,
        )

        when (symptomKey) {
            "safada" -> {
                // Chifrinhos travessos no topo + piscadinha + sobrancelha erguida + sorriso malicioso
                drawPath(
                    Path().apply {
                        // Chifrinhos
                        moveTo(x(6.8f), y(6.4f)); quadraticTo(x(5.6f), y(3.2f), x(8.4f), y(4.6f))
                        moveTo(x(17.2f), y(6.4f)); quadraticTo(x(18.4f), y(3.2f), x(15.6f), y(4.6f))
                        // Olho esquerdo piscando em arco + sobrancelha maliciosa
                        moveTo(x(7.4f), y(11.4f)); quadraticTo(x(9f), y(9.8f), x(10.6f), y(11.4f))
                        // Sobrancelha direita erguida
                        moveTo(x(13.4f), y(9.4f)); quadraticTo(x(15f), y(8.2f), x(16.6f), y(9.2f))
                        // Sorriso ladino / malicioso assimétrico
                        moveTo(x(8.6f), y(15.6f)); quadraticTo(x(12.8f), y(17.8f), x(16f), y(14.2f))
                    },
                    tint,
                    style = stroke,
                )
                drawCircle(tint, radius = x(0.95f), center = Offset(x(15f), y(11.4f)))
            }
            "energia_alta" -> {
                // Estrelinhas nos olhos + sorriso vibrante
                drawPath(
                    Path().apply {
                        moveTo(x(9f), y(9.2f)); lineTo(x(9f), y(12.2f))
                        moveTo(x(7.5f), y(10.7f)); lineTo(x(10.5f), y(10.7f))
                        moveTo(x(15f), y(9.2f)); lineTo(x(15f), y(12.2f))
                        moveTo(x(13.5f), y(10.7f)); lineTo(x(16.5f), y(10.7f))
                        moveTo(x(8.6f), y(15.2f)); quadraticTo(x(12f), y(18.2f), x(15.4f), y(15.2f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "cansaco", "sonolencia" -> {
                // Olhos fechados caídos + "z" sutil + boca bocejo
                drawPath(
                    Path().apply {
                        moveTo(x(7.4f), y(11.2f)); quadraticTo(x(9f), y(12.4f), x(10.6f), y(11.2f))
                        moveTo(x(13.4f), y(11.2f)); quadraticTo(x(15f), y(12.4f), x(16.6f), y(11.2f))
                    },
                    tint,
                    style = stroke,
                )
                drawCircle(tint, radius = x(1.3f), center = Offset(x(12f), y(16f)), style = stroke)
            }
            "inchaco" -> {
                // Bochechas cheias + boca pequena soprada
                drawCircle(tint, radius = x(0.9f), center = Offset(x(9f), y(11.2f)))
                drawCircle(tint, radius = x(0.9f), center = Offset(x(15f), y(11.2f)))
                drawPath(
                    Path().apply {
                        moveTo(x(7f), y(14.4f)); quadraticTo(x(5.8f), y(15.4f), x(7.4f), y(16.2f))
                        moveTo(x(17f), y(14.4f)); quadraticTo(x(18.2f), y(15.4f), x(16.6f), y(16.2f))
                        moveTo(x(10.4f), y(15.6f)); lineTo(x(13.6f), y(15.6f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "dor_ovulatoria", "tensao_muscular" -> {
                // Olhos apertados (><) + boca serrada
                drawPath(
                    Path().apply {
                        moveTo(x(7.6f), y(9.8f)); lineTo(x(10.2f), y(11.2f)); lineTo(x(7.6f), y(12.6f))
                        moveTo(x(16.4f), y(9.8f)); lineTo(x(13.8f), y(11.2f)); lineTo(x(16.4f), y(12.6f))
                        moveTo(x(9f), y(16f)); quadraticTo(x(12f), y(14.6f), x(15f), y(16f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "ondas_calor" -> {
                // Rosto corado com gotinha + boca aberta aliviada
                drawCircle(tint, radius = x(0.9f), center = Offset(x(9f), y(11f)))
                drawCircle(tint, radius = x(0.9f), center = Offset(x(15f), y(11f)))
                drawPath(
                    Path().apply {
                        moveTo(x(17.8f), y(7.8f)); lineTo(x(18.4f), y(9.8f))
                        moveTo(x(9.4f), y(15.8f)); quadraticTo(x(12f), y(14.2f), x(14.6f), y(15.8f))
                    },
                    tint,
                    style = stroke,
                )
            }
            "tontura", "nevoa_mental" -> {
                // Olhos em espiral / tontura + boca ondulada
                drawCircle(tint, radius = x(1.4f), center = Offset(x(8.8f), y(11f)), style = stroke)
                drawCircle(tint, radius = x(1.4f), center = Offset(x(15.2f), y(11f)), style = stroke)
                drawPath(
                    Path().apply {
                        moveTo(x(8.8f), y(15.8f)); quadraticTo(x(10.4f), y(14.8f), x(12f), y(15.8f))
                        quadraticTo(x(13.6f), y(16.8f), x(15.2f), y(15.8f))
                    },
                    tint,
                    style = stroke,
                )
            }
            else -> {
                // Pele glow / muco / outros: sorriso sereno suave
                drawCircle(tint, radius = x(0.9f), center = Offset(x(9f), y(11f)))
                drawCircle(tint, radius = x(0.9f), center = Offset(x(15f), y(11f)))
                drawPath(
                    Path().apply { moveTo(x(9.2f), y(15.2f)); quadraticTo(x(12f), y(17f), x(14.8f), y(15.2f)) },
                    tint,
                    style = stroke,
                )
            }
        }
    }
}

/**
 * Grade de 4 colunas para seleção de sintomas com ícones de emoji em traço fino (mesmo estilo
 * das dicas e humores, sem pílulas brancas).
 */
@Composable
fun SymptomEmoji4ColumnGrid(
    options: List<SymptomOptionSpec>,
    selectedKeys: Collection<String>,
    onToggle: (String) -> Unit,
    accent: Color = BrioPalette.AccentCoral,
    modifier: Modifier = Modifier,
) {
    val ui = LocalBrioUi.current
    val phaseColors = LocalBrioPhaseColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth(),
    ) {
        val rows = options.chunked(4)
        rows.forEachIndexed { rowIndex, rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = if (rowIndex < rows.lastIndex) 8.dp else 0.dp),
            ) {
                rowItems.forEach { opt ->
                    val isSelected = opt.key in selectedKeys
                    val interaction = remember { MutableInteractionSource() }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .iosSpringPress(interaction)
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                role = Role.Checkbox,
                                onClick = { onToggle(opt.key) },
                            )
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .then(
                                    if (isSelected) {
                                        Modifier
                                            .background(accent.copy(alpha = 0.14f), CircleShape)
                                            .border(1.dp, accent.copy(alpha = 0.34f), CircleShape)
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            AuraSymptomEmojiGlyph(
                                symptomKey = opt.key,
                                tint = if (isSelected) accent else BrioPalette.InkDark,
                                size = 21.dp,
                            )
                        }
                        Text(
                            text = opt.labelPtBr,
                            fontFamily = ui,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) BrioPalette.InkDark else BrioPalette.InkMuted, // accent puro ficava abaixo de 4.5:1
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                        )
                    }
                }
                repeat(4 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}


/**
 * RF21: Spline hormonal de dupla trajetória (1:1 com Artboard 04 "Meu Corpo — Níveis hormonais"
 * de `design-system/aura-flo/aura_flo_design_system_h_brido_1.html`): trajetória completa translúcida (0.18) + trajetória
 * ativa vibrante até `activeDay` + ponto circular com borda branca em `activeDay`.
 */
@Composable
fun HormoneCurveCanvas(
    points: List<TypicalHormonePoint>,
    activeDay: Int = 18,
    filter: HormoneSeriesFilter = HormoneSeriesFilter.ALL,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalBrioColors.current
    val surfaces = LocalBrioSurfaces.current
    val dotHaloColor = surfaces.surfaceCard
    val baselineColor = semantic.subtleBorder
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        reveal.animateTo(1f, tween(durationMillis = 2000, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)))
    }
    val animDay by animateFloatAsState(
        targetValue = activeDay.coerceIn(1, 28).toFloat(),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessVeryLow),
        label = "hormoneCanvasDay",
    )

    Canvas(
        modifier = modifier.semantics {
            contentDescription =
                "Gráfico educativo de curvas típicas não medidas de estrogênio, progesterona, testosterona, LH e FSH ao longo de 28 dias. Dia selecionado: $activeDay."
        },
    ) {
        if (points.size < 2) return@Canvas
        val w = size.width
        val h = size.height
        val padX = 10.dp.toPx()
        val padY = 14.dp.toPx()
        val usableW = (w - 2 * padX).coerceAtLeast(1f)
        val usableH = (h - 2 * padY).coerceAtLeast(1f)
        val clampedDay = 1f + (animDay - 1f) * reveal.value
        val maxDrawDay = 1f + 27f * reveal.value

        drawLine(
            color = baselineColor,
            start = Offset(padX, h - padY),
            end = Offset(w - padX, h - padY),
            strokeWidth = 1.dp.toPx(),
        )

        val markerX = padX + ((clampedDay - 1f) / 27f) * usableW
        drawLine(
            color = baselineColor,
            start = Offset(markerX, padY * 0.5f),
            end = Offset(markerX, h - padY),
            strokeWidth = 1.2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f),
        )

        fun interpValue(dayFloat: Float, selector: (TypicalHormonePoint) -> Int): Float {
            val lower = points.lastOrNull { it.cycleDay <= dayFloat } ?: points.first()
            val upper = points.firstOrNull { it.cycleDay >= dayFloat } ?: points.last()
            if (lower.cycleDay == upper.cycleDay) return selector(lower).toFloat()
            val t = (dayFloat - lower.cycleDay) / (upper.cycleDay - lower.cycleDay).toFloat()
            return selector(lower) + (selector(upper) - selector(lower)) * t
        }

        fun drawDualTrajectory(
            seriesFilter: HormoneSeriesFilter,
            selector: (TypicalHormonePoint) -> Int,
            color: Color,
            dashed: Boolean,
        ) {
            val isFocused = filter == HormoneSeriesFilter.ALL || filter == seriesFilter
            val fadeAlpha = if (isFocused) 0.18f else 0.05f
            val activeAlpha = if (isFocused) 1f else 0.14f
            val dashEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f) else null

            val fullPath = Path()
            val activePath = Path()
            val totalSamples = 54
            for (step in 0..totalSamples) {
                val d = 1f + (step / totalSamples.toFloat()) * 27f
                val x = padX + ((d - 1f) / 27f) * usableW
                val y = (h - padY) - (interpValue(d, selector).coerceIn(0f, 100f) / 100f) * usableH
                if (d <= maxDrawDay + 0.05f) {
                    if (step == 0) fullPath.moveTo(x, y) else fullPath.lineTo(x, y)
                }
                if (d <= clampedDay + 0.05f) {
                    if (step == 0) activePath.moveTo(x, y) else activePath.lineTo(x, y)
                }
            }

            drawPath(
                path = fullPath,
                color = color.copy(alpha = fadeAlpha),
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, pathEffect = dashEffect),
            )
            drawPath(
                path = activePath,
                color = color.copy(alpha = activeAlpha),
                style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round, pathEffect = dashEffect),
            )

            val dotY = (h - padY) - (interpValue(clampedDay, selector).coerceIn(0f, 100f) / 100f) * usableH
            drawCircle(
                color = dotHaloColor.copy(alpha = activeAlpha),
                radius = 5.6.dp.toPx(),
                center = Offset(markerX, dotY),
            )
            drawCircle(
                color = color.copy(alpha = activeAlpha),
                radius = 4.2.dp.toPx(),
                center = Offset(markerX, dotY),
            )
        }

        drawDualTrajectory(HormoneSeriesFilter.ESTROGEN, { it.estrogen }, BrioPalette.HormoneEstrogen, dashed = false)
        drawDualTrajectory(HormoneSeriesFilter.PROGESTERONE, { it.progesterone }, BrioPalette.HormoneProgesterone, dashed = false)
        drawDualTrajectory(HormoneSeriesFilter.TESTOSTERONE, { it.testosterone }, BrioPalette.HormoneTestosterone, dashed = false)
        drawDualTrajectory(HormoneSeriesFilter.LH, { it.lh }, BrioPalette.AccentCoralInk, dashed = true)
        drawDualTrajectory(HormoneSeriesFilter.FSH, { it.fsh }, BrioPalette.AccentTealInk, dashed = true)
    }
}

/**
 * Ilustração editorial em traço fino (1.6dp) no estilo Aura × Flo:
 * mulher serena e feliz em perfil com coque, mão repousando com carinho sobre o ventre
 * e coração rosado pulsando suavemente ao abrir na janela menstrual.
 */
@Composable
fun AuraSereneWomanHeartIllustration(
    accent: Color = BrioPalette.PhaseMenstrual,
    size: Dp = 116.dp,
) {
    val infinite = rememberInfiniteTransition(label = "womanHeartBeat")
    val heartScale by infinite.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "heartScale",
    )
    val floatY by infinite.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "womanFloat",
    )

    Canvas(
        modifier = Modifier
            .size(size)
            .graphicsLayer { translationY = floatY.dp.toPx() },
    ) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val ink = BrioPalette.InkDark
        fun x(v: Float) = w * (v / 100f)
        fun y(v: Float) = h * (v / 100f)

        // Aura rosada suave atrás da silhueta
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(x(52f), y(54f)),
                radius = x(46f),
            ),
            radius = x(46f),
            center = Offset(x(52f), y(54f)),
        )

        // Coque e cabelo suave
        drawCircle(
            color = ink,
            radius = x(7.5f),
            center = Offset(x(40f), y(15f)),
            style = stroke,
        )
        drawPath(
            Path().apply {
                moveTo(x(37f), y(22f))
                cubicTo(x(31f), y(26f), x(32f), y(37f), x(40f), y(40f))
                moveTo(x(41f), y(21f))
                cubicTo(x(53f), y(20f), x(58f), y(29f), x(55f), y(38f))
            },
            color = ink,
            style = stroke,
        )

        // Rosto sereno em perfil + olhinho fechado sorrindo + sorriso leve
        drawPath(
            Path().apply {
                moveTo(x(55f), y(28f))
                lineTo(x(57.5f), y(32.5f))
                quadraticTo(x(56f), y(35.5f), x(54.5f), y(39.5f))
                quadraticTo(x(51f), y(42.5f), x(45f), y(41.5f))
                // Olho feliz fechado
                moveTo(x(50f), y(31.5f))
                quadraticTo(x(52.2f), y(33f), x(54f), y(31.5f))
                // Sorriso sereno
                moveTo(x(51.5f), y(36.8f))
                quadraticTo(x(53.8f), y(37.6f), x(55.2f), y(36.4f))
            },
            color = ink,
            style = stroke,
        )

        // Ombro, braço carinhoso e curva suave do ventre
        drawPath(
            Path().apply {
                // Pescoço e costas
                moveTo(x(42f), y(41.5f))
                cubicTo(x(31f), y(48f), x(28f), y(68f), x(33f), y(88f))
                // Peito e curva do ventre
                moveTo(x(50f), y(42f))
                cubicTo(x(56f), y(47f), x(59f), y(53f), x(64f), y(57f))
                cubicTo(x(73f), y(64f), x(71f), y(80f), x(60f), y(88f))
                // Braço e mão repousando com carinho sobre a barriga
                moveTo(x(37f), y(52f))
                cubicTo(x(35f), y(64f), x(39f), y(75f), x(51f), y(77f))
                quadraticTo(x(55f), y(77.5f), x(57f), y(75.5f))
            },
            color = ink,
            style = stroke,
        )

        // Coração pulsante dentro do ventre
        val hx = x(58f)
        val hy = y(68f)
        val hs = x(6.8f) * heartScale
        val heartPath = Path().apply {
            moveTo(hx, hy + hs * 0.72f)
            cubicTo(hx - hs * 1.25f, hy - hs * 0.05f, hx - hs * 0.85f, hy - hs * 1.05f, hx, hy - hs * 0.35f)
            cubicTo(hx + hs * 0.85f, hy - hs * 1.05f, hx + hs * 1.25f, hy - hs * 0.05f, hx, hy + hs * 0.72f)
            close()
        }
        drawPath(heartPath, color = accent.copy(alpha = 0.24f))
        drawPath(heartPath, color = accent, style = stroke)
    }
}

/**
 * Emoji animado em traço fino para o check-in rápido de período menstrual (3 opções).
 */
@Composable
fun AuraAnimatedCheckInEmoji(
    key: String,
    label: String,
    selected: Boolean,
    accent: Color,
    phaseOffsetMs: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ui = LocalBrioUi.current
    val infinite = rememberInfiniteTransition(label = "checkInEmoji_$key")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200 + phaseOffsetMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "animPhase",
    )
    val interaction = remember { MutableInteractionSource() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
            .iosSpringPress(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 4.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .graphicsLayer {
                    translationY = (-2.5f + animPhase * 5f).dp.toPx()
                    rotationZ = if (key == "sensivel") -4f + animPhase * 8f else 0f
                    val s = if (selected) 1.08f else 0.96f + animPhase * 0.06f
                    scaleX = s
                    scaleY = s
                }
                .background(
                    color = if (selected) accent.copy(alpha = 0.16f) else BrioPalette.TipHaloBg.copy(alpha = 0.55f),
                    shape = CircleShape,
                )
                .border(
                    width = if (selected) 1.4.dp else 1.dp,
                    color = if (selected) accent.copy(alpha = 0.55f) else accent.copy(alpha = 0.18f),
                    shape = CircleShape,
                ),
        ) {
            if (key == "cansaco") {
                AuraSymptomEmojiGlyph(
                    symptomKey = "cansaco",
                    tint = if (selected) accent else BrioPalette.InkDark,
                    size = 23.dp,
                )
            } else {
                AuraMoodEmojiGlyph(
                    moodKey = key,
                    tint = if (selected) accent else BrioPalette.InkDark,
                    size = 23.dp,
                )
            }
        }
        Text(
            text = label,
            fontFamily = ui,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) BrioPalette.InkDark else BrioPalette.InkMuted,
            textAlign = TextAlign.Center,
        )
    }
}
