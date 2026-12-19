package com.briolove.app.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioSurfaces
import com.briolove.app.theme.LocalBrioUi

/* ==========================================================================
   FUNDO ATMOSFÉRICO — CSS: base #FDF8F1 + .ambient-glow
   radial-gradient(circle, rgba(242,198,146,0.72) 0%, rgba(253,248,241,0) 70%)
   posicionado em top:-60px; 390x360; centrado.
   ========================================================================== */
enum class AuraWash { APRICOT, CORAL, TEAL }

fun Modifier.auraAmbientBackground(
    wash: AuraWash = AuraWash.APRICOT,
    customBase: Color? = null,
    customCore: Color? = null,
): Modifier = this.drawBehind {
    drawRect(color = customBase ?: BrioPalette.BgIvory)

    val glowCenter = Offset(size.width * 0.5f, 120.dp.toPx())
    val glowRadius = 215.dp.toPx()
    val core = customCore ?: when (wash) {
        AuraWash.APRICOT -> BrioPalette.AmbientGlow
        AuraWash.CORAL -> if (BrioPalette.darkMode) BrioPalette.PhaseMenstrualGlow.copy(alpha = 0.22f) else BrioPalette.PhaseMenstrualGlow
        AuraWash.TEAL -> if (BrioPalette.darkMode) BrioPalette.PhaseOvulatoryGlow.copy(alpha = 0.22f) else BrioPalette.PhaseOvulatoryGlow
    }
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to core,
                0.55f to core.copy(alpha = core.alpha * 0.42f),
                0.78f to Color.Transparent,
                1.0f to Color.Transparent,
            ),
            center = glowCenter,
            radius = glowRadius,
        ),
        radius = glowRadius,
        center = glowCenter,
    )

    // Suave respiro colorido na base acompanhando a fase
    val baseCenter = Offset(size.width * 0.5f, size.height * 0.92f)
    val baseRadius = size.width * 0.65f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(core.copy(alpha = 0.20f), Color.Transparent),
            center = baseCenter,
            radius = baseRadius,
        ),
        radius = baseRadius,
        center = baseCenter,
    )
}

@Composable
fun Modifier.phaseAmbientBackground(): Modifier {
    val phaseColors = LocalBrioPhaseColors.current
    return this.auraAmbientBackground(
        customBase = phaseColors.bg,
        customCore = phaseColors.glow,
    )
}

/* ==========================================================================
   CARD EDITORIAL — CSS .editorial-card
   bg #FFF, radius 22, padding 15/16, shadow 0 10px 30px rgba(138,102,58,.08),
   border 1px rgba(138,102,58,.06)
   ========================================================================== */
@Composable
fun AuraEditorialCard(
    modifier: Modifier = Modifier,
    shapeRadius: Dp = 22.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 15.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(shapeRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = shape,
                clip = false,
                ambientColor = BrioPalette.WarmShadow,
                spotColor = BrioPalette.WarmShadow,
            )
            .clip(shape)
            .background(BrioPalette.SurfaceCard)
            .border(1.dp, BrioPalette.CardHairline, shape)
            .then(
                if (onClick != null) {
                    Modifier
                        .iosSpringPress()
                        .clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(contentPadding),
        content = content,
    )
}

/* ==========================================================================
   KICKER — CSS .section-kicker 9.5px/700, ls .14em, uppercase, muted
   ========================================================================== */
@Composable
fun AuraKicker(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = BrioPalette.InkMuted,
) {
    Text(
        text = text.uppercase(),
        fontFamily = LocalBrioUi.current,
        fontSize = 11.sp,
        lineHeight = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.33.sp,
        color = color,
        textAlign = TextAlign.Center,
        modifier = modifier,
    )
}

/* ==========================================================================
   SYM PILL — CSS .sym-pill: bg #FBF1E3, ink #6B5335, 11px/600, radius 999
   ========================================================================== */
@Composable
fun AuraSymPill(
    label: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(BrioPalette.SymPillBg)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        icon?.invoke()
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = BrioPalette.SymPillInk,
            maxLines = 1,
        )
    }
}

