package com.briolove.shared.importer

import com.briolove.shared.cycle.DesireLevel
import com.briolove.shared.prediction.CyclePredictor
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CycleHistoryImporterTest {

    private val today = LocalDate(2026, 12, 10)

    @Test
    fun ac01_detectsFloJsonAndGroupsConsecutivePeriodDays() {
        val floJson = """
            {
              "cycles": [
                {"start_date": "2026-09-01", "end_date": "2026-09-05", "flow": "medium"},
                {"start_date": "2026-10-02", "end_date": "2026-10-06", "flow": "heavy"}
              ],
              "point_events": [
                {"date": "2026-11-02", "period": "medium", "moods": ["sensitive"], "symptoms": ["cramps"]},
                {"date": "2026-11-03", "period": "light", "moods": ["calm"]},
                {"date": "2026-11-16", "symptoms": ["horny"], "sex": true, "orgasms": 3},
                {"date": "2027-01-05", "period": "medium"}
              ]
            }
        """.trimIndent()

        val bundle = CycleHistoryImporter.parseAndPreview(
            ownerId = "owner-1",
            fileName = "flo_export.json",
            rawContent = floJson,
            existingCycleDates = setOf(LocalDate(2026, 10, 2)),
            existingLogDates = emptySet(),
            today = today,
        )

        assertEquals(ImportSourceFormat.FLO_JSON, bundle.preview.sourceFormat)
        assertEquals(3, bundle.preview.cyclesFound)
        assertEquals(3, bundle.preview.dailyLogsFound)
        assertEquals(1, bundle.preview.intimacyEventsFound)
        assertEquals(listOf(LocalDate(2026, 10, 2)), bundle.preview.conflictingDates)
        assertTrue(bundle.preview.warnings.any { "2027-01-05" in it })
    }

    @Test
    fun ac02_mapsExternalTaxonomyForCsvAndFlo() {
        val csv = """
            date,flow,moods,symptoms,desire,sex,orgasms
            2026-11-14,,happy,cramps;bloating;horny,high,true,3
        """.trimIndent()

        val bundle = CycleHistoryImporter.parseAndPreview(
            ownerId = "owner-1",
            fileName = "history.csv",
            rawContent = csv,
            existingCycleDates = emptySet(),
            existingLogDates = emptySet(),
            today = today,
        )

        assertEquals(ImportSourceFormat.GENERIC_CSV, bundle.preview.sourceFormat)
        val log = bundle.dailyLogs.single()
        assertEquals(listOf("feliz"), log.moods)
        assertEquals(listOf("colica", "inchaco", "safada"), log.sensations)
        assertEquals(DesireLevel.ALTO, log.desire)
        assertEquals(3, bundle.intimacyEvents.single().orgasmCount)
    }

    @Test
    fun ac05_importedHistoricalCyclesRecalculatePredictionEngine() {
        val floJson = """
            {
              "cycles": [
                {"start_date": "2026-06-01", "end_date": "2026-06-05", "flow": "medium"},
                {"start_date": "2026-07-02", "end_date": "2026-07-06", "flow": "medium"},
                {"start_date": "2026-08-02", "end_date": "2026-08-06", "flow": "medium"},
                {"start_date": "2026-09-02", "end_date": "2026-09-06", "flow": "medium"},
                {"start_date": "2026-10-03", "end_date": "2026-10-07", "flow": "medium"},
                {"start_date": "2026-11-03", "end_date": "2026-11-07", "flow": "medium"}
              ]
            }
        """.trimIndent()

        val bundle = CycleHistoryImporter.parseAndPreview(
            ownerId = "owner-1",
            fileName = "flo_6m.json",
            rawContent = floJson,
            existingCycleDates = emptySet(),
            existingLogDates = emptySet(),
            today = today,
        )

        val prediction = CyclePredictor.predict(
            cycles = bundle.cycles,
            referenceDate = today,
        )

        assertEquals(31, prediction.medianCycleLengthDays)
    }
}
