package com.briolove.app.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.BrioPalette
import com.briolove.app.ui.BrioSelectablePill
import com.briolove.app.ui.BrioVectorGlyph
import com.briolove.app.ui.iosSpringPress
import com.briolove.shared.cycle.BrioGlyphKey
import com.briolove.shared.cycle.ClinicalCycleTaxonomy
import com.briolove.shared.cycle.DesireLevel
import com.briolove.shared.cycle.FlowLevel
import com.briolove.shared.cycle.LhTestResult
import com.briolove.shared.cycle.MoodGroup
import com.briolove.shared.cycle.SymptomGroup
import com.briolove.shared.cycle.WishGroup
import kotlin.math.roundToInt

private enum class DiarySectionTab(val label: String, val glyph: BrioGlyphKey) {
    ALL("Visão completa", BrioGlyphKey.SPARKLE),
    MOODS("Humor e sentimentos", BrioGlyphKey.LOTUS),
    BODY("Sintomas e muco", BrioGlyphKey.DROPLET),
    LIBIDO("Libido e vontades", BrioGlyphKey.FLAME),
    NOTES("Sinais e nota", BrioGlyphKey.THERMO),
}

/**
 * Tela 4 (Seção 9): Registro do dia completo — mais de 60 opções clínicas e emocionais
 * categorizadas com ícones vetoriais próprios, escalas de dor 0..10, nuances de libido,
 * desejos alimentares, TCB, teste LH e notas privadas por padrão (RF09–RF14).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyLogScreen(controller: BrioAppController) {
    val existing = controller.currentDailyLog

    var activeSection by remember { mutableStateOf(DiarySectionTab.ALL) }
    var selectedFlow by remember { mutableStateOf(FlowLevel.MEDIO) }

    val selectedMoods = remember {
        mutableStateListOf<String>().apply {
            addAll(existing?.moods ?: listOf("calma"))
        }
    }
    var moodIntensity by remember { mutableStateOf((existing?.moodIntensity ?: 3).toFloat()) }

    val painValues = remember {
        mutableStateMapOf<String, Float>().apply {
            ClinicalCycleTaxonomy.painScales.forEach { spec ->
                put(spec.key, (existing?.pains?.get(spec.key) ?: 0).toFloat())
            }
        }
    }

    val selectedSensations = remember {
        mutableStateListOf<String>().apply {
            addAll(existing?.sensations.orEmpty())
        }
    }
    var selectedDesire by remember { mutableStateOf(existing?.desire) }
    val selectedWishes = remember {
        mutableStateListOf<String>().apply {
            addAll(existing?.wishes.orEmpty())
        }
    }

    var basalTempText by remember { mutableStateOf(existing?.basalTempCelsius?.toString().orEmpty()) }
    var selectedLhTest by remember { mutableStateOf(existing?.lhTest) }
    var privateNote by remember { mutableStateOf("") }
    var shareNote by remember { mutableStateOf(false) }

    val activePhase = controller.ringState.phase
    val phaseProfile = ClinicalCycleTaxonomy.profileFor(activePhase)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Diário do ciclo (${controller.today})",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = "${phaseProfile.titlePtBr} · Nenhum campo é obrigatório. Seus registros alimentam sugestões personalizadas e ficam cifrados localmente.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Filtro rápido estilo Segmented Pills iOS
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        ) {
            DiarySectionTab.entries.forEach { section ->
                BrioSelectablePill(
                    label = section.label,
                    selected = activeSection == section,
                    onClick = { activeSection = section },
                    glyph = section.glyph,
                )
            }
        }

        AnimatedContent(
            targetState = activeSection,
            transitionSpec = {
                fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                    fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
            },
            label = "diarySectionSwitch",
        ) { section ->
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // 1. Menstruação e Fluxo (RF05)
                if (section == DiarySectionTab.ALL || section == DiarySectionTab.BODY) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Menstruação e intensidade do fluxo", style = MaterialTheme.typography.titleMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FlowLevel.entries.forEach { level ->
                                    BrioSelectablePill(
                                        label = level.labelPtBr,
                                        selected = selectedFlow == level,
                                        onClick = { selectedFlow = level },
                                        glyph = level.glyph,
                                        selectedAccent = BrioPalette.AccentCoralInk,
                                        selectedContainer = BrioPalette.AccentCoralSoft,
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
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .iosSpringPress(),
                            ) {
                                Text("Registrar início de menstruação hoje")
                            }
                        }
                    }
                }

                // 2. Humor e Sentimentos categorizados (21 opções + intensidade 1..5 — RF09)
                if (section == DiarySectionTab.ALL || section == DiarySectionTab.MOODS) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Humor e sentimentos (intensidade ${moodIntensity.roundToInt()}/5)",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = phaseProfile.neuroAndMoodPtBr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            MoodGroup.entries.forEach { group ->
                                Text(
                                    text = group.titlePtBr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ClinicalCycleTaxonomy.moodOptions
                                        .filter { it.group == group }
                                        .forEach { opt ->
                                            val active = opt.key in selectedMoods
                                            BrioSelectablePill(
                                                label = opt.labelPtBr,
                                                selected = active,
                                                onClick = {
                                                    if (active) selectedMoods.remove(opt.key) else selectedMoods.add(opt.key)
                                                },
                                                glyph = opt.glyph,
                                            )
                                        }
                                }
                            }

                            Text(
                                text = "Intensidade geral do humor: ${moodIntensity.roundToInt()} de 5",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Slider(
                                value = moodIntensity,
                                onValueChange = { moodIntensity = it },
                                valueRange = 1f..5f,
                                steps = 3,
                            )
                        }
                    }
                }

                // 3. Dores 0..10 (RF10), Sintomas físicos, Sono e Muco Cervical (RF11)
                if (section == DiarySectionTab.ALL || section == DiarySectionTab.BODY) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Escala de dores (0 a 10)", style = MaterialTheme.typography.titleMedium)
                            ClinicalCycleTaxonomy.painScales.forEach { painSpec ->
                                val currentVal = painValues[painSpec.key] ?: 0f
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        BrioVectorGlyph(
                                            key = painSpec.glyph,
                                            tint = BrioPalette.AccentCoralInk,
                                            size = 16.dp,
                                        )
                                        Text(
                                            text = "${painSpec.labelPtBr}: ${currentVal.roundToInt()}/10",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (currentVal.roundToInt() > 0) FontWeight.SemiBold else FontWeight.Normal,
                                        )
                                    }
                                    Slider(
                                        value = currentVal,
                                        onValueChange = { painValues[painSpec.key] = it },
                                        valueRange = 0f..10f,
                                        steps = 9,
                                    )
                                }
                            }

                            Text("Sensações físicas, sono e muco cervical", style = MaterialTheme.typography.titleMedium)
                            SymptomGroup.entries.forEach { group ->
                                Text(
                                    text = group.titlePtBr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrioPalette.AccentCoralInk,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ClinicalCycleTaxonomy.symptomOptions
                                        .filter { it.group == group }
                                        .forEach { opt ->
                                            val active = opt.key in selectedSensations
                                            BrioSelectablePill(
                                                label = opt.labelPtBr,
                                                selected = active,
                                                onClick = {
                                                    if (active) selectedSensations.remove(opt.key) else selectedSensations.add(opt.key)
                                                },
                                                glyph = opt.glyph,
                                                selectedAccent = BrioPalette.AccentCoralInk,
                                                selectedContainer = BrioPalette.AccentCoralSoft,
                                            )
                                        }
                                }
                            }
                        }
                    }
                }

                // 4. Libido, Dinâmica do Desejo, Vontades Relacionais e Desejos Alimentares (RF13, RF14)
                if (section == DiarySectionTab.ALL || section == DiarySectionTab.LIBIDO) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Libido, desejos e vontades do dia", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = phaseProfile.libidoDynamicsPtBr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Text("Nível de desejo sexual hoje (opcional)", style = MaterialTheme.typography.titleSmall)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                DesireLevel.entries.forEach { d ->
                                    val selected = selectedDesire == d
                                    Surface(
                                        color = if (selected) BrioPalette.AccentTealSoft else MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) BrioPalette.AccentTealInk else MaterialTheme.colorScheme.outline,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 52.dp)
                                            .iosSpringPress()
                                            .clickable { selectedDesire = if (selected) null else d },
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        ) {
                                            BrioVectorGlyph(
                                                key = d.glyph,
                                                tint = if (selected) BrioPalette.AccentTealInk else MaterialTheme.colorScheme.onSurfaceVariant,
                                                size = 18.dp,
                                            )
                                            Column {
                                                Text(
                                                    text = d.labelPtBr,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                                Text(
                                                    text = d.subtitlePtBr,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            WishGroup.entries.forEach { group ->
                                Text(
                                    text = group.titlePtBr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrioPalette.AccentTealInk,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ClinicalCycleTaxonomy.wishOptions
                                        .filter { it.group == group }
                                        .forEach { opt ->
                                            val active = opt.key in selectedWishes
                                            BrioSelectablePill(
                                                label = opt.labelPtBr,
                                                selected = active,
                                                onClick = {
                                                    if (active) selectedWishes.remove(opt.key) else selectedWishes.add(opt.key)
                                                },
                                                glyph = opt.glyph,
                                                selectedAccent = BrioPalette.AccentTealInk,
                                                selectedContainer = BrioPalette.AccentTealSoft,
                                            )
                                        }
                                }
                            }
                        }
                    }
                }

                // 5. Biomarcadores (TCB e Teste de LH) + Nota Pessoal Privada (RF12)
                if (section == DiarySectionTab.ALL || section == DiarySectionTab.NOTES) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Biomarcadores opcionais (TCB e LH)", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = basalTempText,
                                onValueChange = { basalTempText = it },
                                label = { Text("Temperatura Corporal Basal (°C, ex: 36.65)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text("Teste de ovulação (LH)", style = MaterialTheme.typography.titleSmall)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf(
                                    LhTestResult.NEGATIVO to "LH negativo",
                                    LhTestResult.POSITIVO to "LH positivo (pico)",
                                    LhTestResult.INDETERMINADO to "Indeterminado",
                                ).forEach { (res, label) ->
                                    val selected = selectedLhTest == res
                                    BrioSelectablePill(
                                        label = label,
                                        selected = selected,
                                        onClick = { selectedLhTest = if (selected) null else res },
                                        glyph = BrioGlyphKey.THERMO,
                                    )
                                }
                            }
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Nota pessoal (privada por padrão — RF12)", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = privateNote,
                                onValueChange = { privateNote = it },
                                label = { Text("Como você está por dentro hoje?") },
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
                                    text = "Tornar esta nota visível ao parceiro (apenas se sintomas estiver liberado)",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                val painsMap = buildMap {
                    painValues.forEach { (k, v) ->
                        val rounded = v.roundToInt()
                        if (rounded > 0) put(k, rounded)
                    }
                }
                val parsedTemp = basalTempText.replace(',', '.').trim().toDoubleOrNull()
                controller.saveDailyLogAndNote(
                    moods = selectedMoods.toList(),
                    moodIntensity = moodIntensity.roundToInt(),
                    pains = painsMap,
                    sensations = selectedSensations.toList(),
                    desire = selectedDesire,
                    wishes = selectedWishes.toList(),
                    noteText = privateNote,
                    shareNoteWithPartner = shareNote,
                    basalTempCelsius = parsedTemp,
                    lhTest = selectedLhTest,
                )
                privateNote = ""
                shareNote = false
            },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .iosSpringPress(),
        ) {
            Text("Salvar diário de hoje (offline + fila sync)")
        }
    }
}