/* ==========================================================================
   BOTÃO ÍCONE CIRCULAR — CSS .app-icon-btn (32px, círculo, sem fundo)
   ========================================================================== */
@Composable
fun AuraRoundIconButton(
    desc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp) // touch target >= 48dp; glyph stays visually compact
            .clip(CircleShape)
            .semantics { contentDescription = desc }
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        content()
    }
}

/* ==========================================================================
   TOP BAR — CSS .app-topbar (padding 4px 20px 6px)
   ========================================================================== */
@Composable
fun AuraTopBar(
    modifier: Modifier = Modifier,
    left: @Composable () -> Unit = { Spacer(Modifier.size(48.dp)) },
    center: @Composable () -> Unit = { Spacer(Modifier.size(1.dp)) },
    right: @Composable () -> Unit = { Spacer(Modifier.size(48.dp)) },
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 6.dp)
            .height(34.dp),
    ) {
        Box(contentAlignment = Alignment.CenterStart) { left() }
        Box(contentAlignment = Alignment.Center) { center() }
        Box(contentAlignment = Alignment.CenterEnd) { right() }
    }
}

/* ==========================================================================
   ÍCONES DE TRAÇO FINO (1.4dp) — paths exatos do artboard
   ========================================================================== */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStroke(width: Float = 1.4f) =
    Stroke(width = width.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

@Composable
fun AuraWavesMenuIcon(size: Dp = 20.dp, tint: Color = BrioPalette.InkDark) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        for (y in listOf(8f, 13f, 18f)) {
            val p = Path().apply {
                moveTo(4f * s, y * s)
                cubicTo(6.5f * s, (y - 1.5f) * s, 9.5f * s, (y + 1.5f) * s, 12f * s, y * s)
                cubicTo(14.5f * s, (y - 1.5f) * s, 17.5f * s, (y + 1.5f) * s, 20f * s, y * s)
            }
            drawPath(p, tint, style = stroke)
        }
    }
}

@Composable
fun AuraCalendarStrokeIcon(size: Dp = 18.dp, tint: Color = BrioPalette.InkDark) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = drawStroke()
        drawRoundRect(
            color = tint,
            topLeft = Offset(3f * s, 4f * s),
            size = Size(18f * s, 17f * s),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f * s, 3f * s),
            style = stroke,
        )
        drawLine(tint, Offset(3f * s, 9f * s), Offset(21f * s, 9f * s), stroke.width)
        drawLine(tint, Offset(8f * s, 2.5f * s), Offset(8f * s, 5.5f * s), stroke.width, StrokeCap.Round)
        drawLine(tint, Offset(16f * s, 2.5f * s), Offset(16f * s, 5.5f * s), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun AuraBellStrokeIcon(size: Dp = 18.dp, tint: Color = BrioPalette.InkDark) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = drawStroke()
        val body = Path().apply {
            moveTo(18f * s, 8f * s)
            cubicTo(18f * s, 4.7f * s, 15.3f * s, 2f * s, 12f * s, 2f * s)
            cubicTo(8.7f * s, 2f * s, 6f * s, 4.7f * s, 6f * s, 8f * s)
            cubicTo(6f * s, 15f * s, 3f * s, 17f * s, 3f * s, 17f * s)
            lineTo(21f * s, 17f * s)
            cubicTo(21f * s, 17f * s, 18f * s, 15f * s, 18f * s, 8f * s)
            close()
        }
        drawPath(body, tint, style = stroke)
        val clapper = Path().apply {
            moveTo(10f * s, 20f * s)
            quadraticTo(12f * s, 22.2f * s, 14f * s, 20f * s)
        }
        drawPath(clapper, tint, style = stroke)
    }
}

