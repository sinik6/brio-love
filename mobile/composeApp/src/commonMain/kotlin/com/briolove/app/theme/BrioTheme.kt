package com.briolove.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import com.briolove.app.resources.Res
import com.briolove.app.resources.cormorant_garamond_400
import com.briolove.app.resources.cormorant_garamond_500
import com.briolove.app.resources.cormorant_garamond_600
import com.briolove.app.resources.plus_jakarta_sans_400
import com.briolove.app.resources.plus_jakarta_sans_500
import com.briolove.app.resources.plus_jakarta_sans_600
import com.briolove.shared.prediction.CyclePhase
import org.jetbrains.compose.resources.Font

/**
 * Design System Híbrido Aura × Flo — tokens exatos do artboard `design-system/aura-flo/aura_flo_design_system_h_brido_1.html`.
 * Fundo Ivory/Creme, brilho Damasco, Âmbar/Ocre, Areia, Turquesa fértil e tinta morna (sem preto puro).
 */
object BrioPalette {
    /** Observable mode for compatibility tokens used by existing Aura components. */
    var darkMode by mutableStateOf(false)
    // ===== AURA × FLO FEMININE EDITORIAL TOKENS =====
    val BgIvory: Color get() = if (darkMode) StudioBg else Color(0xFFFDF6F8)
    val BgApricot: Color get() = if (darkMode) Color(0xFF302321) else Color(0xFFFCE6E1)
    val AccentAmber = Color(0xFFE57F54)       // Laranja salmão (Fase Folicular)
    val AccentAmberInk: Color get() = if (darkMode) Color(0xFFF5B89A) else Color(0xFFA84C28)    // AA em claro e escuro
    val AccentCoral = Color(0xFFE05D86)       // Rosa (Menstruação)
    val AccentCoralInk: Color get() = if (darkMode) Color(0xFFF7A8C1) else Color(0xFFA82C54)    // AA em claro e escuro
    val AccentCoralSoft: Color get() = if (darkMode) Color(0xFF361D27) else Color(0xFFFDEAF0)   // coral/rose container
    val AccentTeal = Color(0xFF4C8EDB)        // Azul suave (Ovulação)
    val AccentTealInk: Color get() = if (darkMode) Color(0xFF9AC9FA) else Color(0xFF285C9E)     // AA em claro e escuro
    val AccentTealSoft: Color get() = if (darkMode) Color(0xFF1D2B3B) else Color(0xFFEBF3FC)    // blue container

    // Cores dedicadas por fase (solicitação visual)
    val PhaseFollicular = Color(0xFFE57F54)       // Laranja salmão
    val PhaseFollicularGlow = Color(0xBCF7B79B)
    val PhaseFollicularBg = Color(0xFFFDF1EB)

    val PhaseMenstrual = Color(0xFFE05D86)        // Rosa
    val PhaseMenstrualGlow = Color(0xB8F5ACC4)
    val PhaseMenstrualBg = Color(0xFFFDECF2)

    val PhaseOvulatory = Color(0xFF4C8EDB)        // Azul
    val PhaseOvulatoryGlow = Color(0xB39EC8F7)
    val PhaseOvulatoryBg = Color(0xFFEDF4FD)

    val PhaseFertile = Color(0xFFD94A6A)          // Vermelho rosado (Período fértil)
    val PhaseFertileGlow = Color(0xB8F29EB0)
    val PhaseFertileBg = Color(0xFFFDE9EE)

    val PhaseLuteal = Color(0xFFD47686)           // Rosa malva
    val PhaseLutealGlow = Color(0xB5F0B7C4)
    val PhaseLutealBg = Color(0xFFFCEEF2)

    val BgMoss = Color(0xFF3B3F2D)            // --bg-moss
    val BgMossDeep = Color(0xFF26291C)        // --bg-moss-deep

    // Gradient stops for active wave
    val WaveActiveStart = Color(0xFFF29F7B)
    val WaveActiveEnd = Color(0xFFE57F54)

