package com.briolove.shared.importer

import com.briolove.shared.cycle.CycleAndDiaryRepository
import com.briolove.shared.cycle.DailyLogEntry
import com.briolove.shared.cycle.DesireLevel
import com.briolove.shared.cycle.FlowLevel
import com.briolove.shared.prediction.CyclePredictionResult
import com.briolove.shared.prediction.CycleRecord
import kotlin.random.Random
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

enum class ImportSourceFormat {
    FLO_JSON,
    CLUE_JSON,
    APPLE_HEALTH_CSV,
    GENERIC_CSV,
}

enum class ImportMergePolicy {
    SKIP_EXISTING,
    OVERWRITE_EXISTING,
}

data class ImportedIntimacyEntry(
    val date: LocalDate,
    val orgasmCount: Int,
)

data class ImportPreviewSummary(
    val sourceFormat: ImportSourceFormat,
    val cyclesFound: Int,
    val dailyLogsFound: Int,
    val intimacyEventsFound: Int,
    val conflictingDates: List<LocalDate>,
    val warnings: List<String>,
)

data class ParsedImportBundle(
    val sourceFormat: ImportSourceFormat,
    val cycles: List<CycleRecord>,
    val dailyLogs: List<DailyLogEntry>,
    val intimacyEvents: List<ImportedIntimacyEntry>,
    val preview: ImportPreviewSummary,
)

data class ImportExecutionResult(
    val importedCycles: Int,
    val importedLogs: Int,
    val importedIntimacy: Int,
    val skippedDates: Int,
    /** RN5: previsão recalculada após o commit (null se nada foi gravado). */
    val prediction: CyclePredictionResult? = null,
)

/**
 * Parser e importador local-first de histórico de ciclo (Flo JSON como padrão + CSV genérico).
 * Segue estritamente `.specs/t11-cycle-history-import/SPEC.md`.
 */
object CycleHistoryImporter {
    const val MAX_IMPORT_BYTES: Int = 10 * 1024 * 1024 // 10 MB

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun parseAndPreview(
        ownerId: String,
        fileName: String,
        rawContent: String,
        existingCycleDates: Set<LocalDate>,
        existingLogDates: Set<LocalDate>,
        today: LocalDate,
    ): ParsedImportBundle {
        require(rawContent.encodeToByteArray().size <= MAX_IMPORT_BYTES) {
            "Arquivo excede o limite de 10 MB."
        }
        val trimmed = rawContent.trim()
        require(trimmed.isNotEmpty()) {
            "Formato não reconhecido. Selecione um JSON exportado do Flo ou CSV válido."
        }

        val warnings = mutableListOf<String>()
        val parsedCycles = mutableListOf<CycleRecord>()
        val parsedLogs = mutableListOf<DailyLogEntry>()
        val parsedIntimacy = mutableListOf<ImportedIntimacyEntry>()
        val format: ImportSourceFormat

        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            format = detectJsonFormat(fileName, trimmed)
            parseFloJson(
                format = format,
                ownerId = ownerId,
                trimmed = trimmed,
                today = today,
                cyclesOut = parsedCycles,
                logsOut = parsedLogs,
                intimacyOut = parsedIntimacy,
                warningsOut = warnings,
            )
        } else if (trimmed.contains(",") && trimmed.lines().size >= 2) {
            format = detectCsvFormat(trimmed)
            parseGenericCsv(
                format = format,
                ownerId = ownerId,
                trimmed = trimmed,
                today = today,
                cyclesOut = parsedCycles,
                logsOut = parsedLogs,
                intimacyOut = parsedIntimacy,
                warningsOut = warnings,
            )
        } else {
            throw IllegalArgumentException(
                "Formato não reconhecido. Selecione um JSON exportado do Flo ou CSV válido.",
            )
        }

