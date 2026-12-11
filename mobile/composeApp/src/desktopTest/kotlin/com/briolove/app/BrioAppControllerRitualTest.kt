package com.briolove.app

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.briolove.app.network.BackendApiClient
import com.briolove.app.state.BrioAppController
import com.briolove.shared.db.BrioDatabase
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * T14 — Diálogo Silencioso de Rituais do Casal.
 * Cobre AC-01 (limite do parceiro), AC-02 (bloqueio da titular),
 * AC-03 (devolução de ajuste ao re-marcar) e AC-04 (flag de animação).
 */
class BrioAppControllerRitualTest {

    private fun createController(): BrioAppController {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        BrioDatabase.Schema.create(driver)
        val db = BrioDatabase(driver)
        return BrioAppController(
            db = db,
            api = BackendApiClient(baseUrl = "http://127.0.0.1:1"),
            today = LocalDate(2026, 12, 8),
        )
    }

    @Test
    fun ac01_partnerCanCancelUpToTwoTitularSuggestions() {
        val controller = createController()
        controller.switchRolePreview("parceiro")

        // Titular marca dois rituais primeiro.
        controller.switchRolePreview("titular")
        assertTrue(controller.toggleRitualFor("titular", "Yoga", active = true))
        assertTrue(controller.toggleRitualFor("titular", "Hidratar", active = true))
        assertEquals("titular", controller.ritualAuthors["Yoga"])
        assertEquals("titular", controller.ritualAuthors["Hidratar"])

        // Parceiro desmarca os dois (limite 2).
        controller.switchRolePreview("parceiro")
        assertTrue(controller.toggleRitualFor("parceiro", "Yoga", active = false))
        assertTrue(controller.toggleRitualFor("parceiro", "Hidratar", active = false))
        assertEquals(0, controller.partnerAdjustmentsRemaining)
        assertTrue(controller.ritualCancelled["Yoga"] == true)
        assertTrue(controller.ritualCancelled["Hidratar"] == true)

        // Terceira tentativa é bloqueada.
        assertTrue(controller.toggleRitualFor("titular", "Encontro", active = true))
        assertFalse(controller.toggleRitualFor("parceiro", "Encontro", active = false))
        assertEquals(0, controller.partnerAdjustmentsRemaining)
        assertTrue("Encontro" in controller.activeRituals)
    }

    @Test
    fun ac02_titularCannotRemoveRitualIndicatedByPartner() {
        val controller = createController()

        // Parceiro indica um ritual.
        controller.switchRolePreview("parceiro")
        assertTrue(controller.toggleRitualFor("parceiro", "Abacate", active = true))
        assertEquals("parceiro", controller.ritualAuthors["Abacate"])
        assertTrue("Abacate" in controller.activeRituals)

        // Titular tenta remover — bloqueado, estado inalterado.
        controller.switchRolePreview("titular")
        assertFalse(controller.toggleRitualFor("titular", "Abacate", active = false))
        assertTrue("Abacate" in controller.activeRituals)
        assertFalse(controller.ritualCancelled["Abacate"] == true)
        assertEquals("parceiro", controller.ritualAuthors["Abacate"])
    }

    @Test
    fun ac03_remarkCancelledSuggestionReturnsAdjustment() {
        val controller = createController()

        controller.switchRolePreview("titular")
        controller.toggleRitualFor("titular", "Yoga", active = true)
        controller.toggleRitualFor("titular", "Hidratar", active = true)

        controller.switchRolePreview("parceiro")
        controller.toggleRitualFor("parceiro", "Yoga", active = false)
        controller.toggleRitualFor("parceiro", "Hidratar", active = false)
        assertEquals(0, controller.partnerAdjustmentsRemaining)

        // Re-marcar Yoga devolve 1 ajuste e limpa o selo de cancelamento.
        assertTrue(controller.toggleRitualFor("parceiro", "Yoga", active = true))
        assertEquals(1, controller.partnerAdjustmentsRemaining)
        assertFalse(controller.ritualCancelled["Yoga"] == true)
        assertTrue("Yoga" in controller.activeRituals)
        assertEquals("titular", controller.ritualAuthors["Yoga"])
    }

    @Test
    fun ac04_cancellationBaseExistsForEntranceAnimation() {
        val controller = createController()
        // Sem cancelamentos: base de animação vazia.
        assertFalse(controller.ritualCancelled.values.any { it })

        controller.switchRolePreview("titular")
        controller.toggleRitualFor("titular", "Yoga", active = true)
        controller.switchRolePreview("parceiro")
        controller.toggleRitualFor("parceiro", "Yoga", active = false)

        // Base de animação presente após o cancelamento (AC-04).
        assertTrue(controller.ritualCancelled.values.any { it })
        assertTrue(controller.activeRituals.all { controller.ritualCancelled[it] != true })
    }
}
