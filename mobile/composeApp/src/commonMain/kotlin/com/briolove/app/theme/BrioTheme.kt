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
 * Paleta autoral mineral/botânica do Ciclo a Dois (WCAG 2.2 AA >= 4.5:1).
 * Evita deliberadamente roxo/lavanda genérico e cremes clichês de template.
 */
object BrioPalette {
    val AlabasterPaper = Color(0xFFFAF7F5)
    val WarmCardSurface = Color(0xFFFFFFFF)
    val SoftMineralSurface = Color(0xFFF1EAE6)
    val SubtleBorder = Color(0xFFDFD2CB)
    val ObsidianPlumInk = Color(0xFF21171D)
    val MutedWarmInk = Color(0xFF5D4C55)

    val BotanicalRose = Color(0xFF8E244D)
    val BotanicalRoseContainer = Color(0xFFFCE8EF)
    val EstuaryTeal = Color(0xFF17635B)
    val EstuaryTealContainer = Color(0xFFE0F2EF)
    val OvulationEmerald = Color(0xFF1A6B41)
    val OvulationEmeraldContainer = Color(0xFFD9EFE3)
    val OchreAmber = Color(0xFF94560E)
    val OchreAmberContainer = Color(0xFFFCF1E1)
    val AlertBrick = Color(0xFFB42318)

    // Dark Mode
    val NightGround = Color(0xFF161114)
    val NightCard = Color(0xFF211A1E)
    val NightSoft = Color(0xFF2C2328)
    val NightBorder = Color(0xFF3E3138)
    val NightInk = Color(0xFFF5EDF1)
    val NightMuted = Color(0xFFC6B5BE)
    val NightRose = Color(0xFFF28FB3)
    val NightTeal = Color(0xFF6AD0C5)
    val NightAmber = Color(0xFFF0B873)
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
)

val LocalBrioColors = staticCompositionLocalOf {
    BrioSemanticColors(
        menstrualAccent = BrioPalette.BotanicalRose,
        menstrualContainer = BrioPalette.BotanicalRoseContainer,
        fertileAccent = BrioPalette.EstuaryTeal,
        fertileContainer = BrioPalette.EstuaryTealContainer,
        ovulationAccent = BrioPalette.OvulationEmerald,
        ovulationContainer = BrioPalette.OvulationEmeraldContainer,
        pmsAccent = BrioPalette.OchreAmber,
        pmsContainer = BrioPalette.OchreAmberContainer,
        subtleBorder = BrioPalette.SubtleBorder,
    )
}

private val LightScheme = lightColorScheme(
    primary = BrioPalette.BotanicalRose,
    onPrimary = Color.White,
    primaryContainer = BrioPalette.BotanicalRoseContainer,
    onPrimaryContainer = BrioPalette.ObsidianPlumInk,
    secondary = BrioPalette.EstuaryTeal,
    onSecondary = Color.White,
    secondaryContainer = BrioPalette.EstuaryTealContainer,
    onSecondaryContainer = BrioPalette.ObsidianPlumInk,
    tertiary = BrioPalette.OchreAmber,
    onTertiary = Color.White,
    tertiaryContainer = BrioPalette.OchreAmberContainer,
    onTertiaryContainer = BrioPalette.ObsidianPlumInk,
    background = BrioPalette.AlabasterPaper,
    onBackground = BrioPalette.ObsidianPlumInk,
    surface = BrioPalette.WarmCardSurface,
    onSurface = BrioPalette.ObsidianPlumInk,
    surfaceVariant = BrioPalette.SoftMineralSurface,
    onSurfaceVariant = BrioPalette.MutedWarmInk,
    outline = BrioPalette.SubtleBorder,
    error = BrioPalette.AlertBrick,
    onError = Color.White,
)

private val DarkScheme = darkColorScheme(
    primary = BrioPalette.NightRose,
    onPrimary = BrioPalette.NightGround,
    primaryContainer = Color(0xFF4C192E),
    onPrimaryContainer = BrioPalette.NightInk,
    secondary = BrioPalette.NightTeal,
    onSecondary = BrioPalette.NightGround,
    secondaryContainer = Color(0xFF123F3A),
    onSecondaryContainer = BrioPalette.NightInk,
    tertiary = BrioPalette.NightAmber,
    onTertiary = BrioPalette.NightGround,
    tertiaryContainer = Color(0xFF4A2E0B),
    onTertiaryContainer = BrioPalette.NightInk,
    background = BrioPalette.NightGround,
    onBackground = BrioPalette.NightInk,
    surface = BrioPalette.NightCard,
    onSurface = BrioPalette.NightInk,
    surfaceVariant = BrioPalette.NightSoft,
    onSurfaceVariant = BrioPalette.NightMuted,
    outline = BrioPalette.NightBorder,
    error = Color(0xFFF97066),
    onError = BrioPalette.NightGround,
)

private val BrioTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 33.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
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
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
)

private val BrioShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun BrioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val semantic = if (darkTheme) {
        BrioSemanticColors(
            menstrualAccent = BrioPalette.NightRose,
            menstrualContainer = Color(0xFF3E1828),
            fertileAccent = BrioPalette.NightTeal,
            fertileContainer = Color(0xFF143834),
            ovulationAccent = Color(0xFF7BE0A8),
            ovulationContainer = Color(0xFF143B26),
            pmsAccent = BrioPalette.NightAmber,
            pmsContainer = Color(0xFF3E2910),
            subtleBorder = BrioPalette.NightBorder,
        )
    } else {
        BrioSemanticColors(
            menstrualAccent = BrioPalette.BotanicalRose,
            menstrualContainer = BrioPalette.BotanicalRoseContainer,
            fertileAccent = BrioPalette.EstuaryTeal,
            fertileContainer = BrioPalette.EstuaryTealContainer,
            ovulationAccent = BrioPalette.OvulationEmerald,
            ovulationContainer = BrioPalette.OvulationEmeraldContainer,
            pmsAccent = BrioPalette.OchreAmber,
            pmsContainer = BrioPalette.OchreAmberContainer,
            subtleBorder = BrioPalette.SubtleBorder,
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
