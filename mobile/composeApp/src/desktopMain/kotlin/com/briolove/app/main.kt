package com.briolove.app

import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.briolove.app.network.BackendApiClient
import com.briolove.app.state.BrioAppController
import com.briolove.shared.db.BrioDatabase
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
        val windowState = rememberWindowState(width = 430.dp, height = 880.dp)
        Window(
            onCloseRequest = ::exitApplication,
            state = windowState,
            title = "Ciclo a Dois — KMP Compose Multiplatform",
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
