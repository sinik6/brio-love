package com.briolove.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.screens.CalendarScreen
import com.briolove.app.screens.CouplePermissionsScreen
import com.briolove.app.screens.CoupleConnectionScreen
import com.briolove.app.screens.DailyLogScreen
import com.briolove.app.screens.HormonesAndReportScreen
import com.briolove.app.screens.IntimacyScreen
import com.briolove.app.screens.OnboardingScreen
import com.briolove.app.screens.NotificationCenterScreen
import com.briolove.app.screens.PhasesScreen
import com.briolove.app.screens.PrivacyAccountScreen
import com.briolove.app.screens.TodayScreen
import com.briolove.app.state.AppOverlay
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.BrioTheme
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.PhaseColorScheme
import com.briolove.app.theme.phaseColorSchemeFor
import com.briolove.shared.cycle.CalendarDayMarker
import com.briolove.shared.prediction.CyclePhase
import com.briolove.app.ui.AuraBottomNav
import com.briolove.app.ui.BrioVectorGlyph
import com.briolove.shared.cycle.BrioGlyphKey
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.delay

/** Reative quando cadastro e autenticação estiverem prontos para uso. */
internal const val AUTH_FLOW_ENABLED = false

/** Ordem visual das abas em `AuraBottomNav`: Hoje, Fases, Meu Corpo, Calendário, Casal. */
private fun visualTabIndex(tab: AppPrimaryTab): Int = when (tab) {
    AppPrimaryTab.TODAY -> 0
    AppPrimaryTab.MORE -> 1
    AppPrimaryTab.DIARY -> 2
    AppPrimaryTab.CALENDAR -> 3
    AppPrimaryTab.COUPLE -> 4
}

/** Curva spring estilo iOS (sem overshooting exagerado, resposta tátil fluida). */
private fun iosSlideTransition(forward: Boolean): ContentTransform {
    val springSpec = spring<IntOffset>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
    return if (forward) {
        (slideInHorizontally(animationSpec = springSpec) { it / 4 } + fadeIn(tween(220))) togetherWith
            (slideOutHorizontally(animationSpec = springSpec) { -it / 6 } + fadeOut(tween(180)))
    } else {
        (slideInHorizontally(animationSpec = springSpec) { -it / 4 } + fadeIn(tween(220))) togetherWith
            (slideOutHorizontally(animationSpec = springSpec) { it / 6 } + fadeOut(tween(180)))
    }
}

@Composable
fun BrioComposeApp(controller: BrioAppController) {
    LaunchedEffect(controller.jwtToken) {
        if (controller.jwtToken != null) {
            while (true) {
                controller.pollCoupleInbox()
                delay(15_000)
            }
        }
    }
    LaunchedEffect(controller.inAppNotification) {
        val current = controller.inAppNotification
        if (current != null) {
            delay(5_000)
            if (controller.inAppNotification == current) controller.inAppNotification = null
        }
    }
    val selectedWeekCell = controller.currentWeekCells.firstOrNull { it.date == controller.activeTodayDate }
    val isFertileDay = selectedWeekCell != null &&
        CalendarDayMarker.FERTILE_WINDOW in selectedWeekCell.markers &&
        controller.ringState.phase != CyclePhase.OVULATORY
    val targetPhaseScheme = phaseColorSchemeFor(controller.ringState.phase, isFertileDay).let { phase ->
        if (controller.darkThemeEnabled) phase.copy(
            ink = BrioPalette.StudioText,
            bg = BrioPalette.StudioBg,
            glow = Color(0x335F3B43),
            container = when (controller.ringState.phase) {
                CyclePhase.MENSTRUAL -> Color(0xFF3B2029)
                CyclePhase.OVULATORY -> Color(0xFF1C2E42)
                CyclePhase.FOLLICULAR -> Color(0xFF3B2B22)
                CyclePhase.LUTEAL -> Color(0xFF38252B)
                else -> Color(0xFF40252D)
            },
        ) else phase
    }
    val pPrimary by animateColorAsState(targetPhaseScheme.primary, tween(600), label = "sysPrimary")
    val pSoft by animateColorAsState(targetPhaseScheme.softAccent, tween(600), label = "sysSoft")
    val pInk by animateColorAsState(targetPhaseScheme.ink, tween(600), label = "sysInk")
    val pBg by animateColorAsState(targetPhaseScheme.bg, tween(600), label = "sysBg")
    val pGlow by animateColorAsState(targetPhaseScheme.glow, tween(600), label = "sysGlow")
    val pContainer by animateColorAsState(targetPhaseScheme.container, tween(600), label = "sysContainer")
    val animatedPhaseScheme = PhaseColorScheme(pPrimary, pSoft, pInk, pBg, pGlow, pContainer)

    BrioTheme(darkTheme = controller.darkThemeEnabled) {
        CompositionLocalProvider(LocalBrioPhaseColors provides animatedPhaseScheme) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(animatedPhaseScheme.bg)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                if (AUTH_FLOW_ENABLED) {
                    AnimatedContent(
                        targetState = controller.isAuthenticated,
                        transitionSpec = { iosSlideTransition(forward = targetState) },
                        label = "authTransition",
                    ) { authenticated ->
                        if (!authenticated) {
                            OnboardingScreen(controller)
                        } else {
                            AuthenticatedAppShell(controller)
                        }
                    }
                } else {
                    AuthenticatedAppShell(controller)
                }
            }
        }
    }
}

