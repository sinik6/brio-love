package com.briolove.app.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.state.BrioAppController
import com.briolove.app.state.DiarySectionFilter
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.BrioSurfaceTokens
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioSurfaces
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.ui.AuraAsteriskIcon
import com.briolove.app.ui.AuraDivider
import com.briolove.app.ui.AuraDnaIcon
import com.briolove.app.ui.AuraEditorialCard
import com.briolove.app.ui.AuraScreenTopBar
import com.briolove.app.ui.AuraThermometerIcon
import com.briolove.app.ui.BrioVectorGlyph
import com.briolove.app.ui.auraAmbientBackground
import com.briolove.app.ui.iosSpringPress
import com.briolove.app.ui.phaseAmbientBackground
import com.briolove.shared.cycle.BrioGlyphKey
import com.briolove.shared.cycle.LhTestResult
import com.briolove.shared.domain.ShareCategory
import com.briolove.shared.prediction.CyclePhase
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Artboard 04 — Meu Corpo / Níveis hormonais, biometria real do diário, exames laboratoriais e resumo clínico.
 */
private enum class HormoneSeries(val label: String) {
    ESTROGEN("Estrogênio"),
    PROGESTERONE("Progesterona"),
    TESTOSTERONE("Testosterona"),
    ;

    fun colorFor(surfaces: BrioSurfaceTokens): Color = when (this) {
        ESTROGEN -> surfaces.hormoneEstrogen
        PROGESTERONE -> surfaces.hormoneProgesterone
        TESTOSTERONE -> surfaces.hormoneTestosterone
    }
}

private fun hormoneValue(series: HormoneSeries, d: Float): Float = when (series) {
    HormoneSeries.ESTROGEN -> {
        val peak1 = 0.88f * exp(-((d - 13.2f) / 3.1f).pow(2f))
        val peak2 = 0.44f * exp(-((d - 21.5f) / 4.2f).pow(2f))
        minOf(0.95f, 0.1f + peak1 + peak2)
    }
    HormoneSeries.PROGESTERONE -> {
        val luteal = 0.78f * exp(-((d - 21f) / 4.6f).pow(2f))
        val daytime = if (d > 12f) luteal else 0.02f
        minOf(0.9f, 0.06f + daytime)
    }
    HormoneSeries.TESTOSTERONE -> {
        val bump = 0.24f * exp(-((d - 14f) / 3.5f).pow(2f))
        0.09f + bump
    }
}

private data class PhaseCopy(val manageTitle: String, val manageCopy: String)

private fun phaseCopyFor(phase: CyclePhase): PhaseCopy = when (phase) {
    CyclePhase.MENSTRUAL -> PhaseCopy(
        "Cuidando do corpo na menstruação",
        "Priorize hidratação morna, descanso restaurador e alimentos ricos em ferro e magnésio para suavizar contrações uterinas.",
    )
    CyclePhase.FOLLICULAR -> PhaseCopy(
        "Aproveitando a fase folicular",
        "Com o aumento da sensibilidade à insulina e da energia, treinos de força leve e novos projetos fluem com mais facilidade.",
    )
    CyclePhase.OVULATORY -> PhaseCopy(
        "Equilíbrio na janela ovulatória",
        "Pico de comunicação e vitalidade. Mantenha boa hidratação e observe sinais sutis como temperatura basal e secreção.",
    )
    CyclePhase.LUTEAL -> PhaseCopy(
        "Lidando com sintomas da fase lútea",
        "O tecido do folículo dominante forma o corpo lúteo, produzindo progesterona e estrogênio. Prefira movimentos suaves como yoga e vitaminas do complexo B.",
    )
}

private fun hormoneCopyFor(phase: CyclePhase): String = when (phase) {
    CyclePhase.MENSTRUAL -> "Estrogênio e progesterona estão em níveis baixos no início do ciclo, sinalizando a renovação do endométrio."
    CyclePhase.FOLLICULAR -> "O estrogênio sobe gradualmente enquanto os folículos amadurecem, elevando disposição, clareza mental e vitalidade."
    CyclePhase.OVULATORY -> "O estrogênio atinge o pico, disparando o aumento do hormônio luteinizante (LH), que leva à liberação do óvulo maduro."
    CyclePhase.LUTEAL -> "A progesterona assume o protagonismo após a ovulação, preparando o organismo e elevando levemente a temperatura basal."
}