    // Gradient stops for active tips (salmon-rose)
    val AmberGradientStart = Color(0xFFF29F7B)
    val AmberGradientEnd = Color(0xFFE57F54)

    // Halo "Encontro" tip
    val HaloBg = Color(0xFFF4E4CE)
    val HaloBorder = Color(0x2EF2CEA0)
    val HaloShadow = Color(0x28A87842)

    // Active tip glow
    val ActiveTipGlow = Color(0x55D9852B)

    // Warm shadow color
    val WarmShadowAmbient = Color(0x33A86E2D)
    val WarmShadowSpot = Color(0x33A86E2D)
    val MoodCardShadow = Color(0x1FA67540)

    // Background gradient stops (kept for compatibility with legacy screens)
    val BgGradientTop: Color get() = if (darkMode) StudioBg else Color(0xFFFDF8F1)
    val BgGradientMid: Color get() = if (darkMode) StudioBg else Color(0xFFFDF8F1)
    val BgGradientBase: Color get() = if (darkMode) StudioBg else Color(0xFFFDF8F1)

    // Ambient rose-peach orb (muito suave no escuro para não manchar textos)
    val AmbientGlow: Color get() = if (darkMode) Color(0x2E7A5038) else Color(0xB8F4B8C8)
    val AmbientGlowSoft: Color get() = if (darkMode) Color(0x147A5038) else Color(0x33F4B8C8)

    // Radial halos (legacy aliases)
    val HaloHeroInner = Color(0xFFF4B8C8)
    val HaloHeroOuter = Color(0xFFF9D5DF)
    val HaloLowerInner = Color(0xFFF6C6D4)

    // Wave track (inactive)
    val WaveTrack = Color(0xFFF0DFE4)

    // Editorial surfaces and strokes (CSS: rgba(138,102,58,x))
    val WarmShadow = Color(0x2E8A663A)        // 0.08 warm card shadow
    val WarmShadowSoft = Color(0x148A663A)
    val CardHairline = Color(0x0F8A663A)      // border 1px rgba(138,102,58,0.06)
    val NavHairline = Color(0x1A8A663A)       // border-top rgba(138,102,58,0.10)
    val AiBarHairline = Color(0x24D88B30)     // rgba(216,139,48,0.14)
    val CtaPillBorder = Color(0x40D88B30)     // rgba(216,139,48,0.25)

    // Symptom pills — CSS .sym-pill
    val SymPillBg = Color(0xFFFBF1E3)
    val SymPillInk = Color(0xFF6B5335)

    // Tip grid active states — CSS .tip-item.active-*
    val TipAmberShadow = Color(0x59D88B30)    // 0 6px 16px rgba(216,139,48,0.35)
    val TipHaloBg = Color(0x6BF2CEA0)         // rgba(242,206,160,0.42)
    val TipHaloRing = Color(0x2EF2CEA0)       // 0 0 0 4px rgba(242,206,160,0.18)

    // Bottom nav inactive ink — escurecido de #9A9287 (2.9:1) para #736B61 (~5.1:1 sobre branco, WCAG AA)
    val NavInactive: Color get() = if (darkMode) Color(0xFFB7AFA5) else Color(0xFF736B61)

    // Sheet handle
    val SheetHandle = Color(0xFFD6CFC5)

    // Notification dot
    val CoralNotification = Color(0xFFE86B82) // with 1dp border in bg color

    // Title color — CSS uses var(--accent-amber) for follicular/luteal phases
    val PhaseTitleAmber = Color(0xFFD88B30)

    // Chip/icon warm tones
    val ChipIconTint = Color(0xFFA67846)
    val ChipIconTintAlt = Color(0xFF8C7458)

    // Carousel card borders - subtle warm
    val CarouselBorder = Color(0xFFEBDCCB)
    val CarouselGradStart = Color(0xFFE8D4BC)
    val CarouselGradEnd = Color(0xFFE6B8B8)

    // Mood card title icon
    val MoodIconTint = Color(0xFF4A3E35)

