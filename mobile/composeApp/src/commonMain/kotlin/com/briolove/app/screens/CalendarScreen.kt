package com.briolove.app.screens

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.ui.AuraEditorialCard
import com.briolove.app.ui.AuraSegmentedPill
import com.briolove.app.ui.AuraTopBar
import com.briolove.app.ui.IntimacyHeartIndicator
import com.briolove.app.ui.auraAmbientBackground
import com.briolove.app.ui.iosSpringPress
import com.briolove.shared.cycle.CalendarDayCell
import com.briolove.shared.cycle.CalendarDayMarker

private val MONTH_NAMES = listOf(
    "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
    "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro",
)

/**
 * Artboard 05 — Calendário do ciclo (fusão Flo + editorial).
 */
@Composable
fun CalendarScreen(controller: BrioAppController) {
    val grid = controller.calendarGrid
    val monthLabel = "${MONTH_NAMES[grid.monthNumber - 1]} ${grid.year}"
    var showLogged by remember { mutableStateOf(true) }

    val selected = controller.selectedCalendarDay
        ?: grid.days.firstOrNull { it.isToday }
        ?: grid.days.firstOrNull()

    // Células iniciais vazias conforme o dia da semana do dia 1 (domingo = coluna 0)
    val leadingBlanks = runCatching {
        grid.days.first().date.dayOfWeek.ordinal % 7
    }.getOrDefault(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .auraAmbientBackground(com.briolove.app.ui.AuraWash.CORAL),
    ) {
        AuraTopBar(
            left = {
                Text(
                    text = monthLabel,
                    fontFamily = LocalBrioSerif.current,
                    fontSize = 22.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrioPalette.InkDark,
                    maxLines = 1,
                )
            },
            right = {
                AuraSegmentedPill(
                    leftLabel = "Registrado",
                    rightLabel = "Previsão",
                    leftSelected = showLogged,
                    onSelectLeft = { showLogged = true },
                    onSelectRight = { showLogged = false },
                )
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .padding(top = 6.dp),
        ) {
            AuraEditorialCard(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 16.dp),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("S", "T", "Q", "Q", "S", "S", "D").forEach { letter ->
                        Text(
                            text = letter,
                            fontFamily = LocalBrioUi.current,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrioPalette.InkMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Column(modifier = Modifier.padding(top = 10.dp)) {
                    val cells: List<CalendarDayCell?> =
                        List(leadingBlanks) { null } + grid.days
                    cells.chunked(7).forEach { week ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 9.dp),
                        ) {
                            repeat(7) { idx ->
                                val cell = week.getOrNull(idx)
                                Box(modifier = Modifier.weight(1f)) {
                                    if (cell != null) {
                                        CalendarDay(
                                            cell = cell,
                                            selected = selected?.date == cell.date,
                                            modeLogged = showLogged,
                                            hasIntimacy = controller.hasIntimacyOn(cell.date) || CalendarDayMarker.INTIMACY_DISCREET in cell.markers,
                                            orgasmCount = controller.orgasmCountOn(cell.date),
                                            onClick = { controller.selectedCalendarDay = cell },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AuraEditorialCard(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 15.dp, vertical = 12.dp),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            ) {
                Text(
                    text = selected?.let { "Dia ${it.date.dayOfMonth} de ${MONTH_NAMES[it.date.monthNumber - 1]}" }
                        ?: "Selecione um dia",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrioPalette.InkDark,
                )
                Text(
                    text = selected?.let { daySummary(it) } ?: "Toque em qualquer dia para ver os detalhes.",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 14.dp),
            ) {
                LegendDot(label = "Menstruação", kind = LegendKind.SOLID_CORAL)
                LegendDot(label = "Previsão", kind = LegendKind.DOTTED_CORAL)
                LegendDot(label = "Janela Fértil", kind = LegendKind.DOTTED_TEAL)
            }
        }
    }
}

private fun daySummary(cell: CalendarDayCell): String = when {
    CalendarDayMarker.LOGGED_MENSTRUATION in cell.markers -> "Menstruação registrada · Toque novamente para remover"
    CalendarDayMarker.PREDICTED_MENSTRUATION in cell.markers -> "Menstruação prevista para este dia."
    CalendarDayMarker.FERTILE_WINDOW in cell.markers ||
        CalendarDayMarker.ESTIMATED_OVULATION in cell.markers -> "Janela fértil estimada · Use preservativo se não deseja engravidar."
    CalendarDayMarker.PMS_WINDOW in cell.markers -> "Janela pré-menstrual (TPM)."
    cell.hasDailyLog -> "Você registrou humor ou sintomas neste dia."
    else -> "Sem registros. Toque para adicionar uma marcação."
}

@Composable
private fun CalendarDay(
    cell: CalendarDayCell,
    selected: Boolean,
    modeLogged: Boolean,
    hasIntimacy: Boolean = false,
    orgasmCount: Int = 0,
    onClick: () -> Unit,
) {
    val isLogged = CalendarDayMarker.LOGGED_MENSTRUATION in cell.markers
    val isPredicted = CalendarDayMarker.PREDICTED_MENSTRUATION in cell.markers
    val isFertile = CalendarDayMarker.FERTILE_WINDOW in cell.markers ||
        CalendarDayMarker.ESTIMATED_OVULATION in cell.markers

    val solid = modeLogged && isLogged
    val dashedCoral = !modeLogged && (isLogged || isPredicted)
    val dottedTeal = !solid && !dashedCoral && isFertile

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .iosSpringPress()
            .clickable(onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(31.dp)
                .then(
                    when {
                        solid -> Modifier.background(BrioPalette.AccentCoral, CircleShape)
                        else -> Modifier
                    },
                )
                .then(
                    if (selected) {
                        Modifier.drawBehind {
                            drawCircle(
                                color = BrioPalette.AccentAmber,
                                radius = size.minDimension / 2f + 2.dp.toPx(),
                                style = Stroke(width = 2.dp.toPx()),
                            )
                        }
                    } else {
                        Modifier
                    },
                ),
        ) {
            if (dashedCoral) {
                Canvas(modifier = Modifier.size(31.dp)) {
                    drawCircle(
                        color = BrioPalette.AccentCoral,
                        style = Stroke(
                            width = 1.6.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 3.4f), 0f),
                        ),
                    )
                }
            }
            if (dottedTeal) {
                Canvas(modifier = Modifier.size(31.dp)) {
                    drawCircle(
                        color = BrioPalette.AccentTeal,
                        style = Stroke(
                            width = 1.6.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 3.4f), 0f),
                        ),
                    )
                }
            }
            Text(
                text = cell.date.dayOfMonth.toString(),
                fontFamily = LocalBrioUi.current,
                fontSize = 12.5.sp,
                fontWeight = if (solid || dashedCoral || dottedTeal) FontWeight.Bold else FontWeight.SemiBold,
                color = when {
                    solid -> Color.White
                    dashedCoral -> BrioPalette.AccentCoral
                    dottedTeal -> BrioPalette.AccentTeal
                    else -> BrioPalette.InkDark
                },
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.height(10.dp),
        ) {
            if (hasIntimacy) {
                IntimacyHeartIndicator(
                    hasMultiOrgasm = orgasmCount > 1,
                    size = 10.dp,
                    tint = BrioPalette.PhaseMenstrual,
                )
            } else if (modeLogged && (isLogged || cell.date.dayOfMonth % 3 == 0)) {
                Dot(color = BrioPalette.AccentCoral)
            }
            if (modeLogged && cell.date.dayOfMonth % 4 == 0) {
                Dot(color = Color(0xFFA59D92))
            }
        }
    }
}

@Composable
private fun Dot(color: Color) {
    Box(
        modifier = Modifier
            .size(3.5.dp)
            .background(color, CircleShape),
    )
}

private enum class LegendKind { SOLID_CORAL, DOTTED_CORAL, DOTTED_TEAL }

@Composable
private fun LegendDot(label: String, kind: LegendKind) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        when (kind) {
            LegendKind.SOLID_CORAL -> Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(BrioPalette.AccentCoral, CircleShape),
            )
            LegendKind.DOTTED_CORAL -> Canvas(modifier = Modifier.size(9.dp)) {
                drawCircle(
                    color = BrioPalette.AccentCoral,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.2f, 2.2f), 0f),
                    ),
                )
            }
            LegendKind.DOTTED_TEAL -> Canvas(modifier = Modifier.size(9.dp)) {
                drawCircle(
                    color = BrioPalette.AccentTeal,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.2f, 2.2f), 0f),
                    ),
                )
            }
        }
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = BrioPalette.InkMuted,
            maxLines = 1,
        )
    }
}
