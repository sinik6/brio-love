package com.briolove.app

import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.briolove.app.network.BackendApiClient
import com.briolove.app.resources.Res
import com.briolove.app.resources.brio_logo
import com.briolove.app.state.BrioAppController
import com.briolove.shared.db.BrioDatabase
import org.jetbrains.compose.resources.painterResource
import java.io.File

fun main() {
    val dataDir = File(System.getProperty("user.home"), ".local/share/brio-love").apply { mkdirs() }
    val dbFile = File(dataDir, "brio_desktop.db")
    val isNew = !dbFile.exists()
    val driver = JdbcSqliteDriver("jdbc:sqlite:${dbFile.absolutePath}")
    if (isNew) {
        BrioDatabase.Schema.create(driver)
    }
    val database = BrioDatabase(driver)

    application {
        // Fixed iPhone viewport 390×844, non-resizable for pixel-perfect preview
        val windowState = rememberWindowState(
            width = 390.dp,
            height = 844.dp,
        )
        Window(
            onCloseRequest = ::exitApplication,
            state = windowState,
            title = "Ciclo a Dois — KMP Compose Multiplatform",
            icon = painterResource(Res.drawable.brio_logo),
            resizable = false,
        ) {
            val controller = remember {
                BrioAppController(
                    db = database,
                    api = BackendApiClient(baseUrl = "http://127.0.0.1:8090"),
                )
            }
            BrioComposeApp(controller)
        }
    }
}