/** Ícone vetorial de pão de forma, mantendo o traço leve dos controles Aura. */
@Composable
fun AuraBreadStrokeIcon(size: Dp = 20.dp, tint: Color = BrioPalette.InkDark) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = drawStroke(1.7f)
        val loaf = Path().apply {
            moveTo(4f * s, 20f * s)
            lineTo(4f * s, 10f * s)
            cubicTo(4f * s, 6f * s, 7f * s, 3f * s, 12f * s, 3f * s)
            cubicTo(17f * s, 3f * s, 20f * s, 6f * s, 20f * s, 10f * s)
            lineTo(20f * s, 20f * s)
            quadraticTo(20f * s, 21f * s, 19f * s, 21f * s)
            lineTo(5f * s, 21f * s)
            quadraticTo(4f * s, 21f * s, 4f * s, 20f * s)
            close()
        }
        drawPath(loaf, tint, style = stroke)
        drawLine(tint, Offset(4f * s, 12f * s), Offset(20f * s, 12f * s), stroke.width)
        drawLine(tint, Offset(8f * s, 15f * s), Offset(8f * s, 18f * s), stroke.width * 0.8f, StrokeCap.Round)
        drawLine(tint, Offset(12f * s, 15f * s), Offset(12f * s, 18f * s), stroke.width * 0.8f, StrokeCap.Round)
        drawLine(tint, Offset(16f * s, 15f * s), Offset(16f * s, 18f * s), stroke.width * 0.8f, StrokeCap.Round)
    }
}

@Composable
fun AuraSparkleIcon(size: Dp = 17.dp, tint: Color = BrioPalette.AccentAmber) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val main = Path().apply {
            moveTo(12f * s, 3f * s)
            lineTo(14f * s, 9.5f * s)
            lineTo(20.5f * s, 12f * s)
            lineTo(14f * s, 14f * s)
            lineTo(12f * s, 20.5f * s)
            lineTo(10f * s, 14f * s)
            lineTo(3.5f * s, 12f * s)
            lineTo(10f * s, 9.5f * s)
            close()
        }
        drawPath(main, tint, style = stroke)
        val mini = Path().apply {
            moveTo(19f * s, 3f * s)
            lineTo(19.8f * s, 5.2f * s)
            lineTo(22f * s, 6f * s)
            lineTo(19.8f * s, 6.8f * s)
            lineTo(19f * s, 9f * s)
            lineTo(18.2f * s, 6.8f * s)
            lineTo(16f * s, 6f * s)
            lineTo(18.2f * s, 5.2f * s)
            close()
        }
        drawPath(mini, tint, style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round))
    }
}

@Composable
fun AuraChevronRight(size: Dp = 15.dp, tint: Color = LocalBrioSurfaces.current.inkMuted) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val p = Path().apply {
            moveTo(9f * s, 6f * s)
            lineTo(15f * s, 12f * s)
            lineTo(9f * s, 18f * s)
        }
        drawPath(p, tint, style = stroke)
    }
}

@Composable
fun AuraBackArrow(size: Dp = 19.dp, tint: Color = BrioPalette.InkDark) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawLine(tint, Offset(19f * s, 12f * s), Offset(5f * s, 12f * s), stroke.width, StrokeCap.Round)
        val p = Path().apply {
            moveTo(11f * s, 6f * s)
            lineTo(5f * s, 12f * s)
            lineTo(11f * s, 18f * s)
        }
        drawPath(p, tint, style = stroke)
    }
}

