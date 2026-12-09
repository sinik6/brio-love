package com.briolove.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.LocalBrioColors
import com.briolove.app.ui.CalendarMarkerGlyph
import com.briolove.shared.cycle.CalendarDayCell
import com.briolove.shared.cycle.CalendarDayMarker

/**
 * Tela 3 (Seção 9): Calendário mensal com legenda por cor + ícone vetorial (RF06) e detalhe do dia.
 */
@Composable
fun CalendarScreen(controller: BrioAppController) {
    val grid = controller.calendarGrid
    val selected = controller.selectedCalendarDay ?: grid.days.firstOrNull { it.isToday }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedButton(
                onClick = {
                    if (controller.calendarMonth == 1) {
                        controller.calendarMonth = 12
                        controller.calendarYear -= 1
                    } else {
                        controller.calendarMonth -= 1
                    }
                    controller.selectedCalendarDay = null
                },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text("Mês anterior")
            }

            Text(
                text = "${monthNamePtBr(grid.monthNumber)} ${grid.year}",
                style = MaterialTheme.typography.headlineSmall,
            )

            OutlinedButton(
                onClick = {
                    if (controller.calendarMonth == 12) {
                        controller.calendarMonth = 1
                        controller.calendarYear += 1
                    } else {
                        controller.calendarMonth += 1
                    }
                    controller.selectedCalendarDay = null
                },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text("Próximo")
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Grade de 7 colunas com células >= 48dp de altura (WCAG 2.5.8)
                val rows = grid.days.chunked(7)
                rows.forEach { week ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        week.forEach { cell ->
                            CalendarDayButton(
                                cell = cell,
                                isSelected = selected?.date == cell.date,
                                onClick = { controller.selectedCalendarDay = cell },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(7 - week.size) {
                            SpacerCell(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Legenda acessível: Cor + Glifo Vetorial + Rótulo (RF06)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Legenda acessível (cor e forma)", style = MaterialTheme.typography.titleSmall)
                CalendarDayMarker.entries.chunked(2).forEach { pair ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        pair.forEach { marker ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                CalendarMarkerGlyph(marker = marker, size = 12.dp)
                                Text(
                                    text = marker.accessibilityLabelPtBr,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (selected != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Dia ${selected.date}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    val desc = if (selected.markers.isEmpty()) {
                        "Sem eventos ou previsões marcadas para esta data."
                    } else {
                        selected.markers.joinToString(" · ") { it.accessibilityLabelPtBr }
                    }
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (selected.hasDailyLog) {
                        Text(
                            text = "Possui diário registrado nesta data.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayButton(
    cell: CalendarDayCell,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalBrioColors.current
    val bgColor = when {
        CalendarDayMarker.LOGGED_MENSTRUATION in cell.markers -> semantic.menstrualContainer
        CalendarDayMarker.ESTIMATED_OVULATION in cell.markers -> semantic.ovulationContainer
        CalendarDayMarker.FERTILE_WINDOW in cell.markers -> semantic.fertileContainer
        CalendarDayMarker.PMS_WINDOW in cell.markers -> semantic.pmsContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        isSelected || cell.isToday -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }
    val a11yText = buildString {
        append("Dia ${cell.date.dayOfMonth}. ")
        if (cell.markers.isNotEmpty()) {
            append(cell.markers.joinToString(", ") { it.accessibilityLabelPtBr })
        }
    }

    Surface(
        color = bgColor,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(if (isSelected || cell.isToday) 2.dp else 1.dp, borderColor),
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .semantics { contentDescription = a11yText }
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
        ) {
            Text(
                text = cell.date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (cell.isToday) FontWeight.Bold else FontWeight.Normal,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                cell.markers.take(3).forEach { marker ->
                    CalendarMarkerGlyph(marker = marker, size = 9.dp)
                }
            }
        }
    }
}

@Composable
private fun SpacerCell(modifier: Modifier = Modifier) {
    Column(modifier = modifier.defaultMinSize(minHeight = 52.dp)) {}
}

private fun monthNamePtBr(m: Int): String = when (m) {
    1 -> "Janeiro"
    2 -> "Fevereiro"
    3 -> "Março"
    4 -> "Abril"
    5 -> "Maio"
    6 -> "Junho"
    7 -> "Julho"
    8 -> "Agosto"
    9 -> "Setembro"
    10 -> "Outubro"
    11 -> "Novembro"
    else -> "Dezembro"
}