    // Text colors
    val InkDark: Color get() = if (darkMode) StudioText else Color(0xFF25221E)
    val InkSecondary: Color get() = if (darkMode) Color(0xFFD0C9BF) else Color(0xFF6B6359)
    // #7C746A ficava ~4.3:1 sobre ivory; #6F675D garante >=4.5:1 (WCAG AA)
    val InkMuted: Color get() = if (darkMode) Color(0xFFB7AFA5) else Color(0xFF6F675D)
    val InkPrimary = Color(0xFF3B3026)        // for active tip labels

    // Surface
    val SurfaceCard: Color get() = if (darkMode) StudioPanel else Color(0xFFFFFFFF)
    val ChipWarmBg: Color get() = if (darkMode) StudioSurface else Color(0xFFFBF1E3)
    val DividerWarm: Color get() = if (darkMode) StudioBorder else Color(0xFFEFE7DC)

    // Hormônios
    val HormoneEstrogen = Color(0xFFEE5A28)
    val HormoneProgesterone = Color(0xFFD8902E)
    val HormoneTestosterone = Color(0xFF2B55D4)
    val AlertBrick = Color(0xFFB42318)

    // Dark Mode (Editorial Moss & Studio Dark)
    val StudioBg = Color(0xFF121211)
    val StudioPanel = Color(0xFF191817)
    val StudioSurface = Color(0xFF201F1D)
    val StudioBorder = Color(0xFF2E2B27)
    val StudioText = Color(0xFFF2EFE9)
    val StudioTextMuted = Color(0xFFA8A298)
    val NightAmber = Color(0xFFF0AD59)
    val NightCoral = Color(0xFFF5829A)
    val NightTeal = Color(0xFF56D4E0)
}

enum class ThemeMode(val storageValue: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
    ;

    companion object {
        fun fromStorage(raw: String?): ThemeMode? = entries.firstOrNull {
            it.storageValue.equals(raw?.trim(), ignoreCase = true)
        }
    }
}

fun relativeLuminance(color: Color): Double {
    fun linearize(channel: Float): Double {
        val c = channel.toDouble().coerceIn(0.0, 1.0)
        return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * linearize(color.red) +
        0.7152 * linearize(color.green) +
        0.0722 * linearize(color.blue)
}

fun contrastRatio(foreground: Color, background: Color): Double {
    val l1 = relativeLuminance(foreground)
    val l2 = relativeLuminance(background)
    return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
}

fun wcagBadgeFor(foreground: Color, background: Color): String {
    val ratio = contrastRatio(foreground, background)
    return when {
        ratio >= 7.0 -> "AAA"
        ratio >= 4.5 -> "AA"
        ratio >= 3.0 -> "AA-UI"
        else -> "FAIL"
    }
}

@Immutable
data class BrioSurfaceTokens(
    val isDark: Boolean,
    val bgCanvas: Color,
    val bgApricotTint: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val surfaceChip: Color,
    val borderHairline: Color,
    val borderStrong: Color,
    val divider: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val inkOnAccent: Color,
    val navSurface: Color,
    val navInactive: Color,
    val scrim: Color,
    val shadowAmbient: Color,
    val shadowSpot: Color,
    val mossCardBg: Color,
    val mossCardInk: Color,
    val hormoneEstrogen: Color,
    val hormoneProgesterone: Color,
    val hormoneTestosterone: Color,
    val alertError: Color,
    val alertErrorContainer: Color,
    val successAccent: Color,
    val successContainer: Color,
    val notificationDot: Color,
    val sheetHandle: Color,
    val waveTrack: Color,
)

private val LightSurfaceTokens = BrioSurfaceTokens(
    isDark = false,
    bgCanvas = Color(0xFFFDF6F8),
    bgApricotTint = Color(0xFFFCE6E1),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFFFFCFA),
    surfaceChip = Color(0xFFFBF1E3),
    borderHairline = Color(0x148A663A),
    borderStrong = Color(0x338A663A),
    divider = Color(0xFFEFE7DC),
    inkPrimary = Color(0xFF25221E),
    inkSecondary = Color(0xFF635B52),
    inkMuted = Color(0xFF6B6359),
    inkOnAccent = Color(0xFFFFFFFF),
    navSurface = Color(0xFFFFFFFF),
    navInactive = Color(0xFF6E665C),
    scrim = Color(0x661C1917),
    shadowAmbient = Color(0x28A86E2D),
    shadowSpot = Color(0x24A86E2D),
    mossCardBg = Color(0xFF3B3F2D),
    mossCardInk = Color(0xFFFDF6F8),
    hormoneEstrogen = Color(0xFFD64B1F),
    hormoneProgesterone = Color(0xFFB36E16),
    hormoneTestosterone = Color(0xFF2B55D4),
    alertError = Color(0xFFB42318),
    alertErrorContainer = Color(0xFFFDECEB),
    successAccent = Color(0xFF1F7A4D),
    successContainer = Color(0xFFE7F6EE),
    notificationDot = Color(0xFFE04F6E),
    sheetHandle = Color(0xFFD6CFC5),
    waveTrack = Color(0xFFF0DFE4),
)

