package com.briolove.app.screens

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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.ui.AuraBackArrow
import com.briolove.app.ui.AuraRoundIconButton
import com.briolove.app.ui.iosSpringPress
import com.briolove.shared.cycle.ClinicalCycleTaxonomy
import com.briolove.shared.prediction.CyclePhase

/**
 * Artboards 02 & 03 — linha do tempo vertical em S das fases.
 * Geometria exata do SVG `0 0 343 495` do HTML de referência.
 */
private data class PhaseNode(
    val phase: CyclePhase,
    val name: String,
    val day: Int,
    val x: Float,
    val y: Float,
)

private val PHASE_NODES = listOf(
    PhaseNode(CyclePhase.MENSTRUAL, "Menstruação", 2, 192f, 55f),
    PhaseNode(CyclePhase.FOLLICULAR, "Folicular", 8, 212f, 155f),
    PhaseNode(CyclePhase.OVULATORY, "Ovulação", 14, 185f, 255f),
    PhaseNode(CyclePhase.LUTEAL, "Lútea", 18, 158f, 355f),
    PhaseNode(CyclePhase.MENSTRUAL, "Novo ciclo", 28, 182f, 450f),
)

@Composable
fun PhasesScreen(controller: BrioAppController) {
    val moss = controller.mossPhasesEnabled
    val ring = controller.ringState
    val activeIdx = PHASE_NODES.indexOfFirst { it.phase == ring.phase }.coerceAtLeast(0)

    val ink = if (moss) Color(0xFFF4F0E6) else BrioPalette.InkDark
    val background: Brush = if (moss) {
        Brush.verticalGradient(listOf(BrioPalette.BgMoss, BrioPalette.BgMossDeep))
    } else {
        Brush.verticalGradient(
            0f to BrioPalette.BgIvory,
            0.55f to Color(0xFFF7E8D4),
            1f to BrioPalette.BgIvory,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind { drawRect(brush = background) },
    ) {
        // Top bar — kicker central, botão Musgo/Creme à direita
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 6.dp)
                .height(34.dp),
        ) {
            AuraRoundIconButton(desc = "Voltar", onClick = { controller.activeTab = AppPrimaryTab.TODAY }) {
                AuraBackArrow(size = 19.dp, tint = ink)
            }
            Text(
                text = if (moss) "MINHA FASE" else "SUAS FASES DO CICLO",
                fontFamily = LocalBrioUi.current,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.47.sp,
                color = ink.copy(alpha = 0.85f),
            )
            Text(
                text = if (moss) "Creme" else "Musgo",
                fontFamily = LocalBrioUi.current,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = ink,
                modifier = Modifier
                    .iosSpringPress()
                    .clickable { controller.mossPhasesEnabled = !moss }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth(),
        ) {
            PhaseSCurve(
                activeIdx = activeIdx,
                moss = moss,
                onSelectPhase = { node ->
                    node.phase?.let { }
                },
            )

            val profile = ClinicalCycleTaxonomy.profileFor(ring.phase)
            Column(
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (moss) Color(0x14FFFFFF) else Color(0xB8FFFFFF))
                    .border(
                        width = 1.dp,
                        color = if (moss) Color(0x1FFFFFFF) else Color.White,
                        shape = RoundedCornerShape(18.dp),
                    )
                    .padding(horizontal = 15.dp, vertical = 13.dp),
            ) {
                Text(
                    text = "Foco na ${PHASE_NODES[activeIdx].name}",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrioPalette.AccentAmber,
                )
                Text(
                    text = profile.hormoneHeadlinePtBr,
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.5.sp,
                    lineHeight = 16.5.sp,
                    color = ink.copy(alpha = 0.88f),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Box(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun PhaseSCurve(
    activeIdx: Int,
    moss: Boolean,
    onSelectPhase: (PhaseNode) -> Unit,
) {
    val ui = LocalBrioUi.current
    val serif = LocalBrioSerif.current
    val ink = if (moss) Color(0xFFF4F0E6) else BrioPalette.InkDark
    val curveStroke = if (moss) Color(0xD9FFFFFF) else Color(0xEBFFFFFF)
    val containerHeight = 495.dp
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        reveal.animateTo(1f, tween(durationMillis = 1900, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)))
    }
    val targetFraction = listOf(0.0f, 0.24f, 0.50f, 0.74f, 1.0f).getOrElse(activeIdx) { 0.5f }
    val activeFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessVeryLow),
        label = "phaseSCurveActive",
    )
    val infiniteTransition = rememberInfiniteTransition(label = "phaseSCurvePulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "nodePulse",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(containerHeight),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val u = size.width / 343f
            val v = size.height / 495f
            fun pt(n: PhaseNode) = Offset(n.x * u, n.y * v)

            val full = Path().apply {
                val p0 = pt(PHASE_NODES[0])
                moveTo(p0.x, p0.y)
                cubicTo(218f * u, 110f * v, 218f * u, 175f * v, 185f * u, 255f * v)
                cubicTo(152f * u, 335f * v, 148f * u, 390f * v, 182f * u, 465f * v)
            }
            val fullMeasure = PathMeasure().apply { setPath(full, false) }
            val drawnFull = Path()
            fullMeasure.getSegment(0f, fullMeasure.length * reveal.value, drawnFull, true)
            drawPath(
                path = drawnFull,
                color = curveStroke,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
            )

            // Trecho ativo âmbar seguindo exatamente a mesma curva S (sem cortar caminho)
            val activeStop = fullMeasure.length * activeFraction * reveal.value
            if (activeStop > 1f) {
                val drawnActive = Path()
                fullMeasure.getSegment(0f, activeStop, drawnActive, true)
                drawPath(
                    path = drawnActive,
                    color = BrioPalette.AccentAmber,
                    style = Stroke(width = 3.6.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            PHASE_NODES.forEachIndexed { i, node ->
                val nodeThreshold = i.toFloat() / (PHASE_NODES.size - 1).coerceAtLeast(1)
                val nodeAlpha = ((reveal.value - nodeThreshold * 0.7f) / 0.3f).coerceIn(0f, 1f)
                if (nodeAlpha > 0.02f) {
                    val p = pt(node)
                    when {
                        i == activeIdx -> {
                            val haloRadius = (22f + pulse * 8f).dp.toPx()
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0x8CD88B30).copy(alpha = 0.55f * nodeAlpha), Color.Transparent),
                                    center = p,
                                    radius = haloRadius,
                                ),
                                radius = haloRadius,
                                center = p,
                            )
                            drawCircle(Color.White, radius = (11f * nodeAlpha).dp.toPx(), center = p)
                        }
                        i < activeIdx -> drawCircle(BrioPalette.AccentAmber, radius = (5.5f * nodeAlpha).dp.toPx(), center = p)
                        else -> drawCircle(Color.White, radius = (4.2f * nodeAlpha).dp.toPx(), center = p, alpha = (if (i == 4) 0.55f else 0.95f) * nodeAlpha)
                    }
                }
            }
        }

        PHASE_NODES.forEachIndexed { i, node ->
            val isActive = i == activeIdx
            Column(
                modifier = Modifier
                    .offset(x = 16.dp, y = node.y.dp - (if (isActive) 22.dp else 9.dp))
                    .iosSpringPress()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onSelectPhase(node) },
                    )
                    .padding(vertical = 2.dp),
            ) {
                Text(
                    text = node.name,
                    fontFamily = if (isActive) serif else ui,
                    fontSize = if (isActive) 32.sp else 14.sp,
                    lineHeight = if (isActive) 33.sp else 18.sp,
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isActive) BrioPalette.AccentAmber else ink.copy(alpha = if (i == 4) 0.45f else 0.78f),
                )
                if (isActive) {
                    Text(
                        text = "Hoje · Dia ${node.day}",
                        fontFamily = ui,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.21.sp,
                        color = BrioPalette.AccentAmber,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
    }
}
