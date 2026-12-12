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
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.BrioPalette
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
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IntimacyScreen(controller: BrioAppController) {
    var dateText by remember { mutableStateOf("2026-12-14") }
    var condom by remember { mutableStateOf(TriChoice.NAO_INFORMAR) }
    val selectedMethods = remember { mutableStateListOf<String>() }
    var selfOrgasm by remember { mutableStateOf(TriChoice.NAO_INFORMAR) }
    var selfCountText by remember { mutableStateOf("") }

    val methodOptions = listOf("DIU", "Pílula", "Coito interrompido", "Injetável", "Anel vaginal")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .auraAmbientBackground(),
    ) {
        AuraScreenTopBar(
            title = "Relação",
            onBack = { controller.activeOverlay = null },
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
                    .background(Brush.linearGradient(listOf(Color(0xFF262820), Color(0xFF171814))))
                    .padding(16.dp),
            ) {
                Column {
                    Text(
                        text = "Privacidade individual por padrão",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF4F1EA),
                    )
                    Text(
                        text = "O registro da outra pessoa permanece bloqueado e só pode ser editado na conta dela.",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = Color(0xFFA3A096),
                        modifier = Modifier.padding(top = 3.dp),
                    )
                    Text(
                        text = "Sem rankings, metas ou comparações.",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 10.5.sp,
                        color = Color(0xFFD9D3C7),
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }

            AuraKicker("Quando aconteceu", modifier = Modifier.padding(bottom = 8.dp))
            Column(modifier = Modifier.padding(bottom = 12.dp)) {
                AuraInputBox(
                    value = dateText,
                    placeholder = "AAAA-MM-DD",
                    onValueChange = { dateText = it },
                )
                Text(
                    text = "Use o formato AAAA-MM-DD. Datas na janela fértil exibem um aviso neutro.",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 10.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(start = 6.dp, top = 5.dp),
                )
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
                    text = "Seu registro individual (${controller.activeRole})",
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
                            selectedAccent = BrioPalette.AccentCoralInk,
                            selectedContainer = BrioPalette.AccentCoralSoft,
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
                        .background(Color(0xFFFBF1E3))
                        .border(1.dp, Color(0x66D88B30), RoundedCornerShape(18.dp))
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
                    .background(BrioPalette.AccentCoral)
                    .iosSpringPress()
                    .clickable {
                        val parsedDate = runCatching { LocalDate.parse(dateText.trim()) }.getOrNull() ?: controller.today
                        controller.logIntimacyEvent(
                            date = parsedDate,
                            condom = condom,
                            methods = selectedMethods.toList(),
                            selfOrgasm = selfOrgasm,
                            selfCount = selfCountText.toIntOrNull(),
                        )
                    },
            ) {
                Text(
                    text = "Salvar registro de relação",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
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
            .background(Color.White)
            .border(1.dp, Color(0xFFDED5C8), RoundedCornerShape(999.dp))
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
