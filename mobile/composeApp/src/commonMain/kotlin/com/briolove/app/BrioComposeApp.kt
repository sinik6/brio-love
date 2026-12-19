package com.briolove.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.screens.CalendarScreen
import com.briolove.app.screens.ClinicalHelpScreen
import com.briolove.app.screens.CoupleConnectionScreen
import com.briolove.app.screens.CouplePermissionsScreen
import com.briolove.app.screens.DailyLogScreen
import com.briolove.app.screens.HormonesAndReportScreen
import com.briolove.app.screens.IntimacyScreen
import com.briolove.app.screens.NotificationCenterScreen
import com.briolove.app.screens.OnboardingScreen
import com.briolove.app.screens.PhasesScreen
import com.briolove.app.screens.PrivacyAccountScreen
import com.briolove.app.screens.TodayScreen
import com.briolove.app.state.AppOverlay
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.state.BrioAppController
import com.briolove.app.state.DiarySectionFilter
import com.briolove.app.state.UiFeedbackBanner
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.BrioTheme
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSurfaces
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.theme.PhaseColorScheme
import com.briolove.app.theme.brioSurfaceTokensFor
import com.briolove.app.theme.coupleRoseSchemeFor
import com.briolove.app.theme.phaseColorSchemeFor
import com.briolove.app.ui.AuraBottomNav
import com.briolove.app.ui.BrioVectorGlyph
import com.briolove.app.ui.ThemeInspectorOverlay
import com.briolove.shared.cycle.BrioGlyphKey
import com.briolove.shared.cycle.CalendarDayMarker
import com.briolove.shared.prediction.CyclePhase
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
    LaunchedEffect(controller.banner) {
        val current = controller.banner
        if (current is UiFeedbackBanner.Success || current is UiFeedbackBanner.Error) {
            delay(4_000)
            if (controller.banner == current) controller.banner = UiFeedbackBanner.Idle
        }
    }

    val isDark = controller.resolveIsDark(isSystemInDarkTheme())
    val surfaces = brioSurfaceTokensFor(isDark)
    val selectedWeekCell = controller.currentWeekCells.firstOrNull { it.date == controller.activeTodayDate }
    val effectivePhase = controller.effectivePhase
    val isFertileDay = controller.previewFertileOverride ?: (
        selectedWeekCell != null &&
            CalendarDayMarker.FERTILE_WINDOW in selectedWeekCell.markers &&
            controller.ringState.phase != CyclePhase.OVULATORY
        )
    val useCoupleRose = isCoupleRoseContext(controller.activeTab, controller.activeOverlay)
    val targetPhaseScheme = if (useCoupleRose) {
        coupleRoseSchemeFor(darkTheme = isDark)
    } else {
        phaseColorSchemeFor(
            phase = effectivePhase,
            isFertileDay = isFertileDay,
            darkTheme = isDark,
        )
    }
    val pPrimary by animateColorAsState(targetPhaseScheme.primary, tween(600), label = "sysPrimary")
    val pSoft by animateColorAsState(targetPhaseScheme.softAccent, tween(600), label = "sysSoft")
    val pInk by animateColorAsState(targetPhaseScheme.ink, tween(600), label = "sysInk")
    val pOnPrimary by animateColorAsState(targetPhaseScheme.onPrimary, tween(600), label = "sysOnPrimary")
    val pBg by animateColorAsState(targetPhaseScheme.bg, tween(600), label = "sysBg")
    val pGlow by animateColorAsState(targetPhaseScheme.glow, tween(600), label = "sysGlow")
    val pContainer by animateColorAsState(targetPhaseScheme.container, tween(600), label = "sysContainer")
    val animatedPhaseScheme = PhaseColorScheme(pPrimary, pSoft, pInk, pOnPrimary, pBg, pGlow, pContainer)

    BrioTheme(
        darkTheme = isDark,
        phase = effectivePhase,
        isFertileDay = isFertileDay,
    ) {
        // Fundo real sob a barra de status/navegação do Android (INV-09)
        val systemBarBackdrop = when {
            controller.enlargedPhoto != null -> surfaces.scrim
            isDark -> surfaces.bgCanvas
            controller.activeOverlay != null -> surfaces.bgCanvas
            controller.activeTab == AppPrimaryTab.MORE && controller.mossPhasesEnabled -> surfaces.mossCardBg
            else -> animatedPhaseScheme.bg
        }
        CompositionLocalProvider(
            LocalBrioSurfaces provides surfaces,
            LocalBrioPhaseColors provides animatedPhaseScheme,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(systemBarBackdrop)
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
                moss = !controller.darkThemeEnabled && controller.mossPhasesEnabled && controller.activeTab == AppPrimaryTab.MORE,
                onSelect = { tab ->
                    controller.enlargedPhoto = null
                    controller.activeOverlay = null
                    controller.activeTab = tab
                },
            )
        }

        val overlay = controller.activeOverlay
        LaunchedEffect(overlay) {
            if (overlay == null) {
                controller.dailyLogTargetDate = null
                controller.dailyLogInitialSection = DiarySectionFilter.ALL
                controller.intimacyTargetDate = null
                controller.enlargedPhoto = null
            }
        }
        AnimatedVisibility(
            visible = overlay != null,
            enter = slideInHorizontally(
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
                initialOffsetX = { it / 3 },
            ) + fadeIn(tween(220)),
            exit = slideOutHorizontally(
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
                targetOffsetX = { it / 3 },
            ) + fadeOut(tween(170)),
            modifier = Modifier.fillMaxSize(),
        ) {
            overlay?.let { currentOverlay ->
                AnimatedContent(
                    targetState = currentOverlay,
                    transitionSpec = {
                        iosSlideTransition(forward = true)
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
                        AppOverlay.PARTNER_NUDGES, AppOverlay.COUPLE_CHAT -> CoupleConnectionScreen(controller)
                        AppOverlay.NOTIFICATION_CENTER, AppOverlay.NUDGE_INBOX, AppOverlay.PHOTO_INBOX -> NotificationCenterScreen(controller)
                        AppOverlay.CLINICAL_HELP -> ClinicalHelpScreen(controller)
                    }
                }
            }
            }
        }

        // Lightbox in-window para foto ampliada (animação iOS scale + fade)
        val lbSurfaces = LocalBrioSurfaces.current
        AnimatedVisibility(
            visible = controller.enlargedPhoto != null,
            enter = fadeIn(tween(220)) + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
            ),
            exit = fadeOut(tween(170)) + scaleOut(targetScale = 0.94f, animationSpec = tween(170)),
            modifier = Modifier.fillMaxSize(),
        ) {
            controller.enlargedPhoto?.let { photo ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(lbSurfaces.scrim) // color-allow: overlay de lightbox
                        .clickable(role = Role.Button, onClickLabel = "Fechar foto ampliada") {
                            controller.enlargedPhoto = null
                        }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        bitmap = photo.image,
                        contentDescription = "Foto recebida ampliada",
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 680.dp)
                            .clip(RoundedCornerShape(22.dp)),
                        contentScale = ContentScale.Fit,
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(lbSurfaces.surfaceElevated.copy(alpha = 0.90f))
                            .border(1.dp, lbSurfaces.borderStrong, RoundedCornerShape(999.dp))
                            .clickable(role = Role.Button) { controller.enlargedPhoto = null }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Fechar",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = lbSurfaces.inkPrimary,
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = controller.themeInspectorOpen,
            enter = slideInVertically(
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { it / 2 },
            ) + fadeIn(tween(200)),
            exit = slideOutVertically(
                animationSpec = tween(180),
                targetOffsetY = { it / 2 },
            ) + fadeOut(tween(150)),
            modifier = Modifier.fillMaxSize(),
        ) {
            val selectedCell = controller.currentWeekCells.firstOrNull { it.date == controller.activeTodayDate }
            val realFertile = selectedCell != null &&
                CalendarDayMarker.FERTILE_WINDOW in selectedCell.markers &&
                controller.ringState.phase != CyclePhase.OVULATORY
            ThemeInspectorOverlay(
                currentMode = controller.themeMode,
                currentPhase = controller.previewPhaseOverride ?: controller.ringState.phase,
                currentFertile = controller.previewFertileOverride ?: realFertile,
                mossEnabled = controller.mossPhasesEnabled,
                onClose = { controller.themeInspectorOpen = false },
                onApplyThemeMode = { controller.setThemeMode(it) },
                onPreviewPhase = { p, fertile ->
                    controller.previewPhaseOverride = p
                    controller.previewFertileOverride = fertile
                },
                onToggleMoss = { controller.mossPhasesEnabled = it },
            )
        }

        val notice = controller.inAppNotification
        AnimatedVisibility(
            visible = notice != null && overlay == null,
            enter = slideInVertically(
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { -it - 40 },
            ) + fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220)),
            exit = slideOutVertically(
                animationSpec = tween(200),
                targetOffsetY = { -it - 40 },
            ) + fadeOut(tween(170)),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Row(
                Modifier
                    .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = BrioPalette.WarmShadow, spotColor = BrioPalette.WarmShadow)
                    .clip(RoundedCornerShape(18.dp))
                    .background(BrioPalette.SurfaceCard)
                    .border(1.dp, BrioPalette.DividerWarm, RoundedCornerShape(18.dp))
                    .semantics { liveRegion = LiveRegionMode.Polite }
                    .clickable(role = Role.Button, onClickLabel = "Abrir novidades do casal") {
                        controller.inAppNotification = null
                        controller.markNotificationsSeen()
                        controller.activeOverlay = AppOverlay.NOTIFICATION_CENTER
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrioVectorGlyph(
                    key = BrioGlyphKey.CHAT_HEART,
                    tint = LocalBrioPhaseColors.current.primary,
                    size = 20.dp,
                    modifier = Modifier.padding(end = 12.dp),
                )
                Text(
                    text = notice.orEmpty(),
                    fontFamily = LocalBrioUi.current,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = BrioPalette.InkDark,
                )
            }
        }

        // Banner global de feedback (INV-07) — animação iOS suave de entrada/saída
        val feedback = controller.banner
        val feedbackVisible = feedback is UiFeedbackBanner.Success || feedback is UiFeedbackBanner.Error
        AnimatedVisibility(
            visible = feedbackVisible,
            enter = slideInVertically(
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { it + 32 },
            ) + fadeIn(tween(200)) + scaleIn(initialScale = 0.96f, animationSpec = tween(200)),
            exit = slideOutVertically(
                animationSpec = tween(180),
                targetOffsetY = { it + 32 },
            ) + fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            val isError = feedback is UiFeedbackBanner.Error
            val message = when (feedback) {
                is UiFeedbackBanner.Success -> feedback.message
                is UiFeedbackBanner.Error -> feedback.message
                else -> ""
            }
            val accent = when {
                isError -> lbSurfaces.alertError
                else -> LocalBrioPhaseColors.current.primary
            }
            Row(
                modifier = Modifier
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = if (overlay == null) 76.dp else 18.dp,
                    )
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(16.dp), ambientColor = BrioPalette.WarmShadow, spotColor = BrioPalette.WarmShadow)
                    .clip(RoundedCornerShape(16.dp))
                    .background(BrioPalette.SurfaceCard)
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .semantics { liveRegion = LiveRegionMode.Polite }
                    .clickable(role = Role.Button, onClickLabel = "Dispensar aviso") {
                        controller.banner = UiFeedbackBanner.Idle
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BrioVectorGlyph(
                    key = if (isError) BrioGlyphKey.SHIELD_SPACE else BrioGlyphKey.SPARKLE,
                    tint = accent,
                    size = 18.dp,
                )
                Text(
                    text = message,
                    fontFamily = LocalBrioUi.current,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrioPalette.InkDark,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private val COUPLE_ROSE_OVERLAYS = setOf(
    AppOverlay.COUPLE_PERMISSIONS,
    AppOverlay.PARTNER_NUDGES,
    AppOverlay.COUPLE_CHAT,
)

fun isCoupleRoseContext(activeTab: AppPrimaryTab, activeOverlay: AppOverlay?): Boolean =
    activeOverlay in COUPLE_ROSE_OVERLAYS ||
        (activeOverlay == null && activeTab == AppPrimaryTab.COUPLE)
