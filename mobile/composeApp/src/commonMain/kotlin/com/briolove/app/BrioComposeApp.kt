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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.briolove.app.screens.CalendarScreen
import com.briolove.app.screens.CouplePermissionsScreen
import com.briolove.app.screens.DailyLogScreen
import com.briolove.app.screens.HormonesAndReportScreen
import com.briolove.app.screens.IntimacyScreen
import com.briolove.app.screens.OnboardingScreen
import com.briolove.app.screens.PrivacyAccountScreen
import com.briolove.app.screens.TodayScreen
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.state.BrioAppController
import com.briolove.app.state.MoreDestination
import com.briolove.app.state.UiFeedbackBanner
import com.briolove.app.theme.BrioTheme
import com.briolove.app.ui.BrioNavGlyph
import com.briolove.app.ui.BrioNavIcon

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
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .fillMaxSize()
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

@Composable
private fun AuthenticatedAppShell(controller: BrioAppController) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Text("Ciclo a Dois", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "${controller.userName.ifEmpty { "Usuária" }} · Fila offline: ${controller.pendingOutboxCount}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(
                                onClick = {
                                    controller.switchRolePreview(
                                        if (controller.activeRole == "titular") "parceiro" else "titular",
                                    )
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                            ) {
                                Text(if (controller.activeRole == "titular") "Ver Parceiro" else "Ver Titular")
                            }
                            TextButton(
                                onClick = { controller.darkThemeEnabled = !controller.darkThemeEnabled },
                                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                            ) {
                                Text(if (controller.darkThemeEnabled) "Claro" else "Escuro")
                            }
                        }
                    }

                    when (val b = controller.banner) {
                        is UiFeedbackBanner.Success -> Text(
                            text = b.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        is UiFeedbackBanner.Error -> Text(
                            text = b.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                        else -> Unit
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                val items = listOf(
                    AppPrimaryTab.TODAY to BrioNavIcon.TODAY_RING,
                    AppPrimaryTab.CALENDAR to BrioNavIcon.CALENDAR_GRID,
                    AppPrimaryTab.DIARY to BrioNavIcon.DIARY_BOOK,
                    AppPrimaryTab.COUPLE to BrioNavIcon.COUPLE_LINK,
                    AppPrimaryTab.MORE to BrioNavIcon.MORE_SECTIONS,
                )
                items.forEach { (tab, icon) ->
                    val selected = controller.activeTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { controller.activeTab = tab },
                        icon = {
                            BrioNavGlyph(
                                icon = icon,
                                tint = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                contentDesc = tab.label,
                            )
                        },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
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
                    AppPrimaryTab.DIARY -> DailyLogScreen(controller)
                    AppPrimaryTab.COUPLE -> CouplePermissionsScreen(controller)
                    AppPrimaryTab.MORE -> MoreSectionHost(controller)
                }
            }
        }
    }
}

@Composable
private fun MoreSectionHost(controller: BrioAppController) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            MoreDestination.entries.forEach { dest ->
                FilterChip(
                    selected = controller.activeMoreDestination == dest,
                    onClick = { controller.activeMoreDestination = dest },
                    label = { Text(dest.title) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                )
            }
        }
        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(
                targetState = controller.activeMoreDestination,
                transitionSpec = {
                    iosSlideTransition(forward = targetState.ordinal >= initialState.ordinal)
                },
                label = "moreTransition",
            ) { dest ->
                when (dest) {
                    MoreDestination.INTIMACY -> IntimacyScreen(controller)
                    MoreDestination.HORMONES_REPORT -> HormonesAndReportScreen(controller)
                    MoreDestination.PRIVACY_ACCOUNT -> PrivacyAccountScreen(controller)
                }
            }
        }
    }
}
