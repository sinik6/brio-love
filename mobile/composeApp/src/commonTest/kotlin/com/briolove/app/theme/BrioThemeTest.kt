package com.briolove.app.theme

import androidx.compose.ui.graphics.Color
import com.briolove.shared.prediction.CyclePhase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class BrioThemeTest {

    @Test
    fun darkSurfacesNeverUsePureBlack() {
        val dark = brioSurfaceTokensFor(darkTheme = true)
        val light = brioSurfaceTokensFor(darkTheme = false)

        val darkSurfaces = listOf(
            dark.bgCanvas,
            dark.bgApricotTint,
            dark.surfaceCard,
            dark.surfaceElevated,
            dark.surfaceChip,
            dark.navSurface,
            dark.mossCardBg,
        )
        darkSurfaces.forEach { color ->
            assertNotEquals(Color(0xFF000000), color, "Dark surface must never be pure #000000")
            val lum = relativeLuminance(color)
            assertTrue(lum in 0.004..0.04, "Dark surface luminance out of warm-obsidian range: $lum for $color")
        }

        assertNotEquals(light.bgCanvas, dark.bgCanvas)
        assertNotEquals(light.surfaceCard, dark.surfaceCard)
        assertNotEquals(light.inkPrimary, dark.inkPrimary)
        assertTrue(dark.isDark)
        assertFalse(light.isDark)
    }

    @Test
    fun allFivePhasesStayDistinctInDarkModeAndDifferFromLightMode() {
        val darkSchemes = listOf(
            phaseColorSchemeFor(CyclePhase.MENSTRUAL, isFertileDay = false, darkTheme = true),
            phaseColorSchemeFor(CyclePhase.FOLLICULAR, isFertileDay = false, darkTheme = true),
            phaseColorSchemeFor(CyclePhase.FOLLICULAR, isFertileDay = true, darkTheme = true),
            phaseColorSchemeFor(CyclePhase.OVULATORY, isFertileDay = true, darkTheme = true),
            phaseColorSchemeFor(CyclePhase.LUTEAL, isFertileDay = false, darkTheme = true),
        )
        val lightSchemes = listOf(
            phaseColorSchemeFor(CyclePhase.MENSTRUAL, isFertileDay = false, darkTheme = false),
            phaseColorSchemeFor(CyclePhase.FOLLICULAR, isFertileDay = false, darkTheme = false),
            phaseColorSchemeFor(CyclePhase.FOLLICULAR, isFertileDay = true, darkTheme = false),
            phaseColorSchemeFor(CyclePhase.OVULATORY, isFertileDay = true, darkTheme = false),
            phaseColorSchemeFor(CyclePhase.LUTEAL, isFertileDay = false, darkTheme = false),
        )

        assertEquals(5, darkSchemes.map { it.primary }.toSet().size, "All 5 dark phase primaries must be distinct")
        assertEquals(5, darkSchemes.map { it.bg }.toSet().size, "All 5 dark phase backgrounds must be distinct")
        assertEquals(5, darkSchemes.map { it.container }.toSet().size, "All 5 dark phase containers must be distinct")

        darkSchemes.zip(lightSchemes).forEach { (dark, light) ->
            assertNotEquals(light.bg, dark.bg)
            assertNotEquals(light.container, dark.container)
            assertNotEquals(light.ink, dark.ink)
            assertNotEquals(light.primary, dark.primary)
        }
    }

    @Test
    fun themeModeStorageValuesRoundTripSafely() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorage("system"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStorage("light"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorage("dark"))
        assertEquals(null, ThemeMode.fromStorage("unknown"))
        assertEquals(null, ThemeMode.fromStorage(null))
    }
}
