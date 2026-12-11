package com.briolove.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.briolove.app.network.BackendApiClient
import com.briolove.app.screens.TodayScreen
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.BrioTheme
import com.briolove.app.ui.AuraBottomNav
import com.briolove.shared.db.BrioDatabase
import kotlin.test.Test
import org.jetbrains.skia.EncodedImageFormat
import java.io.File

class TodayScreenshotTest {
    @Test
    fun renderTodayAt390x844() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        BrioDatabase.Schema.create(driver)
        val controller = BrioAppController(
            db = BrioDatabase(driver),
            api = BackendApiClient(baseUrl = "http://127.0.0.1:8090"),
        )
        val scene = ImageComposeScene(
            width = 780,
            height = 1688,
            density = Density(2f),
        ) {
            BrioTheme(darkTheme = false) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f)) {
                            TodayScreen(controller)
                        }
                        AuraBottomNav(activeTab = AppPrimaryTab.TODAY, onSelect = {})
                    }
                }
            }
        }
        scene.render()
        val image = scene.render()
        val data = image.encodeToData(EncodedImageFormat.PNG)
            ?: error("PNG encode failed")
        val out = File("/tmp/opencode/today.png")
        out.parentFile.mkdirs()
        out.writeBytes(data.bytes)
        println("screenshot=" + out.absolutePath + " bytes=" + out.length())
        scene.close()
    }

    @Test
    fun renderTodayWithPartnerCancelledRitualAt390x844() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        BrioDatabase.Schema.create(driver)
        val controller = BrioAppController(
            db = BrioDatabase(driver),
            api = BackendApiClient(baseUrl = "http://127.0.0.1:8090"),
        )
        // Titular marca 2 rituais; parceiro cancela 1 (restam 1) e marca 1 próprio.
        controller.switchRolePreview("titular")
        controller.toggleRitualFor("titular", "Yoga", active = true)
        controller.toggleRitualFor("titular", "Hidratar", active = true)
        controller.switchRolePreview("parceiro")
        controller.toggleRitualFor("parceiro", "Yoga", active = false)
        controller.toggleRitualFor("parceiro", "Abacate", active = true)

        val scene = ImageComposeScene(
            width = 780,
            height = 1688,
            density = Density(2f),
        ) {
            BrioTheme(darkTheme = false) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f)) {
                            TodayScreen(controller)
                        }
                        AuraBottomNav(activeTab = AppPrimaryTab.TODAY, onSelect = {})
                    }
                }
            }
        }
        scene.render()
        val image = scene.render()
        val data = image.encodeToData(EncodedImageFormat.PNG)
            ?: error("PNG encode failed")
        val out = File("/tmp/opencode/today-partner-cancelled.png")
        out.parentFile.mkdirs()
        out.writeBytes(data.bytes)
        println("screenshotPartner=" + out.absolutePath + " bytes=" + out.length())
        scene.close()
    }
}
