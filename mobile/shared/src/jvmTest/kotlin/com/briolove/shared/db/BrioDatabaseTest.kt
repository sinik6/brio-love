package com.briolove.shared.db

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.briolove.shared.domain.LgpdConsentPolicy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class BrioDatabaseTest {
    @Test
    fun persistsUserAndLgpdConsentInSqlDelightSchema() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        BrioDatabase.Schema.create(driver)
        val db = BrioDatabase(driver)
        val queries = db.brioDatabaseQueries

        val userId = "00000000-0000-4000-8000-000000000001"
        val nowIso = "2026-12-08T21:00:00Z"

        queries.insertUser(
            id = userId,
            nome = "Ana",
            email = "ana@example.com",
            nascimento = "1996-05-10",
            perfil = "titular",
            modo_discreto = 1L,
            created_at = nowIso,
            updated_at = nowIso,
        )

        val user = queries.selectActiveUser().executeAsOneOrNull()
        assertNotNull(user)
        assertEquals("titular", user.perfil)
        assertEquals(1L, user.modo_discreto)

        assertEquals(
            0L,
            queries.hasValidConsent(
                userId,
                LgpdConsentPolicy.CURRENT_VERSION,
                LgpdConsentPolicy.HEALTH_AND_SEXUAL_SCOPE,
            ).executeAsOne(),
        )

        queries.insertConsent(
            id = "00000000-0000-4000-8000-000000000002",
            user_id = userId,
            versao = LgpdConsentPolicy.CURRENT_VERSION,
            escopo = LgpdConsentPolicy.HEALTH_AND_SEXUAL_SCOPE,
            aceito_em = nowIso,
            created_at = nowIso,
            updated_at = nowIso,
        )

        assertEquals(
            1L,
            queries.hasValidConsent(
                userId,
                LgpdConsentPolicy.CURRENT_VERSION,
                LgpdConsentPolicy.HEALTH_AND_SEXUAL_SCOPE,
            ).executeAsOne(),
        )
    }
}