@Composable
fun AuraCloseIcon(size: Dp = 17.dp, tint: Color = BrioPalette.InkDark) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        drawLine(tint, Offset(6f * s, 6f * s), Offset(18f * s, 18f * s), stroke.width, StrokeCap.Round)
        drawLine(tint, Offset(18f * s, 6f * s), Offset(6f * s, 18f * s), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun AuraPulseSearchIcon(size: Dp = 17.dp, tint: Color = BrioPalette.InkDark) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(tint, radius = 7f * s, center = Offset(11f * s, 11f * s), style = stroke)
        drawLine(tint, Offset(16.5f * s, 16.5f * s), Offset(21f * s, 21f * s), stroke.width, StrokeCap.Round)
        val pulse = Path().apply {
            moveTo(7.5f * s, 11f * s)
            lineTo(9f * s, 11f * s)
            lineTo(10.2f * s, 8.5f * s)
            lineTo(12f * s, 13.5f * s)
            lineTo(13.2f * s, 11f * s)
            lineTo(14.5f * s, 11f * s)
        }
        drawPath(pulse, tint, style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun AuraDnaIcon(size: Dp = 20.dp, tint: Color = BrioPalette.InkDark) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = drawStroke()
        val p = Path().apply {
            moveTo(6f * s, 3f * s)
            cubicTo(6f * s, 8f * s, 18f * s, 8f * s, 18f * s, 13f * s)
            cubicTo(18f * s, 18f * s, 6f * s, 18f * s, 6f * s, 21f * s)
            moveTo(18f * s, 3f * s)
            cubicTo(18f * s, 8f * s, 6f * s, 8f * s, 6f * s, 13f * s)
            cubicTo(6f * s, 18f * s, 18f * s, 18f * s, 18f * s, 21f * s)
        }
        drawPath(p, tint, style = stroke)
        drawLine(tint, Offset(8f * s, 6.5f * s), Offset(16f * s, 6.5f * s), stroke.width, StrokeCap.Round)
        drawLine(tint, Offset(8f * s, 17.5f * s), Offset(16f * s, 17.5f * s), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun AuraAsteriskIcon(size: Dp = 19.dp, tint: Color = BrioPalette.InkDark) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = drawStroke()
        drawLine(tint, Offset(12f * s, 3f * s), Offset(12f * s, 21f * s), stroke.width, StrokeCap.Round)
        drawLine(tint, Offset(3f * s, 12f * s), Offset(21f * s, 12f * s), stroke.width, StrokeCap.Round)
        drawLine(tint, Offset(5.6f * s, 5.6f * s), Offset(18.4f * s, 18.4f * s), stroke.width, StrokeCap.Round)
        drawLine(tint, Offset(18.4f * s, 5.6f * s), Offset(5.6f * s, 18.4f * s), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun AuraMonthChevron(back: Boolean, size: Dp = 14.dp, tint: Color = BrioPalette.InkMuted) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val p = Path().apply {
            if (back) {
                moveTo(15f * s, 6f * s)
                lineTo(9f * s, 12f * s)
                lineTo(15f * s, 18f * s)
            } else {
                moveTo(9f * s, 6f * s)
                lineTo(15f * s, 12f * s)
                lineTo(9f * s, 18f * s)
            }
        }
        drawPath(p, tint, style = stroke)
    }
}

/** Pequeno marcador de notificação coral (7dp) com borda marfim 1.5dp. */
@Composable
fun AuraCoralDot(size: Dp = 7.dp, borderColor: Color = BrioPalette.BgIvory) {
    Box(
        modifier = Modifier
            .size(size)
            .background(BrioPalette.AccentCoral, CircleShape)
            .border(1.5.dp, borderColor, CircleShape),
    )
}

/** Divisor de seção warm sutil (nunca cinza Material). */
@Composable
fun AuraDivider(modifier: Modifier = Modifier, color: Color = BrioPalette.NavHairline) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color),
    )
}

/* ==========================================================================
   TOP BAR DE TELA SECUNDÁRIA — CSS .app-topbar (padding 4px 20px 6px)
   ========================================================================== */
@Composable
fun AuraScreenTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    serifTitle: Boolean = true,
    titleSizeSp: Float = 21f,
    titleWeight: FontWeight = FontWeight.SemiBold,
    kicker: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    AuraTopBar(
        modifier = modifier,
        left = {
            if (onBack != null) {
                AuraRoundIconButton(desc = "Voltar", onClick = onBack) {
                    AuraBackArrow(size = 19.dp)
                }
            }
        },
        center = {
            Text(
                text = if (kicker) title.uppercase() else title,
                fontFamily = if (serifTitle) LocalBrioSerif.current else LocalBrioUi.current,
                fontSize = if (kicker) 10.5.sp else titleSizeSp.sp,
                lineHeight = (if (kicker) 13f else titleSizeSp + 2f).sp,
                fontWeight = if (kicker) FontWeight.Bold else titleWeight,
                letterSpacing = if (kicker) 1.47.sp else 0.sp,
                color = BrioPalette.InkDark,
                maxLines = 1,
            )
        },
        right = {
            if (trailing != null) trailing() else Spacer(Modifier.size(48.dp))
        },
    )
}