private val DarkSurfaceTokens = BrioSurfaceTokens(
    isDark = true,
    bgCanvas = Color(0xFF121211),
    bgApricotTint = Color(0xFF241D1B),
    surfaceCard = Color(0xFF1A1917),
    surfaceElevated = Color(0xFF23211E),
    surfaceChip = Color(0xFF282522),
    borderHairline = Color(0xFF34302B),
    borderStrong = Color(0xFF4A443D),
    divider = Color(0xFF2B2824),
    inkPrimary = Color(0xFFF3EFE8),
    inkSecondary = Color(0xFFCFC7BC),
    inkMuted = Color(0xFFABA296),
    inkOnAccent = Color(0xFF171513),
    navSurface = Color(0xFF171614),
    navInactive = Color(0xFFA79E92),
    scrim = Color(0xB30D0C0B),
    shadowAmbient = Color(0x330D0C0B),
    shadowSpot = Color(0x240D0C0B),
    mossCardBg = Color(0xFF262B1D),
    mossCardInk = Color(0xFFEEF0E6),
    hormoneEstrogen = Color(0xFFFF8459),
    hormoneProgesterone = Color(0xFFF2B65A),
    hormoneTestosterone = Color(0xFF74A8FF),
    alertError = Color(0xFFFF7A70),
    alertErrorContainer = Color(0xFF3D1C1B),
    successAccent = Color(0xFF6ED39A),
    successContainer = Color(0xFF1A3324),
    notificationDot = Color(0xFFF27B93),
    sheetHandle = Color(0xFF4E4840),
    waveTrack = Color(0xFF2D2926),
)

fun brioSurfaceTokensFor(darkTheme: Boolean): BrioSurfaceTokens =
    if (darkTheme) DarkSurfaceTokens else LightSurfaceTokens

val LocalBrioSurfaces = staticCompositionLocalOf { LightSurfaceTokens }

@Immutable
data class PhaseColorScheme(
    val primary: Color,
    val softAccent: Color,
    val ink: Color,
    val onPrimary: Color,
    val bg: Color,
    val glow: Color,
    val container: Color,
)

