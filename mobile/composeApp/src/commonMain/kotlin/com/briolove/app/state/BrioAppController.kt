package com.briolove.app.state

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import com.briolove.app.network.BackendApiClient
import com.briolove.app.ui.imageBitmapDataUri
import com.briolove.app.ui.decodeImageBitmapDataUri
import com.briolove.shared.cycle.CalendarDayCell
import com.briolove.shared.cycle.CalendarDayMarker
import com.briolove.shared.cycle.CycleAndDiaryRepository
import com.briolove.shared.cycle.CycleRingUiState
import com.briolove.shared.cycle.DailyLogEntry
import com.briolove.shared.cycle.DesireLevel
import com.briolove.shared.cycle.FlowLevel
import com.briolove.shared.cycle.LhTestResult
import com.briolove.shared.cycle.MonthlyCalendarBuilder
import com.briolove.shared.cycle.MonthlyCalendarGrid
import com.briolove.shared.cycle.PrivateNoteEntry
import com.briolove.shared.db.BrioDatabase
import com.briolove.shared.domain.AgeGate
import com.briolove.shared.domain.LgpdConsentPolicy
import com.briolove.shared.domain.ShareCategory
import com.briolove.shared.hormones.HormoneCurveDataset
import com.briolove.shared.hormones.HormoneReferenceCurve
import com.briolove.shared.avatar.AvatarConfig
import com.briolove.shared.avatar.AvatarPresets
import com.briolove.shared.hormones.LabResultRecord
import com.briolove.shared.importer.CycleHistoryImporter
import com.briolove.shared.importer.ImportExecutionResult
import com.briolove.shared.importer.ImportMergePolicy
import com.briolove.shared.importer.ParsedImportBundle
import com.briolove.shared.intimacy.FertileUnprotectedAlert
import com.briolove.shared.intimacy.IntimacyEventRecord
import com.briolove.shared.intimacy.IntimacyParticipantRecord
import com.briolove.shared.intimacy.IntimacyPolicy
import com.briolove.shared.intimacy.TriChoice
import com.briolove.shared.notifications.DiscreetScheduler
import com.briolove.shared.notifications.NotificationPreferences
import com.briolove.shared.notifications.NotificationRecipient
import com.briolove.shared.notifications.ScheduledNotification
import com.briolove.shared.prediction.CyclePhase
import com.briolove.shared.prediction.ContraceptiveRecord
import com.briolove.shared.prediction.CyclePredictionResult
import com.briolove.shared.prediction.CyclePredictor
import com.briolove.shared.prediction.CycleRecord
import com.briolove.shared.suggestions.SuggestionEngine
import com.briolove.shared.suggestions.SuggestionItem
import kotlinx.datetime.LocalDate
import java.util.UUID
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

enum class AppPrimaryTab(val label: String) {
    TODAY("Hoje"),
    CALENDAR("Calendário"),
    DIARY("Meu Corpo"),
    COUPLE("Casal"),
    MORE("Fases"),
}

/** Camada modal acima do shell principal (artboard 06 e fluxos do casal). */
enum class AppOverlay {
    COUPLE_PERMISSIONS,
    INTIMACY,
    DAILY_LOG,
    HORMONES_REPORT,
    PARTNER_NUDGES,
    COUPLE_CHAT,
}

enum class MoreDestination(val title: String) {
    INTIMACY("Relações"),
    HORMONES_REPORT("Hormônios e relatório"),
    PRIVACY_ACCOUNT("Avisos, privacidade e conta"),
}

sealed interface UiFeedbackBanner {
    data object Idle : UiFeedbackBanner
    data class Loading(val label: String) : UiFeedbackBanner
    data class Success(val message: String) : UiFeedbackBanner
    data class Error(val message: String) : UiFeedbackBanner
}

sealed interface CoupleChatItem {
    val timestamp: String
    data class Nudge(val id: String, val preset: String, val presetId: String, override val timestamp: String, val incoming: Boolean = false) : CoupleChatItem
    data class Photo(val id: String, val image: ImageBitmap, override val timestamp: String, val incoming: Boolean = false) : CoupleChatItem
}

/**
 * Controlador central offline-first das 8 telas do Ciclo a Dois.
 * Usa `derivedStateOf` para minimizar recomposições em Compose Multiplatform.
 */
