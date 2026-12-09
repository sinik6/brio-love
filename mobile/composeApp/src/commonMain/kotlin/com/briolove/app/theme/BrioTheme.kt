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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.resources.Res
import com.briolove.app.resources.cormorant_garamond_400
import com.briolove.app.resources.cormorant_garamond_500
import com.briolove.app.resources.cormorant_garamond_600
import com.briolove.app.resources.plus_jakarta_sans_400
import com.briolove.app.resources.plus_jakarta_sans_500
import com.briolove.app.resources.plus_jakarta_sans_600
import org.jetbrains.compose.resources.Font

/**
 * Design System Híbrido Aura × Flo — tokens exatos do artboard `design-system/aura-flo/aura_flo_design_system_h_brido_1.html`.
 * Fundo Ivory/Creme, brilho Damasco, Âmbar/Ocre, Areia, Turquesa fértil e tinta morna (sem preto puro).
 */
object BrioPalette {
    // ===== AURA × FLO EXACT TOKENS (from HTML reference) =====
    val BgIvory = Color(0xFFFDF8F1)           // --bg-ivory
    val BgApricot = Color(0xFFF9E8D2)         // --bg-apricot
    val AccentAmber = Color(0xFFD88B30)       // --accent-amber
    val AccentAmberInk = Color(0xFF915711)    // --accent-amber-ink (AA on ivory)
    val AccentCoral = Color(0xFFE86480)       // --accent-coral
    val AccentCoralInk = Color(0xFFB32F4D)    // --accent-coral-ink
    val AccentCoralSoft = Color(0xFFFDECEF)   // coral container
    val AccentTeal = Color(0xFF22B5C4)        // --accent-teal
    val AccentTealInk = Color(0xFF0E7682)     // --accent-teal-ink
    val AccentTealSoft = Color(0xFFE4F6F8)    // teal container
    val BgMoss = Color(0xFF3B3F2D)            // --bg-moss
    val BgMossDeep = Color(0xFF26291C)        // --bg-moss-deep

    // Gradient stops for active wave
    val WaveActiveStart = Color(0xFFE5A44E)
    val WaveActiveEnd = Color(0xFFCD7B24)

    // Gradient stops for active tips (amber)
    val AmberGradientStart = Color(0xFFECAC56)
    val AmberGradientEnd = Color(0xFFD9852B)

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
    val BgGradientTop = Color(0xFFFDF8F1)
    val BgGradientMid = Color(0xFFFDF8F1)
    val BgGradientBase = Color(0xFFFDF8F1)

    // Ambient apricot orb — CSS: radial-gradient(circle, rgba(242,198,146,0.72) 0%, rgba(253,248,241,0) 70%)
    val AmbientGlow = Color(0xB8F2C692)
    val AmbientGlowSoft = Color(0x33F2C692)

    // Radial halos (legacy aliases)
    val HaloHeroInner = Color(0xFFEFC898)
    val HaloHeroOuter = Color(0xFFF5DEC0)
    val HaloLowerInner = Color(0xFFF2D6B3)

    // Wave track (inactive) — CSS #EFE1CE
    val WaveTrack = Color(0xFFEFE1CE)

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

    // Bottom nav inactive ink — CSS #9A9287
    val NavInactive = Color(0xFF9A9287)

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
    val InkDark = Color(0xFF25221E)           // --ink-dark
    val InkSecondary = Color(0xFF6B6359)      // slightly darker for AA
    val InkMuted = Color(0xFF7C746A)          // --ink-muted
    val InkPrimary = Color(0xFF3B3026)        // for active tip labels

    // Surface
    val SurfaceCard = Color(0xFFFFFFFF)
    val ChipWarmBg = Color(0xFFFBF1E3)
    val DividerWarm = Color(0xFFEFE7DC)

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
private fun brioSerifFamily(): FontFamily = FontFamily(
    Font(Res.font.cormorant_garamond_400, FontWeight.Normal),
    Font(Res.font.cormorant_garamond_500, FontWeight.Medium),
    Font(Res.font.cormorant_garamond_600, FontWeight.SemiBold),
)

@Composable
private fun brioUiFamily(): FontFamily = FontFamily(
    Font(Res.font.plus_jakarta_sans_400, FontWeight.Normal),
    Font(Res.font.plus_jakarta_sans_500, FontWeight.Medium),
    Font(Res.font.plus_jakarta_sans_600, FontWeight.SemiBold),
)

@Composable
private fun brioTypography(serif: FontFamily, ui: FontFamily): Typography = Typography(
    // Hero phase title: 36sp/600 (CSS .hero-serif-title), warm amber
    headlineLarge = TextStyle(
        fontFamily = serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.36).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = serif,
        fontWeight = FontWeight.Medium,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = serif,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 27.sp,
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
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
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
    content: @Composable () -> Unit,
) {
    val serif = brioSerifFamily()
    val ui = brioUiFamily()

    val semantic = if (darkTheme) {
        BrioSemanticColors(
            menstrualAccent = BrioPalette.NightCoral,
            menstrualContainer = Color(0xFF3E1C24),
            fertileAccent = BrioPalette.NightTeal,
            fertileContainer = Color(0xFF14353A),
            ovulationAccent = BrioPalette.NightAmber,
            ovulationContainer = BrioPalette.BgMoss,
            pmsAccent = BrioPalette.NightAmber,
            pmsContainer = Color(0xFF362815),
            subtleBorder = BrioPalette.StudioBorder,
            ambientGlowCenter = Color(0xFF4A3620),
            mossCard = BrioPalette.BgMossDeep,
            mossCardText = BrioPalette.StudioText,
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
            subtleBorder = BrioPalette.DividerWarm,
            ambientGlowCenter = BrioPalette.HaloHeroInner,
            mossCard = BrioPalette.BgMoss,
            mossCardText = BrioPalette.BgIvory,
        )
    }

    CompositionLocalProvider(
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