        val allImportedDates = buildSet {
            parsedCycles.forEach { add(it.startDate) }
            parsedLogs.forEach { add(it.date) }
        }
        val existingAll = existingCycleDates + existingLogDates
        val conflicts = allImportedDates.filter { it in existingAll }.sorted()

        val preview = ImportPreviewSummary(
            sourceFormat = format,
            cyclesFound = parsedCycles.size,
            dailyLogsFound = parsedLogs.size,
            intimacyEventsFound = parsedIntimacy.size,
            conflictingDates = conflicts,
            warnings = warnings,
        )

        return ParsedImportBundle(
            sourceFormat = format,
            cycles = parsedCycles.sortedBy { it.startDate },
            dailyLogs = parsedLogs.sortedBy { it.date },
            intimacyEvents = parsedIntimacy.sortedBy { it.date },
            preview = preview,
        )
    }

    fun commitImport(
        ownerId: String,
        bundle: ParsedImportBundle,
        policy: ImportMergePolicy,
        repo: CycleAndDiaryRepository,
        existingCycleDates: Set<LocalDate>,
        existingLogDates: Set<LocalDate>,
        referenceDate: LocalDate,
        nowIso: String,
        onIntimacyImported: (ImportedIntimacyEntry) -> Unit = {},
    ): ImportExecutionResult {
        val result = repo.runAtomically {
            var importedCycles = 0
            var importedLogs = 0
            var importedIntimacy = 0
            var skipped = 0

            bundle.cycles.forEach { cycle ->
                if (policy == ImportMergePolicy.SKIP_EXISTING && cycle.startDate in existingCycleDates) {
                    skipped++
                } else {
                    val importId = deterministicId(ownerId, bundle.sourceFormat.name, "cycle", cycle.startDate)
                    // OVERWRITE reaproveita o id do registro existente para não duplicar a data.
                    val id = repo.findCycleIdByStart(ownerId, cycle.startDate) ?: importId
                    repo.logOrUpdateCycle(
                        ownerId = ownerId,
                        cycleId = id,
                        startDate = cycle.startDate,
                        endDate = cycle.endDate,
                        flowLevel = FlowLevel.MEDIO,
                        referenceDate = referenceDate,
                        mutationId = "mut-$importId",
                        nowIso = nowIso,
                    )
                    importedCycles++
                }
            }

            bundle.dailyLogs.forEach { log ->
                if (policy == ImportMergePolicy.SKIP_EXISTING && log.date in existingLogDates) {
                    skipped++
                } else {
                    val importId = deterministicId(ownerId, bundle.sourceFormat.name, "log", log.date)
                    val id = repo.getDailyLog(ownerId, log.date)?.id ?: importId
                    repo.saveDailyLog(
                        ownerId = ownerId,
                        entry = log.copy(id = id),
                        mutationId = "mut-$importId",
                        nowIso = nowIso,
                    )
                    importedLogs++
                }
            }

            bundle.intimacyEvents.forEach { ev ->
                onIntimacyImported(ev)
                importedIntimacy++
            }

            repo.recordImportBatch(
                batchId = "batch-${Random.nextLong().toULong().toString(16)}",
                ownerId = ownerId,
                sourceFormat = bundle.sourceFormat.name,
                importedAtIso = nowIso,
                cyclesCount = importedCycles,
                logsCount = importedLogs,
            )

            ImportExecutionResult(
                importedCycles = importedCycles,
                importedLogs = importedLogs,
                importedIntimacy = importedIntimacy,
                skippedDates = skipped,
            )
        }
        return result.copy(prediction = repo.recalculatePrediction(ownerId, referenceDate))
    }

    private val recognizedJsonKeys = setOf("cycles", "periods", "point_events", "daily_events", "days", "logs", "data")

    private fun detectJsonFormat(fileName: String, trimmed: String): ImportSourceFormat {
        val obj = runCatching { json.parseToJsonElement(trimmed) as? JsonObject }.getOrNull()
            ?: throw IllegalArgumentException("Formato não reconhecido. Selecione um JSON exportado do Flo ou CSV válido.")
        if (obj.keys.none { it in recognizedJsonKeys }) {
            throw IllegalArgumentException("Formato não reconhecido. Selecione um JSON exportado do Flo ou CSV válido.")
        }
        val isClue = fileName.lowercase().contains("clue") ||
            (obj["data"] is JsonArray && obj.keys.none { it == "cycles" || it == "point_events" })
        return if (isClue) ImportSourceFormat.CLUE_JSON else ImportSourceFormat.FLO_JSON
    }

    private fun detectCsvFormat(trimmed: String): ImportSourceFormat {
        val header = trimmed.lineSequence().first().lowercase()
        return if ("startdate" in header || "hkcategoryvaluemenstrualflow" in trimmed.lowercase()) {
            ImportSourceFormat.APPLE_HEALTH_CSV
        } else {
            ImportSourceFormat.GENERIC_CSV
        }
    }

    private fun parseFloJson(
        format: ImportSourceFormat,
        ownerId: String,
        trimmed: String,
        today: LocalDate,
        cyclesOut: MutableList<CycleRecord>,
        logsOut: MutableList<DailyLogEntry>,
        intimacyOut: MutableList<ImportedIntimacyEntry>,
        warningsOut: MutableList<String>,
    ) {
        val root = runCatching { json.parseToJsonElement(trimmed) }.getOrElse {
            throw IllegalArgumentException("JSON inválido: ${it.message}")
        }
        val obj = root as? JsonObject
            ?: throw IllegalArgumentException("JSON do Flo deve ser um objeto raiz.")

        // 1) Array explícito `cycles` (ex.: [{start_date, end_date, flow}])
        val cyclesArr = (obj["cycles"] ?: obj["periods"]) as? JsonArray
        cyclesArr?.forEach { elem ->
            val cObj = elem as? JsonObject ?: return@forEach
            val startRaw = cObj.str("start_date") ?: cObj.str("period_start_date") ?: cObj.str("start")
            val endRaw = cObj.str("end_date") ?: cObj.str("period_end_date") ?: cObj.str("end")
            val start = startRaw?.let(::parseDateOrNull)
            if (start == null) {
                warningsOut += "Ciclo ignorado por data inválida: $startRaw"
                return@forEach
            }
            if (start > today) {
                warningsOut += "Data futura ignorada: $start"
                return@forEach
            }
            val end = endRaw?.let(::parseDateOrNull)?.takeIf { it >= start && it <= today }
            cyclesOut += CycleRecord(
                startDate = start,
                endDate = end,
            )
        }

        // 2) Eventos diários (`point_events`, `daily_events`, `days`, `logs`)
        val eventsArr = (obj["point_events"] ?: obj["daily_events"] ?: obj["days"] ?: obj["logs"] ?: obj["data"]) as? JsonArray
        val periodDaysFromEvents = mutableListOf<Pair<LocalDate, FlowLevel>>()

        eventsArr?.forEach { elem ->
            val eObj = elem as? JsonObject ?: return@forEach
            val dateRaw = eObj.str("date") ?: eObj.str("day")
            val date = dateRaw?.let(::parseDateOrNull)
            if (date == null) {
                warningsOut += "Evento ignorado por data inválida: $dateRaw"
                return@forEach
            }
            if (date > today) {
                warningsOut += "Data futura ignorada: $date"
                return@forEach
            }

            // Fluxo menstrual no evento diário
            val flowStr = eObj.str("flow") ?: eObj.str("period") ?: eObj.str("bleeding")
            val isPeriodBool = (eObj["period"] as? JsonPrimitive)?.booleanOrNull == true
            val mappedFlow = ExternalTaxonomyMapper.mapFlow(flowStr)
                ?: if (isPeriodBool) FlowLevel.MEDIO else null
            if (mappedFlow != null) {
                periodDaysFromEvents += date to mappedFlow
            }

            // Humor e sintomas
            val rawMoods = eObj.stringList("moods") + eObj.stringList("mood")
            val rawSymptoms = eObj.stringList("symptoms") + eObj.stringList("sensations") + eObj.stringList("pain")
            val mappedMoods = rawMoods.mapNotNull { ExternalTaxonomyMapper.mapMood(it) }.distinct()
            val mappedSymptoms = rawSymptoms.mapNotNull { ExternalTaxonomyMapper.mapSymptom(it) }.distinct()
            val desire = ExternalTaxonomyMapper.mapDesire(eObj.str("desire") ?: eObj.str("libido"))
                ?: if ("safada" in mappedSymptoms || "safada" in mappedMoods) DesireLevel.ALTO else null

            if (mappedMoods.isNotEmpty() || mappedSymptoms.isNotEmpty() || desire != null) {
                logsOut += DailyLogEntry(
                    id = deterministicId(ownerId, format.name, "log", date),
                    date = date,
                    moods = mappedMoods,
                    moodIntensity = 3,
                    pains = emptyMap(),
                    sensations = mappedSymptoms,
                    desire = desire,
                    wishes = emptyList(),
                )
            }

            // Intimidade / sexo / orgasmos
            val sexFlag = (eObj["sex"] as? JsonPrimitive)?.booleanOrNull == true ||
                eObj.str("sex")?.lowercase() in setOf("true", "yes", "sim", "1", "protected", "unprotected")
            val orgasms = (eObj["orgasms"] as? JsonPrimitive)?.intOrNull
                ?: (eObj["orgasm_count"] as? JsonPrimitive)?.intOrNull
                ?: if (sexFlag) 1 else 0
            if (sexFlag || orgasms > 0) {
                intimacyOut += ImportedIntimacyEntry(date = date, orgasmCount = orgasms.coerceAtLeast(1))
            }
        }

        // Agrupa dias consecutivos de fluxo (<= 2 dias de intervalo) caso não tenham vindo em `cycles`
        if (periodDaysFromEvents.isNotEmpty()) {
            val existingStarts = cyclesOut.map { it.startDate }.toSet()
            groupConsecutivePeriodDays(ownerId, format, periodDaysFromEvents)
                .filter { it.startDate !in existingStarts }
                .forEach { cyclesOut += it }
        }
    }

    private fun parseGenericCsv(
        format: ImportSourceFormat,
        ownerId: String,
        trimmed: String,
        today: LocalDate,
        cyclesOut: MutableList<CycleRecord>,
        logsOut: MutableList<DailyLogEntry>,
        intimacyOut: MutableList<ImportedIntimacyEntry>,
        warningsOut: MutableList<String>,
    ) {
        val lines = trimmed.lines().filter { it.isNotBlank() }
        val headers = lines.first().split(",").map { it.trim().lowercase() }
        val dateIdx = headers.indexOfFirst { it == "date" || it == "data" || it == "startdate" }
        if (dateIdx < 0) {
            throw IllegalArgumentException("CSV sem coluna 'date'.")
        }
        val flowIdx = headers.indexOfFirst { it == "flow" || it == "fluxo" || it == "value" }
        val moodsIdx = headers.indexOfFirst { it == "moods" || it == "mood" || it == "humor" }
        val symIdx = headers.indexOfFirst { it == "symptoms" || it == "sintomas" }
        val desireIdx = headers.indexOfFirst { it == "desire" || it == "libido" }
        val sexIdx = headers.indexOfFirst { it == "sex" || it == "sexo" }
        val orgIdx = headers.indexOfFirst { it == "orgasms" || it == "orgasmos" }

        val periodDays = mutableListOf<Pair<LocalDate, FlowLevel>>()

        lines.drop(1).forEach { line ->
            val cols = line.split(",").map { it.trim() }
            val date = cols.getOrNull(dateIdx)?.let(::parseDateOrNull)
            if (date == null) {
                warningsOut += "Linha ignorada por data inválida: $line"
                return@forEach
            }
            if (date > today) {
                warningsOut += "Data futura ignorada: $date"
                return@forEach
            }

            if (flowIdx >= 0) {
                ExternalTaxonomyMapper.mapFlow(cols.getOrNull(flowIdx))?.let {
                    periodDays += date to it
                }
            }

            val moods = if (moodsIdx >= 0) {
                cols.getOrNull(moodsIdx).orEmpty().split(";", "|").mapNotNull(ExternalTaxonomyMapper::mapMood).distinct()
            } else {
                emptyList()
            }
            val syms = if (symIdx >= 0) {
                cols.getOrNull(symIdx).orEmpty().split(";", "|").mapNotNull(ExternalTaxonomyMapper::mapSymptom).distinct()
            } else {
                emptyList()
            }
            val desire = if (desireIdx >= 0) {
                ExternalTaxonomyMapper.mapDesire(cols.getOrNull(desireIdx))
            } else {
                null
            } ?: if ("safada" in syms || "safada" in moods) DesireLevel.ALTO else null

            if (moods.isNotEmpty() || syms.isNotEmpty() || desire != null) {
                logsOut += DailyLogEntry(
                    id = deterministicId(ownerId, format.name, "log", date),
                    date = date,
                    moods = moods,
                    moodIntensity = 3,
                    pains = emptyMap(),
                    sensations = syms,
                    desire = desire,
                    wishes = emptyList(),
                )
            }

            val sexVal = if (sexIdx >= 0) cols.getOrNull(sexIdx)?.lowercase() else null
            val orgVal = if (orgIdx >= 0) cols.getOrNull(orgIdx)?.toIntOrNull() ?: 0 else 0
            if (sexVal in setOf("1", "true", "yes", "sim") || orgVal > 0) {
                intimacyOut += ImportedIntimacyEntry(date = date, orgasmCount = orgVal.coerceAtLeast(1))
            }
        }

        if (periodDays.isNotEmpty()) {
            cyclesOut += groupConsecutivePeriodDays(ownerId, format, periodDays)
        }
    }

    private fun groupConsecutivePeriodDays(
        ownerId: String,
        format: ImportSourceFormat,
        days: List<Pair<LocalDate, FlowLevel>>,
    ): List<CycleRecord> {
        val sorted = days.sortedBy { it.first }.distinctBy { it.first }
        if (sorted.isEmpty()) return emptyList()
        val result = mutableListOf<CycleRecord>()
        var start = sorted.first().first
        var end = start
        var flow = sorted.first().second

        for (i in 1 until sorted.size) {
            val (d, f) = sorted[i]
            if (end.daysUntil(d) <= 2) {
                end = d
                if (f == FlowLevel.INTENSO) flow = f
            } else {
                result += CycleRecord(
                    startDate = start,
                    endDate = if (end == start) start.plus(4, DateTimeUnit.DAY) else end,
                )
                start = d
                end = d
                flow = f
            }
        }
        result += CycleRecord(
            startDate = start,
            endDate = if (end == start) start.plus(4, DateTimeUnit.DAY) else end,
        )
        return result
    }

    private fun deterministicId(ownerId: String, source: String, kind: String, date: LocalDate): String =
        "imp-${ownerId.take(12)}-${source.lowercase()}-$kind-$date"

    private fun parseDateOrNull(raw: String): LocalDate? =
        runCatching { LocalDate.parse(raw.trim().take(10)) }.getOrNull()

    private fun JsonObject.str(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull

    private fun JsonObject.stringList(key: String): List<String> = when (val el: JsonElement? = this[key]) {
        is JsonArray -> el.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
        is JsonPrimitive -> el.contentOrNull?.split(",", ";")?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()
        else -> emptyList()
    }
}
