package com.briolove.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSurfaces
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.ui.AuraEditorialCard
import com.briolove.app.ui.AuraKicker
import com.briolove.app.ui.AuraScreenTopBar
import com.briolove.app.ui.BrioSelectablePill
import com.briolove.app.ui.auraAmbientBackground
import com.briolove.app.ui.iosSpringPress
import com.briolove.shared.cycle.BrioGlyphKey
import com.briolove.shared.intimacy.TriChoice
import kotlinx.datetime.LocalDate

/**
 * Relação — proteção, métodos, orgasmo individual (CA06) e alerta fértil neutro (CA08).
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun IntimacyScreen(controller: BrioAppController) {
    var selectedDate by remember(controller.intimacyTargetDate) {
        mutableStateOf(controller.intimacyTargetDate ?: controller.activeTodayDate)
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var condom by remember { mutableStateOf(TriChoice.NAO_INFORMAR) }
    val selectedMethods = remember { mutableStateListOf<String>() }
    var selfOrgasm by remember { mutableStateOf(TriChoice.NAO_INFORMAR) }
    var selfCountText by remember { mutableStateOf("") }

    val formattedDate = "${selectedDate.dayOfMonth.toString().padStart(2, '0')}/${selectedDate.monthNumber.toString().padStart(2, '0')}/${selectedDate.year}"
    val yesterday = LocalDate.fromEpochDays(controller.today.toEpochDays() - 1)
    val methodOptions = listOf("DIU", "Pílula", "Coito interrompido", "Injetável", "Anel vaginal")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .auraAmbientBackground(),
    ) {
        AuraScreenTopBar(
            title = "Relação",
            onBack = { controller.handleBackPress() },
            titleSizeSp = 19f,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            // Aviso de privacidade
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(LocalBrioSurfaces.current.mossCardBg)
                    .padding(16.dp),
            ) {
                Column {
                    Text(
                        text = "Privacidade individual por padrão",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = LocalBrioSurfaces.current.mossCardInk,
                    )
                    Text(
                        text = "O registro da outra pessoa permanece bloqueado e só pode ser editado na conta dela.",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = LocalBrioSurfaces.current.mossCardInk.copy(alpha = 0.72f),
                        modifier = Modifier.padding(top = 3.dp),
                    )
                    Text(
                        text = "Sem rankings, metas ou comparações.",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        color = LocalBrioSurfaces.current.mossCardInk.copy(alpha = 0.88f),
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }

            AuraKicker("Quando aconteceu", modifier = Modifier.padding(bottom = 8.dp))
            Column(modifier = Modifier.padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrioSelectablePill(
                        label = "Hoje",
                        selected = selectedDate == controller.today,
                        onClick = { selectedDate = controller.today },
                    )
                    BrioSelectablePill(
                        label = "Ontem",
                        selected = selectedDate == yesterday,
                        onClick = { selectedDate = yesterday },
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(BrioPalette.SurfaceCard)
                        .border(1.dp, BrioPalette.DividerWarm, RoundedCornerShape(999.dp))
                        .clickable(role = Role.Button, onClickLabel = "Escolher data da relação") { showDatePicker = true }
                        .semantics { contentDescription = "Data da relação: $formattedDate" }
                        .padding(horizontal = 16.dp),
                ) {
                    Text(
                        text = formattedDate,
                        fontFamily = LocalBrioUi.current,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrioPalette.InkDark,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "Alterar data",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrioPalette.AccentCoralInk,
                    )
                }
                Text(
                    text = "Datas na janela fértil exibem um aviso neutro e acolhedor.",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(start = 6.dp),
                )
            }

            if (showDatePicker) {
                val initialMillis = selectedDate.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
                val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            pickerState.selectedDateMillis?.let { ms ->
                                selectedDate = Instant.fromEpochMilliseconds(ms).toLocalDateTime(TimeZone.UTC).date
                            }
                            showDatePicker = false
                        }) { Text("Confirmar", color = BrioPalette.AccentCoralInk) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) {
                            Text("Cancelar", color = BrioPalette.InkSecondary)
                        }
                    },
                ) {
                    DatePicker(state = pickerState, showModeToggle = true)
                }
            }

            AuraEditorialCard(modifier = Modifier.padding(bottom = 12.dp)) {
                Text(
                    text = "Proteção e métodos",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrioPalette.InkDark,
                )
                Text(
                    text = "Preservativo",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 8.dp, bottom = 6.dp),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        TriChoice.SIM to "Sim",
                        TriChoice.NAO to "Não",
                        TriChoice.NAO_INFORMAR to "Não informar",
                    ).forEach { (choice, label) ->
                        BrioSelectablePill(
                            label = label,
                            selected = condom == choice,
                            onClick = { condom = choice },
                            glyph = BrioGlyphKey.SHIELD_SPACE,
                        )
                    }
                }

                Text(
                    text = "Outros métodos utilizados (opcional)",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrioPalette.InkDark,
                    modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    methodOptions.forEach { method ->
                        val active = method in selectedMethods
                        BrioSelectablePill(
                            label = method,
                            selected = active,
                            onClick = {
                                if (active) selectedMethods.remove(method) else selectedMethods.add(method)
                            },
                            glyph = BrioGlyphKey.LEAF,
                            selectedAccent = BrioPalette.AccentTealInk,
                            selectedContainer = BrioPalette.AccentTealSoft,
                        )
                    }
                }
            }

            AuraEditorialCard(modifier = Modifier.padding(bottom = 12.dp)) {
                Text(
                    text = "Seu registro individual",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrioPalette.InkDark,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    listOf(
                        TriChoice.SIM to "Orgasmo: sim",
                        TriChoice.NAO to "Orgasmo: não",
                        TriChoice.NAO_INFORMAR to "Prefiro não informar",
                    ).forEach { (choice, label) ->
                        BrioSelectablePill(
                            label = label,
                            selected = selfOrgasm == choice,
                            onClick = { selfOrgasm = choice },
                            glyph = BrioGlyphKey.SPARKLE,
                            selectedAccent = LocalBrioPhaseColors.current.primary,
                            selectedContainer = LocalBrioPhaseColors.current.container,
                        )
                    }
                }
                Box(modifier = Modifier.padding(top = 10.dp)) {
                    AuraInputBox(
                        value = selfCountText,
                        placeholder = "Quantidade (opcional)",
                        onValueChange = { selfCountText = it.filter(Char::isDigit) },
                    )
                }
            }

            controller.latestFertileAlert?.let { alert ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(LocalBrioSurfaces.current.surfaceChip)
                        .border(1.dp, LocalBrioPhaseColors.current.primary.copy(alpha = 0.40f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                ) {
                    Text(
                        text = alert.title,
                        fontFamily = LocalBrioUi.current,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrioPalette.AccentAmberInk,
                    )
                    Text(
                        text = alert.message,
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = BrioPalette.InkDark,
                        modifier = Modifier.padding(top = 3.dp),
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
                    .height(46.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(LocalBrioPhaseColors.current.primary)
                    .iosSpringPress()
                    .clickable {
                        val saved = controller.logIntimacyEvent(
                            date = selectedDate,
                            condom = condom,
                            methods = selectedMethods.toList(),
                            selfOrgasm = selfOrgasm,
                            selfCount = selfCountText.toIntOrNull(),
                        )
                        if (saved) {
                            controller.activeOverlay = null
                            controller.intimacyTargetDate = null
                        }
                    },
            ) {
                Text(
                    text = "Salvar registro de relação",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = LocalBrioPhaseColors.current.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun AuraInputBox(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
) {
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(BrioPalette.SurfaceCard)
            .border(1.dp, BrioPalette.DividerWarm, RoundedCornerShape(999.dp))
            .padding(horizontal = 14.dp),
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                fontFamily = LocalBrioUi.current,
                fontSize = 12.sp,
                color = BrioPalette.InkMuted,
            )
        }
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
