package com.briolove.app.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import com.briolove.app.ui.AuraAsteriskIcon
import com.briolove.app.ui.AuraDnaIcon
import com.briolove.app.ui.AuraEditorialCard
import com.briolove.app.ui.AuraScreenTopBar
import com.briolove.app.ui.AuraStepsIcon
import com.briolove.app.ui.AuraThermometerIcon
import com.briolove.app.ui.auraAmbientBackground
import com.briolove.app.ui.iosSpringPress
import com.briolove.shared.prediction.CyclePhase
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Artboard 04 — Meu Corpo / Níveis hormonais.
 * Mesma spline gaussiana do HTML (`hormoneValue`) e legenda isolável.
 */
private enum class HormoneSeries(val label: String, val color: Color) {
    ESTROGEN("estrogênio", BrioPalette.HormoneEstrogen),
    PROGESTERONE("progesterona", BrioPalette.HormoneProgesterone),
    TESTOSTERONE("testosterona", BrioPalette.HormoneTestosterone),
}

private fun hormoneValue(series: HormoneSeries, d: Float): Float = when (series) {
    HormoneSeries.ESTROGEN -> {
        val peak1 = 0.88f * exp(-((d - 13.2f) / 3.1f).pow(2f))
        val peak2 = 0.44f * exp(-((d - 21.5f) / 4.2f).pow(2f))
        minOf(0.95f, 0.1f + peak1 + peak2)
    }
    HormoneSeries.PROGESTERONE -> {
        val luteal = 0.78f * exp(-((d - 21f) / 4.6f).pow(2f))
        val daytime = if (d > 12f) luteal else 0.02f
        minOf(0.9f, 0.06f + daytime)
    }
    HormoneSeries.TESTOSTERONE -> {
        val bump = 0.24f * exp(-((d - 14f) / 3.5f).pow(2f))
        0.09f + bump
    }
}

private data class PhaseCopy(val manageTitle: String, val manageCopy: String)

private fun phaseCopyFor(phase: CyclePhase): PhaseCopy = when (phase) {
    CyclePhase.MENSTRUAL -> PhaseCopy(
        "Cuidando do corpo na menstruação",
        "Priorize hidratação morna, descanso restaurador e alimentos ricos em ferro e magnésio para suavizar contrações uterinas.",
    )
    CyclePhase.FOLLICULAR -> PhaseCopy(
        "Aproveitando a fase folicular",
        "Com o aumento da sensibilidade à insulina e da energia, treinos de força leve e novos projetos fluem com mais facilidade.",
    )
    CyclePhase.OVULATORY -> PhaseCopy(
        "Equilíbrio na janela ovulatória",
        "Pico de comunicação e vitalidade. Mantenha boa hidratação e observe sinais sutis como temperatura basal e secreção.",
    )
    CyclePhase.LUTEAL -> PhaseCopy(
        "Lidando com sintomas da fase lútea",
        "O tecido do folículo dominante forma o corpo lúteo, produzindo progesterona e estrogênio. Prefira movimentos suaves como yoga e vitaminas do complexo B.",
    )
}

private fun hormoneCopyFor(phase: CyclePhase): String = when (phase) {
    CyclePhase.MENSTRUAL -> "Estrogênio e progesterona estão em níveis baixos no início do ciclo, sinalizando a renovação do endométrio."
    CyclePhase.FOLLICULAR -> "O estrogênio sobe gradualmente enquanto os folículos amadurecem, elevando disposição, clareza mental e vitalidade."
    CyclePhase.OVULATORY -> "O estrogênio atinge o pico, disparando o aumento do hormônio luteinizante (LH), que leva à liberação do óvulo maduro."
    CyclePhase.LUTEAL -> "A progesterona assume o protagonismo após a ovulação, preparando o organismo e elevando levemente a temperatura basal."
}

