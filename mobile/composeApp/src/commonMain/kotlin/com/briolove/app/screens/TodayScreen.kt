package com.briolove.app.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.state.BrioAppController
import com.briolove.app.state.MoreDestination
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.ui.AuraAnimatedCheckInEmoji
import com.briolove.app.ui.AuraAssistantBar
import com.briolove.app.ui.AuraSereneWomanHeartIllustration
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
import com.briolove.app.ui.GoldenPhaseHeroWidget
import com.briolove.app.ui.MoodEmoji4ColumnGrid
import com.briolove.app.ui.SymptomEmoji4ColumnGrid
import com.briolove.app.ui.auraAmbientBackground
import com.briolove.app.ui.iosSpringPress
import kotlinx.coroutines.delay
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import com.briolove.shared.cycle.BrioGlyphKey
import com.briolove.shared.cycle.CalendarDayMarker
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

    var showQuickLogSheet by remember { mutableStateOf(false) }
    var showAssistantSheet by remember { mutableStateOf(false) }
    var showPartnerNudgeSheet by remember { mutableStateOf(false) }
    var showMenstrualCheckIn by remember { mutableStateOf(false) }
    var menstrualCheckInDismissed by remember { mutableStateOf(false) }

    val phaseProfile = ClinicalCycleTaxonomy.profileFor(ring.phase)
    val selectedWeekCell = controller.currentWeekCells.firstOrNull { it.date == controller.activeTodayDate }
    val isFertileDay = selectedWeekCell != null &&
        CalendarDayMarker.FERTILE_WINDOW in selectedWeekCell.markers &&
        ring.phase != CyclePhase.OVULATORY

    val targetPhaseColor = when {
        ring.phase == CyclePhase.MENSTRUAL -> BrioPalette.PhaseMenstrual
        ring.phase == CyclePhase.OVULATORY -> BrioPalette.PhaseOvulatory
        isFertileDay -> BrioPalette.PhaseFertile
        ring.phase == CyclePhase.FOLLICULAR -> BrioPalette.PhaseFollicular
        else -> BrioPalette.PhaseLuteal
    }
    val targetGlowColor = when {
        ring.phase == CyclePhase.MENSTRUAL -> BrioPalette.PhaseMenstrualGlow
        ring.phase == CyclePhase.OVULATORY -> BrioPalette.PhaseOvulatoryGlow
        isFertileDay -> BrioPalette.PhaseFertileGlow
        ring.phase == CyclePhase.FOLLICULAR -> BrioPalette.PhaseFollicularGlow
        else -> BrioPalette.PhaseLutealGlow
    }
    val targetBgColor = when {
        ring.phase == CyclePhase.MENSTRUAL -> BrioPalette.PhaseMenstrualBg
        ring.phase == CyclePhase.OVULATORY -> BrioPalette.PhaseOvulatoryBg
        isFertileDay -> BrioPalette.PhaseFertileBg
        ring.phase == CyclePhase.FOLLICULAR -> BrioPalette.PhaseFollicularBg
        else -> BrioPalette.PhaseLutealBg
    }

    val phaseTitleColor by animateColorAsState(targetPhaseColor, tween(600), label = "phaseTitleColor")
    val animatedGlow by animateColorAsState(targetGlowColor, tween(600), label = "phaseGlowColor")
    val animatedBg by animateColorAsState(targetBgColor, tween(600), label = "phaseBgColor")
    val heroTitle = when (ring.phase) {
        CyclePhase.MENSTRUAL -> "Menstruação"
        else -> phaseProfile.titlePtBr
    }
    val nextCycleInDays = (prediction.medianCycleLengthDays - ring.cycleDay + 1).coerceAtLeast(1)
    LaunchedEffect(ring.phase, nextCycleInDays, menstrualCheckInDismissed) {
        if (!menstrualCheckInDismissed && (ring.phase == CyclePhase.MENSTRUAL || nextCycleInDays <= 2)) {
            showMenstrualCheckIn = true
        }
    }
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
                log.moods.take(2).forEach { add(AuraBadge(ClinicalCycleTaxonomy.moodLabel(it), BrioGlyphKey.LOTUS, moodKey = it)) }
                log.sensations.take(2).forEach { add(AuraBadge(ClinicalCycleTaxonomy.symptomLabel(it), BrioGlyphKey.FEATHER, symptomKey = it)) }
                log.wishes.take(2).forEach { add(AuraBadge(ClinicalCycleTaxonomy.wishLabel(it), BrioGlyphKey.HEART_PULSE)) }
            }
            if (isEmpty()) {
                add(AuraBadge("Sensível", BrioGlyphKey.FEATHER, moodKey = "sensivel"))
                add(AuraBadge("Calma", BrioGlyphKey.LOTUS, moodKey = "calma"))
                add(AuraBadge("Safada", BrioGlyphKey.FLAME, symptomKey = "safada"))
                add(AuraBadge("Inchaço / Retenção", BrioGlyphKey.DROPLET, symptomKey = "inchaco"))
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
            .auraAmbientBackground(
                customBase = animatedBg,
                customCore = animatedGlow,
            ),
    ) {
        AuraHomeTopBar(
            monthLabel = monthLabel,
            onMenuClick = { controller.activeTab = AppPrimaryTab.COUPLE },
            onCalendarClick = { controller.activeTab = AppPrimaryTab.CALENDAR },
            onNotificationsClick = { showPartnerNudgeSheet = true },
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
                val d = ring.cycleDay.toDouble()
                val estPct = (0.12 + 0.86 * exp(-((d - 13.2) / 3.0).pow(2)) + 0.48 * exp(-((d - 20.5) / 4.2).pow(2)))
                    .coerceAtMost(0.95).times(100).roundToInt()
                val progPct = (0.08 + if (d > 12.0) 0.78 * exp(-((d - 20.5) / 4.6).pow(2)) else 0.02)
                    .coerceAtMost(0.92).times(100).roundToInt()
                val energyPct = when (ring.phase) {
                    CyclePhase.MENSTRUAL -> 54
                    CyclePhase.FOLLICULAR -> 84
                    CyclePhase.OVULATORY -> 92
                    CyclePhase.LUTEAL -> 74
                }
                val libidoLabel = when {
                    ring.phase == CyclePhase.OVULATORY || isFertileDay -> "Alta"
                    ring.phase == CyclePhase.FOLLICULAR -> "Crescente"
                    ring.phase == CyclePhase.LUTEAL -> "Responsiva"
                    else -> "Suave"
                }

                val intimacyDatesSet = controller.intimacyEvents.map { it.date }.toSet()
                val orgasmCountsMap = controller.currentWeekCells.associate { cell ->
                    cell.date to controller.orgasmCountOn(cell.date)
                }

                GoldenPhaseHeroWidget(
                    phaseTitle = heroTitle,
                    cycleDay = ring.cycleDay,
                    totalDays = prediction.medianCycleLengthDays,
                    nextCycleInDays = nextCycleInDays,
                    estrogenPct = estPct,
                    progesteronePct = progPct,
                    energyPct = energyPct,
                    libidoLabel = libidoLabel,
                    weekCells = controller.currentWeekCells,
                    selectedDate = controller.activeTodayDate,
                    onSelectCell = { cell ->
                        controller.activeTodayDate = cell.date
                    },
                    ctaLabel = if (ring.cycleDay <= 5) {
                        "Editar datas da menstruação"
                    } else {
                        "Registrar humor, sintomas e libido"
                    },
                    onCtaClick = { showQuickLogSheet = true },
                    intimacyDates = intimacyDatesSet,
                    orgasmCounts = orgasmCountsMap,
                )

                BotanicalTips4x3Grid(
                    activeTips = controller.activeRituals,
                    onToggleTip = { tip ->
                        controller.toggleRitualFor(controller.activeRole, tip, tip !in controller.activeRituals)
                    },
                    ritualAuthors = controller.ritualAuthors,
                    ritualCancelled = controller.ritualCancelled,
                    currentRole = controller.activeRole,
                    partnerAdjustmentsRemaining = if (controller.activeRole == "parceiro") {
                        controller.partnerAdjustmentsRemaining
                    } else {
                        null
                    },
                    celebrateEntranceOnOpen = controller.ritualCancelled.values.any { it },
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
                        kickerColor = LocalBrioPhaseColors.current.softAccent,
                        background = listOf(Color.White, LocalBrioPhaseColors.current.container),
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
    if (showPartnerNudgeSheet) {
        PartnerNudgeSheet(
            controller = controller,
            onDismiss = { showPartnerNudgeSheet = false },
        )
    }
    if (showMenstrualCheckIn) {
        MenstrualCheckInModal(
            isMenstrualPhase = ring.phase == CyclePhase.MENSTRUAL,
            daysUntil = nextCycleInDays,
            onConfirm = { feelingKey: String ->
                val existing = controller.currentDailyLog
                val moods = if (feelingKey == "cansaco") existing?.moods.orEmpty() else listOf(feelingKey)
                val sensations = if (feelingKey == "cansaco") listOf("cansaco") else existing?.sensations.orEmpty()
                controller.saveDailyLogAndNote(
                    moods = moods,
                    moodIntensity = existing?.moodIntensity ?: 3,
                    pains = existing?.pains.orEmpty(),
                    sensations = sensations,
                    desire = existing?.desire,
                    wishes = existing?.wishes.orEmpty(),
                    noteText = "",
                    shareNoteWithPartner = false,
                    basalTempCelsius = existing?.basalTempCelsius,
                    lhTest = existing?.lhTest,
                )
                menstrualCheckInDismissed = true
                showMenstrualCheckIn = false
            },
            onDismiss = {
                menstrualCheckInDismissed = true
                showMenstrualCheckIn = false
            },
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

@Composable
private fun MenstrualCheckInModal(
    isMenstrualPhase: Boolean,
    daysUntil: Int,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var showFollowUpQuestions by remember { mutableStateOf(false) }
    var confirmedPeriod by remember { mutableStateOf<Boolean?>(null) }
    var selectedFeeling by remember { mutableStateOf("calma") }

    LaunchedEffect(Unit) {
        delay(1000)
        showFollowUpQuestions = true
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(BrioPalette.BgIvory)
                .border(1.dp, BrioPalette.PhaseMenstrual.copy(alpha = 0.22f), RoundedCornerShape(28.dp))
                .padding(horizontal = 20.dp, vertical = 22.dp),
        ) {
            AuraSereneWomanHeartIllustration(
                accent = BrioPalette.PhaseMenstrual,
                size = 116.dp,
            )

            Text(
                text = when {
                    isMenstrualPhase -> "Seu período começou"
                    daysUntil <= 1 -> "Seu período está bem próximo"
                    else -> "Seu período está chegando"
                },
                fontFamily = LocalBrioSerif.current,
                fontSize = 23.sp,
                fontWeight = FontWeight.SemiBold,
                color = BrioPalette.PhaseMenstrual,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp),
            )
            Text(
                text = if (isMenstrualPhase) {
                    "Um momento de acolhimento e cuidado com o seu corpo."
                } else {
                    "Previsão para os próximos $daysUntil dias."
                },
                fontFamily = LocalBrioUi.current,
                fontSize = 11.5.sp,
                color = BrioPalette.InkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp),
            )

            AnimatedVisibility(
                visible = showFollowUpQuestions,
                enter = fadeIn(tween(450)) + expandVertically(tween(450)),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                ) {
                    Text(
                        text = "Você está mesmo nesse período?",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrioPalette.InkDark,
                        textAlign = TextAlign.Center,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SheetChip("Sim, estou", confirmedPeriod == true, BrioPalette.PhaseMenstrual) {
                            confirmedPeriod = true
                        }
                        SheetChip("Ainda não", confirmedPeriod == false, BrioPalette.InkMuted) {
                            confirmedPeriod = false
                            onDismiss()
                        }
                    }

                    Text(
                        text = "Como você está se sentindo?",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrioPalette.InkDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp),
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(vertical = 2.dp),
                    ) {
                        AuraAnimatedCheckInEmoji(
                            key = "calma",
                            label = "Calma",
                            selected = selectedFeeling == "calma",
                            accent = BrioPalette.PhaseMenstrual,
                            phaseOffsetMs = 0,
                            onClick = { selectedFeeling = "calma" },
                        )
                        AuraAnimatedCheckInEmoji(
                            key = "sensivel",
                            label = "Sensível",
                            selected = selectedFeeling == "sensivel",
                            accent = BrioPalette.PhaseMenstrual,
                            phaseOffsetMs = 240,
                            onClick = { selectedFeeling = "sensivel" },
                        )
                        AuraAnimatedCheckInEmoji(
                            key = "cansaco",
                            label = "Cansada",
                            selected = selectedFeeling == "cansaco",
                            accent = BrioPalette.PhaseMenstrual,
                            phaseOffsetMs = 480,
                            onClick = { selectedFeeling = "cansaco" },
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(999.dp))
                            .background(BrioPalette.PhaseMenstrual)
                            .clickable { onConfirm(selectedFeeling) }
                            .padding(vertical = 11.dp),
                    ) {
                        Text(
                            text = "Confirmar e registrar",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
            }
        }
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
                .verticalScroll(rememberScrollState())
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
            MoodEmoji4ColumnGrid(
                options = ClinicalCycleTaxonomy.moodOptions.take(12),
                selectedKeys = quickMoods,
                onToggle = { key ->
                    if (key in quickMoods) quickMoods.remove(key) else quickMoods.add(key)
                },
            )

            SectionLabel("Sintomas e muco cervical")
            SymptomEmoji4ColumnGrid(
                options = ClinicalCycleTaxonomy.symptomOptions.take(8),
                selectedKeys = quickSymptoms,
                onToggle = { key ->
                    if (key in quickSymptoms) quickSymptoms.remove(key) else quickSymptoms.add(key)
                },
            )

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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun PartnerNudgeSheet(
    controller: BrioAppController,
    onDismiss: () -> Unit,
) {
    var customNudge by remember { mutableStateOf("") }
    var lastSentText by remember { mutableStateOf<String?>(null) }
    val presets = listOf(
        "Cutucar com carinho",
        "Tô no clima hoje...",
        "Precisando de chamego sem pressa",
        "Saudade de você hoje",
        "Chamego no sofá hoje à noite?",
        "Hoje quero espaço e descanso",
    )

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Cutucar e enviar indiretas",
                fontFamily = LocalBrioSerif.current,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = BrioPalette.InkDark,
            )
            Text(
                text = "Envie um sinal rápido ou indireta carinhosa para o(a) parceiro(a). Na tela bloqueada aparece apenas em Modo Discreto.",
                fontFamily = LocalBrioUi.current,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = BrioPalette.InkMuted,
            )

            SectionLabel("Toques rápidos")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                presets.forEach { text ->
                    SheetChip(text, lastSentText == text, BrioPalette.AccentCoral) {
                        controller.sendPartnerNudge(text)
                        lastSentText = text
                    }
                }
            }

            SectionLabel("Ou escreva sua indireta")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE3DACD), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    if (customNudge.isEmpty()) {
                        Text(
                            text = "Ex.: passa aqui mais cedo hoje...",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 12.sp,
                            color = BrioPalette.InkMuted,
                        )
                    }
                    BasicTextField(
                        value = customNudge,
                        onValueChange = { customNudge = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = LocalBrioUi.current,
                            fontSize = 12.sp,
                            color = BrioPalette.InkDark,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(BrioPalette.AccentCoral)
                        .clickable {
                            if (customNudge.isNotBlank()) {
                                controller.sendPartnerNudge(customNudge)
                                lastSentText = customNudge.trim()
                                customNudge = ""
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "Cutucar",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }

            if (controller.sentNudges.isNotEmpty()) {
                SectionLabel("Enviados agora")
                controller.sentNudges.take(3).forEach { (msg, discreet) ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFDF3F6))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = msg,
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrioPalette.AccentCoralInk,
                        )
                        Text(
                            text = "Tela bloqueada: \"$discreet\"",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 10.sp,
                            color = BrioPalette.InkMuted,
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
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
