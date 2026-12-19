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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioSurfaces
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.ui.AuraDivider
import com.briolove.app.ui.AuraEditorialCard
import com.briolove.app.ui.BrioVectorGlyph
import com.briolove.app.ui.iosSpringPress
import com.briolove.shared.cycle.BrioGlyphKey
import com.briolove.shared.cycle.ClinicalCycleTaxonomy
import com.briolove.shared.domain.ShareCategory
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
    PhaseNode(CyclePhase.MENSTRUAL, "Menstruação", 2, 234f, 55f),
    PhaseNode(CyclePhase.FOLLICULAR, "Folicular", 8, 254.5f, 155f),
    PhaseNode(CyclePhase.OVULATORY, "Ovulação", 14, 236f, 255f),
    PhaseNode(CyclePhase.LUTEAL, "Lútea", 18, 216f, 355f),
    PhaseNode(CyclePhase.MENSTRUAL, "Novo ciclo", 28, 226f, 450f),
)

@Composable
fun PhasesScreen(controller: BrioAppController) {
    val moss = controller.mossPhasesEnabled
    val surfaces = LocalBrioSurfaces.current
    val phaseColors = LocalBrioPhaseColors.current
    val dark = surfaces.isDark
    val isDarkSurface = moss || dark
    val ring = controller.ringState
    val currentPhase = controller.effectivePhase
    val activeIdx = PHASE_NODES.indexOfFirst { it.phase == currentPhase }.coerceAtLeast(0)
    var inspectedIdx by remember(activeIdx) { mutableStateOf(activeIdx) }

    val ink = when {
        moss -> surfaces.mossCardInk
        dark -> surfaces.inkPrimary
        else -> surfaces.inkPrimary
    }
    val background: Brush = when {
        moss -> Brush.verticalGradient(listOf(surfaces.mossCardBg, surfaces.mossCardBg.copy(alpha = 0.92f)))
        dark -> Brush.verticalGradient(listOf(surfaces.bgCanvas, surfaces.surfaceCard))
        else -> Brush.verticalGradient(
            0f to surfaces.bgCanvas,
            0.55f to surfaces.bgApricotTint,
            1f to surfaces.bgCanvas,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind { drawRect(brush = background) },
    ) {
        // Top bar raiz limpa (sem botão Voltar e sem botão Musgo)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 6.dp)
                .heightIn(min = 40.dp),
        ) {
            Text(
                text = "SUAS FASES DO CICLO",
                fontFamily = LocalBrioUi.current,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.47.sp,
                color = ink.copy(alpha = 0.88f),
            )
        }

        // Guarda Zero-Trust do parceiro (AC-10)
        if (!controller.canPartnerAccess(ShareCategory.FASES)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                AuraEditorialCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        BrioVectorGlyph(
                            key = BrioGlyphKey.SHIELD_SPACE,
                            tint = phaseColors.primary,
                            size = 20.dp,
                        )
                        Text(
                            text = "No tempinho dela",
                            fontFamily = LocalBrioSerif.current,
                            fontSize = 20.sp,
                            lineHeight = 23.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrioPalette.InkDark,
                        )
                    }
                    Text(
                        text = "Por enquanto, esses detalhes estão guardados só para ela — ou o compartilhamento está em uma pausa rápida.",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 12.sp,
                        lineHeight = 17.5.sp,
                        color = BrioPalette.InkMuted,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
            return
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth(),
        ) {
            PhaseSCurve(
                activeIdx = activeIdx,
                inspectedIdx = inspectedIdx,
                currentCycleDay = ring.cycleDay,
                moss = moss,
                dark = dark,
                onSelectPhase = { idx -> inspectedIdx = idx },
            )

            val inspectedNode = PHASE_NODES[inspectedIdx]
            val profile = ClinicalCycleTaxonomy.profileFor(inspectedNode.phase)
            val cardBg = when {
                moss -> surfaces.mossCardInk.copy(alpha = 0.08f)
                dark -> surfaces.surfaceCard
                else -> surfaces.surfaceCard.copy(alpha = 0.88f)
            }
            val cardBorder = when {
                moss -> surfaces.mossCardInk.copy(alpha = 0.16f)
                dark -> surfaces.borderHairline
                else -> surfaces.surfaceCard
            }

            Column(
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(cardBg)
                    .border(
                        width = 1.dp,
                        color = cardBorder,
                        shape = RoundedCornerShape(18.dp),
                    )
                    .padding(horizontal = 15.dp, vertical = 13.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "${if (inspectedIdx == activeIdx) "Fase atual" else "Explorando"} · ${inspectedNode.name}",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            moss -> surfaces.mossCardInk
                            dark -> phaseColors.ink
                            else -> phaseColors.primary
                        },
                    )
                    if (inspectedIdx != activeIdx) {
                        Text(
                            text = "Voltar para hoje",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ink.copy(alpha = 0.78f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(role = Role.Button) { inspectedIdx = activeIdx }
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                Text(
                    text = profile.hormoneHeadlinePtBr,
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.5.sp,
                    lineHeight = 16.5.sp,
                    color = ink.copy(alpha = 0.90f),
                    modifier = Modifier.padding(top = 5.dp),
                )
                AuraDivider(
                    color = if (isDarkSurface) surfaces.inkPrimary.copy(alpha = 0.12f) else surfaces.divider,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                Text(
                    text = profile.libidoDynamicsPtBr,
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = ink.copy(alpha = 0.80f),
                )
            }
            Box(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun PhaseSCurve(
    activeIdx: Int,
    inspectedIdx: Int,
    currentCycleDay: Int,
    moss: Boolean,
    dark: Boolean,
    onSelectPhase: (Int) -> Unit,
) {
    val ui = LocalBrioUi.current
    val serif = LocalBrioSerif.current
    val surfaces = LocalBrioSurfaces.current
    val phaseColors = LocalBrioPhaseColors.current
    val ink = when {
        moss -> surfaces.mossCardInk
        dark -> surfaces.inkPrimary
        else -> surfaces.inkPrimary
    }
    val curveStroke = when {
        moss -> surfaces.mossCardInk.copy(alpha = 0.85f)
        dark -> surfaces.inkPrimary.copy(alpha = 0.34f)
        else -> surfaces.surfaceCard.copy(alpha = 0.92f)
    }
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

    val fullPath = remember { Path() }
    val drawnFullPath = remember { Path() }
    val drawnActivePath = remember { Path() }
    val fullMeasure = remember { PathMeasure() }
    val activeAccent = when {
        moss -> phaseColors.softAccent
        else -> phaseColors.primary
    }
    val activeTitleColor = when {
        moss -> surfaces.mossCardInk
        dark -> phaseColors.primary
        else -> phaseColors.ink
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(containerHeight),
    ) {
        val boxWidth = maxWidth
        val activeFontSize = if (boxWidth < 340.dp) 24.sp else 28.sp
        val activeLineHeight = if (boxWidth < 340.dp) 27.sp else 31.sp

        Canvas(modifier = Modifier.fillMaxSize()) {
            val u = size.width / 343f
            val v = size.height / 495f
            fun pt(n: PhaseNode) = Offset(n.x * u, n.y * v)

            fullPath.reset()
            val p0 = pt(PHASE_NODES[0])
            fullPath.moveTo(p0.x, p0.y)
            fullPath.cubicTo(262f * u, 110f * v, 260f * u, 175f * v, 236f * u, 255f * v)
            fullPath.cubicTo(212f * u, 335f * v, 206f * u, 390f * v, 232f * u, 465f * v)

            fullMeasure.setPath(fullPath, false)
            drawnFullPath.reset()
            fullMeasure.getSegment(0f, fullMeasure.length * reveal.value, drawnFullPath, true)
            drawPath(
                path = drawnFullPath,
                color = curveStroke,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
            )

            // Trecho ativo na cor da fase atual seguindo exatamente a mesma curva S
            val activeStop = fullMeasure.length * activeFraction * reveal.value
            if (activeStop > 1f) {
                drawnActivePath.reset()
                fullMeasure.getSegment(0f, activeStop, drawnActivePath, true)
                drawPath(
                    path = drawnActivePath,
                    color = activeAccent,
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
                                    colors = listOf(phaseColors.glow.copy(alpha = 0.55f * nodeAlpha), Color.Transparent),
                                    center = p,
                                    radius = haloRadius,
                                ),
                                radius = haloRadius,
                                center = p,
                            )
                            drawCircle(if (dark || moss) surfaces.inkPrimary else surfaces.surfaceCard, radius = (11f * nodeAlpha).dp.toPx(), center = p)
                        }
                        i == inspectedIdx -> {
                            drawCircle(
                                color = phaseColors.primary.copy(alpha = 0.28f * nodeAlpha),
                                radius = (12f * nodeAlpha).dp.toPx(),
                                center = p,
                            )
                            drawCircle(
                                color = phaseColors.primary,
                                radius = (6.8f * nodeAlpha).dp.toPx(),
                                center = p,
                            )
                        }
                        i < activeIdx -> drawCircle(phaseColors.primary, radius = (5.5f * nodeAlpha).dp.toPx(), center = p)
                        else -> drawCircle(if (dark || moss) surfaces.inkPrimary else surfaces.surfaceCard, radius = (4.2f * nodeAlpha).dp.toPx(), center = p, alpha = (if (i == 4) 0.55f else 0.95f) * nodeAlpha)
                    }
                }
            }
        }

        PHASE_NODES.forEachIndexed { i, node ->
            val isActive = i == activeIdx
            val isInspected = i == inspectedIdx
            val verticalAdjust = when {
                isActive -> 22.dp
                isInspected -> 15.dp
                else -> 9.dp
            }
            val nodeXDp = boxWidth * (node.x / 343f)
            val maxLabelWidth = (nodeXDp - 16.dp - 22.dp).coerceAtLeast(108.dp)
            Column(
                modifier = Modifier
                    .offset(x = 16.dp, y = node.y.dp - verticalAdjust)
                    .widthIn(max = maxLabelWidth)
                    .iosSpringPress()
                    .semantics { selected = isInspected }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClickLabel = "Explorar ${node.name}",
                        onClick = { onSelectPhase(i) },
                    )
                    .padding(vertical = 4.dp, horizontal = 2.dp),
            ) {
                Text(
                    text = node.name,
                    fontFamily = if (isActive || isInspected) serif else ui,
                    fontSize = when {
                        isActive -> activeFontSize
                        isInspected -> 19.sp
                        else -> 14.sp
                    },
                    lineHeight = when {
                        isActive -> activeLineHeight
                        isInspected -> 21.sp
                        else -> 18.sp
                    },
                    fontWeight = if (isActive || isInspected) FontWeight.SemiBold else FontWeight.Medium,
                    color = when {
                        isActive -> activeTitleColor
                        isInspected -> ink
                        else -> ink.copy(alpha = if (i == 4) 0.62f else 0.78f)
                    },
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
                if (isActive) {
                    Text(
                        text = "Hoje · Dia $currentCycleDay",
                        fontFamily = ui,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.21.sp,
                        color = activeTitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                } else if (isInspected) {
                    Text(
                        text = "Explorando fase",
                        fontFamily = ui,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.21.sp,
                        color = activeTitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
    }
}
