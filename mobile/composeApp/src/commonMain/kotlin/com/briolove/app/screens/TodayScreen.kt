package com.briolove.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.LocalBrioColors
import com.briolove.app.ui.CycleRingCanvas
import com.briolove.shared.domain.ShareCategory
import com.briolove.shared.prediction.CyclePredictor
import com.briolove.shared.prediction.FertilityForecast

/**
 * Tela 2 (Seção 9): Hoje — anel do ciclo, fase ativa, cartão educativo, sugestões com precedência e feedback.
 */
@Composable
fun TodayScreen(controller: BrioAppController) {
    val ring = controller.ringState
    val prediction = controller.prediction
    val semantic = LocalBrioColors.current
    val isPartner = controller.activeRole == "parceiro"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (isPartner) {
            PartnerPrivacySummaryCard(controller)
        }

        val canShowCyclePhase = !isPartner ||
            (!controller.isLinkPaused && controller.sharePermissions[ShareCategory.FASES] == true)

        if (canShowCyclePhase) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CycleRingCanvas(
                        cycleDay = ring.cycleDay,
                        medianLength = prediction.medianCycleLengthDays,
                        phase = ring.phase,
                        phaseLabel = ring.phaseEducationalTitle,
                    )
                    Text(
                        text = "Próximo ciclo previsto em ${ring.daysUntilNextMenstruation} dias (${prediction.nextMenstruationDate})",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    when (val fertility = prediction.fertility) {
                        is FertilityForecast.Visible -> Text(
                            text = "Janela fértil estimada: ${fertility.fertileWindowStart} a ${fertility.fertileWindowEnd}",
                            style = MaterialTheme.typography.bodySmall,
                            color = semantic.fertileAccent,
                        )
                        is FertilityForecast.SuppressedByContraceptive -> Text(
                            text = "Ovulação e janela fértil ocultadas (${fertility.contraceptiveType}).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = semantic.pmsContainer),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = CyclePredictor.FERTILITY_DISCLAIMER,
                            style = MaterialTheme.typography.bodySmall,
                            color = semantic.pmsAccent,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            }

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
                        text = "${ring.phaseEducationalTitle} (curva típica educativa)",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = ring.phaseEducationalSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Sugestões do dia (RF25-RF28, CA07)
        val topSuggestion = controller.suggestions.firstOrNull()
        if (topSuggestion != null && (!isPartner || !controller.isLinkPaused)) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = if (isPartner) "O que pode ajudar hoje" else "Sugestão para hoje",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = if (isPartner) topSuggestion.partnerText else topSuggestion.titularText,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { controller.voteSuggestion(topSuggestion.ruleId, helped = true) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text("Ajudou")
                        }
                        OutlinedButton(
                            onClick = { controller.voteSuggestion(topSuggestion.ruleId, helped = false) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text("Não ajudou")
                        }
                    }
                }
            }
        }

        if (!isPartner) {
            Button(
                onClick = { controller.activeTab = AppPrimaryTab.DIARY },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Text("Registrar como estou hoje")
            }
        }
    }
}

@Composable
private fun PartnerPrivacySummaryCard(controller: BrioAppController) {
    val allowedCount = controller.sharePermissions.values.count { it }
    val statusText = when {
        controller.isLinkPaused ->
            "Compartilhamento em pausa no momento. Nenhuma atualização é exibida."
        allowedCount == 0 ->
            "Nenhuma categoria foi liberada até o momento (padrão opt-in)."
        else -> {
            val activeNames = controller.sharePermissions
                .filterValues { it }
                .keys
                .joinToString(", ") { it.key }
            "Categorias visíveis para você: $activeNames."
        }
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Visão de Parceiro(a)",
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