fun phaseColorSchemeFor(
    phase: CyclePhase,
    isFertileDay: Boolean = false,
    darkTheme: Boolean = BrioPalette.darkMode,
): PhaseColorScheme = if (darkTheme) {
    when {
        phase == CyclePhase.MENSTRUAL -> PhaseColorScheme(
            primary = Color(0xFFF07CA0),
            softAccent = Color(0xFFF59AB7),
            ink = Color(0xFFFFC4D6),
            onPrimary = Color(0xFF171513),
            bg = Color(0xFF2A181F),
            glow = Color(0x4DE05D86),
            container = Color(0xFF361D27),
        )
        phase == CyclePhase.OVULATORY -> PhaseColorScheme(
            primary = Color(0xFF74B2F5),
            softAccent = Color(0xFF96C7F9),
            ink = Color(0xFFCBE3FF),
            onPrimary = Color(0xFF171513),
            bg = Color(0xFF17212C),
            glow = Color(0x4D4C8EDB),
            container = Color(0xFF1D2B3B),
        )
        isFertileDay -> PhaseColorScheme(
            primary = Color(0xFFF26D8A),
            softAccent = Color(0xFFF78DA4),
            ink = Color(0xFFFFC1CF),
            onPrimary = Color(0xFF171513),
            bg = Color(0xFF2B171D),
            glow = Color(0x4DD94A6A),
            container = Color(0xFF3A1D26),
        )
        phase == CyclePhase.FOLLICULAR -> PhaseColorScheme(
            primary = Color(0xFFF29A72),
            softAccent = Color(0xFFF7B494),
            ink = Color(0xFFFFD2BC),
            onPrimary = Color(0xFF171513),
            bg = Color(0xFF291D17),
            glow = Color(0x4DE57F54),
            container = Color(0xFF36241B),
        )
        else -> PhaseColorScheme(
            primary = Color(0xFFE594A4),
            softAccent = Color(0xFFEEB0BC),
            ink = Color(0xFFFFD5DE),
            onPrimary = Color(0xFF171513),
            bg = Color(0xFF271C20),
            glow = Color(0x4DD47686),
            container = Color(0xFF332329),
        )
    }
} else {
    when {
        phase == CyclePhase.MENSTRUAL -> PhaseColorScheme(
            primary = Color(0xFFC43A67),
            softAccent = Color(0xFFEA7499),
            ink = Color(0xFF9C224A),
            onPrimary = Color(0xFFFFFFFF),
            bg = BrioPalette.PhaseMenstrualBg,
            glow = BrioPalette.PhaseMenstrualGlow,
            container = Color(0xFFFDEAF0),
        )
        phase == CyclePhase.OVULATORY -> PhaseColorScheme(
            primary = Color(0xFF2F6EB8),
            softAccent = Color(0xFF66A0E3),
            ink = Color(0xFF23528F),
            onPrimary = Color(0xFFFFFFFF),
            bg = BrioPalette.PhaseOvulatoryBg,
            glow = BrioPalette.PhaseOvulatoryGlow,
            container = Color(0xFFEBF3FC),
        )
        isFertileDay -> PhaseColorScheme(
            primary = Color(0xFFC93C5B),
            softAccent = Color(0xFFE56883),
            ink = Color(0xFF961F3D),
            onPrimary = Color(0xFFFFFFFF),
            bg = BrioPalette.PhaseFertileBg,
            glow = BrioPalette.PhaseFertileGlow,
            container = Color(0xFFFDE9EE),
        )
        phase == CyclePhase.FOLLICULAR -> PhaseColorScheme(
            primary = Color(0xFFB85026),
            softAccent = Color(0xFFEB946E),
            ink = Color(0xFF943E1D),
            onPrimary = Color(0xFFFFFFFF),
            bg = BrioPalette.PhaseFollicularBg,
            glow = BrioPalette.PhaseFollicularGlow,
            container = Color(0xFFFDF1EB),
        )
        else -> PhaseColorScheme(
            primary = Color(0xFFB85468),
            softAccent = Color(0xFFDF8E9B),
            ink = Color(0xFF8C3245),
            onPrimary = Color(0xFFFFFFFF),
            bg = BrioPalette.PhaseLutealBg,
            glow = BrioPalette.PhaseLutealGlow,
            container = Color(0xFFFCEEF2),
        )
    }
}

private val LightCoupleRoseScheme = PhaseColorScheme(
    primary = Color(0xFFC24975),
    softAccent = Color(0xFFEAA2B9),
    ink = Color(0xFF8F2A50),
    onPrimary = Color(0xFFFFFFFF),
    bg = Color(0xFFFDF5F8),
    glow = Color(0x73F4B8C8),
    container = Color(0xFFFCEAF0),
)

