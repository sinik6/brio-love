package com.briolove.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.resources.Res
import com.briolove.app.resources.brio_logo
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioSurfaces
import com.briolove.app.theme.LocalBrioUi
import com.briolove.shared.cycle.BrioGlyphKey
import org.jetbrains.compose.resources.painterResource
import kotlin.math.sin

/* ==========================================================================
   TOP BAR — CSS .app-topbar / .app-icon-btn / .coral-dot
   ondas à esquerda · mês + calendário + sino à direita
   ========================================================================== */
@Composable
fun AuraHomeTopBar(
    monthLabel: String,
    onCoupleConnectionClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    hasUnreadNotifications: Boolean = false,
    modifier: Modifier = Modifier,
) {
    AuraTopBar(
        modifier = modifier,
        left = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Image(
                    painter = painterResource(Res.drawable.brio_logo),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    text = monthLabel,
                    fontFamily = LocalBrioUi.current,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrioPalette.InkDark,
                )
            }
        },
        right = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AuraRoundIconButton(desc = "Conexão do casal", onClick = onCoupleConnectionClick) {
                    BrioVectorGlyph(
                        key = BrioGlyphKey.CHAT_HEART,
                        tint = BrioPalette.AccentCoral,
                        size = 19.dp,
                    )
                }
                AuraRoundIconButton(desc = "Notificações", onClick = onNotificationsClick) {
                    Box(modifier = Modifier.size(18.dp)) {
                        AuraBellStrokeIcon(size = 18.dp, tint = BrioPalette.InkDark)
                        if (hasUnreadNotifications) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 3.dp, y = (-2).dp),
                            ) {
                                AuraCoralDot(size = 7.dp)
                            }
                        }
                    }
                }
            }
        },
    )
}

/* ==========================================================================
   BARRA DE IA FLUTUANTE — CSS .ai-float-bar
   bg #FFF · radius 999 · padding 11/16 · shadow 0 10px 26px rgba(138,102,58,.12)
   border 1px rgba(216,139,48,.14) · sparkle âmbar
   ========================================================================== */
@Composable
fun BrioJamLogoSettingsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var triggerCount by remember { mutableStateOf(0) }
    val dripAnim = remember { Animatable(0f) }

    LaunchedEffect(triggerCount) {
        if (triggerCount > 0) {
            dripAnim.snapTo(0f)
            dripAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
            )
            onClick()
        }
    }

    val t = dripAnim.value
    val squish = if (t > 0f && t < 1f) sin(t * kotlin.math.PI).toFloat() else 0f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .semantics {
                contentDescription = "Configurações"
                role = Role.Button
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { triggerCount++ },
            ),
    ) {
        Image(
            painter = painterResource(Res.drawable.brio_logo),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(27.dp)
                .graphicsLayer {
                    scaleX = 1f + squish * 0.12f
                    scaleY = 1f - squish * 0.10f
                },
        )
        if (t > 0f && t < 1f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val dropAlpha = (1f - t * 0.45f).coerceIn(0f, 0.95f)
                val y1 = h * 0.64f + t * (h * 0.34f)
                val x1 = w * 0.45f
                val drip1 = Path().apply {
                    moveTo(x1 - w * 0.08f, h * 0.60f)
                    cubicTo(
                        x1 - w * 0.09f,
                        (h * 0.60f + y1) * 0.55f,
                        x1 - w * 0.06f,
                        y1,
                        x1,
                        y1 + h * 0.08f,
                    )
                    cubicTo(
                        x1 + w * 0.06f,
                        y1,
                        x1 + w * 0.09f,
                        (h * 0.60f + y1) * 0.55f,
                        x1 + w * 0.08f,
                        h * 0.60f,
                    )
                    close()
                }
                drawPath(drip1, color = Color(0xFFC92446).copy(alpha = dropAlpha)) // color-allow: gota ilustrativa

                val y2 = h * 0.62f + t * (h * 0.24f)
                drawCircle(
                    color = Color(0xFFE0385C).copy(alpha = dropAlpha * 0.9f), // color-allow: gota ilustrativa
                    radius = w * 0.055f,
                    center = Offset(w * 0.63f, y2),
                )
            }
        }
    }
}

