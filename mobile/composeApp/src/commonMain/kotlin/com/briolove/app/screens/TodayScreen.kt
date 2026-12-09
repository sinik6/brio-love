package com.briolove.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.state.BrioAppController
import com.briolove.app.state.MoreDestination
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.ui.AuraAssistantBar
import com.briolove.app.ui.AuraBadge
import com.briolove.app.ui.AuraBottomNav
import com.briolove.app.ui.AuraCloseIcon
import com.briolove.app.ui.AuraHomeTopBar
import com.briolove.app.ui.AuraMoodSummaryCard
import com.briolove.app.ui.AuraQuickLogCard
import com.briolove.app.ui.AuraSparkleIcon
import com.briolove.app.ui.AuraStoryCard
import com.briolove.app.ui.BotanicalTips4x3Grid
import com.briolove.app.ui.EditorialAuraWaveHero
import com.briolove.app.ui.FloWeekStrip
import com.briolove.app.ui.auraAmbientBackground
import com.briolove.app.ui.iosSpringPress
import com.briolove.shared.cycle.BrioGlyphKey
import com.briolove.shared.cycle.ClinicalCycleTaxonomy
import com.briolove.shared.domain.ShareCategory
import com.briolove.shared.prediction.CyclePhase
import com.briolove.shared.prediction.CyclePredictor
import com.briolove.shared.prediction.FertilityForecast

private val MONTHS_PT_BR = listOf(
    "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
    "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro",
)

