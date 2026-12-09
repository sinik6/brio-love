package com.briolove.shared.domain

import kotlinx.datetime.LocalDate

/**
 * Verificação de maioridade (18+) — Constituição Regra 6 e RF01.
 */
object AgeGate {
    const val MINIMUM_AGE_YEARS: Int = 18

    fun calculateAgeYears(birthDate: LocalDate, referenceDate: LocalDate): Int? {
        if (birthDate > referenceDate) return null

        var age = referenceDate.year - birthDate.year
        val hadBirthdayThisYear =
            referenceDate.monthNumber > birthDate.monthNumber ||
                (referenceDate.monthNumber == birthDate.monthNumber &&
                    referenceDate.dayOfMonth >= birthDate.dayOfMonth)

        if (!hadBirthdayThisYear) {
            age -= 1
        }
        return age
    }

    fun isAdult(birthDate: LocalDate, referenceDate: LocalDate): Boolean {
        val age = calculateAgeYears(birthDate, referenceDate) ?: return false
        return age >= MINIMUM_AGE_YEARS
    }
}
