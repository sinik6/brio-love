package com.briolove.app

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.briolove.app.network.BackendApiClient
import com.briolove.app.state.BrioAppController
import com.briolove.shared.cycle.DesireLevel
import com.briolove.shared.db.BrioDatabase
import com.briolove.shared.domain.ShareCategory
import com.briolove.shared.intimacy.TriChoice
import com.briolove.shared.prediction.FertilityForecast
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BrioAppControllerTest {

    private fun createController(): BrioAppController {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        BrioDatabase.Schema.create(driver)
        val db = BrioDatabase(driver)
        // Usa porta offline controlada para provar resiliência local-first (Constituição 5)
        return BrioAppController(
            db = db,
            api = BackendApiClient(baseUrl = "http://127.0.0.1:1"),
            today = LocalDate(2026, 12, 8),
        )
    }

    @Test
    fun acUi01_all8ScreensFlowOfflineFirstFromOnboardingToLgpdDeletion() = runBlocking {
        val controller = createController()
        assertFalse(controller.isAuthenticated)

        // 1. Menor de 18 anos bloqueado no Onboarding (Tela 1)
        val underageOk = controller.completeOnboarding(
            nome = "Jovem",
            email = "jovem@teste.local",
            password = "SenhaForte123",
            birthDateText = "2012-01-01",
            role = "titular",
            lgpdConsentAccepted = true,
        )
        assertFalse(underageOk)
        assertFalse(controller.isAuthenticated)

        // Adulta + consentimento LGPD Art. 11 -> autenticada localmente
        val adultOk = controller.completeOnboarding(
            nome = "Ana",
            email = "ana@teste.local",
            password = "SenhaForte123",
            birthDateText = "1996-05-10",
            role = "titular",
            lgpdConsentAccepted = true,
        )
        assertTrue(adultOk)
        assertTrue(controller.isAuthenticated)

        // 2. Tela Hoje (Tela 2) & Calendário (Tela 3): CA01 (próxima menstruação 29/12)
        assertEquals(LocalDate(2026, 12, 29), controller.prediction.nextMenstruationDate)
        assertEquals(31, controller.calendarGrid.days.size)

        // 3. Tela Diário (Tela 4): vontade 'espaco' + cólica 7 -> sobrescreve sugestão da fase (CA07)
        controller.saveDailyLogAndNote(
            moods = listOf("sensivel"),
            moodIntensity = 4,
            pains = mapOf("colica" to 7),
            sensations = listOf("cansaco"),
            desire = DesireLevel.BAIXO,
            wishes = listOf("espaco"),
            noteText = "Nota privada local",
            shareNoteWithPartner = false,
        )
        assertEquals("wish_space", controller.suggestions.first().ruleId)
        assertFalse(controller.privateNotes.first().shared)
        assertTrue(controller.pendingOutboxCount >= 2)

        // 4. Tela Relações (Tela 5): CA06 anti-BOLA e CA08 alerta fértil neutro em 14/12 sem preservativo
        val bolaBlocked = controller.logIntimacyEvent(
            date = LocalDate(2026, 12, 14),
            condom = TriChoice.SIM,
            methods = emptyList(),
            selfOrgasm = TriChoice.SIM,
            selfCount = 1,
            targetParticipantUserId = "outro-usuario-id",
        )
        assertFalse(bolaBlocked)

        val ownLogged = controller.logIntimacyEvent(
            date = LocalDate(2026, 12, 14),
            condom = TriChoice.NAO,
            methods = emptyList(),
            selfOrgasm = TriChoice.SIM,
            selfCount = 1,
        )
        assertTrue(ownLogged)
        assertNotNull(controller.latestFertileAlert)

        // 5. Tela Hormônios (Tela 6): curva típica não medida + exame real separado
        assertFalse(controller.hormoneCurve.isMeasuredData)
        controller.addLabResult("FSH", "6.2", "mUI/mL", "3.5 - 12.5")
        assertEquals(2, controller.labResults.size)

        // 6. Tela Casal (Tela 7): CA02 todas as 6 categorias começam desligadas
        controller.generateCoupleInvite()
        assertNotNull(controller.inviteCode)
        controller.linkPartnerLocally(controller.inviteCode!!)
        assertTrue(controller.sharePermissions.values.all { !it })
        controller.setCategoryPermission(ShareCategory.FASES, true)
        assertTrue(controller.sharePermissions[ShareCategory.FASES] == true)

        // 7. Tela Avisos & Privacidade (Tela 8): CA09 Modo Discreto + CA05 supressão hormonal + CA10 exclusão LGPD
        assertTrue(controller.scheduledNotifications.isNotEmpty())
        controller.setHormonalContraceptive(true)
        assertIs<FertilityForecast.SuppressedByContraceptive>(controller.prediction.fertility)
        assertNull(controller.latestFertileAlert)

        controller.deleteAccountPermanently()
        assertFalse(controller.isAuthenticated)
        assertEquals("", controller.userId)
    }

    @Test
    fun themeModePersistsAndMigratesFromLegacyPreference() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        BrioDatabase.Schema.create(driver)
        val db = BrioDatabase(driver)

        // Legado: apenas dark_theme_enabled = "true"
        db.brioDatabaseQueries.upsertAppPreference("dark_theme_enabled", "true")
        val migrated = BrioAppController(db = db, api = BackendApiClient(baseUrl = "http://localhost:0"))
        assertEquals(com.briolove.app.theme.ThemeMode.DARK, migrated.themeMode)
        assertTrue(migrated.resolveIsDark(systemInDarkTheme = false))

        // Novo estado SYSTEM acompanha o SO
        migrated.setThemeMode(com.briolove.app.theme.ThemeMode.SYSTEM)
        val reloaded = BrioAppController(db = db, api = BackendApiClient(baseUrl = "http://localhost:0"))
        assertEquals(com.briolove.app.theme.ThemeMode.SYSTEM, reloaded.themeMode)
        assertTrue(reloaded.resolveIsDark(systemInDarkTheme = true))
        assertFalse(reloaded.resolveIsDark(systemInDarkTheme = false))
    }
}
