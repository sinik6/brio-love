package com.briolove.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.briolove.app.state.BrioAppController
import com.briolove.shared.cycle.DesireLevel
import com.briolove.shared.cycle.FlowLevel
import kotlin.math.roundToInt

/**
 * Tela 4 (Seção 9): Registro do dia — Fluxo, Humor 1..5, Dores 0..10, Sensações, Desejo, Vontades e Notas Privadas (RF12).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyLogScreen(controller: BrioAppController) {
    var selectedFlow by remember { mutableStateOf(FlowLevel.MEDIO) }
    val selectedMoods = remember { mutableStateListOf("calma") }
    var moodIntensity by remember { mutableStateOf(3f) }
    var colicPain by remember { mutableStateOf(0f) }
    var headachePain by remember { mutableStateOf(0f) }
    val selectedSensations = remember { mutableStateListOf<String>() }
    var selectedDesire by remember { mutableStateOf<DesireLevel?>(null) }
    val selectedWishes = remember { mutableStateListOf<String>() }
    var privateNote by remember { mutableStateOf("") }
    var shareNote by remember { mutableStateOf(false) }

    val moodOptions = listOf("calma", "feliz", "sensivel", "irritada", "ansiosa", "triste", "energizada", "sobrecarregada", "carente")
    val sensationOptions = listOf("inchaco", "cansaco", "nausea", "acne", "sono", "apetite", "muco cervical")
    val wishOptions = listOf("carinho", "espaco", "conversa", "doce", "descanso", "passeio", "sexo")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Registro de hoje (${controller.today})",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = "Nenhum item é obrigatório. Preencha apenas o que fizer sentido para você hoje.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Seção 1: Menstruação / Fluxo (RF05)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Menstruação e fluxo", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowLevel.entries.forEach { level ->
                        FilterChip(
                            selected = selectedFlow == level,
                            onClick = { selectedFlow = level },
                            label = { Text(level.dbValue) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        controller.recordCyclePeriod(
                            startDate = controller.today,
                            endDate = null,
                            flowLevel = selectedFlow,
                        )
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text("Marcar início de menstruação hoje")
                }
            }
        }

        // Seção 2: Humor (RF09)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Humor e intensidade (${moodIntensity.roundToInt()}/5)", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    moodOptions.forEach { mood ->
                        val active = mood in selectedMoods
                        FilterChip(
                            selected = active,
                            onClick = { if (active) selectedMoods.remove(mood) else selectedMoods.add(mood) },
                            label = { Text(mood) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
                Slider(
                    value = moodIntensity,
                    onValueChange = { moodIntensity = it },
                    valueRange = 1f..5f,
                    steps = 3,
                )
            }
        }

        // Seção 3: Dores 0..10 (RF10) e Sensações (RF11)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Dores e sensações físicas", style = MaterialTheme.typography.titleMedium)
                Text("Cólica: ${colicPain.roundToInt()}/10", style = MaterialTheme.typography.bodyMedium)
                Slider(value = colicPain, onValueChange = { colicPain = it }, valueRange = 0f..10f, steps = 9)
                Text("Dor de cabeça: ${headachePain.roundToInt()}/10", style = MaterialTheme.typography.bodyMedium)
                Slider(value = headachePain, onValueChange = { headachePain = it }, valueRange = 0f..10f, steps = 9)

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    sensationOptions.forEach { s ->
                        val active = s in selectedSensations
                        FilterChip(
                            selected = active,
                            onClick = { if (active) selectedSensations.remove(s) else selectedSensations.add(s) },
                            label = { Text(s) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
            }
        }

        // Seção 4: Vontades do dia e Desejo (RF13, RF14)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Vontades do dia (orientam sugestões)", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    wishOptions.forEach { w ->
                        val active = w in selectedWishes
                        FilterChip(
                            selected = active,
                            onClick = { if (active) selectedWishes.remove(w) else selectedWishes.add(w) },
                            label = { Text(w) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
                Text("Desejo sexual (opcional)", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DesireLevel.entries.forEach { d ->
                        FilterChip(
                            selected = selectedDesire == d,
                            onClick = { selectedDesire = d },
                            label = { Text(d.dbValue.replace('_', ' ')) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
            }
        }

        // Seção 5: Notas livres privadas por padrão (RF12)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Nota pessoal (privada por padrão)", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = privateNote,
                    onValueChange = { privateNote = it },
                    label = { Text("Observações ou queixas do dia") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = shareNote,
                        onCheckedChange = { shareNote = it },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    )
                    Text(
                        text = "Tornar esta nota visível ao parceiro (se sintomas estiver liberado)",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        Button(
            onClick = {
                val painsMap = buildMap {
                    if (colicPain.roundToInt() > 0) put("colica", colicPain.roundToInt())
                    if (headachePain.roundToInt() > 0) put("cabeca", headachePain.roundToInt())
                }
                controller.saveDailyLogAndNote(
                    moods = selectedMoods.toList(),
                    moodIntensity = moodIntensity.roundToInt(),
                    pains = painsMap,
                    sensations = selectedSensations.toList(),
                    desire = selectedDesire,
                    wishes = selectedWishes.toList(),
                    noteText = privateNote,
                    shareNoteWithPartner = shareNote,
                )
                privateNote = ""
                shareNote = false
            },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp),
        ) {
            Text("Salvar diário de hoje (offline + fila sync)")
        }
    }
}