@Composable
fun HormonesAndReportScreen(controller: BrioAppController) {
    val scope = rememberCoroutineScope()
    val ring = controller.ringState
    val currentPhase = controller.effectivePhase
    val surfaces = LocalBrioSurfaces.current
    val phaseColors = LocalBrioPhaseColors.current
    val phaseAccentInk = if (surfaces.isDark) phaseColors.ink else phaseColors.primary
    val isPartner = controller.activeRole == "parceiro"
    val canSeePhases = controller.canPartnerAccess(ShareCategory.FASES)
    val canSeeExams = controller.canPartnerAccess(ShareCategory.EXAMES)
    val canSeeSymptoms = controller.canPartnerAccess(ShareCategory.SINTOMAS)

    val maxCycleDay = maxOf(28, controller.prediction.medianCycleLengthDays)
    var isolated by remember { mutableStateOf<HormoneSeries?>(null) }
    var inspectedDay by remember(ring.cycleDay, maxCycleDay) {
        mutableStateOf(ring.cycleDay.coerceIn(1, maxCycleDay).toFloat())
    }
    val dayInt = inspectedDay.roundToInt().coerceIn(1, maxCycleDay)
    val copy = phaseCopyFor(currentPhase)

    var labHormone by remember { mutableStateOf("") }
    var labValue by remember { mutableStateOf("") }
    var labUnit by remember { mutableStateOf("") }
    var labRef by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .phaseAmbientBackground(),
    ) {
        AuraScreenTopBar(
            title = "Meu Corpo",
            onBack = null,
            titleSizeSp = 21f,
        )

        // Guarda Zero-Trust do parceiro (AC-10)
        if (!canSeePhases && !canSeeExams) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                AuraEditorialCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        BrioVectorGlyph(
                            key = BrioGlyphKey.SHIELD_SPACE,
                            tint = phaseColors.primary,
                            size = 20.dp,
                        )
                        Text(
                            text = "No tempinho dela",
                            fontFamily = LocalBrioSerif.current,
                            fontSize = 20.sp,
                            lineHeight = 23.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrioPalette.InkDark,
                        )
                    }
                    Text(
                        text = "Por enquanto, esses detalhes estão guardados só para ela — ou o compartilhamento está em uma pausa rápida.",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 12.sp,
                        lineHeight = 17.5.sp,
                        color = BrioPalette.InkMuted,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
            return
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 24.dp),
        ) {
            if (canSeePhases) {
                // Card 1 — spline hormonal + scrubber interativo
                AuraEditorialCard(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        modifier = Modifier.padding(bottom = 8.dp),
                    ) {
                        AuraDnaIcon(size = 20.dp, tint = phaseColors.primary)
                        Text(
                            text = "Níveis hormonais",
                            fontFamily = LocalBrioSerif.current,
                            fontSize = 22.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = surfaces.inkPrimary,
                        )
                    }
                    Text(
                        text = hormoneCopyFor(currentPhase),
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                        color = surfaces.inkMuted,
                    )

                    HormoneSpline(
                        currentDay = dayInt,
                        maxDay = maxCycleDay,
                        isolated = isolated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp)
                            .padding(top = 8.dp),
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 8.dp),
                    ) {
                        HormoneSeries.entries.forEach { series ->
                            val dimmed = isolated != null && isolated != series
                            val seriesColor = series.colorFor(surfaces)
                            Text(
                                text = series.label,
                                fontFamily = LocalBrioUi.current,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = seriesColor.copy(alpha = if (dimmed) 0.34f else 1f),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isolated == series) seriesColor.copy(alpha = 0.14f) else Color.Transparent,
                                    )
                                    .clickable(role = Role.Button) {
                                        isolated = if (isolated == series) null else series
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 2.dp),
                    ) {
                        Text(
                            text = "Curva educativa · Dia $dayInt de $maxCycleDay",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = surfaces.inkSecondary,
                        )
                        val todayClamped = ring.cycleDay.coerceIn(1, maxCycleDay)
                        if (dayInt != todayClamped) {
                            Text(
                                text = "Hoje (Dia $todayClamped)",
                                fontFamily = LocalBrioUi.current,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = phaseAccentInk,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(role = Role.Button) { inspectedDay = todayClamped.toFloat() }
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }

                    AuraDayScrubber(
                        value = inspectedDay,
                        maxDay = maxCycleDay,
                        onValueChange = { inspectedDay = it },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Card 2 — manejo da fase
                AuraEditorialCard(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        modifier = Modifier.padding(bottom = 6.dp),
                    ) {
                        AuraAsteriskIcon(size = 19.dp)
                        Text(
                            text = copy.manageTitle,
                            fontFamily = LocalBrioSerif.current,
                            fontSize = 19.sp,
                            lineHeight = 21.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrioPalette.InkDark,
                        )
                    }
                    Text(
                        text = copy.manageCopy,
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                        color = BrioPalette.InkMuted,
                    )
                }
            }

            // Bio strip real — Temperatura Basal e Teste de LH do diário de hoje (INV-01 / AC-08)
            if (!isPartner || canSeeSymptoms) {
                val todayLog = controller.getDailyLogForDate(controller.today)
                val tempText = todayLog?.basalTempCelsius?.let {
                    "${it.toString().replace('.', ',')} °C"
                } ?: "Não anotada"
                val lhText = when (todayLog?.lhTest) {
                    LhTestResult.POSITIVO -> "Pico positivo"
                    LhTestResult.NEGATIVO -> "Negativo"
                    LhTestResult.INDETERMINADO -> "Indeterminado"
                    null -> "Sem teste hoje"
                }
                val openBioNotes: (() -> Unit)? = if (!isPartner) {
                    { controller.openDailyLog(controller.today, DiarySectionFilter.NOTES) }
                } else {
                    null
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                ) {
                    BioPill(
                        value = tempText,
                        label = "Temp. Basal",
                        icon = { AuraThermometerIcon(size = 17.dp, tint = phaseColors.primary) },
                        onClick = openBioNotes,
                        modifier = Modifier.weight(1f),
                    )
                    BioPill(
                        value = lhText,
                        label = "Teste de LH",
                        icon = {
                            BrioVectorGlyph(
                                key = BrioGlyphKey.SPARKLE,
                                tint = phaseColors.primary,
                                size = 17.dp,
                            )
                        },
                        onClick = openBioNotes,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Card 3 — Exames laboratoriais (separados da curva educativa — RF22 / AC-08)
            if (canSeeExams) {
                AuraEditorialCard(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                ) {
                    Text(
                        text = "Exames laboratoriais",
                        fontFamily = LocalBrioSerif.current,
                        fontSize = 19.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrioPalette.InkDark,
                    )
                    Text(
                        text = "Resultados reais de laboratório guardados separadamente da curva típica educativa.",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = BrioPalette.InkMuted,
                        modifier = Modifier.padding(top = 3.dp, bottom = 10.dp),
                    )

                    if (controller.labResults.isEmpty()) {
                        Text(
                            text = "Nenhum exame registrado por aqui ainda.",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.5.sp,
                            color = BrioPalette.InkSecondary,
                            modifier = Modifier.padding(bottom = if (!isPartner) 10.dp else 0.dp),
                        )
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = if (!isPartner) 12.dp else 0.dp),
                        ) {
                            controller.labResults.forEach { lab ->
                                key(lab.id) {
                                    val dateStr = "${lab.date.dayOfMonth.toString().padStart(2, '0')}/${lab.date.monthNumber.toString().padStart(2, '0')}/${lab.date.year}"
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(BrioPalette.ChipWarmBg)
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text(
                                                text = lab.hormone,
                                                fontFamily = LocalBrioUi.current,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BrioPalette.InkDark,
                                            )
                                            Text(
                                                text = "${lab.value.toString().replace('.', ',')} ${lab.unit}",
                                                fontFamily = LocalBrioUi.current,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = phaseAccentInk,
                                            )
                                        }
                                        val meta = buildList {
                                            add(dateStr)
                                            lab.labReference?.let { add("Ref.: $it") }
                                        }.joinToString(" · ")
                                        Text(
                                            text = meta,
                                            fontFamily = LocalBrioUi.current,
                                            fontSize = 10.5.sp,
                                            color = BrioPalette.InkMuted,
                                            modifier = Modifier.padding(top = 2.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!isPartner) {
                        AuraDivider(modifier = Modifier.padding(bottom = 10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            CompactLabField(
                                value = labHormone,
                                placeholder = "Hormônio",
                                onValueChange = { labHormone = it },
                                modifier = Modifier.weight(1.25f),
                            )
                            CompactLabField(
                                value = labValue,
                                placeholder = "Valor",
                                onValueChange = { labValue = it },
                                modifier = Modifier.weight(0.80f),
                            )
                            CompactLabField(
                                value = labUnit,
                                placeholder = "Unidade",
                                onValueChange = { labUnit = it },
                                modifier = Modifier.weight(0.95f),
                            )
                        }
                        CompactLabField(
                            value = labRef,
                            placeholder = "Referência opcional",
                            onValueChange = { labRef = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(top = 10.dp)
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(phaseColors.primary)
                                .iosSpringPress()
                                .clickable(role = Role.Button) {
                                    val beforeCount = controller.labResults.size
                                    controller.addLabResult(
                                        hormone = labHormone,
                                        valueText = labValue,
                                        unit = labUnit,
                                        reference = labRef,
                                    )
                                    if (controller.labResults.size > beforeCount) {
                                        labHormone = ""
                                        labValue = ""
                                        labUnit = ""
                                        labRef = ""
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                        ) {
                            Text(
                                text = "Adicionar exame",
                                fontFamily = LocalBrioUi.current,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = LocalBrioPhaseColors.current.onPrimary,
                            )
                        }
                    }
                }
            }

            // Card 4 — Resumo clínico para consulta (apenas titular — AC-08 / AC-10)
            if (!isPartner) {
                AuraEditorialCard(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                ) {
                    Text(
                        text = "Resumo para consulta",
                        fontFamily = LocalBrioSerif.current,
                        fontSize = 19.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrioPalette.InkDark,
                    )
                    Text(
                        text = "Gere um resumo estruturado com ciclos, sintomas em linguagem médica e exames para levar à sua consulta.",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = BrioPalette.InkMuted,
                        modifier = Modifier.padding(top = 3.dp, bottom = 10.dp),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(phaseColors.primary)
                                .iosSpringPress()
                                .clickable(role = Role.Button) {
                                    scope.launch { controller.exportClinicalReport("pdf") }
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                        ) {
                            Text(
                                text = "Preparar resumo PDF",
                                fontFamily = LocalBrioUi.current,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = LocalBrioPhaseColors.current.onPrimary,
                                maxLines = 1,
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(surfaces.surfaceChip)
                                .border(1.dp, surfaces.borderHairline, RoundedCornerShape(999.dp))
                                .iosSpringPress()
                                .clickable(role = Role.Button) {
                                    scope.launch { controller.exportClinicalReport("json") }
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                        ) {
                            Text(
                                text = "Exportar JSON",
                                fontFamily = LocalBrioUi.current,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrioPalette.InkDark,
                                maxLines = 1,
                            )
                        }
                    }

                    controller.lastExportSummary?.let { summary ->
                        Text(
                            text = summary,
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = BrioPalette.InkSecondary,
                            modifier = Modifier
                                .padding(top = 10.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrioPalette.ChipWarmBg)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactLabField(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaces = LocalBrioSurfaces.current
    val phaseColors = LocalBrioPhaseColors.current
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(surfaces.surfaceChip)
            .border(1.dp, surfaces.borderHairline, RoundedCornerShape(12.dp))
            .semantics { contentDescription = placeholder }
            .padding(horizontal = 10.dp),
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                fontFamily = LocalBrioUi.current,
                fontSize = 11.sp,
                color = surfaces.inkMuted,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = LocalBrioUi.current,
                fontSize = 11.5.sp,
                color = surfaces.inkPrimary,
            ),
            cursorBrush = SolidColor(phaseColors.primary),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun BioPill(
    value: String,
    label: String,
    icon: @Composable () -> Unit,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(BrioPalette.SurfaceCard)
            .border(1.dp, BrioPalette.CardHairline, RoundedCornerShape(16.dp))
            .then(
                if (onClick != null) {
                    Modifier
                        .iosSpringPress()
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Anotar $label no diário",
                            onClick = onClick,
                        )
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 12.dp, vertical = 11.dp),
    ) {
        icon()
        Column {
            Text(
                text = value,
                fontFamily = LocalBrioUi.current,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = BrioPalette.InkDark,
                maxLines = 1,
            )
            Text(
                text = label,
                fontFamily = LocalBrioUi.current,
                fontSize = 11.sp,
                color = BrioPalette.InkMuted,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun HormoneSpline(
    currentDay: Int,
    maxDay: Int,
    isolated: HormoneSeries?,
    modifier: Modifier = Modifier,
) {
    val surfaces = LocalBrioSurfaces.current
    val fullPath = remember { Path() }
    val activePath = remember { Path() }
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        reveal.animateTo(1f, tween(durationMillis = 2000, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)))
    }
    val animDay by animateFloatAsState(
        targetValue = currentDay.toFloat(),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessVeryLow),
        label = "hormoneSplineDay",
    )

    val span = (maxDay - 1).coerceAtLeast(1).toFloat()

    Canvas(modifier = modifier) {
        val padX = 8.dp.toPx()
        val padY = 12.dp.toPx()
        val w = size.width
        val h = size.height
        fun toX(d: Float) = padX + ((d - 1f) / span) * (w - padX * 2f)
        fun toY(v: Float) = h - padY - v * (h - padY * 2f)
        fun normalizedCurveDay(d: Float) = 1f + ((d - 1f) / span) * 27f

        drawLine(
            color = surfaces.divider,
            start = Offset(padX, h - padY),
            end = Offset(w - padX, h - padY),
            strokeWidth = 1.dp.toPx(),
        )

        val maxFullDay = 1f + span * reveal.value
        val targetDay = 1f + (animDay - 1f) * reveal.value

        HormoneSeries.entries.forEach { series ->
            val seriesColor = series.colorFor(surfaces)
            val opFull = if (isolated != null && isolated != series) 0.14f else 1f
            val opFade = if (isolated != null && isolated != series) 0.05f else 0.18f

            fullPath.reset()
            var d = 1f
            while (d <= maxFullDay) {
                val x = toX(d)
                val y = toY(hormoneValue(series, normalizedCurveDay(d)))
                if (d == 1f) fullPath.moveTo(x, y) else fullPath.lineTo(x, y)
                d += 0.5f
            }
            fullPath.lineTo(toX(maxFullDay), toY(hormoneValue(series, normalizedCurveDay(maxFullDay))))
            drawPath(
                path = fullPath,
                color = seriesColor,
                alpha = opFade,
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
            )

            activePath.reset()
            var a = 1f
            while (a <= targetDay) {
                val x = toX(a)
                val y = toY(hormoneValue(series, normalizedCurveDay(a)))
                if (a == 1f) activePath.moveTo(x, y) else activePath.lineTo(x, y)
                a += 0.5f
            }
            activePath.lineTo(toX(targetDay), toY(hormoneValue(series, normalizedCurveDay(targetDay))))
            drawPath(
                path = activePath,
                color = seriesColor,
                alpha = opFull,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
            )

            val cx = toX(targetDay)
            val cy = toY(hormoneValue(series, normalizedCurveDay(targetDay)))
            drawCircle(color = seriesColor, radius = 4.2.dp.toPx(), center = Offset(cx, cy), alpha = opFull)
            drawCircle(
                color = surfaces.surfaceCard,
                radius = 4.2.dp.toPx(),
                center = Offset(cx, cy),
                alpha = opFull,
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }
    }
}

@Composable
private fun AuraDayScrubber(
    value: Float,
    maxDay: Int,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaces = LocalBrioSurfaces.current
    val phaseColors = LocalBrioPhaseColors.current
    val span = (maxDay - 1).coerceAtLeast(1).toFloat()
    val fraction = ((value - 1f) / span).coerceIn(0f, 1f)

    fun emitFraction(rawFraction: Float) {
        val next = 1f + rawFraction.coerceIn(0f, 1f) * span
        onValueChange(next.coerceIn(1f, maxDay.toFloat()))
    }

    Canvas(
        modifier = modifier
            .height(28.dp)
            .pointerInput(maxDay) {
                detectTapGestures { offset ->
                    if (size.width > 0) emitFraction(offset.x / size.width)
                }
            }
            .pointerInput(maxDay) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    if (size.width > 0) emitFraction(change.position.x / size.width)
                }
            }
            .semantics {
                contentDescription = "Explorar curva educativa: dia ${value.roundToInt()} de $maxDay"
            },
    ) {
        val cy = size.height / 2f
        val r = 7.dp.toPx()
        val startX = r
        val endX = (size.width - r).coerceAtLeast(startX)
        val tx = startX + fraction * (endX - startX)

        drawLine(
            color = surfaces.waveTrack,
            start = Offset(startX, cy),
            end = Offset(endX, cy),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = phaseColors.primary,
            start = Offset(startX, cy),
            end = Offset(tx, cy),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = if (surfaces.isDark) surfaces.inkPrimary else surfaces.surfaceCard,
            radius = r,
            center = Offset(tx, cy),
        )
        drawCircle(
            color = phaseColors.primary,
            radius = r,
            center = Offset(tx, cy),
            style = Stroke(width = 2.dp.toPx()),
        )
    }
}