@Composable
fun AuraAssistantBar(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Pergunte sobre hormônios, humor ou libido...",
) {
    val phaseColors = LocalBrioPhaseColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(999.dp),
                clip = false,
                ambientColor = BrioPalette.WarmShadow,
                spotColor = BrioPalette.WarmShadow,
            )
            .clip(RoundedCornerShape(999.dp))
            .background(BrioPalette.SurfaceCard)
            .border(1.dp, phaseColors.softAccent.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
            .iosSpringPress()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
    ) {
        AuraSparkleIcon(size = 17.dp, tint = phaseColors.softAccent)
        Text(
            text = placeholder,
            fontFamily = LocalBrioUi.current,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            color = BrioPalette.InkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/* ==========================================================================
   CARD "Humor, Sintomas & Libido Hoje" — CSS .editorial-card
   lupa+pulso 17dp · título 13.5/700 · resumo 11 muted · chips .sym-pill
   ========================================================================== */
data class AuraBadge(
    val label: String,
    val glyph: BrioGlyphKey,
    val moodKey: String? = null,
    val symptomKey: String? = null,
)

@Composable
fun AuraMoodSummaryCard(
    title: String,
    summary: String,
    badges: List<AuraBadge>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ui = LocalBrioUi.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .iosSpringPress()
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AuraPulseSearchIcon(size = 17.dp, tint = BrioPalette.InkDark)
                Text(
                    text = title,
                    fontFamily = ui,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrioPalette.InkDark,
                )
            }
            AuraChevronRight(size = 15.dp, tint = LocalBrioSurfaces.current.inkMuted)
        }

        Text(
            text = summary,
            fontFamily = ui,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Normal,
            color = BrioPalette.InkMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
        )

        val rows = badges.take(8).chunked(4)
        rows.forEachIndexed { rowIndex, rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = if (rowIndex < rows.lastIndex) 10.dp else 0.dp),
            ) {
                rowItems.forEach { badge ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 2.dp, horizontal = 2.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .background(BrioPalette.TipHaloBg, CircleShape),
                        ) {
                            if (badge.moodKey != null) {
                                AuraMoodEmojiGlyph(
                                    moodKey = badge.moodKey,
                                    tint = BrioPalette.InkDark,
                                    size = 20.dp,
                                )
                            } else if (badge.symptomKey != null) {
                                AuraSymptomEmojiGlyph(
                                    symptomKey = badge.symptomKey,
                                    tint = BrioPalette.InkDark,
                                    size = 20.dp,
                                )
                            } else {
                                BrioVectorGlyph(
                                    key = badge.glyph,
                                    tint = BrioPalette.InkDark,
                                    size = 20.dp,
                                    strokeWidth = 1.4.dp,
                                )
                            }
                        }
                        Text(
                            text = badge.label,
                            fontFamily = ui,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = BrioPalette.InkMuted,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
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

/* ==========================================================================
   QUICK LOG + STORY CARDS — CSS .quick-log-card / .story-card-inner
   ========================================================================== */
@Composable
fun AuraQuickLogCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ui = LocalBrioUi.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .width(92.dp)
            .height(110.dp)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(18.dp),
                clip = false,
                ambientColor = BrioPalette.WarmShadow,
                spotColor = BrioPalette.WarmShadow,
            )
            .clip(RoundedCornerShape(18.dp))
            .background(BrioPalette.SurfaceCard)
            .border(1.dp, BrioPalette.CardHairline, RoundedCornerShape(18.dp))
            .iosSpringPress()
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
    ) {
        Text(
            text = "Registrar\nsintomas",
            fontFamily = ui,
            fontSize = 11.sp,
            lineHeight = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = BrioPalette.InkDark,
            textAlign = TextAlign.Center,
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(30.dp)
                .background(BrioPalette.AccentTeal, CircleShape),
        ) {
            Text(
                text = "+",
                color = LocalBrioPhaseColors.current.onPrimary,
                fontSize = 18.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun AuraStoryCard(
    kicker: String,
    title: String,
    kickerColor: Color,
    background: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val serif = LocalBrioSerif.current
    val ui = LocalBrioUi.current
    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .width(126.dp)
            .height(110.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(20.dp),
                clip = false,
                ambientColor = BrioPalette.WarmShadow,
                spotColor = BrioPalette.WarmShadow,
            )
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(background))
            .border(1.dp, BrioPalette.CarouselBorder, RoundedCornerShape(20.dp))
            .iosSpringPress()
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Text(
            text = kicker.uppercase(),
            fontFamily = ui,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.2.sp,
            color = kickerColor,
            maxLines = 1,
        )
        Text(
            text = title,
            fontFamily = serif,
            fontSize = 16.sp,
            lineHeight = 18.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = BrioPalette.InkDark,
            maxLines = 3,
        )
    }
}

/* ==========================================================================
   BOTTOM NAV — CSS .app-tabbar / .tab-btn
   ========================================================================== */
@Composable
fun AuraBottomNav(
    activeTab: AppPrimaryTab,
    onSelect: (AppPrimaryTab) -> Unit,
    modifier: Modifier = Modifier,
    moss: Boolean = false,
) {
    val ui = LocalBrioUi.current
    val phaseColors = LocalBrioPhaseColors.current
    val items = listOf(
        Triple(AppPrimaryTab.TODAY, "Hoje", AuraNavKind.HOME),
        Triple(AppPrimaryTab.MORE, "Fases", AuraNavKind.PHASES),
        Triple(AppPrimaryTab.DIARY, "Meu Corpo", AuraNavKind.BODY),
        Triple(AppPrimaryTab.CALENDAR, "Calendário", AuraNavKind.CALENDAR),
        Triple(AppPrimaryTab.COUPLE, "Casal", AuraNavKind.COUPLE),
    )

    val surfaces = LocalBrioSurfaces.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                when {
                    surfaces.isDark -> surfaces.navSurface
                    moss -> surfaces.mossCardBg.copy(alpha = 0.96f)
                    else -> surfaces.navSurface.copy(alpha = 0.96f)
                },
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(if (moss) surfaces.mossCardInk.copy(alpha = 0.14f) else surfaces.divider),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 6.dp, vertical = 6.dp),
        ) {
            items.forEach { (tab, label, kind) ->
                val active = tab == activeTab
                val interaction = remember(tab) { MutableInteractionSource() }
                val tint = when {
                    moss && active -> surfaces.mossCardInk
                    moss -> surfaces.mossCardInk.copy(alpha = 0.68f)
                    surfaces.isDark && active -> phaseColors.primary
                    active -> phaseColors.ink
                    else -> surfaces.navInactive
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .iosSpringPress(interaction)
                        .selectable(
                            selected = active,
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelect(tab) },
                        ),
                ) {
                    val iconScale by animateFloatAsState(
                        targetValue = if (active) 1.09f else 1f,
                        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
                        label = "navIconScale",
                    )
                    Box(
                        modifier = Modifier.graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        },
                    ) {
                        AuraNavGlyph(kind = kind, tint = tint, active = active, size = 18.dp)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = label,
                        fontFamily = ui,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                        color = tint,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 2.dp),
                    )
                }
            }
        }
    }
}

