package com.briolove.shared.cycle

import com.briolove.shared.db.BrioDatabase
import com.briolove.shared.prediction.ContraceptiveRecord
import com.briolove.shared.prediction.CyclePredictionResult
import com.briolove.shared.prediction.CyclePredictor
import com.briolove.shared.prediction.CycleRecord
import kotlinx.datetime.LocalDate
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Repositório transacional offline-first da Fase T3.
 * Toda mutação persiste no banco local SQLDelight e enfileira uma operação idempotente em local_sync_outbox (CA04).
 */
class CycleAndDiaryRepository(
    private val db: BrioDatabase,
    private val json: Json = Json { encodeDefaults = true },
) {
    private val queries = db.brioDatabaseQueries

    fun logOrUpdateCycle(
        ownerId: String,
        cycleId: String,
        startDate: LocalDate,
        endDate: LocalDate? = null,
        flowLevel: FlowLevel? = null,
        color: String? = null,
        clots: Boolean? = null,
        referenceDate: LocalDate,
        mutationId: String,
        nowIso: String,
    ): CyclePredictionResult {
        if (endDate != null && endDate < startDate) {
            throw IllegalArgumentException("Data de fim do ciclo não pode ser anterior ao início.")
        }

        val payload = json.encodeToString(
            mapOf(
                "id" to cycleId,
                "owner_id" to ownerId,
                "inicio" to startDate.toString(),
                "fim" to (endDate?.toString() ?: ""),
                "fluxo_medio" to (flowLevel?.dbValue ?: ""),
            ),
        )

        db.transaction {
            queries.upsertCycle(
                id = cycleId,
                owner_id = ownerId,
                inicio = startDate.toString(),
                fim = endDate?.toString(),
                fluxo_medio = flowLevel?.dbValue,
                cor = color,
                coagulos = clots?.let { if (it) 1L else 0L },
                created_at = nowIso,
                updated_at = nowIso,
            )
            queries.enqueueSyncMutation(
                mutation_id = mutationId,
                entity = "cycles",
                entity_id = cycleId,
                operation = "upsert",
                payload_json = payload,
                client_updated_at = nowIso,
            )
        }

        return recalculatePrediction(ownerId = ownerId, referenceDate = referenceDate)
    }

    /** Executa [block] numa única transação (aninhamentos internos se juntam a ela); rollback total em exceção. */
    fun <T> runAtomically(block: () -> T): T = db.transactionWithResult { block() }

    fun findCycleIdByStart(ownerId: String, startDate: LocalDate): String? =
        queries.selectCycleIdByOwnerAndStart(ownerId, startDate.toString()).executeAsOneOrNull()

    fun recordImportBatch(
        batchId: String,
        ownerId: String,
        sourceFormat: String,
        importedAtIso: String,
        cyclesCount: Int,
        logsCount: Int,
    ) {
        queries.insertImportBatch(batchId, ownerId, sourceFormat, importedAtIso, cyclesCount.toLong(), logsCount.toLong())
    }

    fun recalculatePrediction(
        ownerId: String,
        referenceDate: LocalDate,
    ): CyclePredictionResult {
        val cycles = queries.selectActiveCyclesByOwner(ownerId).executeAsList().map { row ->
            CycleRecord(
                startDate = LocalDate.parse(row.inicio),
                endDate = row.fim?.let(LocalDate::parse),
            )
        }
        val contraceptives = queries.selectActiveContraceptivesByOwner(ownerId).executeAsList().map { row ->
            ContraceptiveRecord(
                type = row.tipo,
                suppressesOvulation = row.suprime_ovulacao != 0L,
                startDate = LocalDate.parse(row.inicio),
                endDate = row.fim?.let(LocalDate::parse),
            )
        }

        return CyclePredictor.predict(
            cycles = cycles,
            referenceDate = referenceDate,
            contraceptives = contraceptives,
        )
    }

    fun saveDailyLog(
        ownerId: String,
        entry: DailyLogEntry,
        mutationId: String,
        nowIso: String,
    ): DailyLogEntry {
        entry.validate()

        val payload = json.encodeToString(entry)
        db.transaction {
            queries.upsertDailyLog(
                id = entry.id,
                owner_id = ownerId,
                data_ = entry.date.toString(),
                humor_json = json.encodeToString(entry.moods),
                humor_intensidade = entry.moodIntensity?.toLong(),
                dores_json = json.encodeToString(entry.pains),
                sensacoes_json = json.encodeToString(entry.sensations),
                desejo = entry.desire?.dbValue,
                vontades_json = json.encodeToString(entry.wishes),
                temp_basal = entry.basalTempCelsius,
                teste_lh = entry.lhTest?.dbValue,
                peso_kg = entry.weightKg,
                medicamentos_json = json.encodeToString(entry.medications),
                created_at = nowIso,
                updated_at = nowIso,
            )
            queries.enqueueSyncMutation(
                mutation_id = mutationId,
                entity = "daily_logs",
                entity_id = entry.id,
                operation = "upsert",
                payload_json = payload,
                client_updated_at = nowIso,
            )
        }

        return entry
    }

    fun getDailyLog(ownerId: String, date: LocalDate): DailyLogEntry? {
        val row = queries.selectDailyLogByOwnerAndDate(ownerId, date.toString()).executeAsOneOrNull()
            ?: return null

        return DailyLogEntry(
            id = row.id,
            date = LocalDate.parse(row.data_),
            moods = json.decodeFromString(row.humor_json),
            moodIntensity = row.humor_intensidade?.toInt(),
            pains = json.decodeFromString(row.dores_json),
            sensations = json.decodeFromString(row.sensacoes_json),
            desire = DesireLevel.fromDb(row.desejo),
            wishes = json.decodeFromString(row.vontades_json),
            basalTempCelsius = row.temp_basal,
            lhTest = LhTestResult.fromDb(row.teste_lh),
            weightKg = row.peso_kg,
            medications = json.decodeFromString(row.medicamentos_json),
        )
    }

    /** RF12: Notas livres são privadas por padrão (`shared = false`). */
    fun savePrivateNote(
        ownerId: String,
        noteId: String,
        date: LocalDate,
        text: String,
        shared: Boolean = false,
        mutationId: String,
        nowIso: String,
    ): PrivateNoteEntry {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            throw IllegalArgumentException("Texto da nota não pode ser vazio.")
        }

        val entry = PrivateNoteEntry(
            id = noteId,
            date = date,
            text = trimmed,
            shared = shared,
        )
        val payload = json.encodeToString(entry)

        db.transaction {
            queries.insertPrivateNote(
                id = noteId,
                owner_id = ownerId,
                data_ = date.toString(),
                texto = trimmed,
                compartilhada = if (shared) 1L else 0L,
                created_at = nowIso,
                updated_at = nowIso,
            )
            queries.enqueueSyncMutation(
                mutation_id = mutationId,
                entity = "private_notes",
                entity_id = noteId,
                operation = "upsert",
                payload_json = payload,
                client_updated_at = nowIso,
            )
        }

        return entry
    }
}
