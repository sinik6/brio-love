package com.briolove.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.theme.LocalBrioSurfaces
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.theme.ThemeMode
import com.briolove.app.theme.brioSurfaceTokensFor
import com.briolove.app.theme.contrastRatio
import com.briolove.app.theme.phaseColorSchemeFor
import com.briolove.app.theme.wcagBadgeFor
import com.briolove.shared.prediction.CyclePhase
import kotlin.math.roundToInt

/**
 * Inspetor visual de tema e contraste WCAG 2.2 AA (t19 AC-08).
 *
 * Ferramenta local de diagnóstico (debug/desktop): não lê nem exibe PII,
 * não acessa notas/sintomas/fotos e não persiste preferências clínicas.
 */
@Composable
fun ThemeInspectorOverlay(
    currentMode: ThemeMode,
    currentPhase: CyclePhase,
    currentFertile: Boolean,
    mossEnabled: Boolean,
    onClose: () -> Unit,
    onApplyThemeMode: (ThemeMode) -> Unit,
    onToggleMoss: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var previewDark by remember { mutableStateOf(currentMode != ThemeMode.LIGHT) }
    var previewPhase by remember { mutableStateOf(currentPhase) }
    var previewFertile by remember { mutableStateOf(currentFertile) }
    var previewMoss by remember { mutableStateOf(mossEnabled) }

    val surfaces = brioSurfaceTokensFor(previewDark)
    val phaseScheme = phaseColorSchemeFor(previewPhase, previewFertile, previewDark)
    val ui = LocalBrioUi.current
    val hostSurfaces = LocalBrioSurfaces.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(hostSurfaces.scrim)
            .clickable(onClick = onClose),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(surfaces.surfaceElevated)
                .border(1.dp, surfaces.borderHairline, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .clickable(enabled = false) {}
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Inspetor de tema (Debug)",
                        fontFamily = ui,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = surfaces.inkPrimary,
                    )
                    Text(
                        text = "Tokens WCAG 2.2 AA · sem dados pessoais",
                        fontFamily = ui,
                        fontSize = 11.5.sp,
                        color = surfaces.inkMuted,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(surfaces.surfaceChip)
                        .border(1.dp, surfaces.borderHairline, RoundedCornerShape(999.dp))
                        .clickable(role = Role.Button, onClick = onClose)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Text("Fechar", fontFamily = ui, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = surfaces.inkPrimary)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ThemeMode.entries.forEach { mode ->
                    val active = currentMode == mode
                    val label = when (mode) {
                        ThemeMode.SYSTEM -> "Sistema"
                        ThemeMode.LIGHT -> "Claro"
                        ThemeMode.DARK -> "Escuro"
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) phaseScheme.primary else surfaces.surfaceChip)
                            .clickable(role = Role.Button) {
                                previewDark = mode != ThemeMode.LIGHT
                                onApplyThemeMode(mode)
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            fontFamily = ui,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (active) phaseScheme.onPrimary else surfaces.inkPrimary,
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                val options = listOf(
                    Triple("Menstr.", CyclePhase.MENSTRUAL, false),
                    Triple("Folic.", CyclePhase.FOLLICULAR, false),
                    Triple("Fértil", CyclePhase.FOLLICULAR, true),
                    Triple("Ovul.", CyclePhase.OVULATORY, true),
                    Triple("Lútea", CyclePhase.LUTEAL, false),
                )
                options.forEach { (label, p, fertile) ->
                    val selected = previewPhase == p && previewFertile == fertile
                    val ps = phaseColorSchemeFor(p, fertile, previewDark)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) ps.container else surfaces.surfaceCard)
                            .border(1.dp, if (selected) ps.primary else surfaces.borderHairline, RoundedCornerShape(10.dp))
                            .clickable {
                                previewPhase = p
                                previewFertile = fertile
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(label, fontFamily = ui, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = ps.ink)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (previewMoss) surfaces.mossCardBg else surfaces.surfaceCard)
                    .border(1.dp, surfaces.borderHairline, RoundedCornerShape(12.dp))
                    .clickable {
                        previewMoss = !previewMoss
                        onToggleMoss(previewMoss)
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Modo Musgo na tela de Fases",
                    fontFamily = ui,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (previewMoss) surfaces.mossCardInk else surfaces.inkPrimary,
                )
                Text(
                    text = if (previewMoss) "ON" else "OFF",
                    fontFamily = ui,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (previewMoss) surfaces.mossCardInk else surfaces.inkMuted,
                )
            }

            SwatchRow("bgCanvas / inkPrimary", surfaces.bgCanvas, surfaces.inkPrimary, ui)
            SwatchRow("surfaceCard / inkSecondary", surfaces.surfaceCard, surfaces.inkSecondary, ui)
            SwatchRow("surfaceCard / inkMuted", surfaces.surfaceCard, surfaces.inkMuted, ui)
            SwatchRow("navSurface / navInactive", surfaces.navSurface, surfaces.navInactive, ui)
            SwatchRow("mossCardBg / mossCardInk", surfaces.mossCardBg, surfaces.mossCardInk, ui)
            SwatchRow("phase.bg / phase.ink", phaseScheme.bg, phaseScheme.ink, ui)
            SwatchRow("phase.container / phase.ink", phaseScheme.container, phaseScheme.ink, ui)
            SwatchRow("phase.primary / onPrimary", phaseScheme.primary, phaseScheme.onPrimary, ui)

            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun SwatchRow(
    label: String,
    bg: Color,
    fg: Color,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
) {
    val ratio = ((contrastRatio(fg, bg) * 10.0).roundToInt() / 10.0)
    val badge = wcagBadgeFor(fg, bg)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(fg),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "$label · ${colorHex(bg)}",
                fontFamily = fontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = fg,
            )
        }
        Text(
            text = "${ratio}:1 $badge",
            fontFamily = fontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
        )
    }
}

private fun colorHex(color: Color): String {
    val r = (color.red * 255f).roundToInt().coerceIn(0, 255)
    val g = (color.green * 255f).roundToInt().coerceIn(0, 255)
    val b = (color.blue * 255f).roundToInt().coerceIn(0, 255)
    return "#" + "%02X%02X%02X".format(r, g, b)
}
