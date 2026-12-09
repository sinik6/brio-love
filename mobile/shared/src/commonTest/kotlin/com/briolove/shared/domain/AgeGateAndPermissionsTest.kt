package com.briolove.shared.domain

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AgeGateAndPermissionsTest {
    private val refDate = LocalDate(2026, 12, 8)

    @Test
    fun acceptsExact18thBirthday() {
        assertTrue(AgeGate.isAdult(LocalDate(2008, 12, 8), refDate))
    }

    @Test
    fun rejectsOneDayBefore18thBirthday() {
        assertFalse(AgeGate.isAdult(LocalDate(2008, 12, 9), refDate))
    }

    @Test
    fun rejectsFutureBirthDate() {
        assertNull(AgeGate.calculateAgeYears(LocalDate(2027, 1, 1), refDate))
        assertFalse(AgeGate.isAdult(LocalDate(2027, 1, 1), refDate))
    }

    @Test
    fun handlesLeapDayFeb29() {
        val birth = LocalDate(2008, 2, 29)
        assertFalse(AgeGate.isAdult(birth, LocalDate(2026, 2, 28)))
        assertTrue(AgeGate.isAdult(birth, LocalDate(2026, 3, 1)))
    }

    @Test
    fun defaultSharePermissionsAreAllDisabled() {
        val defaults = ShareCategory.defaultPermissions()
        assertEquals(6, defaults.size)
        assertTrue(defaults.values.all { !it })
    }
}
