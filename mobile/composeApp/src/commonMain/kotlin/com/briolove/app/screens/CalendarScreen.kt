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
import androidx.compose.runtime.remember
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
import com.briolove.app.state.DiarySectionFilter
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioSurfaces
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.theme.phaseColorSchemeFor
import com.briolove.app.ui.AuraEditorialCard
import com.briolove.app.ui.AuraMonthChevron
import com.briolove.app.ui.AuraRoundIconButton
import com.briolove.app.ui.AuraSymPill
import com.briolove.app.ui.AuraTopBar
import com.briolove.app.ui.IntimacyHeartIndicator
import com.briolove.app.ui.auraAmbientBackground
import com.briolove.app.ui.iosSpringPress
import com.briolove.app.ui.phaseAmbientBackground
import com.briolove.shared.cycle.CalendarDayCell
import com.briolove.shared.cycle.CalendarDayMarker
import com.briolove.shared.domain.ShareCategory
import com.briolove.shared.prediction.CyclePhase

private val MONTH_NAMES = listOf(
    "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
    "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro",
)

/**
 * Artboard 05 — Calendário do ciclo (fusão Flo + editorial).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarScreen(controller: BrioAppController) {
    val isPartner = controller.activeRole == "parceiro"
    val canSeePhases = controller.canPartnerAccess(ShareCategory.FASES)
    val canSeeMoods = controller.canPartnerAccess(ShareCategory.HUMOR)
    val canSeeSymptoms = controller.canPartnerAccess(ShareCategory.SINTOMAS)
    val canSeeRelations = controller.canPartnerAccess(ShareCategory.RELACOES)

    val grid = controller.calendarGrid
    val monthLabel = "${MONTH_NAMES[grid.monthNumber - 1]} ${grid.year}"
    val isCurrentMonth = grid.year == controller.today.year && grid.monthNumber == controller.today.monthNumber

    val selected = controller.selectedCalendarDay
        ?: grid.days.firstOrNull { it.isToday }
        ?: grid.days.firstOrNull()

    // Células iniciais vazias conforme o dia da semana do dia 1 (segunda = coluna 0)
    val leadingBlanks = runCatching {
        grid.days.first().date.dayOfWeek.ordinal % 7
    }.getOrDefault(0)

    val surfaces = LocalBrioSurfaces.current
    val phaseColors = LocalBrioPhaseColors.current
    val menstrualScheme = remember(surfaces.isDark) {
        phaseColorSchemeFor(CyclePhase.MENSTRUAL, isFertileDay = false, darkTheme = surfaces.isDark)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .phaseAmbientBackground(),
    ) {
        if (!canSeePhases) {
            AuraTopBar(
                left = {
                    Text(
                        text = "Calendário",
                        fontFamily = LocalBrioSerif.current,
                        fontSize = 22.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrioPalette.InkDark,
                        maxLines = 1,
                    )
                },
            )
            Column(modifier = Modifier.padding(16.dp)) {
                AuraEditorialCard {
                    Text(
                        text = "No tempinho dela",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrioPalette.InkDark,
                    )
                    Text(
                        text = if (controller.isLinkPaused) {
                            "O compartilhamento está em uma pausa rápida agora."
                        } else {
                            "Por enquanto, o calendário do ciclo está guardado só para ela."
                        },
                        fontFamily = LocalBrioUi.current,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = BrioPalette.InkMuted,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
            return@Column
        }

        AuraTopBar(
            left = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AuraRoundIconButton(
                        desc = "Mês anterior",
                        onClick = { controller.shiftCalendarMonth(-1) },
                    ) {
                        AuraMonthChevron(back = true, size = 15.dp, tint = BrioPalette.InkDark)
                    }
                    Text(
                        text = monthLabel,
                        fontFamily = LocalBrioSerif.current,
                        fontSize = 19.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrioPalette.InkDark,
                        maxLines = 1,
                    )
                    AuraRoundIconButton(
                        desc = "Próximo mês",
                        onClick = { controller.shiftCalendarMonth(1) },
                    ) {
                        AuraMonthChevron(back = false, size = 15.dp, tint = BrioPalette.InkDark)
                    }
                }
            },
            right = {
                if (!isCurrentMonth) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(phaseColors.primary)
                            .clickable(role = Role.Button) { controller.jumpCalendarToToday() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "Hoje",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = phaseColors.onPrimary,
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(phaseColors.container)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = "Ciclo + Previsão",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (surfaces.isDark) phaseColors.ink else phaseColors.primary,
                        )
                    }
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
                    listOf(
                        "S" to "Segunda-feira",
                        "T" to "Terça-feira",
                        "Q" to "Quarta-feira",
                        "Q" to "Quinta-feira",
                        "S" to "Sexta-feira",
                        "S" to "Sábado",
                        "D" to "Domingo",
                    ).forEach { (letter, fullName) ->
                        Text(
                            text = letter,
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrioPalette.InkMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { contentDescription = fullName },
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
                                            hasIntimacy = canSeeRelations && (controller.hasIntimacyOn(cell.date) || CalendarDayMarker.INTIMACY_DISCREET in cell.markers),
                                            orgasmCount = if (canSeeRelations) controller.orgasmCountOn(cell.date) else 0,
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
                val dayMoods = if (canSeeMoods) dayLog?.moods.orEmpty() else emptyList()
                val daySymptoms = if (canSeeSymptoms) dayLog?.sensations.orEmpty() else emptyList()
                val dayOrgasms = if (canSeeRelations) controller.orgasmCountOn(selDate) else 0
                val dayHasSex = canSeeRelations && controller.hasIntimacyOn(selDate)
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
                        if (!isPartner) {
                            val isMenstrual = CalendarDayMarker.LOGGED_MENSTRUATION in selected.markers
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (isMenstrual) menstrualScheme.primary else surfaces.surfaceChip)
                                    .clickable(role = Role.Button) {
                                        controller.toggleMenstrualDay(selDate)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = if (isMenstrual) "Menstruação ativa" else "Marcar menstruação",
                                    fontFamily = LocalBrioUi.current,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isMenstrual) menstrualScheme.onPrimary else surfaces.inkPrimary,
                                )
                            }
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

                    if (canSeeMoods || canSeeSymptoms) {
                        Text(
                            text = when {
                                dayLog == null -> "Nada anotado neste dia."
                                dayMoods.isEmpty() && daySymptoms.isEmpty() -> "Diário preenchido."
                                else -> buildList {
                                    if (canSeeMoods && dayMoods.isNotEmpty()) add("${dayMoods.size} humor(es)")
                                    if (canSeeSymptoms && daySymptoms.isNotEmpty()) add("${daySymptoms.size} sintoma(s)")
                                }.joinToString(" · ").ifEmpty { "Diário preenchido." }
                            },
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.5.sp,
                            color = BrioPalette.InkSecondary,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }

                    if (!isPartner) {
                        CalendarActionPill(
                            label = "Abrir diário desta data",
                            primary = true,
                            onClick = { controller.openDailyLog(selDate, DiarySectionFilter.ALL) },
                        )

                        Text(
                            text = "MOMENTO A DOIS",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = BrioPalette.InkMuted,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            val sexActive = dayHasSex && dayOrgasms <= 1
                            val twoActive = dayHasSex && dayOrgasms == 2
                            val overTwoActive = dayHasSex && dayOrgasms > 2
                            QuickIntimacyChip(
                                label = "Sem registro",
                                active = !dayHasSex,
                                onClick = { controller.setQuickIntimacyForDate(selDate, null) },
                            )
                            QuickIntimacyChip(
                                label = "Momento a dois",
                                active = sexActive,
                                onClick = { controller.setQuickIntimacyForDate(selDate, if (sexActive) null else 1) },
                            )
                            QuickIntimacyChip(
                                label = "2 orgasmos",
                                active = twoActive,
                                onClick = { controller.setQuickIntimacyForDate(selDate, if (twoActive) null else 2) },
                            )
                            QuickIntimacyChip(
                                label = "3+ orgasmos",
                                active = overTwoActive,
                                onClick = { controller.setQuickIntimacyForDate(selDate, if (overTwoActive) null else 3) },
                            )
                        }
                        Box(modifier = Modifier.height(8.dp))
                        CalendarActionPill(
                            label = "Detalhes e proteção",
                            primary = false,
                            onClick = { controller.openIntimacyLog(selDate) },
                        )
                    }
                }

                AuraEditorialCard(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 15.dp, vertical = 14.dp),
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                ) {
                    Text(
                        text = "Cuidados sugeridos para ${selDate.dayOfMonth}/${selDate.monthNumber}",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrioPalette.InkDark,
                    )
                    val topSuggestion = daySuggestions.firstOrNull()
                    if (topSuggestion != null) {
                        Text(
                            text = if (isPartner) topSuggestion.partnerText else topSuggestion.titularText,
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.5.sp,
                            lineHeight = 16.5.sp,
                            color = BrioPalette.InkMuted,
                            modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
                        )
                    }
                    if (dayRituals.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            dayRituals.forEach { ritual ->
                                AuraSymPill(label = ritual)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickIntimacyChip(label: String, active: Boolean, onClick: () -> Unit) {
    val phaseColors = LocalBrioPhaseColors.current
    val surfaces = LocalBrioSurfaces.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) phaseColors.primary else surfaces.surfaceChip)
            .border(1.dp, if (active) phaseColors.primary else surfaces.borderHairline, RoundedCornerShape(999.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (active) phaseColors.onPrimary else surfaces.inkPrimary,
        )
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
    val phaseColors = LocalBrioPhaseColors.current
    val surfaces = LocalBrioSurfaces.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (primary) phaseColors.primary else surfaces.surfaceChip)
            .border(1.dp, if (primary) phaseColors.primary else surfaces.borderHairline, RoundedCornerShape(999.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
    ) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (primary) phaseColors.onPrimary else surfaces.inkPrimary,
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
    val surfaces = LocalBrioSurfaces.current
    val phaseColors = LocalBrioPhaseColors.current
    val menstrualScheme = remember(surfaces.isDark) {
        phaseColorSchemeFor(CyclePhase.MENSTRUAL, isFertileDay = false, darkTheme = surfaces.isDark)
    }
    val ovulatoryScheme = remember(surfaces.isDark) {
        phaseColorSchemeFor(CyclePhase.OVULATORY, isFertileDay = true, darkTheme = surfaces.isDark)
    }

    val isLogged = CalendarDayMarker.LOGGED_MENSTRUATION in cell.markers
    val isPredicted = CalendarDayMarker.PREDICTED_MENSTRUATION in cell.markers
    val isFertile = CalendarDayMarker.FERTILE_WINDOW in cell.markers ||
        CalendarDayMarker.ESTIMATED_OVULATION in cell.markers

    val solid = isLogged
    val dashedCoral = !isLogged && isPredicted
    val dottedTeal = !solid && !dashedCoral && isFertile

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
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
                .size(34.dp)
                .drawBehind {
                    val c = center
                    val innerR = size.minDimension / 2f
                    val dashStroke = 1.6.dp.toPx()
                    if (solid) {
                        drawCircle(
                            color = menstrualScheme.primary,
                            radius = innerR,
                            center = c,
                        )
                    }
                    if (dashedCoral) {
                        drawCircle(
                            color = menstrualScheme.primary,
                            radius = innerR - dashStroke / 2f,
                            center = c,
                            style = Stroke(
                                width = dashStroke,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.2f, 4.2f), 0f),
                            ),
                        )
                    }
                    if (dottedTeal) {
                        drawCircle(
                            color = ovulatoryScheme.primary,
                            radius = innerR - dashStroke / 2f,
                            center = c,
                            style = Stroke(
                                width = dashStroke,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.2f, 4.2f), 0f),
                            ),
                        )
                    }
                    if (selected) {
                        val ringStroke = 1.8.dp.toPx()
                        drawCircle(
                            color = phaseColors.primary,
                            radius = innerR + 2.4.dp.toPx(),
                            center = c,
                            style = Stroke(width = ringStroke),
                        )
                    }
                },
        ) {
            Text(
                text = cell.date.dayOfMonth.toString(),
                fontFamily = LocalBrioUi.current,
                fontSize = 12.5.sp,
                lineHeight = 12.5.sp,
                textAlign = TextAlign.Center,
                fontWeight = if (solid || dashedCoral || dottedTeal || selected) FontWeight.Bold else FontWeight.SemiBold,
                color = when {
                    solid -> menstrualScheme.onPrimary
                    dashedCoral -> if (surfaces.isDark) menstrualScheme.ink else menstrualScheme.ink
                    dottedTeal -> if (surfaces.isDark) ovulatoryScheme.ink else ovulatoryScheme.ink
                    else -> surfaces.inkPrimary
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
                    tint = menstrualScheme.primary,
                )
            } else if (cell.hasDailyLog) {
                Dot(color = phaseColors.primary)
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
    val surfaces = LocalBrioSurfaces.current
    val phaseColors = LocalBrioPhaseColors.current
    val menstrualColor = remember(surfaces.isDark) {
        phaseColorSchemeFor(CyclePhase.MENSTRUAL, isFertileDay = false, darkTheme = surfaces.isDark).primary
    }
    val ovulatoryColor = remember(surfaces.isDark) {
        phaseColorSchemeFor(CyclePhase.OVULATORY, isFertileDay = true, darkTheme = surfaces.isDark).primary
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        when (kind) {
            LegendKind.SOLID_CORAL -> Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(menstrualColor, CircleShape),
            )
            LegendKind.DOTTED_CORAL -> Canvas(modifier = Modifier.size(9.dp)) {
                drawCircle(
                    color = menstrualColor,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.6f, 2.4f), 0f),
                    ),
                )
            }
            LegendKind.LOG_DOT -> Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(phaseColors.primary, CircleShape),
            )
            LegendKind.DOTTED_TEAL -> Canvas(modifier = Modifier.size(9.dp)) {
                drawCircle(
                    color = ovulatoryColor,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.6f, 2.4f), 0f),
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
