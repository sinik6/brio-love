package com.briolove.app.theme

import androidx.compose.ui.graphics.Color
import com.briolove.shared.prediction.CyclePhase
import kotlin.test.Test
import kotlin.test.assertTrue

class ContrastAuditTest {

    @Test
    fun surfaceTokensMeetWcag22AaInLightAndDark() {
        listOf(false, true).forEach { dark ->
            val mode = if (dark) "DARK" else "LIGHT"
            val s = brioSurfaceTokensFor(darkTheme = dark)

            assertContrast(mode, "inkPrimary on bgCanvas", s.inkPrimary, s.bgCanvas, 4.5)
            assertContrast(mode, "inkPrimary on surfaceCard", s.inkPrimary, s.surfaceCard, 4.5)
            assertContrast(mode, "inkPrimary on surfaceElevated", s.inkPrimary, s.surfaceElevated, 4.5)
            assertContrast(mode, "inkPrimary on surfaceChip", s.inkPrimary, s.surfaceChip, 4.5)
            assertContrast(mode, "inkSecondary on bgCanvas", s.inkSecondary, s.bgCanvas, 4.5)
            assertContrast(mode, "inkSecondary on surfaceCard", s.inkSecondary, s.surfaceCard, 4.5)
            assertContrast(mode, "inkMuted on bgCanvas", s.inkMuted, s.bgCanvas, 4.5)
            assertContrast(mode, "inkMuted on surfaceCard", s.inkMuted, s.surfaceCard, 4.5)
            assertContrast(mode, "navInactive on navSurface", s.navInactive, s.navSurface, 4.5)
            assertContrast(mode, "mossCardInk on mossCardBg", s.mossCardInk, s.mossCardBg, 4.5)
            assertContrast(mode, "alertError on surfaceCard", s.alertError, s.surfaceCard, 4.5)
            assertContrast(mode, "alertError on alertErrorContainer", s.alertError, s.alertErrorContainer, 4.5)
            assertContrast(mode, "successAccent on surfaceCard", s.successAccent, s.surfaceCard, 3.0)
            assertContrast(mode, "hormoneEstrogen on surfaceCard", s.hormoneEstrogen, s.surfaceCard, 3.0)
            assertContrast(mode, "hormoneProgesterone on surfaceCard", s.hormoneProgesterone, s.surfaceCard, 3.0)
            assertContrast(mode, "hormoneTestosterone on surfaceCard", s.hormoneTestosterone, s.surfaceCard, 3.0)
        }
    }

    @Test
    fun allFivePhaseSchemesMeetWcag22AaInLightAndDark() {
        val phases = listOf(
            Triple("MENSTRUAL", CyclePhase.MENSTRUAL, false),
            Triple("FOLLICULAR", CyclePhase.FOLLICULAR, false),
            Triple("FERTILE", CyclePhase.FOLLICULAR, true),
            Triple("OVULATORY", CyclePhase.OVULATORY, true),
            Triple("LUTEAL", CyclePhase.LUTEAL, false),
        )
        listOf(false, true).forEach { dark ->
            val mode = if (dark) "DARK" else "LIGHT"
            val s = brioSurfaceTokensFor(darkTheme = dark)
            phases.forEach { (label, phase, fertile) ->
                val p = phaseColorSchemeFor(phase, isFertileDay = fertile, darkTheme = dark)
                assertContrast(mode, "$label ink on bg", p.ink, p.bg, 4.5)
                assertContrast(mode, "$label ink on container", p.ink, p.container, 4.5)
                assertContrast(mode, "$label onPrimary on primary", p.onPrimary, p.primary, 4.5)
                assertContrast(mode, "$label primary on surfaceCard", p.primary, s.surfaceCard, 3.0)
            }
        }
    }

    @Test
    fun coupleRoseSchemeMeetsWcag22AaInLightAndDark() {
        listOf(false, true).forEach { dark ->
            val mode = if (dark) "DARK" else "LIGHT"
            val s = brioSurfaceTokensFor(darkTheme = dark)
            val rose = coupleRoseSchemeFor(darkTheme = dark)
            assertContrast(mode, "COUPLE_ROSE ink on bg", rose.ink, rose.bg, 4.5)
            assertContrast(mode, "COUPLE_ROSE ink on container", rose.ink, rose.container, 4.5)
            assertContrast(mode, "COUPLE_ROSE onPrimary on primary", rose.onPrimary, rose.primary, 4.5)
            assertContrast(mode, "COUPLE_ROSE primary on surfaceCard", rose.primary, s.surfaceCard, 3.0)
        }
    }

    @Test
    fun wcagBadgeHelperReportsAccurateTier() {
        assertTrue(wcagBadgeFor(Color(0xFFF3EFE8), Color(0xFF121211)) == "AAA")
        assertTrue(wcagBadgeFor(Color(0xFF121211), Color(0xFF1A1917)) == "FAIL")
    }

    private fun assertContrast(mode: String, name: String, fg: Color, bg: Color, minRatio: Double) {
        val ratio = contrastRatio(fg, bg)
        assertTrue(
            ratio >= minRatio,
            "[$mode] $name contrast ${formatRatio(ratio)}:1 < $minRatio:1",
        )
    }

    private fun formatRatio(ratio: Double): String {
        val rounded = kotlin.math.round(ratio * 100.0) / 100.0
        return rounded.toString()
    }
}
