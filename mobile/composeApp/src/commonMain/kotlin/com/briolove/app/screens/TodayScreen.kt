package com.briolove.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.state.BrioAppController
import com.briolove.app.state.MoreDestination
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioColors
import com.briolove.app.ui.AuraSineWaveBar
import com.briolove.app.ui.BrioSelectablePill
import com.briolove.app.ui.BrioVectorGlyph
import com.briolove.app.ui.CycleRingCanvas
import com.briolove.app.ui.FloWeekStrip
import com.briolove.app.ui.PhaseSCurveTimelineCard
import com.briolove.app.ui.iosSpringPress
import com.briolove.shared.cycle.BrioGlyphKey
import com.briolove.shared.cycle.ClinicalCycleTaxonomy
import com.briolove.shared.domain.ShareCategory
import com.briolove.shared.hormones.HormoneReferenceCurve
import com.briolove.shared.prediction.CyclePredictor
import com.briolove.shared.prediction.FertilityForecast

private enum class StoryTopic {
    NEURO_MOOD,
    LIBIDO_DYNAMICS,
    NUTRITION_SYNC,
}

/**
 * Tela 2 (Seção 9): Hoje — Design System Híbrido Aura × Flo com fluidez spring iOS,
 * tira semanal Flo, onda senoidal, cards story-ring inspirados em Flo/Lively,
 * Curva-S das 4 fases (Creme / Musgo #3B3F2D) e Quick-Log Bottom Sheet.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(controller: BrioAppController) {
    val ring = controller.ringState
    val prediction = controller.prediction
    val semantic = LocalBrioColors.current
    val isPartner = controller.activeRole == "parceiro"

    var expandedPhase by remember(ring.phase) { mutableStateOf(ring.phase) }
    var activeStory by remember { mutableStateOf<StoryTopic?>(null) }
    var showQuickLogSheet by remember { mutableStateOf(false) }

    val phaseProfile = ClinicalCycleTaxonomy.profileFor(ring.phase)
    val todayHormones = HormoneReferenceCurve.interpolateDay(
        cycleDay = ring.cycleDay,
        medianLengthDays = prediction.medianCycleLengthDays,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (isPartner) {
            PartnerPrivacySummaryCard(controller)
        }

        val canShowCyclePhase = !isPartner ||
            (!controller.isLinkPaused && controller.sharePermissions[ShareCategory.FASES] == true)

        if (canShowCyclePhase) {
            // 1. Tira Semanal de 7 dias estilo Flo
            FloWeekStrip(
                weekCells = controller.currentWeekCells,
                onSelectCell = { cell ->
                    controller.selectedCalendarDay = cell
                    controller.activeTab = AppPrimaryTab.CALENDAR
                },
            )

            // 2. Hero Card Aura × Flo: Orbe do Ciclo + Onda Senoidal + Janela Fértil (CA05)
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
                    Text(
                        text = phaseProfile.seasonArchetypePtBr,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )

                    CycleRingCanvas(
                        cycleDay = ring.cycleDay,
                        medianLength = prediction.medianCycleLengthDays,
                        phase = ring.phase,
                        phaseLabel = ring.phaseEducationalTitle,
                    )

                    AuraSineWaveBar(
                        cycleDay = ring.cycleDay,
                        medianLength = prediction.medianCycleLengthDays,
                        phase = ring.phase,
                    )

                    Text(
                        text = "Próximo ciclo previsto em ${ring.daysUntilNextMenstruation} dias (${prediction.nextMenstruationDate})",
                        style = MaterialTheme.typography.titleMedium,
                    )

                    when (val fertility = prediction.fertility) {
                        is FertilityForecast.Visible -> Text(
                            text = "Janela fértil estimada: ${fertility.fertileWindowStart} a ${fertility.fertileWindowEnd}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = semantic.fertileAccent,
                        )
                        is FertilityForecast.SuppressedByContraceptive -> Text(
                            text = "Ovulação e janela fértil ocultadas (${fertility.contraceptiveType}).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    // Mini-barras fisiológicas educativas do dia (RF21)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .iosSpringPress()
                            .clickable {
                                controller.activeMoreDestination = MoreDestination.HORMONES_REPORT
                                controller.activeTab = AppPrimaryTab.MORE
                            },
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Pulso hormonal típico — Dia ${ring.cycleDay}",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Text(
                                    text = "Ver curva →",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                MiniHormoneMeter("Estrog.", todayHormones.estrogen, BrioPalette.HormoneEstrogen, Modifier.weight(1f))
                                MiniHormoneMeter("Progest.", todayHormones.progesterone, BrioPalette.HormoneProgesterone, Modifier.weight(1f))
                                MiniHormoneMeter("Testost.", todayHormones.testosterone, BrioPalette.HormoneTestosterone, Modifier.weight(1f))
                                MiniHormoneMeter("LH", todayHormones.lh, BrioPalette.AccentCoralInk, Modifier.weight(1f))
                            }
                        }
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

            // 3. Carrossel de Stories Diários (Flo & Lively Insights + Quick-Log '+')
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Insights diários da sua fase",
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    if (!isPartner) {
                        StoryInsightCard(
                            title = "Registrar +",
                            subtitle = "Check-in rápido",
                            glyph = BrioGlyphKey.SPARKLE,
                            ringColors = listOf(BrioPalette.AccentCoral, BrioPalette.AccentAmber),
                            isActive = showQuickLogSheet,
                            onClick = { showQuickLogSheet = true },
                        )
                    }
                    StoryInsightCard(
                        title = "Humor & Cérebro",
                        subtitle = "Serotonina/GABA",
                        glyph = BrioGlyphKey.LOTUS,
                        ringColors = listOf(BrioPalette.AccentAmber, BrioPalette.HormoneEstrogen),
                        isActive = activeStory == StoryTopic.NEURO_MOOD,
                        onClick = {
                            activeStory = if (activeStory == StoryTopic.NEURO_MOOD) null else StoryTopic.NEURO_MOOD
                        },
                    )
                    StoryInsightCard(
                        title = "Libido & Toque",
                        subtitle = "Desejo na fase",
                        glyph = BrioGlyphKey.FLAME,
                        ringColors = listOf(BrioPalette.AccentCoral, BrioPalette.AccentTeal),
                        isActive = activeStory == StoryTopic.LIBIDO_DYNAMICS,
                        onClick = {
                            activeStory = if (activeStory == StoryTopic.LIBIDO_DYNAMICS) null else StoryTopic.LIBIDO_DYNAMICS
                        },
                    )
                    StoryInsightCard(
                        title = "Cycle Syncing",
                        subtitle = "Nutrição & corpo",
                        glyph = BrioGlyphKey.COCOA,
                        ringColors = listOf(BrioPalette.AccentTeal, BrioPalette.BgMoss),
                        isActive = activeStory == StoryTopic.NUTRITION_SYNC,
                        onClick = {
                            activeStory = if (activeStory == StoryTopic.NUTRITION_SYNC) null else StoryTopic.NUTRITION_SYNC
                        },
                    )
                }

                activeStory?.let { story ->
                    val (storyTitle, storyBody, refLabel) = when (story) {
                        StoryTopic.NEURO_MOOD -> Triple(
                            "Neuroquímica e humor na ${phaseProfile.titlePtBr}",
                            "${phaseProfile.hormoneHeadlinePtBr}\n\n${phaseProfile.neuroAndMoodPtBr}",
                            phaseProfile.referenceSourceLabel,
                        )
                        StoryTopic.LIBIDO_DYNAMICS -> Triple(
                            "Dinâmica da libido e sensorialidade",
                            "${phaseProfile.libidoDynamicsPtBr}\n\n${phaseProfile.bodyAndCervicalSignalsPtBr}",
                            "Flo Health · Ritmo de Libido e Sinais Corporais",
                        )
                        StoryTopic.NUTRITION_SYNC -> Triple(
                            "Nutrição, metabolismo e movimento",
                            "${phaseProfile.nutritionAndMovementPtBr}\n\nApoio a dois: ${phaseProfile.partnerActionGuidePtBr}",
                            "Lively · Cycle Syncing & Bem-Estar",
                        )
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, BrioPalette.AccentAmber),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(storyTitle, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = storyBody,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Referência visual e clínica: $refLabel (curva típica educativa)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }

        // 4. Sugestões do dia com precedência (RF25-RF28, CA07)
        val topSuggestion = controller.suggestions.firstOrNull()
        if (topSuggestion != null && (!isPartner || !controller.isLinkPaused)) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = semantic.mossCard,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BrioVectorGlyph(
                            key = BrioGlyphKey.SPARKLE,
                            tint = BrioPalette.NightAmber,
                            size = 18.dp,
                        )
                        Text(
                            text = if (isPartner) "O que pode ajudar hoje" else "Sugestão personalizada de hoje",
                            style = MaterialTheme.typography.titleMedium,
                            color = semantic.mossCardText,
                        )
                    }
                    Text(
                        text = if (isPartner) topSuggestion.partnerText else topSuggestion.titularText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = semantic.mossCardText.copy(alpha = 0.92f),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BrioSelectablePill(
                            label = "Ajudou",
                            selected = (controller.suggestionFeedbackScores[topSuggestion.ruleId] ?: 0) > 0,
                            onClick = { controller.voteSuggestion(topSuggestion.ruleId, helped = true) },
                            glyph = BrioGlyphKey.HEART_PULSE,
                        )
                        BrioSelectablePill(
                            label = "Não ajudou",
                            selected = (controller.suggestionFeedbackScores[topSuggestion.ruleId] ?: 0) < 0,
                            onClick = { controller.voteSuggestion(topSuggestion.ruleId, helped = false) },
                            glyph = BrioGlyphKey.SHIELD_SPACE,
                        )
                    }
                }
            }
        }

        // 5. Curva-S das 4 Fases (Creme Editorial e Musgo Noturno #3B3F2D)
        if (canShowCyclePhase) {
            PhaseSCurveTimelineCard(
                activePhase = ring.phase,
                expandedPhase = expandedPhase,
                mossMode = controller.mossPhaseCardEnabled,
                onToggleMossMode = { controller.mossPhaseCardEnabled = !controller.mossPhaseCardEnabled },
                onSelectPhase = { expandedPhase = it },
            )
        }

        if (!isPartner) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedButton(
                    onClick = { showQuickLogSheet = true },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 50.dp)
                        .iosSpringPress(),
                ) {
                    Text("Check-in rápido")
                }
                Button(
                    onClick = { controller.activeTab = AppPrimaryTab.DIARY },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 50.dp)
                        .iosSpringPress(),
                ) {
                    Text("Diário completo")
                }
            }
        }
    }

    // iOS Spring Bottom Sheet de registro rápido
    if (showQuickLogSheet) {
        val quickMoods = remember {
            mutableStateListOf<String>().apply {
                addAll(controller.currentDailyLog?.moods ?: listOf("calma"))
            }
        }
        val quickSymptoms = remember {
            mutableStateListOf<String>().apply {
                addAll(controller.currentDailyLog?.sensations.orEmpty())
            }
        }
        val quickWishes = remember {
            mutableStateListOf<String>().apply {
                addAll(controller.currentDailyLog?.wishes.orEmpty())
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showQuickLogSheet = false },
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Check-in rápido · Dia ${ring.cycleDay}",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = "Toque nos sinais de hoje. Para escala de dores, libido detalhada e notas privadas, abra o Diário completo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Text("Como você se sente?", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ClinicalCycleTaxonomy.moodOptions.take(10).forEach { opt ->
                        val active = opt.key in quickMoods
                        BrioSelectablePill(
                            label = opt.labelPtBr,
                            selected = active,
                            onClick = { if (active) quickMoods.remove(opt.key) else quickMoods.add(opt.key) },
                            glyph = opt.glyph,
                        )
                    }
                }

                Text("Corpo e sintomas", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ClinicalCycleTaxonomy.symptomOptions.take(8).forEach { opt ->
                        val active = opt.key in quickSymptoms
                        BrioSelectablePill(
                            label = opt.labelPtBr,
                            selected = active,
                            onClick = { if (active) quickSymptoms.remove(opt.key) else quickSymptoms.add(opt.key) },
                            glyph = opt.glyph,
                            selectedAccent = BrioPalette.AccentCoralInk,
                            selectedContainer = BrioPalette.AccentCoralSoft,
                        )
                    }
                }

                Text("Vontades e libido", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ClinicalCycleTaxonomy.wishOptions.take(8).forEach { opt ->
                        val active = opt.key in quickWishes
                        BrioSelectablePill(
                            label = opt.labelPtBr,
                            selected = active,
                            onClick = { if (active) quickWishes.remove(opt.key) else quickWishes.add(opt.key) },
                            glyph = opt.glyph,
                            selectedAccent = BrioPalette.AccentTealInk,
                            selectedContainer = BrioPalette.AccentTealSoft,
                        )
                    }
                }

                Button(
                    onClick = {
                        val existing = controller.currentDailyLog
                        controller.saveDailyLogAndNote(
                            moods = quickMoods.toList(),
                            moodIntensity = existing?.moodIntensity ?: 3,
                            pains = existing?.pains.orEmpty(),
                            sensations = quickSymptoms.toList(),
                            desire = existing?.desire,
                            wishes = quickWishes.toList(),
                            noteText = "",
                            shareNoteWithPartner = false,
                            basalTempCelsius = existing?.basalTempCelsius,
                            lhTest = existing?.lhTest,
                        )
                        showQuickLogSheet = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .padding(bottom = 12.dp),
                ) {
                    Text("Salvar check-in")
                }
            }
        }
    }
}

@Composable
private fun MiniHormoneMeter(
    label: String,
    value: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier,
    ) {
        Text(
            text = "$label $value%",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((value.coerceIn(6, 100)) / 100f)
                    .height(5.dp)
                    .background(color, RoundedCornerShape(99.dp)),
            )
        }
    }
}

@Composable
private fun StoryInsightCard(
    title: String,
    subtitle: String,
    glyph: BrioGlyphKey,
    ringColors: List<Color>,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        color = if (isActive) BrioPalette.BgApricot else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) ringColors.first() else MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier
            .width(126.dp)
            .defaultMinSize(minHeight = 116.dp)
            .iosSpringPress()
            .clickable(onClick = onClick),
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(ringColors),
                        shape = CircleShape,
                    )
                    .padding(4.dp)
                    .background(MaterialTheme.colorScheme.background, CircleShape),
            ) {
                BrioVectorGlyph(
                    key = glyph,
                    tint = ringColors.first(),
                    size = 18.dp,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
