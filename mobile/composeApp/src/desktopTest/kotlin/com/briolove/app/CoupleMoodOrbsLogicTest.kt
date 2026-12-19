package com.briolove.app

import com.briolove.app.ui.orbHarmonyCaption
import com.briolove.app.ui.shouldTriggerOrbKiss
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CoupleMoodOrbsLogicTest {

    @Test
    fun kissTriggersWhenMoodDifferenceIsAtMostOneEvenWithDifferentLibidos() {
        assertTrue(shouldTriggerOrbKiss(leftMoodIndex = 2, rightMoodIndex = 3, leftLibido = 0.10f, rightLibido = 0.90f))
        assertTrue(shouldTriggerOrbKiss(leftMoodIndex = 3, rightMoodIndex = 2, leftLibido = 0.15f, rightLibido = 0.85f))
        assertTrue(shouldTriggerOrbKiss(leftMoodIndex = 0, rightMoodIndex = 1, leftLibido = 0.20f, rightLibido = 0.70f))
        assertTrue(shouldTriggerOrbKiss(leftMoodIndex = 4, rightMoodIndex = 4, leftLibido = 0.05f, rightLibido = 0.95f))
        assertEquals("Clima próximo", orbHarmonyCaption(leftMoodIndex = 2, rightMoodIndex = 3, leftLibido = 0.10f, rightLibido = 0.90f))
    }

    @Test
    fun kissTriggersWhenLibidoMatchesEvenWithDistantMoods() {
        assertTrue(shouldTriggerOrbKiss(leftMoodIndex = 0, rightMoodIndex = 4, leftLibido = 0.60f, rightLibido = 0.61f))
        assertTrue(shouldTriggerOrbKiss(leftMoodIndex = 1, rightMoodIndex = 3, leftLibido = 0.50f, rightLibido = 0.525f))
        assertEquals("Mesma sintonia", orbHarmonyCaption(leftMoodIndex = 0, rightMoodIndex = 4, leftLibido = 0.60f, rightLibido = 0.61f))
    }

    @Test
    fun bothMoodCloseAndLibidoMatchedShowsFullHarmonyCaption() {
        assertTrue(shouldTriggerOrbKiss(leftMoodIndex = 3, rightMoodIndex = 4, leftLibido = 0.75f, rightLibido = 0.76f))
        assertEquals("Em sintonia", orbHarmonyCaption(leftMoodIndex = 3, rightMoodIndex = 4, leftLibido = 0.75f, rightLibido = 0.76f))
    }

    @Test
    fun kissDoesNotTriggerWhenMoodDiffIsTwoOrMoreAndLibidoDiffers() {
        assertFalse(shouldTriggerOrbKiss(leftMoodIndex = 1, rightMoodIndex = 3, leftLibido = 0.20f, rightLibido = 0.80f))
        assertFalse(shouldTriggerOrbKiss(leftMoodIndex = 0, rightMoodIndex = 2, leftLibido = 0.30f, rightLibido = 0.35f))
        assertNull(orbHarmonyCaption(leftMoodIndex = 1, rightMoodIndex = 3, leftLibido = 0.20f, rightLibido = 0.80f))
    }
}