/**
 * Tela "Hoje" — Artboard 01 do design system Aura × Flo
 * (`design-system/aura-flo/aura_flo_design_system_h_brido_1.html`), pixel a pixel:
 * top bar 44dp, faixa semanal Flo, hero serif + onda orgânica 264dp,
 * grade 4×3 de 12 rituais, barra de IA flutuante, card editorial de humor
 * e strip de insights (abaixo da dobra).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(controller: BrioAppController) {
    val ring = controller.ringState
    val prediction = controller.prediction
    val isPartner = controller.activeRole == "parceiro"

    var activeTips by remember { mutableStateOf(setOf("Yoga", "Magnésio", "Encontro")) }
    var showQuickLogSheet by remember { mutableStateOf(false) }
    var showAssistantSheet by remember { mutableStateOf(false) }

    val phaseProfile = ClinicalCycleTaxonomy.profileFor(ring.phase)
    val phaseTitleColor = when (ring.phase) {
        CyclePhase.MENSTRUAL -> BrioPalette.AccentCoral
        CyclePhase.FOLLICULAR -> BrioPalette.AccentAmber
        CyclePhase.OVULATORY -> BrioPalette.AccentTeal
        CyclePhase.LUTEAL -> BrioPalette.AccentAmber
    }
    val heroTitle = when (ring.phase) {
        CyclePhase.MENSTRUAL -> "Menstruação"
        else -> phaseProfile.titlePtBr
    }
    val nextCycleInDays = (prediction.medianCycleLengthDays - ring.cycleDay + 1).coerceAtLeast(1)
    val subtitle = when (prediction.fertility) {
        is FertilityForecast.SuppressedByContraceptive -> "Dia ${ring.cycleDay} de ${prediction.medianCycleLengthDays} · Janela fértil oculta"
        is FertilityForecast.Visible ->
            if (isPartner) {
                "Dia ${ring.cycleDay} de ${prediction.medianCycleLengthDays} · Visão de parceiro(a)"
            } else {
                "Dia ${ring.cycleDay} de ${prediction.medianCycleLengthDays} · Próximo ciclo em $nextCycleInDays dias"
            }
    }
    val monthLabel = MONTHS_PT_BR[controller.calendarMonth - 1]

    val canShowCyclePhase = !isPartner ||
        (!controller.isLinkPaused && controller.sharePermissions[ShareCategory.FASES] == true)

    val loggedBadges = remember(controller.currentDailyLog, ring.cycleDay) {
        buildList {
            controller.currentDailyLog?.let { log ->
                log.moods.take(2).forEach { add(AuraBadge(ClinicalCycleTaxonomy.moodLabel(it), BrioGlyphKey.LOTUS)) }
                log.sensations.take(2).forEach { add(AuraBadge(ClinicalCycleTaxonomy.symptomLabel(it), BrioGlyphKey.FEATHER)) }
                log.wishes.take(2).forEach { add(AuraBadge(ClinicalCycleTaxonomy.wishLabel(it), BrioGlyphKey.HEART_PULSE)) }
            }
            if (isEmpty()) {
                add(AuraBadge("Sensível", BrioGlyphKey.FEATHER))
                add(AuraBadge("Calma", BrioGlyphKey.LOTUS))
                add(AuraBadge("Inchaço / Retenção", BrioGlyphKey.DROPLET))
                add(AuraBadge("Mamas sensíveis", BrioGlyphKey.FEATHER))
                add(AuraBadge("Carinho sem pressa", BrioGlyphKey.HEART_PULSE))
                add(AuraBadge("Chocolate / Cacau", BrioGlyphKey.COCOA))
            }
        }
    }
    val summary = controller.suggestions.firstOrNull()?.let {
        val text = if (isPartner) it.partnerText else it.titularText
        "Prioridade ${it.priority} · $text"
    } ?: "Estes sintomas costumam aparecer nesta fase."

    Column(
        modifier = Modifier
            .fillMaxSize()
            .auraAmbientBackground(),
    ) {
        AuraHomeTopBar(
            monthLabel = monthLabel,
            onMenuClick = { controller.activeTab = AppPrimaryTab.COUPLE },
            onCalendarClick = { controller.activeTab = AppPrimaryTab.CALENDAR },
            onNotificationsClick = { controller.activeTab = AppPrimaryTab.COUPLE },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth(),
        ) {
            if (!canShowCyclePhase) {
                PartnerPrivacyCard(controller)
            } else {
                FloWeekStrip(
                    weekCells = controller.currentWeekCells,
                    onSelectCell = { cell ->
                        controller.selectedCalendarDay = cell
                        controller.activeTab = AppPrimaryTab.CALENDAR
                    },
                )

                EditorialAuraWaveHero(
                    title = heroTitle,
                    subtitle = subtitle,
                    accent = phaseTitleColor,
                    progress = ((ring.cycleDay - 1).toFloat() / 27f),
                    ctaLabel = if (ring.cycleDay <= 5) {
                        "Editar datas da menstruação"
                    } else {
                        "Registrar humor, sintomas e libido"
                    },
                    onCtaClick = { showQuickLogSheet = true },
                )

                BotanicalTips4x3Grid(
                    activeTips = activeTips,
                    onToggleTip = { tip ->
                        activeTips = if (tip in activeTips) activeTips - tip else activeTips + tip
                    },
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 10.dp),
                )

                AuraAssistantBar(
                    onClick = { showAssistantSheet = true },
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
                )

                AuraMoodSummaryCard(
                    title = "Humor, Sintomas & Libido Hoje",
                    summary = summary,
                    badges = loggedBadges,
                    onClick = { showQuickLogSheet = true },
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                )

                // Insights Flo — abaixo da primeira dobra
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 14.dp),
                ) {
                    AuraQuickLogCard(onClick = { showQuickLogSheet = true })
                    AuraStoryCard(
                        kicker = "Guia Diário",
                        title = "Seu corpo na ${phaseProfile.titlePtBr.removePrefix("Fase ").lowercase().replaceFirstChar { it.uppercase() }}",
                        kickerColor = BrioPalette.AccentAmber,
                        background = listOf(Color(0xFFFFF7EC), Color(0xFFF6E2C8)),
                        onClick = { controller.activeTab = AppPrimaryTab.DIARY },
                    )
                    AuraStoryCard(
                        kicker = "Assistente",
                        title = "Assistente de Saúde",
                        kickerColor = BrioPalette.AccentCoral,
                        background = listOf(Color(0xFFFDF1F4), Color(0xFFF7DCE4)),
                        onClick = { showAssistantSheet = true },
                    )
                }
            }
        }
    }

    if (showAssistantSheet) {
        AssistantSheet(
            profile = phaseProfile,
            cycleDay = ring.cycleDay,
            onDismiss = { showAssistantSheet = false },
        )
    }

    if (showQuickLogSheet) {
        QuickLogSheet(
            controller = controller,
            cycleDay = ring.cycleDay,
            disclaimer = CyclePredictor.FERTILITY_DISCLAIMER,
            onDismiss = { showQuickLogSheet = false },
        )
    }
}

@Composable
private fun PartnerPrivacyCard(controller: BrioAppController) {
    Column(modifier = Modifier.padding(16.dp)) {
        androidx.compose.material3.Surface(
            color = Color.White,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, BrioPalette.CardHairline),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Privacidade opt-in",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrioPalette.InkDark,
                )
                Text(
                    text = if (controller.isLinkPaused) {
                        "Compartilhamento em pausa temporária pela titular."
                    } else {
                        "A titular ainda não liberou a categoria Fases para visualização."
                    },
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = BrioPalette.InkMuted,
                )
            }
        }
    }
}

/* ==========================================================================
   SHEETS — CSS .sheet-panel / .sheet-chip / .ai-msg-bubble / .ai-input
   ========================================================================== */
