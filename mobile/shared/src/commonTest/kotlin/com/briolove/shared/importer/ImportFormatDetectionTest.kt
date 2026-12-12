package com.briolove.shared.importer

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** T11: detecção de formato (Clue JSON, Apple Saúde CSV) e edge cases de rejeição. */
class ImportFormatDetectionTest {
    private val today = LocalDate(2026, 12, 10)

    private fun preview(name: String, content: String) =
        CycleHistoryImporter.parseAndPreview("o", name, content, emptySet(), emptySet(), today)

    @Test
    fun detectsClueJson() {
        val clue = """{"data":[{"day":"2026-11-02","period":"medium","pain":["cramps"]},{"day":"2026-11-03","period":"light"}]}"""
        val b = preview("ClueBackup.cluedata", clue)
        assertEquals(ImportSourceFormat.CLUE_JSON, b.sourceFormat)
        assertEquals(1, b.preview.cyclesFound)
        assertEquals(listOf("colica"), b.dailyLogs.single().sensations)
    }

    @Test
    fun detectsAppleHealthCsv() {
        val csv = """
            startDate,endDate,value
            2026-11-02,2026-11-02,HKCategoryValueMenstrualFlowMedium
            2026-11-03,2026-11-03,HKCategoryValueMenstrualFlowLight
        """.trimIndent()
        val b = preview("export.csv", csv)
        assertEquals(ImportSourceFormat.APPLE_HEALTH_CSV, b.sourceFormat)
        assertEquals(1, b.preview.cyclesFound)
    }

    @Test
    fun rejectsJsonWithoutRecognizedKeys() {
        assertFailsWith<IllegalArgumentException> { preview("x.json", """{"foo":1}""") }
    }

    @Test
    fun rejectsOversizedFile() {
        val big = "a".repeat(CycleHistoryImporter.MAX_IMPORT_BYTES + 1)
        assertFailsWith<IllegalArgumentException> { preview("big.csv", big) }
    }
}
