package com.briolove.shared.rituals

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CoupleRitualPolicyTest {

    @Test
    fun ac01_partnerCanCancelUpToTwoOfHerSuggestions() {
        var state = CoupleRitualState(herSelected = setOf("Yoga", "Chá morno", "Encontro"))

        val r1 = CoupleRitualPolicy.toggleByPartner(state, "Yoga")
        assertNull(r1.blockedReason)
        state = r1.state
        assertEquals(1, state.remainingPartnerCancellations)

        val r2 = CoupleRitualPolicy.toggleByPartner(state, "Chá morno")
        assertNull(r2.blockedReason)
        state = r2.state
        assertEquals(0, state.remainingPartnerCancellations)

        val r3 = CoupleRitualPolicy.toggleByPartner(state, "Encontro")
        assertNotNull(r3.blockedReason)
        assertTrue("Encontro" in r3.state.herSelected)
        assertEquals(setOf("Yoga", "Chá morno"), r3.state.cancelledByPartner)
    }

    @Test
    fun ac02_titularCannotUnmarkPartnerIndicatedRitual() {
        val state = CoupleRitualState(
            herSelected = setOf("Yoga"),
            partnerSelected = setOf("Magnésio"),
        )

        val res = CoupleRitualPolicy.toggleByTitular(state, "Magnésio")
        assertNotNull(res.blockedReason)
        assertTrue("Magnésio" in res.state.partnerSelected)
    }
}
