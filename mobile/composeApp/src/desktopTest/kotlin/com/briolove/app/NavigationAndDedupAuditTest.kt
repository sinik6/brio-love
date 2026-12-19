package com.briolove.app

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.Density
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.briolove.app.network.BackendApiClient
import com.briolove.app.state.AppOverlay
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.state.BrioAppController
import com.briolove.app.state.CoupleChatItem
import com.briolove.app.state.DiarySectionFilter
import com.briolove.app.state.UiFeedbackBanner
import com.briolove.shared.cycle.CalendarDayMarker
import com.briolove.shared.db.BrioDatabase
import com.briolove.shared.intimacy.TriChoice
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NavigationAndDedupAuditTest {

    private fun newDb(): BrioDatabase {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        BrioDatabase.Schema.create(driver)
        return BrioDatabase(driver)
    }

    private fun newController(
        db: BrioDatabase = newDb(),
        today: LocalDate = LocalDate(2026, 12, 8),
    ): BrioAppController = BrioAppController(
        db = db,
        api = BackendApiClient(baseUrl = "http://127.0.0.1:1"),
        today = today,
    )

    @Test
    fun ac01_ac02_canonicalNavigationRemovesDuplicateHormonesOverlayAndRoutesContextualDiaryAndIntimacy() {
        val overlayNames = AppOverlay.entries.map { it.name }.toSet()
        assertFalse("HORMONES_REPORT" in overlayNames, "Duplicate HORMONES_REPORT overlay must be removed")
        assertTrue("CLINICAL_HELP" in overlayNames, "Dedicated CLINICAL_HELP overlay must exist")

        val controller = newController(today = LocalDate(2026, 12, 2))
        val targetDate = LocalDate(2026, 12, 2)
        controller.openDailyLog(date = targetDate, section = DiarySectionFilter.FLOW)
        assertEquals(AppOverlay.DAILY_LOG, controller.activeOverlay)
        assertEquals(targetDate, controller.dailyLogTargetDate)
        assertEquals(DiarySectionFilter.FLOW, controller.dailyLogInitialSection)

        controller.openIntimacyLog(date = LocalDate(2026, 12, 5))
        assertEquals(AppOverlay.INTIMACY, controller.activeOverlay)
        assertEquals(LocalDate(2026, 12, 5), controller.intimacyTargetDate)
    }

    @Test
    fun ac04_menstrualCheckInRecordsPeriodPersistsDismissalAcrossTabsAndSkipsPartner() {
        val db = newDb()
        // Dia 2 do ciclo menstrual (início 2026-12-01, hoje 2026-12-02)
        val controller = newController(db = db, today = LocalDate(2026, 12, 2))
        assertTrue(controller.shouldShowMenstrualCheckIn)

        // Visão parceiro nunca vê modal de check-in menstrual da titular
        controller.switchRolePreview("parceiro")
        assertFalse(controller.shouldShowMenstrualCheckIn)
        controller.switchRolePreview("titular")
        assertTrue(controller.shouldShowMenstrualCheckIn)

        // Confirmar check-in registra menstruação na data + salva sentimento + persiste dispensa no SQLite
        val futurePeriodDay = newController(db = db, today = LocalDate(2026, 12, 28))
        assertTrue(futurePeriodDay.shouldShowMenstrualCheckIn)
        futurePeriodDay.confirmMenstrualCheckIn(confirmedPeriod = true, feelingKey = "sensivel")
        assertFalse(futurePeriodDay.shouldShowMenstrualCheckIn)
        assertTrue(futurePeriodDay.cycles.any { it.startDate == LocalDate(2026, 12, 28) })

        // Reinstanciar controller no mesmo banco na mesma data não reabre o modal
        val reloaded = newController(db = db, today = LocalDate(2026, 12, 28))
        assertFalse(reloaded.shouldShowMenstrualCheckIn)
    }

    @Test
    fun ac09_calendarShiftsAcrossYearBoundariesAndQuickIntimacyIsIdempotentNotAdditive() {
        val controller = newController(today = LocalDate(2027, 1, 10))
        assertEquals(2027, controller.calendarYear)
        assertEquals(1, controller.calendarMonth)

        controller.shiftCalendarMonth(-1)
        assertEquals(2026, controller.calendarYear)
        assertEquals(12, controller.calendarMonth)

        controller.shiftCalendarMonth(+1)
        assertEquals(2027, controller.calendarYear)
        assertEquals(1, controller.calendarMonth)

        controller.shiftCalendarMonth(-3)
        controller.jumpCalendarToToday()
        assertEquals(2027, controller.calendarYear)
        assertEquals(1, controller.calendarMonth)

        val date = LocalDate(2026, 12, 14)
        controller.setQuickIntimacyForDate(date, orgasmBucket = 1)
        assertTrue(controller.hasIntimacyOn(date))
        assertEquals(1, controller.orgasmCountOn(date))

        // Clicar em "2 orgasmos" substitui para 2 (não soma 1 + 2 = 3!)
        controller.setQuickIntimacyForDate(date, orgasmBucket = 2)
        assertEquals(2, controller.orgasmCountOn(date))
        assertEquals(1, controller.intimacyEvents.count { it.date == date })

        // Tocar novamente no mesmo bucket ou null remove o registro da data
        controller.setQuickIntimacyForDate(date, orgasmBucket = null)
        assertFalse(controller.hasIntimacyOn(date))
        assertEquals(0, controller.orgasmCountOn(date))

        // Toggle de dia menstrual marca e desmarca
        val toggleDate = LocalDate(2027, 1, 15)
        controller.toggleMenstrualDay(toggleDate)
        assertTrue(CalendarDayMarker.LOGGED_MENSTRUATION in controller.calendarGrid.days.first { it.date == toggleDate }.markers)
        controller.toggleMenstrualDay(toggleDate)
        assertFalse(CalendarDayMarker.LOGGED_MENSTRUATION in controller.calendarGrid.days.first { it.date == toggleDate }.markers)
    }

    @Test
    fun ac05_ac12_hierarchicalBackPressAndDynamicSystemBarContrast() {
        val controller = newController()
        // Tela Hoje clara -> status bar clara (ícones escuros de bateria e rede: isDarkTopSystemBar == false)
        assertFalse(controller.isDarkTopSystemBar)
        assertFalse(controller.isDarkBottomSystemBar)
        assertFalse(controller.canHandleBackPress)

        // Aba Fases com Musgo ativo -> topo escuro (ícones brancos: isDarkTopSystemBar == true)
        controller.activeTab = AppPrimaryTab.MORE
        controller.mossPhasesEnabled = true
        assertTrue(controller.isDarkTopSystemBar)
        assertTrue(controller.canHandleBackPress)

        // Overlay claro aberto por cima de Fases Musgo -> topo volta a ser claro (ícones escuros!)
        controller.activeOverlay = AppOverlay.PARTNER_NUDGES
        assertFalse(controller.isDarkTopSystemBar)

        // Sub-navegação hierárquica: COUPLE_CHAT -> PARTNER_NUDGES -> null -> MORE -> TODAY
        controller.activeOverlay = AppOverlay.COUPLE_CHAT
        assertTrue(controller.handleBackPress())
        assertEquals(AppOverlay.PARTNER_NUDGES, controller.activeOverlay)

        assertTrue(controller.handleBackPress())
        assertNull(controller.activeOverlay)

        // Agora de volta em Fases Musgo -> back volta para TODAY
        assertTrue(controller.handleBackPress())
        assertEquals(AppPrimaryTab.TODAY, controller.activeTab)
        assertFalse(controller.handleBackPress())

        // Sub-navegação da Central de Notificações + Foto ampliada
        val dummyPhoto = CoupleChatItem.Photo("p1", ImageBitmap(4, 4), "2026-12-08", incoming = true)
        controller.activeOverlay = AppOverlay.PHOTO_INBOX
        controller.enlargedPhoto = dummyPhoto
        assertTrue(controller.isDarkTopSystemBar) // Lightbox escuro -> ícones brancos na status bar

        assertTrue(controller.handleBackPress())
        assertNull(controller.enlargedPhoto)
        assertEquals(AppOverlay.PHOTO_INBOX, controller.activeOverlay)

        assertTrue(controller.handleBackPress())
        assertEquals(AppOverlay.NOTIFICATION_CENTER, controller.activeOverlay)

        assertTrue(controller.handleBackPress())
        assertNull(controller.activeOverlay)

        // Tema Escuro global -> status bar e nav bar escuras (ícones brancos)
        controller.darkThemeEnabled = true
        assertTrue(controller.isDarkTopSystemBar)
        assertTrue(controller.isDarkBottomSystemBar)
    }

    @Test
    fun ac11_controllerFeedbackMessagesHaveZeroTechnicalOrSpecJargon() = runBlocking {
        val controller = newController()
        val forbiddenTokens = listOf("CA02", "CA06", "CA10", "SQLCipher", "Postgres", "RLS", "enfileirado", "bytes")

        controller.saveDailyLogAndNote(
            moods = listOf("calma"),
            moodIntensity = 3,
            pains = emptyMap(),
            sensations = emptyList(),
            desire = null,
            wishes = emptyList(),
            noteText = "Notinha fofa",
            shareNoteWithPartner = false,
        )
        val msg1 = (controller.banner as UiFeedbackBanner.Success).message
        forbiddenTokens.forEach { token -> assertFalse(msg1.contains(token, ignoreCase = true), "Leaked '$token' in '$msg1'") }

        controller.generateCoupleInvite()
        controller.linkPartnerLocally(controller.inviteCode!!)
        val msg2 = (controller.banner as UiFeedbackBanner.Success).message
        forbiddenTokens.forEach { token -> assertFalse(msg2.contains(token, ignoreCase = true), "Leaked '$token' in '$msg2'") }

        controller.logIntimacyEvent(
            date = LocalDate(2026, 12, 8),
            condom = TriChoice.SIM,
            methods = emptyList(),
            selfOrgasm = TriChoice.SIM,
            selfCount = 1,
            targetParticipantUserId = "outro-id",
        )
        val msg3 = (controller.banner as UiFeedbackBanner.Error).message
        forbiddenTokens.forEach { token -> assertFalse(msg3.contains(token, ignoreCase = true), "Leaked '$token' in '$msg3'") }

        controller.exportClinicalReport("json")
        val msg4 = (controller.banner as UiFeedbackBanner.Success).message
        forbiddenTokens.forEach { token -> assertFalse(msg4.contains(token, ignoreCase = true), "Leaked '$token' in '$msg4'") }
    }

    @Test
    fun allTabsAndOverlaysRenderCleanlyInLightAndDarkModes() {
        listOf(false, true).forEach { dark ->
            val controller = newController()
            controller.darkThemeEnabled = dark
            val scene = ImageComposeScene(width = 780, height = 1688, density = Density(2f)) {
                BrioComposeApp(controller)
            }
            try {
                AppPrimaryTab.entries.forEach { tab ->
                    controller.activeOverlay = null
                    controller.activeTab = tab
                    scene.render()
                }
                AppOverlay.entries.forEach { overlay ->
                    controller.activeOverlay = overlay
                    scene.render()
                }
            } finally {
                scene.close()
            }
        }
    }

    @Test
    fun t20_coupleRoseContextAndCompactOvulatoryViewportRenderCleanly() {
        val controller = newController()
        controller.previewPhaseOverride = com.briolove.shared.prediction.CyclePhase.OVULATORY
        assertEquals(com.briolove.shared.prediction.CyclePhase.OVULATORY, controller.effectivePhase)

        assertTrue(isCoupleRoseContext(AppPrimaryTab.COUPLE, null))
        assertTrue(isCoupleRoseContext(AppPrimaryTab.TODAY, AppOverlay.PARTNER_NUDGES))
        assertTrue(isCoupleRoseContext(AppPrimaryTab.TODAY, AppOverlay.COUPLE_CHAT))
        assertTrue(isCoupleRoseContext(AppPrimaryTab.TODAY, AppOverlay.COUPLE_PERMISSIONS))
        assertFalse(isCoupleRoseContext(AppPrimaryTab.TODAY, null))
        assertFalse(isCoupleRoseContext(AppPrimaryTab.MORE, null))
        assertFalse(isCoupleRoseContext(AppPrimaryTab.DIARY, null))
        assertFalse(isCoupleRoseContext(AppPrimaryTab.CALENDAR, null))

        listOf(false, true).forEach { dark ->
            listOf(640, 780).forEach { widthPx ->
                controller.darkThemeEnabled = dark
                val scene = ImageComposeScene(width = widthPx, height = 1688, density = Density(2f)) {
                    BrioComposeApp(controller)
                }
                try {
                    AppPrimaryTab.entries.forEach { tab ->
                        controller.activeOverlay = null
                        controller.activeTab = tab
                        scene.render()
                    }
                } finally {
                    scene.close()
                }
            }
        }
    }
}