/* ==========================================================================
   SEGMENTED PILL — CSS calendário "Registrado / Previsão"
   container #EFE7DC, radius 99, padding 2
   ========================================================================== */
@Composable
fun AuraSegmentedPill(
    leftLabel: String,
    rightLabel: String,
    leftSelected: Boolean,
    onSelectLeft: () -> Unit,
    onSelectRight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaces = LocalBrioSurfaces.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(surfaces.surfaceChip)
            .padding(2.dp),
    ) {
        SegmentButton(leftLabel, leftSelected, onSelectLeft)
        SegmentButton(rightLabel, !leftSelected, onSelectRight)
    }
}

@Composable
private fun SegmentButton(label: String, selected: Boolean, onClick: () -> Unit) {
    val surfaces = LocalBrioSurfaces.current
    Text(
        text = label,
        fontFamily = LocalBrioUi.current,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = if (selected) surfaces.inkPrimary else surfaces.inkMuted,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) surfaces.surfaceCard else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

/* ==========================================================================
   CHIP DE META — CSS .goal-pill
   ========================================================================== */
@Composable
fun AuraGoalPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaces = LocalBrioSurfaces.current
    val phase = LocalBrioPhaseColors.current
    Text(
        text = label,
        fontFamily = LocalBrioUi.current,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (selected) phase.ink else surfaces.inkMuted,
        maxLines = 1,
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) phase.container else surfaces.surfaceCard)
            .border(
                width = 1.dp,
                color = if (selected) phase.primary else surfaces.borderHairline,
                shape = RoundedCornerShape(999.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp),
    )
}

/* ==========================================================================
   LINHA DE AJUSTE — CSS .settings-row (13px 18px, hairline 8%)
   ========================================================================== */
@Composable
fun AuraSettingsRow(
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    divider: Boolean = true,
    trailing: @Composable () -> Unit = { AuraChevronRight(size = 15.dp, tint = LocalBrioSurfaces.current.inkMuted) },
) {
    val surfaces = LocalBrioSurfaces.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 13.dp),
        ) {
            Text(
                text = label,
                fontFamily = LocalBrioUi.current,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = surfaces.inkPrimary,
            )
            trailing()
        }
        if (divider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(surfaces.divider),
            )
        }
    }
}

/* ==========================================================================
   ÍCONES ADICIONAIS — traço fino 1.5
   ========================================================================== */
@Composable
fun AuraPersonIcon(size: Dp = 20.dp, tint: Color = BrioPalette.InkDark) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = drawStroke(1.5f)
        drawCircle(tint, radius = 3.5f * s, center = Offset(12f * s, 8.5f * s), style = stroke)
        val p = Path().apply {
            moveTo(5f * s, 19.5f * s)
            cubicTo(6.2f * s, 16f * s, 8.8f * s, 14.5f * s, 12f * s, 14.5f * s)
            cubicTo(15.2f * s, 14.5f * s, 17.8f * s, 16f * s, 19f * s, 19.5f * s)
        }
        drawPath(p, tint, style = stroke)
    }
}

@Composable
fun AuraThermometerIcon(size: Dp = 17.dp, tint: Color = LocalBrioPhaseColors.current.primary) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = drawStroke(1.5f)
        drawLine(tint, Offset(12f * s, 4f * s), Offset(12f * s, 14.5f * s), stroke.width, StrokeCap.Round)
        drawCircle(tint, radius = 4.2f * s, center = Offset(12f * s, 17f * s), style = stroke)
        drawLine(tint, Offset(10f * s, 4f * s), Offset(14f * s, 4f * s), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun AuraStepsIcon(size: Dp = 17.dp, tint: Color = LocalBrioPhaseColors.current.primary) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = drawStroke(1.5f)
        val p = Path().apply {
            moveTo(4f * s, 16f * s)
            lineTo(8f * s, 10f * s)
            lineTo(12f * s, 13f * s)
            lineTo(16f * s, 6f * s)
            lineTo(20f * s, 16f * s)
            close()
        }
        drawPath(p, tint, style = stroke)
    }
}

