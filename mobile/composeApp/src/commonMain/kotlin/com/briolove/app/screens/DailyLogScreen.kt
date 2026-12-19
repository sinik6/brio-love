package com.briolove.app.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.state.BrioAppController
import com.briolove.app.state.DiarySectionFilter
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioSurfaces
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.ui.AuraCheckIcon
import com.briolove.app.ui.AuraEditorialCard
import com.briolove.app.ui.AuraKicker
import com.briolove.app.ui.AuraScreenTopBar
import com.briolove.app.ui.AuraSlider
import com.briolove.app.ui.BrioSelectablePill
import com.briolove.app.ui.BrioVectorGlyph
import com.briolove.app.ui.MoodEmoji4ColumnGrid
import com.briolove.app.ui.SymptomEmoji4ColumnGrid
import com.briolove.app.ui.auraAmbientBackground
import com.briolove.app.ui.phaseAmbientBackground
import com.briolove.app.ui.iosSpringPress
import com.briolove.shared.cycle.BrioGlyphKey
import com.briolove.shared.cycle.ClinicalCycleTaxonomy
import com.briolove.shared.cycle.DesireLevel
import com.briolove.shared.cycle.FlowLevel
import com.briolove.shared.cycle.LhTestResult
import com.briolove.shared.cycle.MoodGroup
import com.briolove.shared.cycle.SymptomGroup
import com.briolove.shared.cycle.WishGroup
import kotlin.math.roundToInt

private enum class DiarySectionTab(val label: String, val glyph: BrioGlyphKey) {
    ALL("Visão completa", BrioGlyphKey.SPARKLE),
    FLOW("Menstruação e fluxo", BrioGlyphKey.DROPLET),
    MOODS("Humor e sentimentos", BrioGlyphKey.LOTUS),
    BODY("Sintomas e muco", BrioGlyphKey.WAVE),
    LIBIDO("Libido e vontades", BrioGlyphKey.FLAME),
    NOTES("Escrever nota", BrioGlyphKey.CHAT_HEART),
}

private fun DiarySectionFilter.toTab(): DiarySectionTab = when (this) {
    DiarySectionFilter.ALL -> DiarySectionTab.ALL
    DiarySectionFilter.FLOW -> DiarySectionTab.FLOW
    DiarySectionFilter.MOODS -> DiarySectionTab.MOODS
    DiarySectionFilter.BODY -> DiarySectionTab.BODY
    DiarySectionFilter.LIBIDO -> DiarySectionTab.LIBIDO
    DiarySectionFilter.NOTES -> DiarySectionTab.NOTES
}

