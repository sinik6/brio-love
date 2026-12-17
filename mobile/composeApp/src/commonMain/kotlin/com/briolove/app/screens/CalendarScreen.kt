package com.briolove.app.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.briolove.app.state.AppOverlay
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
import com.briolove.app.ui.BotanicalTips4x3Grid
import com.briolove.app.ui.IntimacyHeartIndicator
import com.briolove.app.ui.auraAmbientBackground
import com.briolove.app.ui.iosSpringPress
import com.briolove.shared.cycle.CalendarDayCell
import com.briolove.shared.cycle.CalendarDayMarker
import com.briolove.shared.cycle.FlowLevel
import com.briolove.shared.intimacy.TriChoice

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
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(BrioPalette.AccentCoralSoft)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "Ciclo + Previsão",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrioPalette.AccentCoralInk,
                    )
                }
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
                            fontSize = 11.sp,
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

            CalendarLegend(modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp))

            if (selected != null) {
                val selDate = selected.date
                val dayLog = controller.getDailyLogForDate(selDate)
                val dayMoods = dayLog?.moods.orEmpty()
                val daySymptoms = dayLog?.sensations.orEmpty()
                val dayOrgasms = controller.orgasmCountOn(selDate)
                val dayHasSex = controller.hasIntimacyOn(selDate)
                val daySuggestions = controller.suggestionsForDate(selDate)
                val dayRituals = controller.recommendedRitualsForDate(selDate)

                AuraEditorialCard(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 15.dp, vertical = 14.dp),
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Dia ${selDate.dayOfMonth} de ${MONTH_NAMES[selDate.monthNumber - 1]}",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrioPalette.InkDark,
                        )
                        val isMenstrual = CalendarDayMarker.LOGGED_MENSTRUATION in selected.markers
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (isMenstrual) BrioPalette.AccentCoral else Color(0xFFF3ECE2))
                                .clickable {
                                    controller.recordCyclePeriod(selDate, selDate, FlowLevel.MEDIO)
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = if (isMenstrual) "Menstruação ativa" else "Marcar menstruação",
                                fontFamily = LocalBrioUi.current,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isMenstrual) Color.White else BrioPalette.InkDark,
                            )
                        }
                    }

                    Text(
                        text = daySummary(selected),
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = BrioPalette.InkMuted,
                        modifier = Modifier.padding(top = 3.dp, bottom = 10.dp),
                    )

                    Text(
                        text = dayLog?.let {
                            if (dayMoods.isEmpty() && daySymptoms.isEmpty()) "Diário preenchido."
                            else "${dayMoods.size} humor(es) · ${daySymptoms.size} sintoma(s) registrados"
                        } ?: "Nada registrado neste dia.",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.5.sp,
                        color = BrioPalette.InkSecondary,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    CalendarActionPill(
                        label = "Abrir diário desta data",
                        primary = true,
                        onClick = {
                            controller.dailyLogTargetDate = selDate
                            controller.activeOverlay = AppOverlay.DAILY_LOG
                        },
                    )

                    Text(
                        text = "RELAÇÃO ÍNTIMA",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = BrioPalette.InkMuted,
                        modifier = Modifier.padding(top = 10.dp, bottom = 6.dp),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val sexActive = dayHasSex && dayOrgasms <= 1
                        val twoActive = dayHasSex && dayOrgasms == 2
                        val overTwoActive = dayHasSex && dayOrgasms > 2
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (sexActive) BrioPalette.AccentCoral else Color(0xFFF3ECE2))
                                .clickable {
                                    controller.logIntimacyEvent(selDate, TriChoice.NAO_INFORMAR, emptyList(), TriChoice.SIM, 1)
                                }
                                .padding(horizontal = 11.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "Teve sexo",
                                fontFamily = LocalBrioUi.current,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (sexActive) Color.White else BrioPalette.InkDark,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (twoActive) BrioPalette.AccentCoral else Color(0xFFF3ECE2))
                                .clickable {
                                    controller.logIntimacyEvent(selDate, TriChoice.NAO_INFORMAR, emptyList(), TriChoice.SIM, 2)
                                }
                                .padding(horizontal = 11.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "2 orgasmos",
                                fontFamily = LocalBrioUi.current,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (twoActive) Color.White else BrioPalette.InkDark,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (overTwoActive) BrioPalette.AccentCoral else Color(0xFFF3ECE2))
                                .clickable {
                                    controller.logIntimacyEvent(selDate, TriChoice.NAO_INFORMAR, emptyList(), TriChoice.SIM, 3)
                                }
                                .padding(horizontal = 11.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "3+ orgasmos",
                                fontFamily = LocalBrioUi.current,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (overTwoActive) Color.White else BrioPalette.InkDark,
                            )
                        }
                    }
                }

                AuraEditorialCard(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 15.dp, vertical = 14.dp),
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                ) {
                    Text(
                        text = "Recomendações para o Dia ${selDate.dayOfMonth}",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrioPalette.InkDark,
                    )
                    val topSuggestion = daySuggestions.firstOrNull()
                    if (topSuggestion != null) {
                        Text(
                            text = topSuggestion.titularText,
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.5.sp,
                            lineHeight = 16.5.sp,
                            color = BrioPalette.InkMuted,
                            modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
                        )
                    }
                    BotanicalTips4x3Grid(
                        activeTips = dayRituals.toSet(),
                        onToggleTip = {},
                    )
                }
            }

        }
    }
}