@Composable
fun HormonesAndReportScreen(controller: BrioAppController) {
    val ring = controller.ringState
    var isolated by remember { mutableStateOf<HormoneSeries?>(null) }
    var inspectedDay by remember(ring.cycleDay) {
        mutableStateOf(ring.cycleDay.coerceIn(1, 28).toFloat())
    }
    val dayInt = inspectedDay.roundToInt().coerceIn(1, 28)
    val copy = phaseCopyFor(ring.phase)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .auraAmbientBackground(),
    ) {
        AuraScreenTopBar(
            title = "Meu Corpo",
            onBack = { controller.activeTab = AppPrimaryTab.TODAY },
            titleSizeSp = 21f,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .padding(top = 6.dp),
        ) {
            // Card 1 — spline hormonal
            AuraEditorialCard(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier.padding(bottom = 8.dp),
                ) {
                    AuraDnaIcon(size = 20.dp)
                    Text(
                        text = "Níveis hormonais",
                        fontFamily = LocalBrioSerif.current,
                        fontSize = 22.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrioPalette.InkDark,
                    )
                }
                Text(
                    text = hormoneCopyFor(ring.phase),
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.5.sp,
                    lineHeight = 17.sp,
                    color = BrioPalette.InkMuted,
                )

                HormoneSpline(
                    currentDay = dayInt,
                    isolated = isolated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .padding(top = 8.dp),
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    HormoneSeries.entries.forEach { series ->
                        val dimmed = isolated != null && isolated != series
                        Text(
                            text = series.label,
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = series.color.copy(alpha = if (dimmed) 0.3f else 1f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    isolated = if (isolated == series) null else series
                                }
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                    }
                }

            }

            // Card 2 — manejo da fase
            AuraEditorialCard(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier.padding(bottom = 6.dp),
                ) {
                    AuraAsteriskIcon(size = 19.dp)
                    Text(
                        text = copy.manageTitle,
                        fontFamily = LocalBrioSerif.current,
                        fontSize = 19.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrioPalette.InkDark,
                    )
                }
                Text(
                    text = copy.manageCopy,
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.5.sp,
                    lineHeight = 17.sp,
                    color = BrioPalette.InkMuted,
                )
            }

            // Bio strip — temperatura basal e passos
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
            ) {
                BioPill(
                    value = "36,48 °C",
                    label = "Temp. Basal",
                    icon = { AuraThermometerIcon(size = 17.dp) },
                    modifier = Modifier.weight(1f),
                )
                BioPill(
                    value = "4.820",
                    label = "Passos hoje",
                    icon = { AuraStepsIcon(size = 17.dp) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BioPill(
    value: String,
    label: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(horizontal = 12.dp, vertical = 11.dp),
    ) {
        icon()
        Column {
            Text(
                text = value,
                fontFamily = LocalBrioUi.current,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = BrioPalette.InkDark,
            )
            Text(
                text = label,
                fontFamily = LocalBrioUi.current,
                fontSize = 10.sp,
                color = BrioPalette.InkMuted,
            )
        }
    }
}

@Composable
private fun HormoneSpline(
    currentDay: Int,
    isolated: HormoneSeries?,
    modifier: Modifier = Modifier,
) {
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        reveal.animateTo(1f, tween(durationMillis = 2000, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)))
    }
    val animDay by animateFloatAsState(
        targetValue = currentDay.toFloat(),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessVeryLow),
        label = "hormoneSplineDay",
    )

    Canvas(modifier = modifier) {
        val padX = 8.dp.toPx()
        val padY = 12.dp.toPx()
        val w = size.width
        val h = size.height
        fun toX(d: Float) = padX + ((d - 1f) / 27f) * (w - padX * 2f)
        fun toY(v: Float) = h - padY - v * (h - padY * 2f)

        // Linha de base #EFE7DC
        drawLine(
            color = Color(0xFFEFE7DC),
            start = androidx.compose.ui.geometry.Offset(padX, h - padY),
            end = androidx.compose.ui.geometry.Offset(w - padX, h - padY),
            strokeWidth = 1.dp.toPx(),
        )

        val maxFullDay = 1f + 27f * reveal.value
        val targetDay = 1f + (animDay - 1f) * reveal.value

        HormoneSeries.entries.forEach { series ->
            val opFull = if (isolated != null && isolated != series) 0.14f else 1f
            val opFade = if (isolated != null && isolated != series) 0.05f else 0.18f

            val full = Path()
            var d = 1f
            while (d <= maxFullDay) {
                val x = toX(d)
                val y = toY(hormoneValue(series, d))
                if (d == 1f) full.moveTo(x, y) else full.lineTo(x, y)
                d += 0.5f
            }
            full.lineTo(toX(maxFullDay), toY(hormoneValue(series, maxFullDay)))
            drawPath(
                path = full,
                color = series.color,
                alpha = opFade,
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
            )

            val active = Path()
            var a = 1f
            while (a <= targetDay) {
                val x = toX(a)
                val y = toY(hormoneValue(series, a))
                if (a == 1f) active.moveTo(x, y) else active.lineTo(x, y)
                a += 0.5f
            }
            active.lineTo(toX(targetDay), toY(hormoneValue(series, targetDay)))
            drawPath(
                path = active,
                color = series.color,
                alpha = opFull,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
            )

            val cx = toX(targetDay)
            val cy = toY(hormoneValue(series, targetDay))
            drawCircle(color = series.color, radius = 4.2.dp.toPx(), center = androidx.compose.ui.geometry.Offset(cx, cy), alpha = opFull)
            drawCircle(
                color = Color.White,
                radius = 4.2.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(cx, cy),
                alpha = opFull,
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }
    }
}

@Composable
private fun AuraDayScrubber(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier.height(22.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFFEFE7DC)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth((value - 1f) / 27f)
                .height(4.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(BrioPalette.AccentAmber),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth((value - 1f) / 27f)
                .padding(end = 7.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .background(Color.White, CircleShape)
                    .border(2.dp, BrioPalette.AccentAmber, CircleShape),
            )
        }
    }
}