@Composable
fun AuraPlusIcon(size: Dp = 14.dp, tint: Color = LocalBrioPhaseColors.current.onPrimary) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        drawLine(tint, Offset(12f * s, 5f * s), Offset(12f * s, 19f * s), stroke.width, StrokeCap.Round)
        drawLine(tint, Offset(5f * s, 12f * s), Offset(19f * s, 12f * s), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun AuraCheckIcon(size: Dp = 14.dp, tint: Color = LocalBrioPhaseColors.current.primary) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val p = Path().apply {
            moveTo(5f * s, 12.5f * s)
            lineTo(10f * s, 17.5f * s)
            lineTo(19f * s, 7f * s)
        }
        drawPath(p, tint, style = stroke)
    }
}

/**
 * Toggle editorial animado inspirado na fluidez de `Day to Night.json` (500ms, CubicBezier(0.87, 0, 0.13, 1)),
 * adaptado para o tema feminino e dinâmico do Brio Love (acompanha a cor da fase atual):
 * - OFF: trilho marfim rosado suave, pérola à esquerda e pétalas/pontos de aura à direita.
 * - ON: trilho na cor da fase atual, pérola deslizando e rotacionando para a direita com brilho editorial e brilhos cintilantes à esquerda.
 */
@Composable
fun AuraSoftToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val phaseColors = LocalBrioPhaseColors.current
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(
            durationMillis = 500,
            easing = CubicBezierEasing(0.87f, 0f, 0.13f, 1f),
        ),
        label = "brioPhaseToggle",
    )

    val surfaces = LocalBrioSurfaces.current
    val trackBg = lerp(surfaces.surfaceChip, phaseColors.primary, progress)
    val trackBorder = lerp(surfaces.borderStrong, phaseColors.ink.copy(alpha = 0.72f), progress)
    val orbColor = if (surfaces.isDark) surfaces.inkPrimary else surfaces.surfaceCard // color-allow: orb de contraste do switch
    val orbAccent = lerp(phaseColors.softAccent.copy(alpha = 0.40f), phaseColors.primary.copy(alpha = 0.65f), progress)

    Canvas(
        modifier = modifier
            .size(width = 52.dp, height = 26.dp)
            .clip(RoundedCornerShape(999.dp))
            .iosSpringPress()
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .semantics { contentDescription = if (checked) "Ativado" else "Desativado" },
    ) {
        val w = size.width
        val h = size.height
        fun px(v: Float) = w * (v / 80f)
        fun py(v: Float) = h * (v / 40f)

        // Trilho em pílula adaptado ao tema do app
        drawRoundRect(
            color = trackBg,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(h / 2f, h / 2f),
        )
        drawRoundRect(
            color = trackBorder,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(h / 2f, h / 2f),
            style = Stroke(width = 1.15.dp.toPx()),
        )

        // Pontos suaves de aura / pétalas (visíveis no estado OFF, deslizam e somem ao ativar)
        val softDotsAlpha = (1f - progress * 1.18f).coerceIn(0f, 1f)
        if (softDotsAlpha > 0.01f) {
            val shiftX = px(52.5f + (24.5f - 52.5f) * progress) - px(16.5f)
            val dotColor = phaseColors.softAccent.copy(alpha = 0.42f * softDotsAlpha)
            drawCircle(dotColor, radius = py(4.6f), center = Offset(shiftX + px(14f), py(21f)))
            drawCircle(orbColor.copy(alpha = 0.85f * softDotsAlpha), radius = py(3.2f), center = Offset(shiftX + px(22f), py(15f)))
            drawCircle(dotColor, radius = py(2.4f), center = Offset(shiftX + px(8f), py(13f)))
        }

        // Brilhos editoriais 4 pontas (visíveis no estado ON, entram deslizando à esquerda)
        val sparkleAlpha = ((progress - 0.15f) / 0.85f).coerceIn(0f, 1f)
        if (sparkleAlpha > 0.01f) {
            val starShiftX = px(47.5f + (26f - 47.5f) * progress) - px(20f)
            val starShiftY = py(18.5f + (20f - 18.5f) * progress) - py(16f)
            val starColor = phaseColors.onPrimary.copy(alpha = sparkleAlpha)

            fun drawFourPointSparkle(cx: Float, cy: Float, r: Float) {
                val p = Path().apply {
                    moveTo(cx, cy - r)
                    quadraticTo(cx, cy, cx + r, cy)
                    quadraticTo(cx, cy, cx, cy + r)
                    quadraticTo(cx, cy, cx - r, cy)
                    quadraticTo(cx, cy, cx, cy - r)
                    close()
                }
                drawPath(p, color = starColor)
            }

            drawFourPointSparkle(starShiftX + px(23.5f), starShiftY + py(16f), py(3.4f))
            drawFourPointSparkle(starShiftX + px(9.5f), starShiftY + py(9f), py(2.2f))
            drawFourPointSparkle(starShiftX + px(35f), starShiftY + py(25f), py(1.9f))
            drawCircle(starColor, radius = py(1.1f), center = Offset(starShiftX + px(14f), starShiftY + py(27f)))
        }

        // Pérola central deslizando de x=19 para x=61 e rotacionando -90° -> 0°
        val orbCx = px(19f + (61f - 19f) * progress)
        val orbCy = py(20f)
        val orbR = py(14.5f)

        drawCircle(
            color = phaseColors.ink.copy(alpha = 0.14f),
            radius = orbR + 1.dp.toPx(),
            center = Offset(orbCx, orbCy + 1.dp.toPx()),
        )

        rotate(degrees = -90f + 90f * progress, pivot = Offset(orbCx, orbCy)) {
            drawCircle(color = orbColor, radius = orbR, center = Offset(orbCx, orbCy))

            // Arco interno sutil na cor da fase
            drawArc(
                color = orbAccent,
                startAngle = 35f,
                sweepAngle = 155f,
                useCenter = false,
                topLeft = Offset(orbCx - orbR * 0.72f, orbCy - orbR * 0.72f),
                size = Size(orbR * 1.44f, orbR * 1.44f),
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
            )

            // Núcleo sutil da pérola aparece ao ativar
            val dotAlpha = ((progress - 0.35f) / 0.65f).coerceIn(0f, 1f)
            if (dotAlpha > 0.01f) {
                drawCircle(
                    color = phaseColors.primary.copy(alpha = dotAlpha * 0.85f),
                    radius = py(3.2f),
                    center = Offset(orbCx, orbCy),
                )
            }
        }
    }
}