/** Legenda logo abaixo da grade: explica círculos, pontos e coração. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarLegend(modifier: Modifier = Modifier) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        LegendDot(label = "Menstruação", kind = LegendKind.SOLID_CORAL)
        LegendDot(label = "Prevista", kind = LegendKind.DOTTED_CORAL)
        LegendDot(label = "Fértil", kind = LegendKind.DOTTED_TEAL)
        LegendDot(label = "Com registro", kind = LegendKind.LOG_DOT)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            IntimacyHeartIndicator(hasMultiOrgasm = false, hasOverTwoOrgasms = false, size = 10.dp, tint = BrioPalette.PhaseMenstrual)
            Text("Relação", fontFamily = LocalBrioUi.current, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = BrioPalette.InkMuted)
        }
    }
}

private fun daySummary(cell: CalendarDayCell): String = when {
    CalendarDayMarker.LOGGED_MENSTRUATION in cell.markers -> "Menstruação registrada."
    CalendarDayMarker.PREDICTED_MENSTRUATION in cell.markers -> "Menstruação prevista para este dia."
    CalendarDayMarker.FERTILE_WINDOW in cell.markers ||
        CalendarDayMarker.ESTIMATED_OVULATION in cell.markers -> "Janela fértil estimada."
    CalendarDayMarker.PMS_WINDOW in cell.markers -> "Janela pré-menstrual (TPM)."
    cell.hasDailyLog -> "Humor ou sintomas registrados."
    else -> "Dia sem marcações do ciclo."
}

@Composable
private fun CalendarActionPill(label: String, primary: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (primary) BrioPalette.AccentCoral else Color(0xFFF3ECE2))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (primary) Color.White else BrioPalette.InkDark,
        )
    }
}

/** Descrição falada do dia para leitores de tela. */
private fun dayA11yLabel(cell: CalendarDayCell, hasIntimacy: Boolean): String = buildList {
    add("${cell.date.dayOfMonth} de ${MONTH_NAMES[cell.date.monthNumber - 1]}")
    if (cell.isToday) add("hoje")
    if (CalendarDayMarker.LOGGED_MENSTRUATION in cell.markers) add("menstruação registrada")
    else if (CalendarDayMarker.PREDICTED_MENSTRUATION in cell.markers) add("menstruação prevista")
    if (CalendarDayMarker.FERTILE_WINDOW in cell.markers || CalendarDayMarker.ESTIMATED_OVULATION in cell.markers) add("janela fértil")
    if (cell.hasDailyLog) add("com registro")
    if (hasIntimacy) add("relação íntima")
}.joinToString(", ")

@Composable
private fun CalendarDay(
    cell: CalendarDayCell,
    selected: Boolean,
    hasIntimacy: Boolean = false,
    orgasmCount: Int = 0,
    onClick: () -> Unit,
) {
    val isLogged = CalendarDayMarker.LOGGED_MENSTRUATION in cell.markers
    val isPredicted = CalendarDayMarker.PREDICTED_MENSTRUATION in cell.markers
    val isFertile = CalendarDayMarker.FERTILE_WINDOW in cell.markers ||
        CalendarDayMarker.ESTIMATED_OVULATION in cell.markers

    val solid = isLogged
    val dashedCoral = !isLogged && isPredicted
    val dottedTeal = !solid && !dashedCoral && isFertile

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .iosSpringPress()
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = dayA11yLabel(cell, hasIntimacy)
                this.selected = selected
            },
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
                    // Tons "ink" garantem contraste AA no número (coral/azul puros ficavam ~3.5:1).
                    dashedCoral -> BrioPalette.AccentCoralInk
                    dottedTeal -> BrioPalette.AccentTealInk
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
                    hasOverTwoOrgasms = orgasmCount > 2,
                    size = 10.dp,
                    tint = BrioPalette.PhaseMenstrual,
                )
            } else if (cell.hasDailyLog) {
                // Ponto = dia com humor/sintomas registrados (antes era decorativo por dayOfMonth % 3/% 4).
                Dot(color = BrioPalette.AccentCoralInk)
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

private enum class LegendKind { SOLID_CORAL, DOTTED_CORAL, DOTTED_TEAL, LOG_DOT }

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
            LegendKind.LOG_DOT -> Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(BrioPalette.AccentCoralInk, CircleShape),
            )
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
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = BrioPalette.InkMuted,
            maxLines = 1,
        )
    }
}