private val DarkCoupleRoseScheme = PhaseColorScheme(
    primary = Color(0xFFF2A7BE),
    softAccent = Color(0xFFF7C3D4),
    ink = Color(0xFFFFD6E3),
    onPrimary = Color(0xFF171513),
    bg = Color(0xFF121211),
    glow = Color(0x33EFA5BC),
    container = Color(0xFF2D1E24),
)

fun coupleRoseSchemeFor(darkTheme: Boolean = BrioPalette.darkMode): PhaseColorScheme =
    if (darkTheme) DarkCoupleRoseScheme else LightCoupleRoseScheme

val LocalBrioPhaseColors = staticCompositionLocalOf {
    phaseColorSchemeFor(CyclePhase.FOLLICULAR, isFertileDay = false, darkTheme = false)
}

@Immutable
data class BrioSemanticColors(
    val menstrualAccent: Color,
    val menstrualContainer: Color,
    val fertileAccent: Color,
    val fertileContainer: Color,
    val ovulationAccent: Color,
    val ovulationContainer: Color,
    val pmsAccent: Color,
    val pmsContainer: Color,
    val subtleBorder: Color,
    val ambientGlowCenter: Color,
    val mossCard: Color,
    val mossCardText: Color,
)

val LocalBrioColors = staticCompositionLocalOf {
    BrioSemanticColors(
        menstrualAccent = BrioPalette.AccentCoralInk,
        menstrualContainer = BrioPalette.AccentCoralSoft,
        fertileAccent = BrioPalette.AccentTealInk,
        fertileContainer = BrioPalette.AccentTealSoft,
        ovulationAccent = BrioPalette.BgMoss,
        ovulationContainer = BrioPalette.BgApricot,
        pmsAccent = BrioPalette.AccentAmberInk,
        pmsContainer = BrioPalette.BgApricot,
        subtleBorder = BrioPalette.DividerWarm,
        ambientGlowCenter = BrioPalette.HaloHeroInner,
        mossCard = BrioPalette.BgMoss,
        mossCardText = BrioPalette.BgIvory,
    )
}

/** Família editorial (Cormorant Garamond embutida — nunca serif do sistema). */
val LocalBrioSerif = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }

/** Família de interface (Plus Jakarta Sans embutida). */
val LocalBrioUi = staticCompositionLocalOf<FontFamily> { FontFamily.SansSerif }

private val LightScheme = lightColorScheme(
    primary = BrioPalette.AccentAmber,
    onPrimary = Color.White,
    primaryContainer = BrioPalette.BgApricot,
    onPrimaryContainer = BrioPalette.InkDark,
    secondary = BrioPalette.AccentTeal,
    onSecondary = Color.White,
    secondaryContainer = BrioPalette.AccentTealSoft,
    onSecondaryContainer = BrioPalette.InkDark,
    tertiary = BrioPalette.AccentCoral,
    onTertiary = Color.White,
    tertiaryContainer = BrioPalette.AccentCoralSoft,
    onTertiaryContainer = BrioPalette.InkDark,
    background = BrioPalette.BgIvory,
    onBackground = BrioPalette.InkDark,
    surface = BrioPalette.SurfaceCard,
    onSurface = BrioPalette.InkDark,
    surfaceVariant = BrioPalette.ChipWarmBg,
    onSurfaceVariant = BrioPalette.InkSecondary,
    outline = BrioPalette.DividerWarm,
    error = BrioPalette.AlertBrick,
    onError = Color.White,
)

