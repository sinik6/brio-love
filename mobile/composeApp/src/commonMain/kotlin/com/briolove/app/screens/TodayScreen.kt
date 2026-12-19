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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.briolove.app.state.AppOverlay
import com.briolove.app.state.BrioAppController
import com.briolove.app.state.DiarySectionFilter
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioSurfaces
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.ui.AuraAnimatedCheckInEmoji
import com.briolove.app.ui.AuraAssistantBar
import com.briolove.app.ui.AuraBadge
import com.briolove.app.ui.AuraCloseIcon
import com.briolove.app.ui.AuraHomeTopBar
import com.briolove.app.ui.AuraMoodSummaryCard
import com.briolove.app.ui.AuraSereneWomanHeartIllustration
import com.briolove.app.ui.AuraSparkleIcon
import com.briolove.app.ui.AuraStoryCard
import com.briolove.app.ui.BotanicalTips4x3Grid
import com.briolove.app.ui.BrioVectorGlyph
import com.briolove.app.ui.CoupleMoodOrbsCard
import com.briolove.app.ui.GoldenPhaseHeroWidget
import com.briolove.app.ui.auraAmbientBackground
import com.briolove.shared.cycle.BrioGlyphKey
import com.briolove.shared.cycle.CalendarDayMarker
import com.briolove.shared.cycle.DesireLevel
import com.briolove.shared.cycle.ClinicalCycleTaxonomy
import com.briolove.shared.cycle.PhasePhysiologyProfile
import com.briolove.shared.domain.ShareCategory
import com.briolove.shared.prediction.CyclePhase
import kotlinx.coroutines.delay
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt

private val MONTHS_PT_BR = listOf(
    "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
    "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro",
)