private enum class AuraNavKind { HOME, PHASES, BODY, CALENDAR, COUPLE }

@Composable
private fun AuraNavGlyph(
    kind: AuraNavKind,
    tint: Color,
    active: Boolean,
    size: Dp,
) {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width / 24f
        val stroke = Stroke(
            width = (if (active) 1.7.dp else 1.3.dp).toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val p = Path()

        when (kind) {
            AuraNavKind.HOME -> {
                p.moveTo(3f * s, 10.5f * s)
                p.lineTo(12f * s, 3f * s)
                p.lineTo(21f * s, 10.5f * s)
                p.lineTo(21f * s, 20f * s)
                p.lineTo(14f * s, 20f * s)
                p.lineTo(14f * s, 14f * s)
                p.lineTo(10f * s, 14f * s)
                p.lineTo(10f * s, 20f * s)
                p.lineTo(3f * s, 20f * s)
                p.close()
                drawPath(p, tint, style = stroke)
            }
            AuraNavKind.PHASES -> {
                p.moveTo(12f * s, 3f * s)
                p.cubicTo(16f * s, 7f * s, 16f * s, 17f * s, 12f * s, 21f * s)
                drawPath(p, tint, style = stroke)
                drawCircle(tint, radius = 2.2f * s, center = Offset(12f * s, 12f * s))
            }
            AuraNavKind.BODY -> {
                p.moveTo(4f * s, 15f * s)
                p.cubicTo(7f * s, 9f * s, 9f * s, 9f * s, 12f * s, 15f * s)
                p.cubicTo(15f * s, 21f * s, 17f * s, 21f * s, 20f * s, 11f * s)
                drawPath(p, tint, style = stroke)
            }
            AuraNavKind.CALENDAR -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(3f * s, 4f * s),
                    size = Size(18f * s, 17f * s),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f * s, 3f * s),
                    style = stroke,
                )
                drawLine(tint, Offset(3f * s, 9f * s), Offset(21f * s, 9f * s), stroke.width)
            }
            AuraNavKind.COUPLE -> {
                drawCircle(tint, radius = 4.6f * s, center = Offset(9.2f * s, 12f * s), style = stroke)
                drawCircle(tint, radius = 4.6f * s, center = Offset(14.8f * s, 12f * s), style = stroke)
            }
        }
    }
}
