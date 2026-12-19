package com.briolove.app

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.briolove.app.network.BackendApiClient
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.state.BrioAppController
import com.briolove.shared.db.BrioDatabase
import com.briolove.shared.domain.ShareCategory
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PartnerPrivacyGuardAuditTest {

    private fun newController(): BrioAppController {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        BrioDatabase.Schema.create(driver)
        return BrioAppController(
            db = BrioDatabase(driver),
            api = BackendApiClient(baseUrl = "http://127.0.0.1:1"),
            today = LocalDate(2026, 12, 8),
        )
    }

    @Test
    fun ac10_zeroTrustPartnerAccessBlocksUnsharedCategoriesAndPauseModeAcrossAllTabs() = runBlocking {
        val controller = newController()

        // Titular sempre tem acesso total aos próprios dados
        ShareCategory.entries.forEach { cat ->
            assertTrue(controller.canPartnerAccess(cat))
        }

        // Ao alternar para parceiro, todas as 6 categorias nascem bloqueadas
        controller.switchRolePreview("parceiro")
        ShareCategory.entries.forEach { cat ->
            assertFalse(controller.canPartnerAccess(cat), "Category $cat must start blocked for partner")
        }

        // Liberar FASES e EXAMES libera apenas essas duas categorias
        controller.setCategoryPermission(ShareCategory.FASES, true)
        controller.setCategoryPermission(ShareCategory.EXAMES, true)
        assertTrue(controller.canPartnerAccess(ShareCategory.FASES))
        assertTrue(controller.canPartnerAccess(ShareCategory.EXAMES))
        assertFalse(controller.canPartnerAccess(ShareCategory.RELACOES))
        assertFalse(controller.canPartnerAccess(ShareCategory.SINTOMAS))

        // Ativar Modo Pausa bloqueia imediatamente todas as categorias para o parceiro
        controller.setPauseSharing(true)
        ShareCategory.entries.forEach { cat ->
            assertFalse(controller.canPartnerAccess(cat), "Pause mode must block $cat for partner")
        }

        // Renderizar todas as 5 abas na visão parceiro bloqueada sem crash
        val scene = ImageComposeScene(width = 780, height = 1688, density = Density(2f)) {
            BrioComposeApp(controller)
        }
        try {
            AppPrimaryTab.entries.forEach { tab ->
                controller.activeTab = tab
                scene.render()
            }
        } finally {
            scene.close()
        }
    }
}