private val DarkScheme = darkColorScheme(
    primary = BrioPalette.NightAmber,
    onPrimary = BrioPalette.StudioBg,
    primaryContainer = BrioPalette.BgMoss,
    onPrimaryContainer = BrioPalette.StudioText,
    secondary = BrioPalette.NightTeal,
    onSecondary = BrioPalette.StudioBg,
    secondaryContainer = Color(0xFF14383D),
    onSecondaryContainer = BrioPalette.StudioText,
    tertiary = BrioPalette.NightCoral,
    onTertiary = BrioPalette.StudioBg,
    tertiaryContainer = Color(0xFF471E28),
    onTertiaryContainer = BrioPalette.StudioText,
    background = BrioPalette.StudioBg,
    onBackground = BrioPalette.StudioText,
    surface = BrioPalette.StudioPanel,
    onSurface = BrioPalette.StudioText,
    surfaceVariant = BrioPalette.StudioSurface,
    onSurfaceVariant = BrioPalette.StudioTextMuted,
    outline = BrioPalette.StudioBorder,
    error = Color(0xFFF97066),
    onError = BrioPalette.StudioBg,
)

@Composable
private fun brioSerifFamily(): FontFamily = brioUiFamily()

@Composable
private fun brioUiFamily(): FontFamily = FontFamily(
    Font(Res.font.plus_jakarta_sans_400, FontWeight.Normal),
    Font(Res.font.plus_jakarta_sans_500, FontWeight.Medium),
    Font(Res.font.plus_jakarta_sans_600, FontWeight.SemiBold),
)

@Composable
private fun brioTypography(serif: FontFamily, ui: FontFamily): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.Light,
        fontSize = 46.sp,
        lineHeight = 50.sp,
        letterSpacing = (-0.5).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.36).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.Medium,
        fontSize = 28.sp,
        lineHeight = 32.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.3).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.2).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 23.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 21.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 17.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 13.sp,
        letterSpacing = 1.4.sp,
    ),
)

private val BrioShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
)

@Composable
fun BrioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    phase: CyclePhase = CyclePhase.FOLLICULAR,
    isFertileDay: Boolean = false,
    content: @Composable () -> Unit,
) {
    BrioPalette.darkMode = darkTheme
    val serif = brioSerifFamily()
    val ui = brioUiFamily()
    val surfaces = brioSurfaceTokensFor(darkTheme)
    val phaseScheme = phaseColorSchemeFor(phase = phase, isFertileDay = isFertileDay, darkTheme = darkTheme)

    val semantic = if (darkTheme) {
        BrioSemanticColors(
            menstrualAccent = BrioPalette.NightCoral,
            menstrualContainer = Color(0xFF3E1C24),
            fertileAccent = BrioPalette.NightTeal,
            fertileContainer = Color(0xFF14353A),
            ovulationAccent = BrioPalette.NightAmber,
            ovulationContainer = surfaces.mossCardBg,
            pmsAccent = BrioPalette.NightAmber,
            pmsContainer = Color(0xFF362815),
            subtleBorder = surfaces.borderHairline,
            ambientGlowCenter = Color(0xFF4A3620),
            mossCard = surfaces.mossCardBg,
            mossCardText = surfaces.mossCardInk,
        )
    } else {
        BrioSemanticColors(
            menstrualAccent = BrioPalette.AccentCoralInk,
            menstrualContainer = BrioPalette.AccentCoralSoft,
            fertileAccent = BrioPalette.AccentTealInk,
            fertileContainer = BrioPalette.AccentTealSoft,
            ovulationAccent = BrioPalette.BgMoss,
            ovulationContainer = BrioPalette.BgApricot,
            pmsAccent = BrioPalette.AccentAmberInk,
            pmsContainer = BrioPalette.BgApricot,
            subtleBorder = surfaces.divider,
            ambientGlowCenter = BrioPalette.HaloHeroInner,
            mossCard = surfaces.mossCardBg,
            mossCardText = surfaces.mossCardInk,
        )
    }

    CompositionLocalProvider(
        LocalBrioSurfaces provides surfaces,
        LocalBrioPhaseColors provides phaseScheme,
        LocalBrioColors provides semantic,
        LocalBrioSerif provides serif,
        LocalBrioUi provides ui,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = brioTypography(serif, ui),
            shapes = BrioShapes,
            content = content,
        )
    }
}