/**
 * Diário do ciclo completo (RF09–RF14) — 60+ opções clínicas e emocionais
 * no visual editorial Aura × Flo: cards 22dp, títulos serif, pills de
 * sintomas, sliders âmbar e nota privada por padrão.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyLogScreen(controller: BrioAppController) {
    val targetDate = controller.dailyLogTargetDate ?: controller.today
    val existing = controller.getDailyLogForDate(targetDate)
    val existingNote = remember(targetDate) { controller.getPrivateNoteForDate(targetDate) }

    var activeSection by remember(controller.dailyLogInitialSection, targetDate) {
        mutableStateOf(controller.dailyLogInitialSection.toTab())
    }
    var selectedFlow by remember { mutableStateOf(FlowLevel.MEDIO) }

    val selectedMoods = remember(targetDate) {
        mutableStateListOf<String>().apply {
            addAll(existing?.moods.orEmpty())
        }
    }
    var moodIntensity by remember(targetDate) { mutableStateOf((existing?.moodIntensity ?: 3).toFloat()) }

    val painValues = remember(targetDate) {
        mutableStateMapOf<String, Float>().apply {
            ClinicalCycleTaxonomy.painScales.forEach { spec ->
                put(spec.key, (existing?.pains?.get(spec.key) ?: 0).toFloat())
            }
        }
    }

    val selectedSensations = remember(targetDate) {
        mutableStateListOf<String>().apply {
            addAll(existing?.sensations.orEmpty())
        }
    }
    var selectedDesire by remember(targetDate) { mutableStateOf(existing?.desire) }
    val selectedWishes = remember(targetDate) {
        mutableStateListOf<String>().apply {
            addAll(existing?.wishes.orEmpty())
        }
    }

    var basalTempText by remember(targetDate) { mutableStateOf(existing?.basalTempCelsius?.toString().orEmpty()) }
    var selectedLhTest by remember(targetDate) { mutableStateOf(existing?.lhTest) }
    var privateNote by remember(targetDate) { mutableStateOf(existingNote?.text.orEmpty()) }
    var shareNote by remember(targetDate) { mutableStateOf(existingNote?.shared ?: false) }

    val activePhase = controller.ringState.phase
    val phaseProfile = ClinicalCycleTaxonomy.profileFor(activePhase)

    val phaseColors = LocalBrioPhaseColors.current
    val surfaces = LocalBrioSurfaces.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .phaseAmbientBackground(),
    ) {
        AuraScreenTopBar(
            title = "Diário do ciclo",
            onBack = { controller.handleBackPress() },
            titleSizeSp = 19f,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = targetDate.let { d ->
                    val months = listOf("janeiro", "fevereiro", "março", "abril", "maio", "junho", "julho", "agosto", "setembro", "outubro", "novembro", "dezembro")
                    "${d.dayOfMonth} de ${months[d.monthNumber - 1]}"
                },
                fontFamily = LocalBrioSerif.current,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = BrioPalette.InkDark,
            )
            Text(
                text = "${phaseProfile.titlePtBr} · Nenhum campo é obrigatório. Seus registros alimentam sugestões personalizadas e ficam cifrados localmente.",
                fontFamily = LocalBrioUi.current,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = BrioPalette.InkMuted,
            )

            // Filtro rápido em pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                DiarySectionTab.entries.forEach { section ->
                    BrioSelectablePill(
                        label = section.label,
                        selected = activeSection == section,
                        onClick = { activeSection = section },
                        glyph = section.glyph,
                    )
                }
            }

            AnimatedContent(
                targetState = activeSection,
                transitionSpec = {
                    fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                        fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
                },
                label = "diarySectionSwitch",
            ) { section ->
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // 1. Menstruação e fluxo (RF05)
                    if (section == DiarySectionTab.ALL || section == DiarySectionTab.FLOW) {
                        AuraEditorialCard {
                            DiaryCardTitle(BrioGlyphKey.DROPLET, "Menstruação e fluxo")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 10.dp),
                            ) {
                                FlowLevel.entries.forEach { level ->
                                    BrioSelectablePill(
                                        label = level.labelPtBr,
                                        selected = selectedFlow == level,
                                        onClick = { selectedFlow = level },
                                        glyph = level.glyph,
                                        selectedAccent = phaseColors.primary,
                                        selectedContainer = phaseColors.container,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            AuraOutlinePill(
                                label = "Registrar início de menstruação nesta data",
                                accent = if (surfaces.isDark) phaseColors.ink else phaseColors.primary,
                                onClick = {
                                    controller.recordCyclePeriod(
                                        startDate = targetDate,
                                        endDate = null,
                                        flowLevel = selectedFlow,
                                    )
                                },
                            )
                        }
                    }

                    // 2. Humor e sentimentos (RF09)
                    if (section == DiarySectionTab.ALL || section == DiarySectionTab.MOODS) {
                        AuraEditorialCard {
                            DiaryCardTitle(
                                BrioGlyphKey.LOTUS,
                                "Humor e sentimentos · ${moodIntensity.roundToInt()}/5",
                            )
                            Text(
                                text = phaseProfile.neuroAndMoodPtBr,
                                fontFamily = LocalBrioUi.current,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = BrioPalette.InkMuted,
                                modifier = Modifier.padding(top = 4.dp),
                            )

                            MoodGroup.entries.forEach { group ->
                                GroupLabel(group.titlePtBr, BrioPalette.AccentAmberInk)
                                MoodEmoji4ColumnGrid(
                                    options = ClinicalCycleTaxonomy.moodOptions.filter { it.group == group },
                                    selectedKeys = selectedMoods,
                                    onToggle = { key ->
                                        if (key in selectedMoods) selectedMoods.remove(key) else selectedMoods.add(key)
                                    },
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                            }

                            Text(
                                text = "Intensidade geral do humor: ${moodIntensity.roundToInt()} de 5",
                                fontFamily = LocalBrioUi.current,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BrioPalette.InkDark,
                                modifier = Modifier.padding(top = 12.dp),
                            )
                            AuraSlider(
                                value = moodIntensity,
                                onValueChange = { moodIntensity = it },
                                valueRange = 1f..5f,
                                steps = 4,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }

                    // 3. Dores, sensações, sono e muco (RF10/RF11)
                    if (section == DiarySectionTab.ALL || section == DiarySectionTab.BODY) {
                        AuraEditorialCard {
                            DiaryCardTitle(BrioGlyphKey.FLAME, "Escala de dores (0 a 10)")
                            ClinicalCycleTaxonomy.painScales.forEach { painSpec ->
                                val currentVal = painValues[painSpec.key] ?: 0f
                                Column(modifier = Modifier.padding(top = 8.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    ) {
                                        BrioVectorGlyph(
                                            key = painSpec.glyph,
                                            tint = if (surfaces.isDark) phaseColors.ink else phaseColors.primary,
                                            size = 15.dp,
                                        )
                                        Text(
                                            text = "${painSpec.labelPtBr} · ${currentVal.roundToInt()}/10",
                                            fontFamily = LocalBrioUi.current,
                                            fontSize = 11.sp,
                                            fontWeight = if (currentVal.roundToInt() > 0) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (currentVal.roundToInt() > 0) BrioPalette.InkDark else BrioPalette.InkMuted,
                                        )
                                    }
                                    AuraSlider(
                                        value = currentVal,
                                        onValueChange = { painValues[painSpec.key] = it },
                                        valueRange = 0f..10f,
                                        steps = 10,
                                    )
                                }
                            }

                            GroupLabel("Sensações físicas, sono e muco", if (surfaces.isDark) phaseColors.ink else phaseColors.primary, topPadding = 10.dp)
                            SymptomGroup.entries
                                .filter { it != SymptomGroup.CLIMA_DESEJO }
                                .forEach { group ->
                                    GroupLabel(group.titlePtBr, BrioPalette.InkMuted, topPadding = 8.dp)
                                    SymptomEmoji4ColumnGrid(
                                        options = ClinicalCycleTaxonomy.symptomOptions.filter { it.group == group },
                                        selectedKeys = selectedSensations,
                                        onToggle = { key ->
                                            if (key in selectedSensations) selectedSensations.remove(key) else selectedSensations.add(key)
                                        },
                                        modifier = Modifier.padding(top = 6.dp),
                                    )
                                }
                        }
                    }

                    // 4. Libido, desejo e vontades (RF13/RF14)
                    if (section == DiarySectionTab.ALL || section == DiarySectionTab.LIBIDO) {
                        AuraEditorialCard {
                            DiaryCardTitle(BrioGlyphKey.FLAME, "Libido, desejos e vontades")
                            Text(
                                text = phaseProfile.libidoDynamicsPtBr,
                                fontFamily = LocalBrioUi.current,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = BrioPalette.InkMuted,
                                modifier = Modifier.padding(top = 4.dp),
                            )

                            GroupLabel(SymptomGroup.CLIMA_DESEJO.titlePtBr, if (surfaces.isDark) phaseColors.ink else phaseColors.primary, topPadding = 12.dp)
                            SymptomEmoji4ColumnGrid(
                                options = ClinicalCycleTaxonomy.symptomOptions.filter { it.group == SymptomGroup.CLIMA_DESEJO },
                                selectedKeys = selectedSensations,
                                onToggle = { key ->
                                    if (key in selectedSensations) selectedSensations.remove(key) else selectedSensations.add(key)
                                },
                                modifier = Modifier.padding(top = 6.dp),
                            )

                            GroupLabel("Nível de desejo sexual hoje (opcional)", BrioPalette.InkMuted, topPadding = 12.dp)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                DesireLevel.entries.forEach { d ->
                                    val selected = selectedDesire == d
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(if (selected) phaseColors.container else surfaces.surfaceCard)
                                            .border(
                                                width = if (selected) 1.5.dp else 1.dp,
                                                color = if (selected) phaseColors.primary else surfaces.borderHairline,
                                                shape = RoundedCornerShape(16.dp),
                                            )
                                            .iosSpringPress()
                                            .clickable { selectedDesire = if (selected) null else d }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                    ) {
                                        BrioVectorGlyph(
                                            key = d.glyph,
                                            tint = if (selected) (if (surfaces.isDark) phaseColors.ink else phaseColors.primary) else surfaces.inkMuted,
                                            size = 18.dp,
                                        )
                                        Column {
                                            Text(
                                                text = d.labelPtBr,
                                                fontFamily = LocalBrioUi.current,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = BrioPalette.InkDark,
                                            )
                                            Text(
                                                text = d.subtitlePtBr,
                                                fontFamily = LocalBrioUi.current,
                                                fontSize = 11.sp,
                                                lineHeight = 14.sp,
                                                color = BrioPalette.InkMuted,
                                            )
                                        }
                                    }
                                }
                            }

                            WishGroup.entries.forEach { group ->
                                GroupLabel(group.titlePtBr, BrioPalette.AccentTealInk, topPadding = 14.dp)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ClinicalCycleTaxonomy.wishOptions
                                        .filter { it.group == group }
                                        .forEach { opt ->
                                            val active = opt.key in selectedWishes
                                            BrioSelectablePill(
                                                label = opt.labelPtBr,
                                                selected = active,
                                                onClick = {
                                                    if (active) selectedWishes.remove(opt.key) else selectedWishes.add(opt.key)
                                                },
                                                glyph = opt.glyph,
                                                selectedAccent = phaseColors.primary,
                                                selectedContainer = phaseColors.container,
                                            )
                                        }
                                }
                            }
                        }
                    }

                    // 5. Biomarcadores e nota privada (RF12)
                    if (section == DiarySectionTab.ALL || section == DiarySectionTab.NOTES) {
                        AuraEditorialCard {
                            DiaryCardTitle(BrioGlyphKey.THERMO, "Biomarcadores (TCB e LH)")
                            AuraField(
                                label = "Temperatura Corporal Basal (°C, ex: 36.65)",
                                value = basalTempText,
                                onValueChange = { basalTempText = it },
                                modifier = Modifier.padding(top = 10.dp),
                            )
                            GroupLabel("Teste de ovulação (LH)", BrioPalette.InkMuted, topPadding = 12.dp)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf(
                                    LhTestResult.NEGATIVO to "LH negativo",
                                    LhTestResult.POSITIVO to "LH positivo (pico)",
                                    LhTestResult.INDETERMINADO to "Indeterminado",
                                ).forEach { (res, label) ->
                                    val selected = selectedLhTest == res
                                    BrioSelectablePill(
                                        label = label,
                                        selected = selected,
                                        onClick = { selectedLhTest = if (selected) null else res },
                                        glyph = BrioGlyphKey.THERMO,
                                    )
                                }
                            }
                        }

                        AuraEditorialCard {
                            DiaryCardTitle(BrioGlyphKey.SHIELD_SPACE, "Nota pessoal · privada")
                            AuraNoteField(
                                value = privateNote,
                                onValueChange = { privateNote = it },
                                modifier = Modifier.padding(top = 10.dp),
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                                    .iosSpringPress()
                                    .clickable { shareNote = !shareNote },
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (shareNote) BrioPalette.AccentAmber else Color.Transparent)
                                        .border(
                                            width = if (shareNote) 0.dp else 1.2.dp,
                                            color = if (shareNote) LocalBrioPhaseColors.current.primary else LocalBrioSurfaces.current.borderStrong,
                                            shape = RoundedCornerShape(6.dp),
                                        ),
                                ) {
                                    if (shareNote) AuraCheckIcon(size = 12.dp, tint = LocalBrioPhaseColors.current.onPrimary)
                                }
                                Text(
                                    text = "Dividir esta notinha com meu par (precisa ter Sintomas liberado)",
                                    fontFamily = LocalBrioUi.current,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = BrioPalette.InkMuted,
                                )
                            }
                        }
                    }
                }
            }

            // CTA de salvar
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(LocalBrioPhaseColors.current.primary)
                    .iosSpringPress()
                    .clickable {
                        val painsMap = buildMap {
                            painValues.forEach { (k, v) ->
                                val rounded = v.roundToInt()
                                if (rounded > 0) put(k, rounded)
                            }
                        }
                        val parsedTemp = basalTempText.replace(',', '.').trim().toDoubleOrNull()
                        controller.saveDailyLogAndNote(
                            moods = selectedMoods.toList(),
                            moodIntensity = moodIntensity.roundToInt(),
                            pains = painsMap,
                            sensations = selectedSensations.toList(),
                            desire = selectedDesire,
                            wishes = selectedWishes.toList(),
                            noteText = privateNote,
                            shareNoteWithPartner = shareNote,
                            basalTempCelsius = parsedTemp,
                            lhTest = selectedLhTest,
                            date = targetDate,
                        )
                        controller.activeOverlay = null
                        controller.dailyLogTargetDate = null
                        controller.dailyLogInitialSection = DiarySectionFilter.ALL
                    },
            ) {
                Text(
                    text = if (targetDate == controller.today) "Salvar diário de hoje"
                    else "Salvar diário de ${targetDate.dayOfMonth}/${targetDate.monthNumber}",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = LocalBrioPhaseColors.current.onPrimary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DiaryCardTitle(glyph: BrioGlyphKey, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        BrioVectorGlyph(key = glyph, tint = BrioPalette.InkDark, size = 18.dp)
        Text(
            text = title,
            fontFamily = LocalBrioSerif.current,
            fontSize = 19.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = BrioPalette.InkDark,
        )
    }
}

@Composable
private fun GroupLabel(text: String, color: Color, topPadding: androidx.compose.ui.unit.Dp = 12.dp) {
    Text(
        text = text.uppercase(),
        fontFamily = LocalBrioUi.current,
        fontSize = 11.sp,
        lineHeight = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.9.sp,
        color = color,
        modifier = Modifier.padding(top = topPadding, bottom = 2.dp),
    )
}

@Composable
private fun AuraField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = BrioPalette.InkMuted,
        )
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(BrioPalette.BgIvory)
                .border(1.dp, LocalBrioSurfaces.current.borderHairline, RoundedCornerShape(999.dp))
                .padding(horizontal = 14.dp),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = LocalBrioUi.current,
                    fontSize = 12.sp,
                    color = BrioPalette.InkDark,
                ),
                cursorBrush = SolidColor(BrioPalette.AccentAmber),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AuraNoteField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(BrioPalette.BgIvory)
            .border(1.dp, LocalBrioSurfaces.current.borderHairline, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        if (value.isEmpty()) {
            Text(
                text = "Como você está por dentro hoje?",
                fontFamily = LocalBrioUi.current,
                fontSize = 11.5.sp,
                color = BrioPalette.InkMuted,
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(
                fontFamily = LocalBrioUi.current,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = BrioPalette.InkDark,
            ),
            cursorBrush = SolidColor(BrioPalette.AccentAmber),
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun AuraOutlinePill(label: String, accent: Color, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(999.dp))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
            .iosSpringPress()
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = accent,
        )
    }
}