/**
 * Shell fiel ao `app-body` do artboard: conteúdo full-bleed + tab bar de 64dp.
 * Nada de Scaffold/TopAppBar/tonalElevation Material 3.
 */
@Composable
private fun AuthenticatedAppShell(controller: BrioAppController) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                AnimatedContent(
                    targetState = controller.activeTab,
                    transitionSpec = {
                        // Direção segue a ordem visual da bottom nav, não a ordem do enum.
                        iosSlideTransition(forward = visualTabIndex(targetState) >= visualTabIndex(initialState))
                    },
                    label = "tabTransition",
                ) { tab ->
                    when (tab) {
                        AppPrimaryTab.TODAY -> TodayScreen(controller)
                        AppPrimaryTab.CALENDAR -> CalendarScreen(controller)
                        AppPrimaryTab.DIARY -> HormonesAndReportScreen(controller)
                        AppPrimaryTab.COUPLE -> PrivacyAccountScreen(controller)
                        AppPrimaryTab.MORE -> PhasesScreen(controller)
                    }
                }
            }

            AuraBottomNav(
                activeTab = controller.activeTab,
                moss = controller.mossPhasesEnabled && controller.activeTab == AppPrimaryTab.MORE,
                onSelect = { tab ->
                    controller.activeOverlay = null
                    controller.activeTab = tab
                },
            )
        }

        val overlay = controller.activeOverlay
        LaunchedEffect(overlay) {
            if (overlay == null) controller.dailyLogTargetDate = null
        }
        if (overlay != null) {
            AnimatedContent(
                targetState = overlay,
                transitionSpec = {
                    (fadeIn(tween(180))) togetherWith (fadeOut(tween(140)))
                },
                label = "overlayTransition",
                modifier = Modifier.fillMaxSize(),
            ) { layer ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BrioPalette.BgIvory),
                ) {
                    when (layer) {
                        AppOverlay.COUPLE_PERMISSIONS -> CouplePermissionsScreen(controller)
                        AppOverlay.INTIMACY -> IntimacyScreen(controller)
                        AppOverlay.DAILY_LOG -> DailyLogScreen(controller)
                        AppOverlay.HORMONES_REPORT -> HormonesAndReportScreen(controller)
                        AppOverlay.PARTNER_NUDGES, AppOverlay.COUPLE_CHAT -> CoupleConnectionScreen(controller)
                        AppOverlay.NOTIFICATION_CENTER, AppOverlay.NUDGE_INBOX, AppOverlay.PHOTO_INBOX -> NotificationCenterScreen(controller)
                    }
                }
            }
        }
        val notice = controller.inAppNotification
        if (notice != null && overlay == null) {
            Row(
                Modifier.align(Alignment.TopCenter)
                    .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = BrioPalette.WarmShadow, spotColor = BrioPalette.WarmShadow)
                    .clip(RoundedCornerShape(18.dp))
                    // Segue o tema: claro no modo claro, painel escuro só no modo escuro.
                    .background(BrioPalette.SurfaceCard)
                    .border(1.dp, BrioPalette.DividerWarm, RoundedCornerShape(18.dp))
                    .semantics { liveRegion = LiveRegionMode.Polite }
                    .clickable(role = Role.Button, onClickLabel = "Abrir notificações") {
                        controller.inAppNotification = null
                        controller.activeOverlay = AppOverlay.NOTIFICATION_CENTER
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrioVectorGlyph(
                    key = BrioGlyphKey.CHAT_HEART,
                    tint = if (controller.darkThemeEnabled) BrioPalette.NightCoral else BrioPalette.AccentCoralInk,
                    size = 20.dp,
                    modifier = Modifier.padding(end = 12.dp),
                )
                Text(notice, fontFamily = LocalBrioUi.current, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = BrioPalette.InkDark)
            }
        }
    }
}