/**
 * Tela "Hoje" — Artboard 01 do design system Aura × Flo:
 * top bar canônica com conexão do casal + sino de notificações, hero de fase com
 * faixa semanal, grade 4×3 de 12 rituais, barra única do Guia do Ciclo & Casal,
 * resumo real do diário (sem badges fictícias) e atalhos rápidos não duplicados.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(controller: BrioAppController) {
    val ring = controller.ringState
    val prediction = controller.prediction
    val isPartner = controller.activeRole == "parceiro"

    var showAssistantSheet by remember { mutableStateOf(false) }

    val phaseProfile = ClinicalCycleTaxonomy.profileFor(ring.phase)
    val selectedWeekCell = controller.currentWeekCells.firstOrNull { it.date == controller.activeTodayDate }
    val isFertileDay = selectedWeekCell != null &&
        CalendarDayMarker.FERTILE_WINDOW in selectedWeekCell.markers &&
        ring.phase != CyclePhase.OVULATORY

    val surfaces = LocalBrioSurfaces.current
    val phaseColors = LocalBrioPhaseColors.current
    val targetGlowColor = phaseColors.glow
    val targetBgColor = if (surfaces.isDark) {
        BrioPalette.StudioBg
    } else when {
        ring.phase == CyclePhase.MENSTRUAL -> BrioPalette.PhaseMenstrualBg
        ring.phase == CyclePhase.OVULATORY -> BrioPalette.PhaseOvulatoryBg
        isFertileDay -> BrioPalette.PhaseFertileBg
        ring.phase == CyclePhase.FOLLICULAR -> BrioPalette.PhaseFollicularBg
        else -> BrioPalette.PhaseLutealBg
    }

    val animatedGlow by animateColorAsState(targetGlowColor, tween(600), label = "phaseGlowColor")
    val animatedBg by animateColorAsState(targetBgColor, tween(600), label = "phaseBgColor")
    val heroTitle = when (ring.phase) {
        CyclePhase.MENSTRUAL -> "Menstruação"
        else -> phaseProfile.titlePtBr
    }
    val nextCycleInDays = (prediction.medianCycleLengthDays - ring.cycleDay + 1).coerceAtLeast(1)
    val monthLabel = MONTHS_PT_BR[controller.calendarMonth - 1]

    val canShowCyclePhase = controller.canPartnerAccess(ShareCategory.FASES)
    val canSeeMood = controller.canPartnerAccess(ShareCategory.HUMOR)
    val canSeeSymptoms = controller.canPartnerAccess(ShareCategory.SINTOMAS)
    val canSeeDesire = controller.canPartnerAccess(ShareCategory.DESEJO)
    val canSeeIntimacy = controller.canPartnerAccess(ShareCategory.RELACOES)

    val dayLog = controller.getDailyLogForDate(controller.activeTodayDate)
    val loggedBadges = if (dayLog == null) {
        emptyList()
    } else {
        buildList {
            if (canSeeMood) {
                dayLog.moods.take(2).forEach {
                    add(AuraBadge(ClinicalCycleTaxonomy.moodLabel(it), BrioGlyphKey.LOTUS, moodKey = it))
                }
            }
            dayLog.sensations
                .filter { key -> if (key == "safada") canSeeDesire else canSeeSymptoms }
                .take(2)
                .forEach {
                    add(AuraBadge(ClinicalCycleTaxonomy.symptomLabel(it), BrioGlyphKey.FEATHER, symptomKey = it))
                }
            if (canSeeDesire) {
                dayLog.wishes.take(2).forEach {
                    add(AuraBadge(ClinicalCycleTaxonomy.wishLabel(it), BrioGlyphKey.HEART_PULSE))
                }
            }
        }
    }

    val activeSuggestion = controller.suggestions.firstOrNull { item ->
        if (!isPartner) {
            true
        } else {
            when (item.priority) {
                1 -> canSeeDesire
                2 -> canSeeSymptoms
                3 -> canSeeMood
                else -> canShowCyclePhase
            }
        }
    }
    val baseSummary = activeSuggestion?.let {
        val selo = when (it.priority) {
            1 -> "Pedido do coração"
            2 -> "Cuidado especial hoje"
            3 -> "Sintonia a dois"
            else -> "Dica da fase"
        }
        val text = if (isPartner) it.partnerText else it.titularText
        "$selo · $text"
    }
    val summary = when {
        loggedBadges.isEmpty() && !isPartner && baseSummary != null ->
            "$baseSummary Toque para anotar como você está hoje."
        loggedBadges.isEmpty() && !isPartner ->
            "Toque para anotar como você está hoje."
        baseSummary != null ->
            baseSummary
        else ->
            "Cada fase traz um ritmo único de cuidado e sintonia."
    }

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
            onCoupleConnectionClick = { controller.activeOverlay = AppOverlay.PARTNER_NUDGES },
            onNotificationsClick = {
                controller.markNotificationsSeen()
                controller.activeOverlay = AppOverlay.NOTIFICATION_CENTER
            },
            hasUnreadNotifications = controller.unreadIncomingCount > 0,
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

                val intimacyDatesSet = if (canSeeIntimacy) {
                    controller.intimacyEvents.map { it.date }.toSet()
                } else {
                    emptySet()
                }
                val orgasmCountsMap = if (canSeeIntimacy) {
                    controller.currentWeekCells.associate { cell ->
                        cell.date to controller.orgasmCountOn(cell.date)
                    }
                } else {
                    emptyMap()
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
                        "Editar menstruação e fluxo"
                    } else {
                        "Registrar como estou hoje"
                    },
                    onCtaClick = {
                        if (!isPartner) {
                            controller.openDailyLog(
                                date = controller.activeTodayDate,
                                section = if (ring.cycleDay <= 5) DiarySectionFilter.FLOW else DiarySectionFilter.ALL,
                            )
                        }
                    },
                    intimacyDates = intimacyDatesSet,
                    orgasmCounts = orgasmCountsMap,
                )

                val currentDayLog = controller.getDailyLogForDate(controller.activeTodayDate)
                val defaultOwnLibido = when (currentDayLog?.desire) {
                    DesireLevel.ALTO -> 0.90f
                    DesireLevel.MEDIO -> 0.58f
                    DesireLevel.BAIXO -> 0.22f
                    DesireLevel.SEM_DESEJO -> 0.08f
                    DesireLevel.NAO_INFORMAR, null -> when {
                        ring.phase == CyclePhase.OVULATORY || isFertileDay -> 0.85f
                        ring.phase == CyclePhase.FOLLICULAR -> 0.62f
                        ring.phase == CyclePhase.LUTEAL -> 0.45f
                        else -> 0.22f
                    }
                }
                var partnerOrbMood by remember { mutableStateOf(1) }
                var ownOrbMood by remember { mutableStateOf(3) }
                var partnerOrbLibido by remember { mutableStateOf(0.18f) }
                var ownOrbLibido by remember(defaultOwnLibido) { mutableStateOf(defaultOwnLibido) }

                CoupleMoodOrbsCard(
                    leftName = if (isPartner) "Ela" else "Meu amor",
                    rightName = "Você",
                    leftMoodIndex = partnerOrbMood,
                    rightMoodIndex = ownOrbMood,
                    leftLibido = partnerOrbLibido,
                    rightLibido = ownOrbLibido,
                    onLeftMoodChange = { partnerOrbMood = it },
                    onRightMoodChange = { ownOrbMood = it },
                    onLeftLibidoChange = { partnerOrbLibido = it },
                    onRightLibidoChange = { ownOrbLibido = it },
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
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
                    placeholder = "Tire dúvidas sobre sua fase, corpo ou sintonia a dois...",
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
                )

                AuraMoodSummaryCard(
                    title = "Como estou hoje",
                    summary = summary,
                    badges = loggedBadges,
                    onClick = {
                        if (!isPartner) {
                            controller.openDailyLog(
                                date = controller.activeTodayDate,
                                section = DiarySectionFilter.ALL,
                            )
                        }
                    },
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                )

                if (!isPartner) {
                    val todayNote = controller.getPrivateNoteForDate(controller.activeTodayDate)
                    WrittenDiaryPromptCard(
                        noteText = todayNote?.text.orEmpty(),
                        isShared = todayNote?.shared == true,
                        daySeed = controller.activeTodayDate.dayOfYear,
                        onClick = {
                            controller.openDailyLog(
                                date = controller.activeTodayDate,
                                section = DiarySectionFilter.NOTES,
                            )
                        },
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp),
                    )
                }

                // Ações rápidas não duplicadas — intimidade e carinho do casal
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 14.dp),
                ) {
                    AuraStoryCard(
                        kicker = "Momento a dois",
                        title = "Registrar intimidade",
                        kickerColor = BrioPalette.AccentCoral,
                        background = listOf(surfaces.surfaceCard, phaseColors.container),
                        onClick = { controller.openIntimacyLog(controller.activeTodayDate) },
                        modifier = Modifier.weight(1f),
                    )
                    AuraStoryCard(
                        kicker = "Nosso cantinho",
                        title = "Mandar um carinho",
                        kickerColor = LocalBrioPhaseColors.current.softAccent,
                        background = listOf(BrioPalette.SurfaceCard, LocalBrioPhaseColors.current.container),
                        onClick = { controller.activeOverlay = AppOverlay.PARTNER_NUDGES },
                        modifier = Modifier.weight(1f),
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

    if (controller.shouldShowMenstrualCheckIn) {
        MenstrualCheckInModal(
            isMenstrualPhase = ring.phase == CyclePhase.MENSTRUAL,
            daysUntil = nextCycleInDays,
            onConfirmPeriod = { feelingKey: String ->
                controller.confirmMenstrualCheckIn(
                    confirmedPeriod = true,
                    feelingKey = feelingKey,
                )
            },
            onNotYet = { feelingKey: String ->
                controller.confirmMenstrualCheckIn(
                    confirmedPeriod = false,
                    feelingKey = feelingKey,
                )
            },
            onDismiss = {
                controller.dismissMenstrualCheckInForToday()
            },
        )
    }
}

@Composable
private fun WrittenDiaryPromptCard(
    noteText: String,
    isShared: Boolean,
    daySeed: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaces = LocalBrioSurfaces.current
    val phase = LocalBrioPhaseColors.current
    val ui = LocalBrioUi.current
    val prompts = listOf(
        "Quer desabafar ou guardar algo de hoje?",
        "O que te fez sorrir hoje?",
        "Como seu corpo pediu carinho hoje?",
        "Um pensamento só seu pra lembrar depois...",
    )
    val prompt = prompts[daySeed.mod(prompts.size)]
    val hasNote = noteText.isNotBlank()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(surfaces.surfaceCard)
            .border(1.dp, if (hasNote) phase.primary.copy(alpha = 0.40f) else surfaces.borderHairline, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BrioVectorGlyph(
                    key = BrioGlyphKey.CHAT_HEART,
                    tint = if (surfaces.isDark) phase.ink else phase.primary,
                    size = 15.dp,
                )
                Text(
                    text = "Meu diário de hoje",
                    fontFamily = ui,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = surfaces.inkPrimary,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isShared) phase.container else surfaces.surfaceChip)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = if (isShared) "Compartilhado" else "Só você vê",
                    fontFamily = ui,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isShared) phase.ink else surfaces.inkMuted,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (hasNote) noteText.trim() else prompt,
                fontFamily = ui,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                maxLines = 2,
                color = if (hasNote) surfaces.inkSecondary else surfaces.inkMuted,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (hasNote) phase.container else phase.primary)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = if (hasNote) "Editar" else "Escrever",
                    fontFamily = ui,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (hasNote) phase.ink else phase.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun PartnerPrivacyCard(controller: BrioAppController) {
    Column(modifier = Modifier.padding(16.dp)) {
        Surface(
            color = BrioPalette.SurfaceCard,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, BrioPalette.CardHairline),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "No tempinho dela",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrioPalette.InkDark,
                )
                Text(
                    text = if (controller.isLinkPaused) {
                        "O compartilhamento está em uma pausa rápida agora."
                    } else {
                        "Por enquanto, esses detalhes estão guardados só para ela."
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
    val bg = when {
        selected && BrioPalette.darkMode -> accent.copy(alpha = 0.22f)
        selected -> LocalBrioPhaseColors.current.container
        else -> BrioPalette.SurfaceCard
    }
    val borderColor = if (selected) accent else BrioPalette.DividerWarm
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
    onConfirmPeriod: (String) -> Unit,
    onNotYet: (String) -> Unit,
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
                            onNotYet(selectedFeeling)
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
                            .clickable { onConfirmPeriod(selectedFeeling) }
                            .padding(vertical = 11.dp),
                    ) {
                        Text(
                            text = "Confirmar e registrar",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = LocalBrioPhaseColors.current.onPrimary,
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
    profile: PhasePhysiologyProfile,
    cycleDay: Int,
    onDismiss: () -> Unit,
) {
    var customQuestion by remember { mutableStateOf("") }
    var selectedChipIndex by remember(cycleDay) { mutableStateOf<Int?>(null) }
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
                    text = "Guia do Ciclo & Casal",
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
                        .background(BrioPalette.DividerWarm, CircleShape)
                        .clickable(onClick = onDismiss),
                ) {
                    AuraCloseIcon(size = 13.dp, tint = BrioPalette.InkDark)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(BrioPalette.SurfaceCard)
                    .border(1.dp, LocalBrioPhaseColors.current.softAccent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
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
                SheetChip("Hormônios hoje", selectedChipIndex == 0, BrioPalette.AccentCoral) {
                    selectedChipIndex = 0
                    answer = profile.hormoneHeadlinePtBr
                }
                SheetChip("Alimentação e corpo", selectedChipIndex == 1, BrioPalette.AccentCoral) {
                    selectedChipIndex = 1
                    answer = profile.nutritionAndMovementPtBr
                }
                SheetChip("Dica para o casal", selectedChipIndex == 2, BrioPalette.AccentCoral) {
                    selectedChipIndex = 2
                    answer = profile.partnerActionGuidePtBr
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
                        .background(BrioPalette.SurfaceCard)
                        .border(1.dp, BrioPalette.DividerWarm, RoundedCornerShape(999.dp))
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
                        textStyle = TextStyle(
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
                            selectedChipIndex = null
                            val q = customQuestion.lowercase()
                            answer = when {
                                "libido" in q || "desejo" in q -> profile.libidoDynamicsPtBr
                                "comer" in q || "doce" in q -> profile.nutritionAndMovementPtBr
                                "parceir" in q || "ajudar" in q || "casal" in q -> profile.partnerActionGuidePtBr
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
                        color = LocalBrioPhaseColors.current.onPrimary,
                    )
                }
            }
        }
    }
}