/* ==========================================================================
   SLIDER EDITORIAL — trilha #EFE1CE 4dp, ativo âmbar, thumb branco + anel 2dp
   ========================================================================== */
@Composable
fun AuraSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
) {
    val span = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val stepsCount = steps.coerceAtLeast(0)

    fun emit(f: Float) {
        val raw = valueRange.start + f.coerceIn(0f, 1f) * span
        val snapped = if (stepsCount > 0) {
            val stepSize = span / stepsCount
            kotlin.math.round(raw / stepSize) * stepSize
        } else {
            raw
        }
        onValueChange(snapped.coerceIn(valueRange.start, valueRange.endInclusive))
    }

    val surfaces = LocalBrioSurfaces.current
    val phaseColors = LocalBrioPhaseColors.current
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .pointerInput(valueRange, stepsCount) {
                detectTapGestures { offset -> emit(offset.x / size.width) }
            }
            .pointerInput(valueRange, stepsCount) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    emit(change.position.x / size.width)
                }
            }
            .semantics { contentDescription = "Ajuste de valor" },
    ) {
        val cy = size.height / 2f
        val r = 8.dp.toPx()
        val startX = r
        val endX = size.width - r
        val tx = startX + fraction * (endX - startX)
        drawLine(
            color = surfaces.waveTrack,
            start = Offset(startX, cy),
            end = Offset(endX, cy),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = phaseColors.primary,
            start = Offset(startX, cy),
            end = Offset(tx, cy),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawCircle(if (surfaces.isDark) surfaces.inkPrimary else surfaces.surfaceCard, radius = r, center = Offset(tx, cy))
        drawCircle(
            color = phaseColors.primary,
            radius = r,
            center = Offset(tx, cy),
            style = Stroke(width = 2.dp.toPx()),
        )
    }
}
