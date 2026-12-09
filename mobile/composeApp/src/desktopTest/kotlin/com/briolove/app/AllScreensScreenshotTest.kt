package com.briolove.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.briolove.app.network.BackendApiClient
import com.briolove.app.screens.CalendarScreen
import com.briolove.app.screens.CouplePermissionsScreen
import com.briolove.app.screens.DailyLogScreen
import com.briolove.app.screens.HormonesAndReportScreen
import com.briolove.app.screens.IntimacyScreen
import com.briolove.app.screens.OnboardingScreen
import com.briolove.app.screens.PhasesScreen
import com.briolove.app.screens.PrivacyAccountScreen
import com.briolove.app.screens.TodayScreen
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.BrioTheme
import com.briolove.app.ui.AuraBottomNav
import com.briolove.shared.db.BrioDatabase
import kotlin.test.Test
import org.jetbrains.skia.EncodedImageFormat
import java.io.File

/** Renderiza cada artboard a 390×844 (@2x) para comparação pixel a pixel. */
class AllScreensScreenshotTest {

    private fun newController(): BrioAppController {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        BrioDatabase.Schema.create(driver)
        return BrioAppController(
            db = BrioDatabase(driver),
            api = BackendApiClient(baseUrl = "http://127.0.0.1:8090"),
        )
    }

    private fun render(
        name: String,
        tab: AppPrimaryTab?,
        content: @androidx.compose.runtime.Composable (BrioAppController) -> Unit,
    ) {
        val controller = newController()
        val scene = ImageComposeScene(width = 780, height = 1688, density = Density(2f)) {
            BrioTheme(darkTheme = false) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BrioPalette.BgIvory)
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            content(controller)
                        }
                        if (tab != null) {
                            AuraBottomNav(
                                activeTab = tab,
                                moss = controller.mossPhasesEnabled && tab == AppPrimaryTab.MORE,
                                onSelect = {},
                            )
                        }
                    }
                }
            }
        }
        scene.render()
        val image = scene.render()
        val data = image.encodeToData(EncodedImageFormat.PNG) ?: error("encode failed")
        val out = File("/tmp/opencode/$name.png")
        out.parentFile.mkdirs()
        out.writeBytes(data.bytes)
        println("screenshot=" + out.absolutePath + " bytes=" + out.length())
        scene.close()
    }

    @Test fun today() = render("s_today", AppPrimaryTab.TODAY) { TodayScreen(it) }
    @Test fun phases() = render("s_phases", AppPrimaryTab.MORE) { PhasesScreen(it) }
    @Test fun phasesMoss() = render("s_phases_moss", AppPrimaryTab.MORE) { c ->
        c.mossPhasesEnabled = true
        PhasesScreen(c)
    }
    @Test fun body() = render("s_body", AppPrimaryTab.DIARY) { HormonesAndReportScreen(it) }
    @Test fun calendar() = render("s_calendar", AppPrimaryTab.CALENDAR) { CalendarScreen(it) }
    @Test fun profile() = render("s_profile", AppPrimaryTab.COUPLE) { PrivacyAccountScreen(it) }
    @Test fun onboarding() = render("s_onboarding", null) { OnboardingScreen(it) }
    @Test fun dailyLog() = render("s_daily_log", null) { DailyLogScreen(it) }
    @Test fun intimacy() = render("s_intimacy", null) { IntimacyScreen(it) }
    @Test fun couplePermissions() = render("s_couple_perms", null) { CouplePermissionsScreen(it) }
}
