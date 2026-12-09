package com.briolove.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.briolove.app.network.BackendApiClient
import com.briolove.app.state.BrioAppController
import com.briolove.shared.db.BrioDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val driver = AndroidSqliteDriver(
            schema = BrioDatabase.Schema,
            context = applicationContext,
            name = "brio_love_local.db",
        )
        val database = BrioDatabase(driver)

        setContent {
            val controller = remember {
                BrioAppController(
                    db = database,
                    api = BackendApiClient(baseUrl = "http://10.0.2.2:8090"),
                )
            }
            BrioComposeApp(controller)
        }
    }
}
