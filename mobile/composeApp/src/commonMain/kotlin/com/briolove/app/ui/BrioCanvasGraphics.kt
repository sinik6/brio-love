package com.briolove.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioUi
import com.briolove.shared.cycle.BrioGlyphKey
import com.briolove.shared.cycle.CalendarDayCell
import com.briolove.shared.cycle.CalendarDayMarker
import com.briolove.shared.cycle.ClinicalCycleTaxonomy
import com.briolove.shared.hormones.TypicalHormonePoint
import com.briolove.shared.prediction.CyclePhase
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
    pressedScale: Float = 0.95f,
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
 * Pill selecionável estilo iOS / Aura × Flo com ícone vetorial de traço fino (1.5dp).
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
        targetValue = if (selected) selectedContainer else Color.White,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pillBg",
    )
    val border by animateColorAsState(
        targetValue = if (selected) selectedAccent else Color(0x298A663A),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pillBorder",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) selectedAccent else BrioPalette.InkDark,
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
            val isFertile = cell != null && (
                CalendarDayMarker.FERTILE_WINDOW in cell.markers ||
                    CalendarDayMarker.ESTIMATED_OVULATION in cell.markers
                )
            val isToday = cell?.isToday == true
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
                    fontSize = 9.5.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrioPalette.InkMuted,
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(30.dp),
                ) {
                    if (isToday) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .shadow(
                                    elevation = 3.dp,
                                    shape = CircleShape,
                                    ambientColor = Color(0x248A663A),
                                    spotColor = Color(0x248A663A),
                                )
                                .background(Color.White, CircleShape),
                        )
                    }
                    if (isFertile) {
                        Canvas(modifier = Modifier.size(30.dp)) {
                            drawCircle(
                                color = BrioPalette.AccentTeal,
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
                            isToday -> BrioPalette.AccentAmber
                            isFertile -> BrioPalette.AccentTeal
                            isMenstrual -> BrioPalette.AccentCoral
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
    val animatedPct by animateFloatAsState(
        targetValue = progress.coerceIn(0.02f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "auraWavePct",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 8.dp),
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

        // SVG 264x36: M18 22 Q 82 6, 138 18 T 246 14
        Canvas(
            modifier = Modifier
                .padding(top = 10.dp, bottom = 8.dp)
                .width(264.dp)
                .height(36.dp)
                .semantics { contentDescription = "Onda de progresso do ciclo" },
        ) {
            val u = size.width / 264f
            val v = size.height / 36f
            val path = Path().apply {
                moveTo(18f * u, 22f * v)
                quadraticTo(82f * u, 6f * v, 138f * u, 18f * v)
                quadraticTo(194f * u, 30f * v, 246f * u, 14f * v)
            }

            // Trilha inativa #EFE1CE, 5dp
            drawPath(
                path = path,
                color = BrioPalette.WaveTrack,
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
            )

            val measure = PathMeasure()
            measure.setPath(path, false)
            val length = measure.length
            val stop = (length * animatedPct).coerceIn(0f, length)
            if (stop > 0.5f) {
                val active = Path()
                measure.getSegment(0f, stop, active, true)
                drawPath(
                    path = active,
                    color = accent,
                    style = Stroke(width = 5.2.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            val thumb = measure.getPosition(stop)
            // drop-shadow(0 3px 8px rgba(138,102,58,0.22))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x388A663A), Color.Transparent),
                    center = Offset(thumb.x, thumb.y + 2.5.dp.toPx()),
                    radius = 16.dp.toPx(),
                ),
                radius = 16.dp.toPx(),
                center = Offset(thumb.x, thumb.y + 2.5.dp.toPx()),
            )
            drawCircle(color = Color.White, radius = 10.dp.toPx(), center = thumb)
            drawCircle(
                color = accent,
                radius = 10.dp.toPx(),
                center = thumb,
                style = Stroke(width = 2.dp.toPx()),
            )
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
                .background(Color(0xD9FFFFFF))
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
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BotanicalTips4x3Grid(
    activeTips: Set<String>,
    onToggleTip: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ui = LocalBrioUi.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth(),
    ) {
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
                                onClick = { onToggleTip(item.id) },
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
                                        isAmber -> Modifier
                                            .shadow(
                                                elevation = 6.dp,
                                                shape = CircleShape,
                                                ambientColor = BrioPalette.TipAmberShadow,
                                                spotColor = BrioPalette.TipAmberShadow,
                                            )
                                            .background(BrioPalette.AccentAmber, CircleShape)
                                        isHalo -> Modifier.background(BrioPalette.TipHaloBg, CircleShape)
                                        else -> Modifier
                                    },
                                ),
                        ) {
                            AuraTipGlyph(
                                id = item.id,
                                tint = if (isAmber) Color.White else BrioPalette.InkDark,
                                size = 20.dp,
                            )
                        }
                        Text(
                            text = item.id,
                            fontFamily = ui,
                            fontSize = 10.sp,
                            lineHeight = 11.5.sp,
                            fontWeight = if (isAmber) FontWeight.Bold else FontWeight.Medium,
                            color = if (isAmber) BrioPalette.AccentAmber else BrioPalette.InkMuted,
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
    val baselineColor = semantic.subtleBorder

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
        val clampedDay = activeDay.coerceIn(1, 28)

        drawLine(
            color = baselineColor,
            start = Offset(padX, h - padY),
            end = Offset(w - padX, h - padY),
            strokeWidth = 1.dp.toPx(),
        )

        val markerX = padX + ((clampedDay - 1) / 27f) * usableW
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
                if (step == 0) fullPath.moveTo(x, y) else fullPath.lineTo(x, y)
                if (d <= clampedDay + 0.01f) {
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

            val dotY = (h - padY) - (interpValue(clampedDay.toFloat(), selector).coerceIn(0f, 100f) / 100f) * usableH
            drawCircle(
                color = Color.White.copy(alpha = activeAlpha),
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
