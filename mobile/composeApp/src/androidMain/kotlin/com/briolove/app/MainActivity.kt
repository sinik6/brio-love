package com.briolove.app

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.briolove.app.network.BackendApiClient
import com.briolove.app.state.BrioAppController
import com.briolove.shared.db.BrioDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        val driver = AndroidSqliteDriver(
            schema = BrioDatabase.Schema,
            context = applicationContext,
            name = "brio_love_local.db",
        )
        // Garante compatibilidade com bancos locais criados antes da tabela app_preferences
        driver.execute(
            identifier = null,
            sql = "CREATE TABLE IF NOT EXISTS app_preferences (key TEXT NOT NULL PRIMARY KEY, value TEXT NOT NULL)",
            parameters = 0,
        )
        val database = BrioDatabase(driver)

        setContent {
            val controller = remember {
                BrioAppController(
                    db = database,
                    api = BackendApiClient(baseUrl = BuildConfig.BRIO_API_URL),
                )
            }
            val view = LocalView.current
            val systemDark = isSystemInDarkTheme()
            val darkTop = controller.isDarkTopSystemBar(systemDark)
            val darkBottom = controller.isDarkBottomSystemBar(systemDark)

            // INV-09: sincroniza ícones de bateria, rede, Wi-Fi e relógio com a cor real do topo/base
            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTop) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkBottom) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                )
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTop
                    isAppearanceLightNavigationBars = !darkBottom
                }
            }

            // INV-10: retorno hierárquico (foto ampliada -> sub-caixa -> central/chat -> overlay -> aba Hoje)
            BackHandler(
                enabled = (!AUTH_FLOW_ENABLED || controller.isAuthenticated) && controller.canHandleBackPress,
            ) {
                controller.handleBackPress()
            }

            BrioComposeApp(controller)
        }
    }
}
