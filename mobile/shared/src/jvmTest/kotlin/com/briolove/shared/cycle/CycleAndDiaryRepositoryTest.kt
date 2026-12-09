package com.briolove.shared.cycle

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.briolove.shared.db.BrioDatabase
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull

class CycleAndDiaryRepositoryTest {

    private fun createInMemoryRepo(): Pair<BrioDatabase, CycleAndDiaryRepository> {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        BrioDatabase.Schema.create(driver)
        val db = BrioDatabase(driver)
        return db to CycleAndDiaryRepository(db)
    }

    @Test
    fun acT303_logAndRetroactiveEditRecalculatesPredictionsAndEnqueuesOutbox() {
        val (db, repo) = createInMemoryRepo()
        val ownerId = "00000000-0000-4000-8000-000000000001"
        val refDate = LocalDate(2026, 12, 8)

        // Registra 2 ciclos de 28 dias (03/11 -> 01/12)
        repo.logOrUpdateCycle(
            ownerId = ownerId,
            cycleId = "cycle-1",
            startDate = LocalDate(2026, 11, 3),
            endDate = LocalDate(2026, 11, 7),
            flowLevel = FlowLevel.MEDIO,
            referenceDate = refDate,
            mutationId = "mut-1",
            nowIso = "2026-12-08T10:00:00Z",
        )
        val initialPrediction = repo.logOrUpdateCycle(
            ownerId = ownerId,
            cycleId = "cycle-2",
            startDate = LocalDate(2026, 12, 1),
            endDate = LocalDate(2026, 12, 5),
            flowLevel = FlowLevel.INTENSO,
            referenceDate = refDate,
            mutationId = "mut-2",
            nowIso = "2026-12-08T10:01:00Z",
        )
        assertEquals(28, initialPrediction.medianCycleLengthDays)
        assertEquals(LocalDate(2026, 12, 29), initialPrediction.nextMenstruationDate)

        // RF07: Editar data passada (cycle-1 muda de 03/11 para 01/11 -> ciclo de 30 dias)
        val recalculated = repo.logOrUpdateCycle(
            ownerId = ownerId,
            cycleId = "cycle-1",
            startDate = LocalDate(2026, 11, 1),
            endDate = LocalDate(2026, 11, 5),
            flowLevel = FlowLevel.MEDIO,
            referenceDate = refDate,
            mutationId = "mut-3",
            nowIso = "2026-12-08T10:02:00Z",
        )
        assertEquals(30, recalculated.medianCycleLengthDays)
        assertEquals(LocalDate(2026, 12, 31), recalculated.nextMenstruationDate)

        // CA04: Cada mutação offline enfileirada no outbox sem duplicação
        val outbox = db.brioDatabaseQueries.selectPendingSyncMutations().executeAsList()
        assertEquals(3, outbox.size)
        assertEquals(listOf("mut-1", "mut-2", "mut-3"), outbox.map { it.mutation_id })
    }

    @Test
    fun acT304_dailyLogValidatesBoundsPrivateNoteDefaultsFalseAndEnqueuesOutbox() {
        val (db, repo) = createInMemoryRepo()
        val ownerId = "00000000-0000-4000-8000-000000000001"
        val date = LocalDate(2026, 12, 8)

        // EC-T3-02: Humor fora de 1..5 e dor fora de 0..10 devem falhar sem tocar o banco
        assertFailsWith<IllegalArgumentException> {
            repo.saveDailyLog(
                ownerId = ownerId,
                entry = DailyLogEntry(
                    id = "log-bad-mood",
                    date = date,
                    moods = listOf("sensivel"),
                    moodIntensity = 6,
                ),
                mutationId = "mut-bad-1",
                nowIso = "2026-12-08T11:00:00Z",
            )
        }
        assertFailsWith<IllegalArgumentException> {
            repo.saveDailyLog(
                ownerId = ownerId,
                entry = DailyLogEntry(
                    id = "log-bad-pain",
                    date = date,
                    pains = mapOf("colica" to 11),
                ),
                mutationId = "mut-bad-2",
                nowIso = "2026-12-08T11:00:00Z",
            )
        }
        assertEquals(0, db.brioDatabaseQueries.selectPendingSyncMutations().executeAsList().size)

        // US03: Registro diário válido em poucos toques
        repo.saveDailyLog(
            ownerId = ownerId,
            entry = DailyLogEntry(
                id = "log-1",
                date = date,
                moods = listOf("sensivel", "calma"),
                moodIntensity = 4,
                pains = mapOf("colica" to 6, "lombar" to 4),
                sensations = listOf("inchaco", "cansaco"),
                desire = DesireLevel.BAIXO,
                wishes = listOf("carinho", "descanso"),
            ),
            mutationId = "mut-log-1",
            nowIso = "2026-12-08T11:05:00Z",
        )

        val storedLog = repo.getDailyLog(ownerId, date)
        assertNotNull(storedLog)
        assertEquals(4, storedLog.moodIntensity)
        assertEquals(6, storedLog.pains["colica"])
        assertEquals(listOf("carinho", "descanso"), storedLog.wishes)

        // RF12: Nota livre privada por padrão (compartilhada = false)
        val note = repo.savePrivateNote(
            ownerId = ownerId,
            noteId = "note-1",
            date = date,
            text = "Dia puxado no trabalho, preciso descansar cedo.",
            mutationId = "mut-note-1",
            nowIso = "2026-12-08T11:06:00Z",
        )
        assertFalse(note.shared)

        val outbox = db.brioDatabaseQueries.selectPendingSyncMutations().executeAsList()
        assertEquals(2, outbox.size)
        assertEquals(listOf("mut-log-1", "mut-note-1"), outbox.map { it.mutation_id })
    }
}
