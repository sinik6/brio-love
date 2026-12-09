package com.briolove.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Design System Híbrido Aura × Flo (Warm Ivory, Apricot, Amber, Coral, Teal & Editorial Moss).
 * Mantém contraste WCAG 2.2 AA (>= 4.5:1) para textos e elementos interativos.
 */
object BrioPalette {
    // Light Mode (Aura × Flo Ivory & Apricot)
    val BgIvory = Color(0xFFFDF8F1)
    val BgApricot = Color(0xFFF9E8D2)
    val WarmCard = Color(0xFFFFFFFF)
    val InkDark = Color(0xFF25221E)
    val InkMuted = Color(0xFF6B6359) // Escurecido levemente para >= 4.5:1 sobre #FDF8F1
    val SubtleBorder = Color(0xFFEBDCCB)

    val AccentAmber = Color(0xFFD88B30)
    val AccentAmberInk = Color(0xFF915711) // Contraste AA sobre Ivory
    val AccentCoral = Color(0xFFE86480)
    val AccentCoralInk = Color(0xFFB32F4D)
    val AccentCoralSoft = Color(0xFFFDECEF)
    val AccentTeal = Color(0xFF22B5C4)
    val AccentTealInk = Color(0xFF0E7682)
    val AccentTealSoft = Color(0xFFE4F6F8)
    val BgMoss = Color(0xFF3B3F2D)
    val BgMossDeep = Color(0xFF26291C)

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
        subtleBorder = BrioPalette.SubtleBorder,
        ambientGlowCenter = Color(0xFFF2C692),
        mossCard = BrioPalette.BgMoss,
        mossCardText = BrioPalette.BgIvory,
    )
}

private val LightScheme = lightColorScheme(
    primary = BrioPalette.AccentAmberInk,
    onPrimary = Color.White,
    primaryContainer = BrioPalette.BgApricot,
    onPrimaryContainer = BrioPalette.InkDark,
    secondary = BrioPalette.AccentTealInk,
    onSecondary = Color.White,
    secondaryContainer = BrioPalette.AccentTealSoft,
    onSecondaryContainer = BrioPalette.InkDark,
    tertiary = BrioPalette.AccentCoralInk,
    onTertiary = Color.White,
    tertiaryContainer = BrioPalette.AccentCoralSoft,
    onTertiaryContainer = BrioPalette.InkDark,
    background = BrioPalette.BgIvory,
    onBackground = BrioPalette.InkDark,
    surface = BrioPalette.WarmCard,
    onSurface = BrioPalette.InkDark,
    surfaceVariant = BrioPalette.BgApricot,
    onSurfaceVariant = BrioPalette.InkMuted,
    outline = BrioPalette.SubtleBorder,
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

private val BrioTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 23.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.5.sp,
        lineHeight = 23.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
)

private val BrioShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
)

@Composable
fun BrioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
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
            subtleBorder = BrioPalette.SubtleBorder,
            ambientGlowCenter = Color(0xFFF2C692),
            mossCard = BrioPalette.BgMoss,
            mossCardText = BrioPalette.BgIvory,
        )
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalBrioColors provides semantic) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = BrioTypography,
            shapes = BrioShapes,
            content = content,
        )
    }
}
