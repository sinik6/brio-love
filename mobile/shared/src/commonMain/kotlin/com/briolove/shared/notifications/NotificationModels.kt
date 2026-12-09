package com.briolove.shared.notifications

import com.briolove.shared.domain.ShareCategory
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
enum class NotificationKind {
    MENSTRUATION_UPCOMING,
    PMS_START,
    FERTILE_WINDOW_START,
    OVULATION_UPCOMING,
    CYCLE_DELAY,
    DAILY_LOG_REMINDER,
}

/** RF23 + RF24: Preferências individuais de notificação com Modo Discreto ativo por padrão. */
@Serializable
data class NotificationPreferences(
    val discreetMode: Boolean = true,
    val enabledKinds: Set<NotificationKind> = NotificationKind.entries.toSet(),
    val menstruationOffsetsDays: List<Int> = listOf(3, 1),
    val pmsOffsetDays: Int = 5,
    val ovulationOffsetDays: Int = 1,
    val delayOffsetDays: Int = 2,
    val defaultHour: Int = 9,
    val defaultMinute: Int = 0,
    val dailyReminderHour: Int = 20,
    val dailyReminderMinute: Int = 0,
)

/** RF24.1: Controle de permissão e Modo Pausa para notificações do parceiro. */
sealed interface NotificationRecipient {
    data object Titular : NotificationRecipient
    data class Partner(
        val permissions: Map<ShareCategory, Boolean>,
        val isLinkPaused: Boolean = false,
    ) : NotificationRecipient
}

data class ScheduledNotification(
    val id: String,
    val kind: NotificationKind,
    val scheduledDate: LocalDate,
    val hour: Int,
    val minute: Int,
    val title: String,
    val body: String,
    val isDiscreet: Boolean,
)
