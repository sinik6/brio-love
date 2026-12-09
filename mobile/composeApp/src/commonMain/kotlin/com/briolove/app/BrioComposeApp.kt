package com.briolove.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import com.briolove.app.screens.CalendarScreen
import com.briolove.app.screens.CouplePermissionsScreen
import com.briolove.app.screens.DailyLogScreen
import com.briolove.app.screens.HormonesAndReportScreen
import com.briolove.app.screens.IntimacyScreen
import com.briolove.app.screens.OnboardingScreen
import com.briolove.app.screens.PhasesScreen
import com.briolove.app.screens.PrivacyAccountScreen
import com.briolove.app.screens.TodayScreen
import com.briolove.app.state.AppOverlay
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.BrioTheme
import com.briolove.app.ui.AuraBottomNav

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
    BrioTheme(darkTheme = controller.darkThemeEnabled) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BrioPalette.BgIvory)
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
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
                        iosSlideTransition(forward = targetState.ordinal >= initialState.ordinal)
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
                    }
                }
            }
        }
    }
}
