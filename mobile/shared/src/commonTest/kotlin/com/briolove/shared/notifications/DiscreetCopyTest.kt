package com.briolove.shared.notifications

import com.briolove.shared.domain.ShareCategory
import com.briolove.shared.prediction.ContraceptiveRecord
import com.briolove.shared.prediction.CyclePredictor
import com.briolove.shared.prediction.CycleRecord
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DiscreetCopyTest {

    private val baseCycles = listOf(
        CycleRecord(startDate = LocalDate(2026, 10, 6)),
        CycleRecord(startDate = LocalDate(2026, 11, 3)),
        CycleRecord(startDate = LocalDate(2026, 12, 1)),
    )

    @Test
    fun acT501_schedulesDefaultAlertsWithStrictDiscreetCopyOnLockScreen() {
        val referenceDate = LocalDate(2026, 12, 8)
        val prediction = CyclePredictor.predict(
            cycles = baseCycles,
            referenceDate = referenceDate,
        )
        val prefs = NotificationPreferences()
        assertTrue(prefs.discreetMode)

        val scheduled = DiscreetScheduler.schedule(
            prediction = prediction,
            referenceDate = referenceDate,
            preferences = prefs,
            recipient = NotificationRecipient.Titular,
        )

        // Verifica datas previstas (CA01: fértil 10/12, ovulação 15/12 -> aviso 14/12, TPM 24/12, menstr 29/12 -> 26 e 28/12, atraso 31/12)
        assertTrue(scheduled.any { it.kind == NotificationKind.FERTILE_WINDOW_START && it.scheduledDate == LocalDate(2026, 12, 10) })
        assertTrue(scheduled.any { it.kind == NotificationKind.OVULATION_UPCOMING && it.scheduledDate == LocalDate(2026, 12, 14) })
        assertTrue(scheduled.any { it.kind == NotificationKind.PMS_START && it.scheduledDate == LocalDate(2026, 12, 24) })
        assertTrue(scheduled.any { it.kind == NotificationKind.MENSTRUATION_UPCOMING && it.scheduledDate == LocalDate(2026, 12, 26) })
        assertTrue(scheduled.any { it.kind == NotificationKind.MENSTRUATION_UPCOMING && it.scheduledDate == LocalDate(2026, 12, 28) })
        assertTrue(scheduled.any { it.kind == NotificationKind.CYCLE_DELAY && it.scheduledDate == LocalDate(2026, 12, 31) })
        assertTrue(scheduled.any { it.kind == NotificationKind.DAILY_LOG_REMINDER && it.scheduledDate == referenceDate })

        // CA09: Nenhuma notificação discreta pode conter termos sensíveis na tela bloqueada
        scheduled.forEach { item ->
            assertTrue(item.isDiscreet)
            assertFalse(
                DiscreetScheduler.containsForbiddenTerms(item.title),
                "Título não discreto detectado: ${item.title}",
            )
            assertFalse(
                DiscreetScheduler.containsForbiddenTerms(item.body),
                "Corpo não discreto detectado: ${item.body}",
            )
        }
    }

    @Test
    fun acT502_hormonalContraceptiveSuppressesFertilityAndOvulationNotifications() {
        val referenceDate = LocalDate(2026, 12, 8)
        val prediction = CyclePredictor.predict(
            cycles = baseCycles,
            referenceDate = referenceDate,
            contraceptives = listOf(
                ContraceptiveRecord(
                    type = "Pilula combinada",
                    suppressesOvulation = true,
                    startDate = LocalDate(2026, 1, 1),
                ),
            ),
        )

        val scheduled = DiscreetScheduler.schedule(
            prediction = prediction,
            referenceDate = referenceDate,
        )

        assertFalse(scheduled.any { it.kind == NotificationKind.FERTILE_WINDOW_START })
        assertFalse(scheduled.any { it.kind == NotificationKind.OVULATION_UPCOMING })
        assertTrue(scheduled.any { it.kind == NotificationKind.MENSTRUATION_UPCOMING })
    }

    @Test
    fun acT503_partnerNotificationsRespectFasesPermissionAndPauseMode() {
        val referenceDate = LocalDate(2026, 12, 8)
        val prediction = CyclePredictor.predict(
            cycles = baseCycles,
            referenceDate = referenceDate,
        )

        // Sem permissão 'fases' -> zero avisos
        val noPermission = DiscreetScheduler.schedule(
            prediction = prediction,
            referenceDate = referenceDate,
            recipient = NotificationRecipient.Partner(
                permissions = mapOf(ShareCategory.FASES to false, ShareCategory.HUMOR to true),
                isLinkPaused = false,
            ),
        )
        assertEquals(emptyList(), noPermission)

        // Com 'fases = true', mas Modo Pausa ativo -> zero avisos (RF04.1)
        val paused = DiscreetScheduler.schedule(
            prediction = prediction,
            referenceDate = referenceDate,
            recipient = NotificationRecipient.Partner(
                permissions = mapOf(ShareCategory.FASES to true),
                isLinkPaused = true,
            ),
        )
        assertEquals(emptyList(), paused)

        // Com 'fases = true' e não pausado -> recebe avisos discretos de ciclo, sem lembrete de diário da titular
        val allowed = DiscreetScheduler.schedule(
            prediction = prediction,
            referenceDate = referenceDate,
            recipient = NotificationRecipient.Partner(
                permissions = mapOf(ShareCategory.FASES to true),
                isLinkPaused = false,
            ),
        )
        assertTrue(allowed.isNotEmpty())
        assertFalse(allowed.any { it.kind == NotificationKind.DAILY_LOG_REMINDER })
        assertTrue(allowed.all { it.isDiscreet && !DiscreetScheduler.containsForbiddenTerms(it.body) })
    }
}
