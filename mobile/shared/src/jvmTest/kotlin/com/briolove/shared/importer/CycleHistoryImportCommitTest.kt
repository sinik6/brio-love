package com.briolove.shared.importer

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.briolove.shared.cycle.CycleAndDiaryRepository
import com.briolove.shared.cycle.DailyLogEntry
import com.briolove.shared.db.BrioDatabase
import com.briolove.shared.prediction.CycleRecord
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** T11 AC-03 (merge policy + idempotência), atomicidade (RN2), auditoria import_batches e AC-05 via repositório. */
class CycleHistoryImportCommitTest {

    private val owner = "00000000-0000-4000-8000-0000000000aa"
    private val today = LocalDate(2026, 12, 10)
    private val now = "2026-12-10T10:00:00Z"

    private fun newDb(): Pair<BrioDatabase, CycleAndDiaryRepository> {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        BrioDatabase.Schema.create(driver)
        val db = BrioDatabase(driver)
        return db to CycleAndDiaryRepository(db)
    }

    private val csv = """
        date,flow,moods,symptoms,desire,sex,orgasms
        2026-12-01,medium,,,,,
        2026-12-02,medium,happy,cramps,high,true,2
        2026-12-03,light,calm,,,,
    """.trimIndent()

    private fun logsOn(db: BrioDatabase, date: LocalDate) =
        db.brioDatabaseQueries.selectDailyLogsByOwnerAndDate(owner, date.toString()).executeAsList()

    private fun manualLog(repo: CycleAndDiaryRepository) = repo.saveDailyLog(
        ownerId = owner,
        entry = DailyLogEntry(
            id = "manual-log-1202",
            date = LocalDate(2026, 12, 2),
            moods = listOf("triste"),
            moodIntensity = 2,
            pains = emptyMap(),
            sensations = emptyList(),
            desire = null,
            wishes = emptyList(),
        ),
        mutationId = "mut-manual-1202",
        nowIso = now,
    )

    @Test
    fun ac03_skipExistingPreservesManualAndReimportCreatesNoDuplicates() {
        val (db, repo) = newDb()
        manualLog(repo)
        val existingLogs = setOf(LocalDate(2026, 12, 2))

        val bundle = CycleHistoryImporter.parseAndPreview(owner, "h.csv", csv, emptySet(), existingLogs, today)
        assertEquals(listOf(LocalDate(2026, 12, 2)), bundle.preview.conflictingDates)

        val first = CycleHistoryImporter.commitImport(
            owner, bundle, ImportMergePolicy.SKIP_EXISTING, repo, emptySet(), existingLogs, today, now,
        )
        assertTrue(first.skippedDates >= 1)
        assertEquals(listOf("triste"), repo.getDailyLog(owner, LocalDate(2026, 12, 2))!!.moods)

        val outboxAfterFirst = db.brioDatabaseQueries.selectPendingSyncMutations().executeAsList().size
        CycleHistoryImporter.commitImport(
            owner, bundle, ImportMergePolicy.SKIP_EXISTING, repo, emptySet(), existingLogs, today, now,
        )
        assertEquals(1, logsOn(db, LocalDate(2026, 12, 2)).size)
        assertEquals(1, logsOn(db, LocalDate(2026, 12, 3)).size)
        assertEquals(1, db.brioDatabaseQueries.selectActiveCyclesByOwner(owner).executeAsList().size)
        assertEquals(outboxAfterFirst, db.brioDatabaseQueries.selectPendingSyncMutations().executeAsList().size)
        assertEquals(2L, db.brioDatabaseQueries.countImportBatchesByOwner(owner).executeAsOne())
    }

    @Test
    fun ac03_overwriteReplacesManualRowInPlaceWithoutDuplicate() {
        val (db, repo) = newDb()
        manualLog(repo)
        val existingLogs = setOf(LocalDate(2026, 12, 2))
        val bundle = CycleHistoryImporter.parseAndPreview(owner, "h.csv", csv, emptySet(), existingLogs, today)

        val res = CycleHistoryImporter.commitImport(
            owner, bundle, ImportMergePolicy.OVERWRITE_EXISTING, repo, emptySet(), existingLogs, today, now,
        )
        assertEquals(0, res.skippedDates)
        val rows = logsOn(db, LocalDate(2026, 12, 2))
        assertEquals(1, rows.size)
        assertEquals("manual-log-1202", rows.single().id)
        assertEquals(listOf("feliz"), repo.getDailyLog(owner, LocalDate(2026, 12, 2))!!.moods)
    }

    @Test
    fun commitIsAtomicOnFailure() {
        val (db, repo) = newDb()
        val bad = ParsedImportBundle(
            sourceFormat = ImportSourceFormat.GENERIC_CSV,
            cycles = listOf(
                CycleRecord(LocalDate(2026, 10, 1), LocalDate(2026, 10, 5)),
                CycleRecord(LocalDate(2026, 11, 5), LocalDate(2026, 11, 1)), // fim < início
            ),
            dailyLogs = emptyList(),
            intimacyEvents = emptyList(),
            preview = ImportPreviewSummary(ImportSourceFormat.GENERIC_CSV, 2, 0, 0, emptyList(), emptyList()),
        )
        assertFailsWith<IllegalArgumentException> {
            CycleHistoryImporter.commitImport(
                owner, bad, ImportMergePolicy.SKIP_EXISTING, repo, emptySet(), emptySet(), today, now,
            )
        }
        assertEquals(0, db.brioDatabaseQueries.selectActiveCyclesByOwner(owner).executeAsList().size)
        assertEquals(0, db.brioDatabaseQueries.selectPendingSyncMutations().executeAsList().size)
        assertEquals(0L, db.brioDatabaseQueries.countImportBatchesByOwner(owner).executeAsOne())
    }

    @Test
    fun ac05_commitRecalculatesPredictionTo31Days() {
        val (_, repo) = newDb()
        val starts = listOf("2026-06-01", "2026-07-02", "2026-08-02", "2026-09-02", "2026-10-03", "2026-11-03")
        val json = starts.joinToString(prefix = "{\"cycles\":[", postfix = "]}") { "{\"start_date\":\"$it\"}" }
        val bundle = CycleHistoryImporter.parseAndPreview(owner, "flo.json", json, emptySet(), emptySet(), today)
        val res = CycleHistoryImporter.commitImport(
            owner, bundle, ImportMergePolicy.SKIP_EXISTING, repo, emptySet(), emptySet(), today, now,
        )
        assertEquals(6, res.importedCycles)
        assertEquals(31, res.prediction?.medianCycleLengthDays)
    }
}
