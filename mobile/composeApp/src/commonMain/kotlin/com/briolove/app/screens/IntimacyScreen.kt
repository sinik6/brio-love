package com.briolove.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.LocalBrioColors
import com.briolove.shared.intimacy.TriChoice
import kotlinx.datetime.LocalDate

/**
 * Tela 5 (Seção 9): Relação — proteção, métodos, orgasmo individual isolado (CA06) e alerta fértil neutro (CA08).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IntimacyScreen(controller: BrioAppController) {
    val semantic = LocalBrioColors.current
    var dateText by remember { mutableStateOf("2026-12-14") }
    var condom by remember { mutableStateOf(TriChoice.NAO_INFORMAR) }
    val selectedMethods = remember { mutableStateListOf<String>() }
    var selfOrgasm by remember { mutableStateOf(TriChoice.NAO_INFORMAR) }
    var selfCountText by remember { mutableStateOf("") }

    val methodOptions = listOf("DIU", "Pílula", "Coito interrompido", "Injetável", "Anel vaginal")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Registro de relação", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Sem rankings, metas ou comparações. Cada pessoa preenche apenas a própria experiência (CA06).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        OutlinedTextField(
            value = dateText,
            onValueChange = { dateText = it },
            label = { Text("Data (AAAA-MM-DD)") },
            supportingText = { Text("Dica de teste CA08: 2026-12-14 está na janela fértil padrão.") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Preservativo", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        TriChoice.SIM to "Sim",
                        TriChoice.NAO to "Não",
                        TriChoice.NAO_INFORMAR to "Não informar",
                    ).forEach { (choice, label) ->
                        FilterChip(
                            selected = condom == choice,
                            onClick = { condom = choice },
                            label = { Text(label) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }

                Text("Outros métodos utilizados (opcional)", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    methodOptions.forEach { method ->
                        val active = method in selectedMethods
                        FilterChip(
                            selected = active,
                            onClick = { if (active) selectedMethods.remove(method) else selectedMethods.add(method) },
                            label = { Text(method) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
            }
        }

        // CA06: Orgasmo estritamente individual (o campo do outro membro fica bloqueado)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Seu registro individual (${controller.activeRole})",
                    style = MaterialTheme.typography.titleMedium,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        TriChoice.SIM to "Orgasmo: sim",
                        TriChoice.NAO to "Orgasmo: não",
                        TriChoice.NAO_INFORMAR to "Prefiro não informar",
                    ).forEach { (choice, label) ->
                        FilterChip(
                            selected = selfOrgasm == choice,
                            onClick = { selfOrgasm = choice },
                            label = { Text(label) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
                OutlinedTextField(
                    value = selfCountText,
                    onValueChange = { selfCountText = it.filter(Char::isDigit) },
                    label = { Text("Quantidade (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = "O campo da outra pessoa permanece bloqueado e só pode ser editado na conta dela.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        controller.latestFertileAlert?.let { alert ->
            Card(
                colors = CardDefaults.cardColors(containerColor = semantic.pmsContainer),
                border = BorderStroke(1.dp, semantic.pmsAccent),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(alert.title, style = MaterialTheme.typography.titleSmall, color = semantic.pmsAccent)
                    Text(alert.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        Button(
            onClick = {
                val parsedDate = runCatching { LocalDate.parse(dateText.trim()) }.getOrNull() ?: controller.today
                controller.logIntimacyEvent(
                    date = parsedDate,
                    condom = condom,
                    methods = selectedMethods.toList(),
                    selfOrgasm = selfOrgasm,
                    selfCount = selfCountText.toIntOrNull(),
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp),
        ) {
            Text("Salvar registro de relação")
        }
    }
}