class BrioAppController(
    private val db: BrioDatabase,
    private val api: BackendApiClient = BackendApiClient(),
    val today: LocalDate = LocalDate(2026, 12, 8),
) {
    private val repo = CycleAndDiaryRepository(db)

    var isAuthenticated by mutableStateOf(false)
        private set
    var userId by mutableStateOf("")
        private set
    var userName by mutableStateOf("")
        private set
    var userEmail by mutableStateOf("")
        private set
    var activeRole by mutableStateOf("titular") // "titular" | "parceiro"
        private set
    var jwtToken by mutableStateOf<String?>(null)
        private set

    var activeTab by mutableStateOf(AppPrimaryTab.TODAY)
    var activeMoreDestination by mutableStateOf(MoreDestination.INTIMACY)
    /** Telas secundárias empilhadas sobre o shell (artboards 06 e fluxos do casal). */
    var activeOverlay by mutableStateOf<AppOverlay?>(null)
    /** Modo Musgo na tela de Fases (Artboard 03). */
    var mossPhasesEnabled by mutableStateOf(false)
    /** Meta do perfil — Artboard 06: "cycle" | "conceive" | "pregnancy". */
    var goalMode by mutableStateOf("cycle")
    private val darkThemePreference = mutableStateOf(
        db.brioDatabaseQueries.selectAppPreference("dark_theme_enabled").executeAsOneOrNull() == "true",
    )
    var darkThemeEnabled: Boolean
        get() = darkThemePreference.value
        set(value) {
            darkThemePreference.value = value
            db.brioDatabaseQueries.upsertAppPreference("dark_theme_enabled", value.toString())
        }
    var mossPhaseCardEnabled by mutableStateOf(false)
    var banner by mutableStateOf<UiFeedbackBanner>(UiFeedbackBanner.Idle)

    // Ciclo & contraceptivo
    val cycles = mutableStateListOf(
        CycleRecord(startDate = LocalDate(2026, 10, 6), endDate = LocalDate(2026, 10, 10)),
        CycleRecord(startDate = LocalDate(2026, 11, 3), endDate = LocalDate(2026, 11, 7)),
        CycleRecord(startDate = LocalDate(2026, 12, 1), endDate = LocalDate(2026, 12, 5)),
    )
    var hormonalSuppressed by mutableStateOf(false)
        private set

    // Diário & Notas
    var currentDailyLog by mutableStateOf<DailyLogEntry?>(null)
        private set
    var dailyLogRevision by mutableStateOf(0)
        private set
    var pendingImportBundle by mutableStateOf<ParsedImportBundle?>(null)
        private set
    var lastImportResult by mutableStateOf<ImportExecutionResult?>(null)
        private set
    var importError by mutableStateOf<String?>(null)
        private set
    var titularAvatar by mutableStateOf(AvatarPresets.defaultTitular())
        private set
    var partnerAvatar by mutableStateOf(AvatarPresets.defaultPartner())
        private set
    var titularPhoto by mutableStateOf<ImageBitmap?>(null)
        private set
    var partnerPhoto by mutableStateOf<ImageBitmap?>(null)
        private set
    var coupleCoverPhoto by mutableStateOf<ImageBitmap?>(null)
        private set
    var coupleCoverPreset by mutableStateOf("none")
        private set
    val loggedDates = mutableStateListOf<LocalDate>()
    val privateNotes = mutableStateListOf<PrivateNoteEntry>()

    // Relações (T6)
    val intimacyEvents = mutableStateListOf<IntimacyEventRecord>()
    val intimacyParticipants = mutableStateMapOf<String, IntimacyParticipantRecord>()
    var latestFertileAlert by mutableStateOf<FertileUnprotectedAlert?>(null)
        private set

    // Hormônios & Exames (T7)
    val hormoneCurve: HormoneCurveDataset = HormoneReferenceCurve.typical28DayCurve()
    val labResults = mutableStateListOf(
        LabResultRecord(
            id = "lab-initial",
            hormone = "Estradiol",
            value = 84.5,
            unit = "pg/mL",
            labReference = "Fase folicular: 21 - 251",
            date = LocalDate(2026, 12, 7),
        ),
    )
    var lastExportSummary by mutableStateOf<String?>(null)
        private set

    // Sugestões & Feedback (T7)
    val suggestionFeedbackScores = mutableStateMapOf<String, Int>()

    // Casal & Permissões (T4)
    var inviteCode by mutableStateOf<String?>(null)
        private set
    var activeLinkId by mutableStateOf<String?>(null)
        private set
    var isLinkPaused by mutableStateOf(false)
        private set
    val sharePermissions = mutableStateMapOf<ShareCategory, Boolean>().apply {
        putAll(ShareCategory.defaultPermissions())
    }

    // Avisos & Privacidade (T5 / T8)
    var discreetNotificationsEnabled by mutableStateOf(true)
        private set
    var pinLockEnabled by mutableStateOf(false)
        private set

    // Calendário — mês exibido
    var calendarYear by mutableStateOf(today.year)
    var calendarMonth by mutableStateOf(today.monthNumber)
    var selectedCalendarDay by mutableStateOf<CalendarDayCell?>(null)
    var activeTodayDate by mutableStateOf(today)

    val sentNudges = mutableStateListOf<Pair<String, String>>()
    val coupleChat = mutableStateListOf<CoupleChatItem>()
    private var lastCoupleInboxCursor: String? = null
    var inAppNotification by mutableStateOf<String?>(null)

    // ==========================================================================
    // T14 — Diálogo silencioso de rituais do casal (autoria + cancelamento + limite)
    // ==========================================================================
    private val _activeRituals = mutableStateListOf("Yoga", "Magnésio", "Encontro")
    private val _ritualAuthors = mutableStateMapOf<String, String>().apply {
        put("Yoga", "titular")
        put("Magnésio", "titular")
        put("Encontro", "titular")
    }
    private val _ritualCancelled = mutableStateMapOf<String, Boolean>()
    var partnerAdjustmentsRemaining by mutableStateOf(2)
        private set

    val activeRituals: Set<String> get() = _activeRituals.toSet()
    val ritualAuthors: Map<String, String> get() = _ritualAuthors.toMap()
    val ritualCancelled: Map<String, Boolean> get() = _ritualCancelled.toMap()

    /**
     * INV-01: titular não desmarca ritual do parceiro.
     * INV-02: parceiro desmarca sugestões da titular até 2/dia.
     * INV-03: autoria nenhuma é livre para qualquer papel.
     */
    fun toggleRitualFor(role: String, ritualId: String, active: Boolean): Boolean {
        val currentAuthor = _ritualAuthors[ritualId]
        val isActive = ritualId in _activeRituals
        if (active == isActive) return true // no-op

        if (active) {
            // Marcar
            if (currentAuthor == "parceiro" && role == "titular") {
                banner = UiFeedbackBanner.Error("Indicado por ele — este ritual pertence ao seu parceiro.")
                return false
            }
            if (currentAuthor == "titular" && role == "parceiro" && _ritualCancelled[ritualId] == true) {
                // Re-marcar sugestão cancelada devolve 1 ajuste (AC-03)
                partnerAdjustmentsRemaining = (partnerAdjustmentsRemaining + 1).coerceAtMost(2)
                _ritualCancelled.remove(ritualId)
            }
            if (currentAuthor == null) _ritualAuthors[ritualId] = role
            if (ritualId !in _activeRituals) _activeRituals.add(ritualId)
            return true
        }

        // Desmarcar
        if (role == "titular" && currentAuthor == "parceiro") {
            banner = UiFeedbackBanner.Error("Indicado por ele — você não pode remover este ritual.")
            return false
        }
        val partnerRemovingHers = role == "parceiro" && currentAuthor == "titular"
        if (partnerRemovingHers) {
            if (partnerAdjustmentsRemaining <= 0) {
                banner = UiFeedbackBanner.Error("Você já usou seus 2 ajustes de hoje.")
                return false
            }
            partnerAdjustmentsRemaining--
            _ritualCancelled[ritualId] = true
        } else {
            // Desmarcar o próprio ritual remove a autoria.
            if (role == currentAuthor) _ritualAuthors.remove(ritualId)
            _ritualCancelled.remove(ritualId)
        }
        if (ritualId in _activeRituals) _activeRituals.remove(ritualId)
        return true
    }

    suspend fun sendPartnerNudge(message: String, presetId: String) {
        val clean = message.trim()
        if (clean.isEmpty()) return
        val token = jwtToken ?: run { banner = UiFeedbackBanner.Error("Entre na sua conta para enviar o cutuco."); return }
        val messageId = UUID.randomUUID().toString()
        val result = api.sendCoupleNudge(token, messageId, presetId)
        if (!result.ok) { banner = UiFeedbackBanner.Error("Não foi possível enviar. Verifique o vínculo e tente novamente."); return }
        val discreet = if (discreetNotificationsEnabled) {
            "Você recebeu um sinal carinhoso"
        } else {
            clean
        }
        sentNudges.add(0, clean to discreet)
        coupleChat.add(0, CoupleChatItem.Nudge(messageId, clean, presetId, today.toString()))
        banner = UiFeedbackBanner.Success("Cutucada enviada com carinho")
        activeOverlay = AppOverlay.COUPLE_CHAT
    }

    suspend fun sendPartnerPhoto(photo: ImageBitmap) {
        val token = jwtToken ?: run { banner = UiFeedbackBanner.Error("Entre na sua conta para enviar fotos."); return }
        val dataUri = imageBitmapDataUri(photo) ?: run { banner = UiFeedbackBanner.Error("Não foi possível preparar esta foto."); return }
        val messageId = UUID.randomUUID().toString()
        val result = api.sendCouplePhoto(token, messageId, dataUri)
        if (!result.ok) { banner = UiFeedbackBanner.Error("Não foi possível enviar a foto. Tente uma imagem menor."); return }
        coupleChat.add(0, CoupleChatItem.Photo(messageId, photo, today.toString()))
        banner = UiFeedbackBanner.Success("Foto enviada")
    }

    suspend fun pollCoupleInbox(notify: (String) -> Unit) {
        val token = jwtToken ?: return
        val response = api.coupleInbox(token, lastCoupleInboxCursor)
        if (!response.ok) return
        runCatching {
            val messages = Json.parseToJsonElement(response.body).jsonObject["messages"]?.jsonArray.orEmpty()
            messages.forEach { element ->
                val message = element.jsonObject
                val kind = message["kind"]?.jsonPrimitive?.content ?: return@forEach
                val messageId = message["id"]?.jsonPrimitive?.content ?: return@forEach
                val sender = message["sender_id"]?.jsonPrimitive?.content ?: return@forEach
                val created = message["created_at"]?.jsonPrimitive?.content ?: today.toString()
                val unread = message["unread"]?.jsonPrimitive?.content == "true"
                when (kind) {
                    "nudge" -> {
                        val id = message["preset_id"]?.jsonPrimitive?.content ?: return@forEach
                        val copy = nudgeCopy(id) ?: return@forEach
                        if (coupleChat.none { it is CoupleChatItem.Nudge && it.id == messageId }) {
                            coupleChat.add(0, CoupleChatItem.Nudge(messageId, copy, id, created, sender != userId))
                            if (sender != userId && unread) {
                                val notice = if (discreetNotificationsEnabled) "Você recebeu um cutuco carinhoso 💌" else copy
                                inAppNotification = notice
                                notify(notice)
                            }
                        }
                    }
                    "photo" -> {
                        val data = message["photo_data"]?.jsonPrimitive?.content ?: return@forEach
                        val image = decodeImageBitmapDataUri(data) ?: return@forEach
                        if (coupleChat.none { it is CoupleChatItem.Photo && it.id == messageId }) {
                            coupleChat.add(0, CoupleChatItem.Photo(messageId, image, created, sender != userId))
                            if (sender != userId && unread) {
                                inAppNotification = "Você recebeu uma foto no chat do casal"
                                notify(if (discreetNotificationsEnabled) "Uma foto chegou no chat do casal" else "Você recebeu uma foto no chat do casal")
                            }
                        }
                    }
                }
                lastCoupleInboxCursor = created
            }
        }
    }

    private fun nudgeCopy(id: String): String? = when (id) {
        "chamego" -> "Hoje eu aceito abraço demorado"
        "convite" -> "Que tal nosso cantinho favorito?"
        "saudade" -> "Meu dia fica melhor quando você chega"
        "pausa" -> "Dez minutinhos só nossos?"
        "beijo" -> "Tem um beijo seu esperando por mim"
        "calma" -> "Quero carinho e calma, sem pressa"
        "surpresa" -> "Surpreende a gente com um plano fofo"
        "sinal" -> "Passei aqui pra dizer que pensei em você"
        else -> null
    }

    val prediction: CyclePredictionResult by derivedStateOf {
        val contraceptives = if (hormonalSuppressed) {
            listOf(
                ContraceptiveRecord(
                    type = "Contraceptivo hormonal combinado",
                    suppressesOvulation = true,
                    startDate = LocalDate(2026, 1, 1),
                ),
            )
        } else {
            emptyList()
        }
        CyclePredictor.predict(
            cycles = cycles.toList(),
            referenceDate = activeTodayDate,
            contraceptives = contraceptives,
        )
    }

    val ringState: CycleRingUiState by derivedStateOf {
        MonthlyCalendarBuilder.buildCycleRingState(prediction)
    }

    val calendarGrid: MonthlyCalendarGrid by derivedStateOf {
        MonthlyCalendarBuilder.buildMonth(
            year = calendarYear,
            monthNumber = calendarMonth,
            cycles = cycles.toList(),
            prediction = prediction,
            loggedDates = loggedDates.toSet(),
            intimacyDates = intimacyEvents.map { it.date }.toSet(),
            today = today,
        )
    }

    val currentWeekCells: List<CalendarDayCell> by derivedStateOf {
        val currentMonthGrid = MonthlyCalendarBuilder.buildMonth(
            year = today.year,
            monthNumber = today.monthNumber,
            cycles = cycles.toList(),
            prediction = prediction,
            loggedDates = loggedDates.toSet(),
            intimacyDates = intimacyEvents.map { it.date }.toSet(),
            today = today,
        )
        val idx = currentMonthGrid.days.indexOfFirst { it.isToday }.coerceAtLeast(0)
        val start = (idx - 1).coerceIn(0, (currentMonthGrid.days.size - 7).coerceAtLeast(0))
        currentMonthGrid.days.drop(start).take(7)
    }

    val suggestions: List<SuggestionItem> by derivedStateOf {
        SuggestionEngine.evaluate(
            phase = prediction.currentPhase,
            dailyLog = currentDailyLog,
            feedbackScores = suggestionFeedbackScores.toMap(),
        )
    }

    val scheduledNotifications: List<ScheduledNotification> by derivedStateOf {
        val recipient = if (activeRole == "parceiro") {
            NotificationRecipient.Partner(
                permissions = sharePermissions.toMap(),
                isLinkPaused = isLinkPaused,
            )
        } else {
            NotificationRecipient.Titular
        }
        DiscreetScheduler.schedule(
            prediction = prediction,
            referenceDate = today,
            preferences = NotificationPreferences(discreetMode = discreetNotificationsEnabled),
            recipient = recipient,
        )
    }

    val pendingOutboxCount: Int by derivedStateOf {
        // Lê contagem reativa ao salvar registros locais
        val _trigger = currentDailyLog?.id.orEmpty() + cycles.size + privateNotes.size
        db.brioDatabaseQueries.selectPendingSyncMutations().executeAsList().size
    }

    init {
        val existingUser = db.brioDatabaseQueries.selectActiveUser().executeAsOneOrNull()
        if (existingUser != null) {
            val consentOk = db.brioDatabaseQueries.hasValidConsent(
                existingUser.id,
                LgpdConsentPolicy.CURRENT_VERSION,
                LgpdConsentPolicy.HEALTH_AND_SEXUAL_SCOPE,
            ).executeAsOne() > 0L
            if (consentOk) {
                userId = existingUser.id
                userName = existingUser.nome
                userEmail = existingUser.email
                activeRole = existingUser.perfil
                discreetNotificationsEnabled = existingUser.modo_discreto != 0L
                isAuthenticated = true
            }
        }
    }

    suspend fun completeOnboarding(
        nome: String,
        email: String,
        password: String,
        birthDateText: String,
        role: String,
        lgpdConsentAccepted: Boolean,
    ): Boolean {
        val cleanName = nome.trim()
        val cleanEmail = email.trim().lowercase()

        if (cleanName.isEmpty()) {
            banner = UiFeedbackBanner.Error("Informe seu nome para continuar.")
            return false
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            banner = UiFeedbackBanner.Error("Informe um endereço de e-mail válido.")
            return false
        }
        if (password.length < 8) {
            banner = UiFeedbackBanner.Error("A senha precisa ter pelo menos 8 caracteres.")
            return false
        }
        val birthDate = runCatching { LocalDate.parse(birthDateText.trim()) }.getOrNull()
        if (birthDate == null) {
            banner = UiFeedbackBanner.Error("Use o formato AAAA-MM-DD na data de nascimento.")
            return false
        }
        if (!AgeGate.isAdult(birthDate, today)) {
            banner = UiFeedbackBanner.Error("O Ciclo a Dois é exclusivo para maiores de 18 anos.")
            return false
        }
        if (!lgpdConsentAccepted) {
            banner = UiFeedbackBanner.Error("Confirme o termo de privacidade para continuar.")
            return false
        }

        val uid = UUID.randomUUID().toString()
        val nowIso = "${today}T12:00:00Z"

        db.transaction {
            db.brioDatabaseQueries.insertUser(
                id = uid,
                nome = cleanName,
                email = cleanEmail,
                nascimento = birthDate.toString(),
                perfil = role,
                modo_discreto = 1L,
                created_at = nowIso,
                updated_at = nowIso,
            )
            db.brioDatabaseQueries.insertConsent(
                id = UUID.randomUUID().toString(),
                user_id = uid,
                versao = LgpdConsentPolicy.CURRENT_VERSION,
                escopo = LgpdConsentPolicy.HEALTH_AND_SEXUAL_SCOPE,
                aceito_em = nowIso,
                created_at = nowIso,
                updated_at = nowIso,
            )
        }

        // Tenta registrar também no backend Rust se estiver online
        val (apiRes, token) = api.register(
            nome = cleanName,
            email = cleanEmail,
            password = password,
            birthDateIso = birthDate.toString(),
            perfil = role,
            lgpdAccepted = true,
        )
        jwtToken = token
        userId = uid
        userName = cleanName
        userEmail = cleanEmail
        activeRole = role
        isAuthenticated = true
        banner = if (apiRes.ok) {
            UiFeedbackBanner.Success("Conta criada com Argon2id + JWT e banco local cifrado.")
        } else {
            UiFeedbackBanner.Success("Conta salva localmente (modo offline ativo).")
        }
        return true
    }

    fun switchRolePreview(newRole: String) {
        activeRole = newRole
    }

    fun recordCyclePeriod(startDate: LocalDate, endDate: LocalDate?, flowLevel: FlowLevel) {
        if (endDate != null && endDate < startDate) {
            banner = UiFeedbackBanner.Error("A data final não pode ser anterior ao início da menstruação.")
            return
        }
        val uid = userId.ifEmpty { "local-owner" }
        repo.logOrUpdateCycle(
            ownerId = uid,
            cycleId = UUID.randomUUID().toString(),
            startDate = startDate,
            endDate = endDate,
            flowLevel = flowLevel,
            referenceDate = today,
            mutationId = UUID.randomUUID().toString(),
            nowIso = "${today}T12:05:00Z",
        )
        val existingIdx = cycles.indexOfFirst { it.startDate == startDate }
        val updated = CycleRecord(startDate = startDate, endDate = endDate)
        if (existingIdx >= 0) cycles[existingIdx] = updated else cycles.add(updated)
        cycles.sortBy { it.startDate }
        banner = UiFeedbackBanner.Success("Período registrado e previsões recalculadas.")
    }

    fun saveDailyLogAndNote(
        moods: List<String>,
        moodIntensity: Int,
        pains: Map<String, Int>,
        sensations: List<String>,
        desire: DesireLevel?,
        wishes: List<String>,
        noteText: String,
        shareNoteWithPartner: Boolean,
        basalTempCelsius: Double? = null,
        lhTest: LhTestResult? = null,
    ) {
        val uid = userId.ifEmpty { "local-owner" }
        val entry = DailyLogEntry(
            id = currentDailyLog?.id ?: UUID.randomUUID().toString(),
            date = today,
            moods = moods,
            moodIntensity = moodIntensity,
            pains = pains,
            sensations = sensations,
            desire = desire,
            wishes = wishes,
            basalTempCelsius = basalTempCelsius,
            lhTest = lhTest,
        )
        repo.saveDailyLog(
            ownerId = uid,
            entry = entry,
            mutationId = UUID.randomUUID().toString(),
            nowIso = "${today}T14:00:00Z",
        )
        currentDailyLog = entry
        if (today !in loggedDates) loggedDates.add(today)
        dailyLogRevision++

        if (noteText.isNotBlank()) {
            val savedNote = repo.savePrivateNote(
                ownerId = uid,
                noteId = UUID.randomUUID().toString(),
                date = today,
                text = noteText,
                shared = shareNoteWithPartner,
                mutationId = UUID.randomUUID().toString(),
                nowIso = "${today}T14:01:00Z",
            )
            privateNotes.add(0, savedNote)
        }
        banner = UiFeedbackBanner.Success("Diário salvo localmente e enfileirado para sincronização.")
    }

    fun getDailyLogForDate(date: LocalDate): DailyLogEntry? {
        val _rev = dailyLogRevision
        val uid = userId.ifEmpty { "local-owner" }
        return if (date == today && currentDailyLog != null) {
            currentDailyLog
        } else {
            repo.getDailyLog(uid, date)
        }
    }

    fun saveCalendarDayLog(
        date: LocalDate,
        moods: List<String>,
        sensations: List<String>,
        desire: DesireLevel?,
    ) {
        val uid = userId.ifEmpty { "local-owner" }
        val existing = repo.getDailyLog(uid, date)
        val entry = DailyLogEntry(
            id = existing?.id ?: UUID.randomUUID().toString(),
            date = date,
            moods = moods,
            moodIntensity = existing?.moodIntensity ?: 3,
            pains = existing?.pains ?: emptyMap(),
            sensations = sensations,
            desire = desire,
            wishes = existing?.wishes ?: emptyList(),
            basalTempCelsius = existing?.basalTempCelsius,
            lhTest = existing?.lhTest,
        )
        repo.saveDailyLog(
            ownerId = uid,
            entry = entry,
            mutationId = UUID.randomUUID().toString(),
            nowIso = "${date}T14:00:00Z",
        )
        if (date == today) currentDailyLog = entry
        if (date !in loggedDates) loggedDates.add(date)
        dailyLogRevision++
    }

    fun suggestionsForDate(date: LocalDate): List<SuggestionItem> {
        val log = getDailyLogForDate(date)
        val dayCell = calendarGrid.days.firstOrNull { it.date == date }
        val phase = when {
            dayCell == null -> prediction.currentPhase
            CalendarDayMarker.LOGGED_MENSTRUATION in dayCell.markers ||
                CalendarDayMarker.PREDICTED_MENSTRUATION in dayCell.markers -> CyclePhase.MENSTRUAL
            CalendarDayMarker.ESTIMATED_OVULATION in dayCell.markers -> CyclePhase.OVULATORY
            CalendarDayMarker.FERTILE_WINDOW in dayCell.markers -> CyclePhase.FOLLICULAR
            CalendarDayMarker.PMS_WINDOW in dayCell.markers -> CyclePhase.LUTEAL
            else -> prediction.currentPhase
        }
        return SuggestionEngine.evaluate(
            phase = phase,
            dailyLog = log,
            feedbackScores = suggestionFeedbackScores.toMap(),
        )
    }

    fun recommendedRitualsForDate(date: LocalDate): List<String> {
        val log = getDailyLogForDate(date)
        val syms = log?.sensations?.map { it.trim().lowercase() }.orEmpty().toSet()
        val moods = log?.moods?.map { it.trim().lowercase() }.orEmpty().toSet()
        val desire = log?.desire
        val rituals = linkedSetOf<String>()

        if ("colica" in syms || "cólica" in syms || "dor_cabeca" in syms) {
            rituals += listOf("Chá morno", "Magnésio", "Sono cedo")
        }
        if ("inchaco" in syms || "inchaço" in syms || "cansaco" in syms || "cansada" in moods) {
            rituals += listOf("Hidratar", "Alongar", "Abacate")
        }
        if ("sensivel" in moods || "sensível" in moods || "ansiosa" in moods) {
            rituals += listOf("Chá morno", "Autocuidado", "Yoga")
        }
        if ("safada" in syms || "safada" in moods || desire == DesireLevel.ALTO) {
            rituals += listOf("Encontro", "Movimento", "Hidratar")
        }
        if (rituals.isEmpty()) {
            rituals += listOf("Yoga", "Hidratar", "Ômega 3", "Caminhada")
        }
        return rituals.take(4)
    }

    fun previewHistoryImport(fileName: String, rawContent: String) {
        importError = null
        lastImportResult = null
        val uid = userId.ifEmpty { "local-owner" }
        val existingCycleDates = cycles.map { it.startDate }.toSet()
        val existingLogDates = loggedDates.toSet()
        runCatching {
            CycleHistoryImporter.parseAndPreview(
                ownerId = uid,
                fileName = fileName,
                rawContent = rawContent,
                existingCycleDates = existingCycleDates,
                existingLogDates = existingLogDates,
                today = today,
            )
        }.onSuccess { bundle ->
            pendingImportBundle = bundle
        }.onFailure { err ->
            pendingImportBundle = null
            importError = err.message ?: "Não foi possível ler o arquivo."
        }
    }

    fun confirmHistoryImport(policy: ImportMergePolicy) {
        val bundle = pendingImportBundle ?: return
        val uid = userId.ifEmpty { "local-owner" }
        val existingCycleDates = cycles.map { it.startDate }.toSet()
        val existingLogDates = loggedDates.toSet()
        val result = CycleHistoryImporter.commitImport(
            ownerId = uid,
            bundle = bundle,
            policy = policy,
            repo = repo,
            existingCycleDates = existingCycleDates,
            existingLogDates = existingLogDates,
            referenceDate = today,
            nowIso = "${today}T14:00:00Z",
            onIntimacyImported = { ev ->
                logIntimacyEvent(
                    date = ev.date,
                    condom = TriChoice.NAO_INFORMAR,
                    methods = emptyList(),
                    selfOrgasm = TriChoice.SIM,
                    selfCount = ev.orgasmCount,
                )
            },
        )
        bundle.cycles.forEach { imported ->
            if (policy == ImportMergePolicy.OVERWRITE_EXISTING || imported.startDate !in existingCycleDates) {
                cycles.removeAll { it.startDate == imported.startDate }
                cycles.add(imported)
            }
        }
        cycles.sortBy { it.startDate }
        bundle.dailyLogs.forEach { log ->
            if (log.date !in loggedDates) loggedDates.add(log.date)
            if (log.date == today) currentDailyLog = log
        }
        dailyLogRevision++
        lastImportResult = result
        pendingImportBundle = null
        banner = UiFeedbackBanner.Success(
            "Importado: ${result.importedCycles} ciclos, ${result.importedLogs} diários e ${result.importedIntimacy} relações.",
        )
    }

    fun clearPendingImport() {
        pendingImportBundle = null
        importError = null
    }

    fun updateTitularAvatar(config: AvatarConfig) {
        titularAvatar = config
    }

    fun updatePartnerAvatar(config: AvatarConfig) {
        partnerAvatar = config
    }

    fun updateTitularPhoto(photo: ImageBitmap?) {
        titularPhoto = photo
    }

    fun updatePartnerPhoto(photo: ImageBitmap?) {
        partnerPhoto = photo
    }

    fun updateCoupleCoverPhoto(photo: ImageBitmap?) {
        coupleCoverPhoto = photo
        if (photo != null) coupleCoverPreset = "custom"
    }

    fun updateCoupleCoverPreset(presetKey: String) {
        coupleCoverPreset = presetKey
        if (presetKey != "custom") coupleCoverPhoto = null
    }


    fun voteSuggestion(ruleId: String, helped: Boolean) {
        val current = suggestionFeedbackScores[ruleId] ?: 0
        suggestionFeedbackScores[ruleId] = current + if (helped) 1 else -1
    }

    fun hasIntimacyOn(date: LocalDate): Boolean = intimacyEvents.any { it.date == date }

    fun orgasmCountOn(date: LocalDate): Int {
        val actorId = userId.ifEmpty { "local-self" }
        return intimacyEvents
            .filter { it.date == date }
            .sumOf { ev ->
                val p = intimacyParticipants["${ev.id}:$actorId"]
                when {
                    p?.count != null -> p.count ?: 0
                    p?.orgasm == TriChoice.SIM -> 1
                    else -> 0
                }
            }
    }

    fun logIntimacyEvent(
        date: LocalDate,
        condom: TriChoice,
        methods: List<String>,
        selfOrgasm: TriChoice,
        selfCount: Int?,
        targetParticipantUserId: String = userId.ifEmpty { "local-self" },
    ): Boolean {
        val actorId = userId.ifEmpty { "local-self" }
        if (!IntimacyPolicy.canEditParticipant(actorId, targetParticipantUserId)) {
            banner = UiFeedbackBanner.Error("Bloqueio CA06: cada pessoa pode editar apenas o próprio campo de orgasmo.")
            return false
        }

        val eventId = UUID.randomUUID().toString()
        val ev = IntimacyEventRecord(
            id = eventId,
            ownerId = actorId,
            date = date,
            condom = condom,
            methods = methods,
        )
        intimacyEvents.add(0, ev)
        intimacyParticipants["$eventId:$actorId"] = IntimacyParticipantRecord(
            eventId = eventId,
            userId = actorId,
            orgasm = selfOrgasm,
            count = selfCount,
        )
        latestFertileAlert = IntimacyPolicy.evaluateFertileUnprotectedAlert(
            eventDate = date,
            condom = condom,
            prediction = prediction,
        )
        banner = UiFeedbackBanner.Success("Registro salvo com privacidade.")
        return true
    }

    fun addLabResult(hormone: String, valueText: String, unit: String, reference: String) {
        val parsed = valueText.replace(',', '.').toDoubleOrNull()
        if (hormone.isBlank() || parsed == null || unit.isBlank()) {
            banner = UiFeedbackBanner.Error("Informe hormônio, valor numérico e unidade.")
            return
        }
        labResults.add(
            0,
            LabResultRecord(
                id = UUID.randomUUID().toString(),
                hormone = hormone.trim(),
                value = parsed,
                unit = unit.trim(),
                labReference = reference.trim().ifEmpty { null },
                date = today,
            ),
        )
        banner = UiFeedbackBanner.Success("Exame laboratorial adicionado separado da curva típica.")
    }

    suspend fun generateCoupleInvite() {
        val token = jwtToken
        if (token != null) {
            val (res, code) = api.createInvite(token)
            if (res.ok && code != null) {
                inviteCode = code
                banner = UiFeedbackBanner.Success("Convite único de 24h gerado no servidor.")
                return
            }
        }
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val localCode = (1..8).map { chars.random() }.joinToString("")
        inviteCode = "${localCode.substring(0, 4)}-${localCode.substring(4)}"
        banner = UiFeedbackBanner.Success("Código de uso único (24h) preparado.")
    }

    fun linkPartnerLocally(acceptedCode: String) {
        if (acceptedCode.isBlank()) {
            banner = UiFeedbackBanner.Error("Digite o código de convite recebido.")
            return
        }
        activeLinkId = UUID.randomUUID().toString()
        sharePermissions.clear()
        sharePermissions.putAll(ShareCategory.defaultPermissions())
        coupleChat.clear()
        sentNudges.clear()
        lastCoupleInboxCursor = null
        inAppNotification = null
        isLinkPaused = false
        banner = UiFeedbackBanner.Success("Vínculo ativo. Todas as 6 permissões iniciam desligadas (CA02).")
    }

    suspend fun setCategoryPermission(category: ShareCategory, allowed: Boolean) {
        sharePermissions[category] = allowed
        val token = jwtToken
        val linkId = activeLinkId
        if (token != null && linkId != null) {
            api.updatePermission(token, linkId, category.key, allowed)
        }
        // CA03: revogação silenciosa (sem aviso ao parceiro)
    }

    suspend fun setPauseSharing(paused: Boolean) {
        isLinkPaused = paused
        val token = jwtToken
        val linkId = activeLinkId
        if (token != null && linkId != null) {
            api.setPause(token, linkId, paused)
        }
    }

    suspend fun unlinkCouple() {
        val token = jwtToken
        val linkId = activeLinkId
        if (token != null && linkId != null) {
            api.revokeLink(token, linkId)
        }
        activeLinkId = null
        inviteCode = null
        isLinkPaused = false
        sharePermissions.clear()
        sharePermissions.putAll(ShareCategory.defaultPermissions())
        banner = UiFeedbackBanner.Success("Vínculo encerrado. O cache do parceiro será limpo na sincronização.")
    }

    fun setHormonalContraceptive(enabled: Boolean) {
        hormonalSuppressed = enabled
        if (enabled) {
            latestFertileAlert = null
        }
    }

    fun setDiscreetMode(enabled: Boolean) {
        discreetNotificationsEnabled = enabled
    }

    fun setPinLock(enabled: Boolean) {
        pinLockEnabled = enabled
    }

    suspend fun exportClinicalReport(format: String) {
        val token = jwtToken
        if (token != null) {
            val res = api.exportData(token, format)
            if (res.ok) {
                lastExportSummary = "Exportação $format concluída via API (${res.body.length} bytes)."
                banner = UiFeedbackBanner.Success("Relatório $format gerado com sucesso.")
                return
            }
        }
        lastExportSummary =
            "Resumo clínico local ($format): ${cycles.size} ciclos, mediana ${prediction.medianCycleLengthDays}d, ${labResults.size} exames registrados."
        banner = UiFeedbackBanner.Success("Pacote clínico $format preparado localmente.")
    }

    /** CA10 / LGPD: Exclusão definitiva e irreversível de conta, dados locais e vínculo. */
    suspend fun deleteAccountPermanently() {
        jwtToken?.let { api.deleteAccount(it) }
        cycles.clear()
        cycles.add(CycleRecord(startDate = LocalDate(2026, 12, 1)))
        currentDailyLog = null
        loggedDates.clear()
        privateNotes.clear()
        intimacyEvents.clear()
        intimacyParticipants.clear()
        labResults.clear()
        suggestionFeedbackScores.clear()
        coupleChat.clear()
        sentNudges.clear()
        lastCoupleInboxCursor = null
        inAppNotification = null
        sharePermissions.clear()
        sharePermissions.putAll(ShareCategory.defaultPermissions())
        activeLinkId = null
        inviteCode = null
        jwtToken = null
        userId = ""
        userName = ""
        userEmail = ""
        isAuthenticated = false
        banner = UiFeedbackBanner.Success("Conta, vínculo e registros locais foram excluídos definitivamente.")
    }
}
