package com.briolove.shared.notifications

import com.briolove.shared.domain.ShareCategory
import com.briolove.shared.prediction.CyclePredictionResult
import com.briolove.shared.prediction.FertilityForecast
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/**
 * Agendador local determinístico de avisos com Modo Discreto padrão (Constituição 8, RF23-RF24.1, CA05, CA09).
 */
object DiscreetScheduler {
    private val forbiddenNormalizedTerms = listOf(
        "menstruacao",
        "ovulacao",
        "fertil",
        "sexo",
        "orgasmo",
        "tpm",
    )

    fun containsForbiddenTerms(text: String): Boolean {
        val normalized = normalizePtBr(text)
        return forbiddenNormalizedTerms.any { term -> normalized.contains(term) }
    }

    fun schedule(
        prediction: CyclePredictionResult,
        referenceDate: LocalDate,
        preferences: NotificationPreferences = NotificationPreferences(),
        recipient: NotificationRecipient = NotificationRecipient.Titular,
    ): List<ScheduledNotification> {
        if (recipient is NotificationRecipient.Partner) {
            if (recipient.isLinkPaused) return emptyList()
            if (recipient.permissions[ShareCategory.FASES] != true) return emptyList()
        }

        val items = mutableListOf<ScheduledNotification>()

        fun addIfEligible(
            kind: NotificationKind,
            date: LocalDate,
            suffix: String = "",
            hour: Int = preferences.defaultHour,
            minute: Int = preferences.defaultMinute,
        ) {
            if (kind !in preferences.enabledKinds) return
            if (date < referenceDate) return
            val (title, body) = buildCopy(kind = kind, discreetMode = preferences.discreetMode)
            if (preferences.discreetMode) {
                require(!containsForbiddenTerms(title) && !containsForbiddenTerms(body)) {
                    "Violação de Modo Discreto (CA09) detectada para $kind."
                }
            }
            items += ScheduledNotification(
                id = "${kind.name.lowercase()}_${date}$suffix",
                kind = kind,
                scheduledDate = date,
                hour = hour,
                minute = minute,
                title = title,
                body = body,
                isDiscreet = preferences.discreetMode,
            )
        }

        // Menstruação prevista (padrão: 3 dias e 1 dia antes)
        preferences.menstruationOffsetsDays.distinct().forEach { offset ->
            if (offset >= 0) {
                addIfEligible(
                    kind = NotificationKind.MENSTRUATION_UPCOMING,
                    date = prediction.nextMenstruationDate.minus(offset, DateTimeUnit.DAY),
                    suffix = "_d$offset",
                )
            }
        }

        // Início da TPM (padrão: 5 dias antes da menstruação)
        addIfEligible(
            kind = NotificationKind.PMS_START,
            date = prediction.nextMenstruationDate.minus(preferences.pmsOffsetDays, DateTimeUnit.DAY),
        )

        // Janela fértil e ovulação estimada — suprimidos sob contraceptivo hormonal (CA05)
        val fertility = prediction.fertility
        if (fertility is FertilityForecast.Visible) {
            addIfEligible(
                kind = NotificationKind.FERTILE_WINDOW_START,
                date = fertility.fertileWindowStart,
            )
            addIfEligible(
                kind = NotificationKind.OVULATION_UPCOMING,
                date = fertility.estimatedOvulation.minus(
                    preferences.ovulationOffsetDays,
                    DateTimeUnit.DAY,
                ),
            )
        }

        // Atraso: 2 dias após o fim da faixa prevista
        addIfEligible(
            kind = NotificationKind.CYCLE_DELAY,
            date = prediction.nextMenstruationRangeEnd.plus(
                preferences.delayOffsetDays,
                DateTimeUnit.DAY,
            ),
        )

        // Lembrete diário de registro (exclusivo da titular)
        if (recipient is NotificationRecipient.Titular) {
            addIfEligible(
                kind = NotificationKind.DAILY_LOG_REMINDER,
                date = referenceDate,
                hour = preferences.dailyReminderHour,
                minute = preferences.dailyReminderMinute,
            )
        }

        return items.sortedWith(compareBy<ScheduledNotification> { it.scheduledDate }.thenBy { it.hour }.thenBy { it.minute })
    }

    private fun buildCopy(kind: NotificationKind, discreetMode: Boolean): Pair<String, String> {
        if (discreetMode) {
            return when (kind) {
                NotificationKind.MENSTRUATION_UPCOMING ->
                    "Ciclo a Dois" to "Novo ciclo previsto em breve. Confira o app."
                NotificationKind.PMS_START ->
                    "Ciclo a Dois" to "Fase de maior sensibilidade chegando."
                NotificationKind.FERTILE_WINDOW_START ->
                    "Ciclo a Dois" to "Nova fase do ciclo iniciada hoje."
                NotificationKind.OVULATION_UPCOMING ->
                    "Ciclo a Dois" to "Marco importante do ciclo previsto para amanhã."
                NotificationKind.CYCLE_DELAY ->
                    "Ciclo a Dois" to "Seu ciclo passou da data prevista. Quer atualizar?"
                NotificationKind.DAILY_LOG_REMINDER ->
                    "Ciclo a Dois" to "Como você está se sentindo hoje?"
            }
        }

        return when (kind) {
            NotificationKind.MENSTRUATION_UPCOMING ->
                "Ciclo a Dois" to "Sua menstruação está prevista para os próximos dias."
            NotificationKind.PMS_START ->
                "Ciclo a Dois" to "Início previsto da fase pré-menstrual (TPM)."
            NotificationKind.FERTILE_WINDOW_START ->
                "Ciclo a Dois" to "Primeiro dia da janela fértil estimada."
            NotificationKind.OVULATION_UPCOMING ->
                "Ciclo a Dois" to "Ovulação estimada para amanhã."
            NotificationKind.CYCLE_DELAY ->
                "Ciclo a Dois" to "Sua menstruação passou da faixa prevista. Quer registrar?"
            NotificationKind.DAILY_LOG_REMINDER ->
                "Ciclo a Dois" to "Reserve um momento para registrar seu dia."
        }
    }

    private fun normalizePtBr(input: String): String =
        input.lowercase()
            .replace('á', 'a')
            .replace('à', 'a')
            .replace('â', 'a')
            .replace('ã', 'a')
            .replace('é', 'e')
            .replace('ê', 'e')
            .replace('í', 'i')
            .replace('ó', 'o')
            .replace('ô', 'o')
            .replace('õ', 'o')
            .replace('ú', 'u')
            .replace('ç', 'c')
}