@Composable
private fun SheetHandle() {
    Box(
        modifier = Modifier
            .padding(vertical = 4.dp)
            .width(36.dp)
            .height(4.dp)
            .background(BrioPalette.SheetHandle, RoundedCornerShape(99.dp)),
    )
}

@Composable
private fun SheetChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    val bg = if (selected) Color(0xFFFCEAF0) else Color.White
    val borderColor = if (selected) accent else Color(0xFFE3DACD)
    val fg = if (selected) accent else BrioPalette.InkDark
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = fg,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun AssistantSheet(
    profile: com.briolove.shared.cycle.PhasePhysiologyProfile,
    cycleDay: Int,
    onDismiss: () -> Unit,
) {
    var customQuestion by remember { mutableStateOf("") }
    var answer by remember(cycleDay) {
        mutableStateOf(
            "Dia $cycleDay (${profile.titlePtBr}): ${profile.hormoneHeadlinePtBr}\n\n${profile.neuroAndMoodPtBr}",
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = BrioPalette.BgIvory,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        dragHandle = { SheetHandle() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                AuraSparkleIcon(size = 18.dp)
                Text(
                    text = "Assistente Aura",
                    fontFamily = LocalBrioSerif.current,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrioPalette.InkDark,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(26.dp)
                        .background(Color(0xFFEFE7DC), CircleShape)
                        .clickable(onClick = onDismiss),
                ) {
                    AuraCloseIcon(size = 13.dp, tint = BrioPalette.InkDark)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0x2ED88B30), RoundedCornerShape(16.dp))
                    .padding(horizontal = 13.dp, vertical = 11.dp),
            ) {
                Text(
                    text = answer,
                    fontFamily = LocalBrioUi.current,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = BrioPalette.InkDark,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SheetChip("Inchaço na fase lútea?", false, BrioPalette.AccentCoral) {
                    answer = profile.nutritionAndMovementPtBr
                }
                SheetChip("O que comer hoje?", false, BrioPalette.AccentCoral) {
                    answer = profile.nutritionAndMovementPtBr
                }
                SheetChip("Como está meu estrogênio?", false, BrioPalette.AccentCoral) {
                    answer = profile.hormoneHeadlinePtBr
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
            ) {
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFDED5C8), RoundedCornerShape(999.dp))
                        .padding(horizontal = 14.dp),
                ) {
                    if (customQuestion.isEmpty()) {
                        Text(
                            "Pergunte sobre seu ciclo...",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 12.sp,
                            color = BrioPalette.InkMuted,
                        )
                    }
                    BasicTextField(
                        value = customQuestion,
                        onValueChange = { customQuestion = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = LocalBrioUi.current,
                            fontSize = 12.sp,
                            color = BrioPalette.InkDark,
                        ),
                        cursorBrush = SolidColor(BrioPalette.AccentAmber),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(38.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(BrioPalette.AccentAmber)
                        .clickable {
                            val q = customQuestion.lowercase()
                            answer = when {
                                "libido" in q || "desejo" in q -> profile.libidoDynamicsPtBr
                                "comer" in q || "doce" in q -> profile.nutritionAndMovementPtBr
                                "parceir" in q || "ajudar" in q -> profile.partnerActionGuidePtBr
                                else -> "${profile.hormoneHeadlinePtBr} ${profile.bodyAndCervicalSignalsPtBr}"
                            }
                            customQuestion = ""
                        }
                        .padding(horizontal = 14.dp),
                ) {
                    Text(
                        "Enviar",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun QuickLogSheet(
    controller: BrioAppController,
    cycleDay: Int,
    disclaimer: String,
    onDismiss: () -> Unit,
) {
    val quickMoods = remember {
        mutableStateListOf<String>().apply { addAll(controller.currentDailyLog?.moods ?: listOf("calma")) }
    }
    val quickSymptoms = remember {
        mutableStateListOf<String>().apply { addAll(controller.currentDailyLog?.sensations.orEmpty()) }
    }
    val quickWishes = remember {
        mutableStateListOf<String>().apply { addAll(controller.currentDailyLog?.wishes.orEmpty()) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = BrioPalette.BgIvory,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        dragHandle = { SheetHandle() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Registrar sintomas",
                fontFamily = LocalBrioSerif.current,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = BrioPalette.InkDark,
            )
            Text(
                text = "Dia $cycleDay · Selecione os indicadores de hoje:",
                fontFamily = LocalBrioUi.current,
                fontSize = 11.5.sp,
                color = BrioPalette.InkMuted,
            )

            SectionLabel("Humor e sentimentos")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                ClinicalCycleTaxonomy.moodOptions.take(9).forEach { opt ->
                    val active = opt.key in quickMoods
                    SheetChip(opt.labelPtBr, active, BrioPalette.AccentAmber) {
                        if (active) quickMoods.remove(opt.key) else quickMoods.add(opt.key)
                    }
                }
            }

            SectionLabel("Sintomas e muco cervical")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                ClinicalCycleTaxonomy.symptomOptions.take(8).forEach { opt ->
                    val active = opt.key in quickSymptoms
                    SheetChip(opt.labelPtBr, active, BrioPalette.AccentCoral) {
                        if (active) quickSymptoms.remove(opt.key) else quickSymptoms.add(opt.key)
                    }
                }
            }

            SectionLabel("Libido, desejos e vontades")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                ClinicalCycleTaxonomy.wishOptions.take(8).forEach { opt ->
                    val active = opt.key in quickWishes
                    SheetChip(opt.labelPtBr, active, BrioPalette.AccentTeal) {
                        if (active) quickWishes.remove(opt.key) else quickWishes.add(opt.key)
                    }
                }
            }

            Text(
                text = disclaimer,
                fontFamily = LocalBrioUi.current,
                fontSize = 10.5.sp,
                lineHeight = 14.sp,
                color = BrioPalette.InkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(BrioPalette.AccentCoral)
                    .clickable {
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
                        onDismiss()
                    }
                    .padding(bottom = 0.dp),
            ) {
                Text(
                    text = "Salvar (${quickMoods.size + quickSymptoms.size + quickWishes.size})",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontFamily = LocalBrioUi.current,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = BrioPalette.InkDark,
        modifier = Modifier.padding(top = 2.dp),
    )
}
