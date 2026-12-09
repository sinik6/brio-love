package com.briolove.app.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.state.AppOverlay
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.ui.AuraChevronRight
import com.briolove.app.ui.AuraCloseIcon
import com.briolove.app.ui.AuraEditorialCard
import com.briolove.app.ui.AuraGoalPill
import com.briolove.app.ui.AuraKicker
import com.briolove.app.ui.AuraPersonIcon
import com.briolove.app.ui.AuraRoundIconButton
import com.briolove.app.ui.AuraSettingsRow
import com.briolove.app.ui.AuraSoftToggle
import com.briolove.app.ui.AuraTopBar
import com.briolove.app.ui.auraAmbientBackground
import com.briolove.app.ui.iosSpringPress
import kotlinx.coroutines.launch

/**
 * Artboard 06 — Perfil, gestação & configurações.
 * Mantém todos os controles reais (modo discreto, contraceptivo, PIN, LGPD)
 * numa seção secundária abaixo das seis linhas editoriais do artboard.
 */
@Composable
fun PrivacyAccountScreen(controller: BrioAppController) {
    val scope = rememberCoroutineScope()
    var confirmDeletionStep by remember { mutableStateOf(false) }
    val goal = controller.goalMode

    Column(
        modifier = Modifier
            .fillMaxSize()
            .auraAmbientBackground(),
    ) {
        AuraTopBar(
            left = {
                AuraRoundIconButton(desc = "Fechar", onClick = { controller.activeTab = AppPrimaryTab.TODAY }) {
                    AuraCloseIcon(size = 17.dp)
                }
            },
            center = {
                Text(
                    text = "Configurações",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrioPalette.InkDark,
                )
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth(),
        ) {
            PremiumCard(controller)

            Text(
                text = "Minha meta:",
                fontFamily = LocalBrioUi.current,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = BrioPalette.InkDark,
                modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 10.dp),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
            ) {
                AuraGoalPill("Acompanhar meu ciclo", goal == "cycle", { controller.goalMode = "cycle" })
                AuraGoalPill("Engravidar", goal == "conceive", { controller.goalMode = "conceive" })
                AuraGoalPill("Acompanhar gravidez", goal == "pregnancy", { controller.goalMode = "pregnancy" })
            }

            if (goal == "pregnancy") {
                AuraEditorialCard(
                    modifier = Modifier
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFFFFF5EC), Color(0xFFFBE2D2))),
                            RoundedCornerShape(22.dp),
                        ),
                ) {
                    Text(
                        text = "MODO GESTAÇÃO ATIVO",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = Color(0xFF9A5D44),
                    )
                    Text(
                        text = "11 semanas · 1 dia",
                        fontFamily = LocalBrioSerif.current,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF5A3121),
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    Text(
                        text = "O painel Hoje agora exibe o acompanhamento semanal da gestação.",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = Color(0xFF7E4F3B),
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }

            // Linhas exatas do artboard 06 — border-top + hairline por linha
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0x148A663A)),
                )
                AuraSettingsRow("Gráficos e relatórios", onClick = {
                    controller.activeOverlay = AppOverlay.HORMONES_REPORT
                })
                AuraSettingsRow("Ciclo e ovulação", onClick = {
                    controller.activeTab = AppPrimaryTab.CALENDAR
                })
                AuraSettingsRow(
                    label = "Preferências de tema",
                    onClick = { controller.darkThemeEnabled = !controller.darkThemeEnabled },
                    trailing = {
                        Text(
                            text = if (controller.darkThemeEnabled) "Escuro" else "Creme",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrioPalette.InkMuted,
                        )
                    },
                )
                AuraSettingsRow(
                    label = "Código de acesso",
                    onClick = { controller.setPinLock(!controller.pinLockEnabled) },
                    trailing = { AuraSoftToggle(controller.pinLockEnabled, { controller.setPinLock(it) }) },
                )
                AuraSettingsRow(
                    label = "Lembretes",
                    onClick = { controller.setDiscreetMode(!controller.discreetNotificationsEnabled) },
                    trailing = {
                        AuraSoftToggle(controller.discreetNotificationsEnabled, { controller.setDiscreetMode(it) })
                    },
                )
                AuraSettingsRow("Ajuda", onClick = {
                    controller.activeOverlay = AppOverlay.COUPLE_PERMISSIONS
                })
            }

            // Seção funcional extra (privacidade, casal, LGPD)
            Box(modifier = Modifier.height(18.dp))
            AuraKicker("Privacidade & dados", modifier = Modifier.padding(bottom = 6.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .border(1.dp, BrioPalette.CardHairline, RoundedCornerShape(18.dp)),
            ) {
                AuraSettingsRow("Privacidade do casal", onClick = {
                    controller.activeOverlay = AppOverlay.COUPLE_PERMISSIONS
                })
                AuraSettingsRow("Relações e intimidade", onClick = {
                    controller.activeOverlay = AppOverlay.INTIMACY
                })
                AuraSettingsRow("Diário completo", onClick = {
                    controller.activeOverlay = AppOverlay.DAILY_LOG
                })
                AuraSettingsRow(
                    label = "Contraceptivo hormonal",
                    onClick = { controller.setHormonalContraceptive(!controller.hormonalSuppressed) },
                    trailing = {
                        AuraSoftToggle(controller.hormonalSuppressed, { controller.setHormonalContraceptive(it) })
                    },
                )
                AuraSettingsRow(
                    label = "Exportar dados (LGPD)",
                    onClick = { scope.launch { controller.exportClinicalReport("json") } },
                    divider = false,
                )
            }

            controller.lastExportSummary?.let { summary ->
                Text(
                    text = summary,
                    fontFamily = LocalBrioUi.current,
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }

            // Exclusão definitiva em duas etapas (CA10 / LGPD)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 22.dp),
            ) {
                Text(
                    text = "Exclusão definitiva (LGPD)",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrioPalette.AccentCoralInk,
                )
                Text(
                    text = "Remove irreversivelmente sua conta, todos os registros locais e remotos e encerra o vínculo do casal (CA10).",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 10.5.sp,
                    lineHeight = 15.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 3.dp, bottom = 10.dp),
                )
                if (!confirmDeletionStep) {
                    OutlinedPill(
                        label = "Solicitar exclusão total da conta",
                        onClick = { confirmDeletionStep = true },
                    )
                } else {
                    Text(
                        text = "Esta ação não pode ser desfeita. Confirme somente se deseja apagar todos os dados.",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 10.5.sp,
                        lineHeight = 15.sp,
                        color = BrioPalette.AccentCoralInk,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    FilledPill(
                        label = "Confirmar exclusão permanente",
                        background = BrioPalette.AccentCoral,
                        onClick = {
                            confirmDeletionStep = false
                            scope.launch { controller.deleteAccountPermanently() }
                        },
                    )
                    Box(modifier = Modifier.height(8.dp))
                    OutlinedPill(
                        label = "Cancelar",
                        onClick = { confirmDeletionStep = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun PremiumCard(controller: BrioAppController) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF262820), Color(0xFF171814))))
            .drawBehind {
                // SVG 140x140 viewBox 0 0 120 120 · right:8 top:-14 (CSS .premium-card-dark)
                val box = 140.dp.toPx()
                val s = box / 120f
                val ox = size.width - box - 8.dp.toPx()
                val oy = (-14).dp.toPx()
                fun x(v: Float) = ox + v * s
                fun y(v: Float) = oy + v * s
                val leaf = Path().apply {
                    moveTo(x(98f), y(14f))
                    cubicTo(x(74f), y(14f), x(44f), y(30f), x(26f), y(54f))
                    cubicTo(x(14f), y(70f), x(10f), y(90f), x(10f), y(106f))
                    lineTo(x(24f), y(96f))
                    cubicTo(x(44f), y(94f), x(66f), y(86f), x(82f), y(70f))
                    cubicTo(x(98f), y(54f), x(104f), y(30f), x(98f), y(14f))
                    close()
                }
                drawPath(leaf, color = Color(0x1AFFFFFF))
            }
            .padding(18.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color(0xFF31332A), CircleShape)
                        .border(1.5.dp, Color(0xFF4A4D40), CircleShape),
                ) {
                    AuraPersonIcon(size = 22.dp, tint = Color(0xFFB6B3A8))
                }
                Column {
                    Text(
                        text = controller.userEmail.ifEmpty { "florence@aura.health" },
                        fontFamily = LocalBrioUi.current,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF4F1EA),
                        maxLines = 1,
                    )
                    Text(
                        text = "Editar informações",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        color = Color(0xFFA3A096),
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clickable { controller.activeOverlay = AppOverlay.DAILY_LOG },
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.linearGradient(listOf(BrioPalette.AccentCoral, BrioPalette.AccentAmber)))
                        .padding(horizontal = 11.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "Aura Premium",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF161412),
                    )
                }
            }
        }
    }
}

@Composable
private fun OutlinedPill(label: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(999.dp))
            .border(1.dp, Color(0x40E86480), RoundedCornerShape(999.dp))
            .iosSpringPress()
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = BrioPalette.AccentCoralInk,
        )
    }
}

@Composable
private fun FilledPill(label: String, background: Color, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(background)
            .iosSpringPress()
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}
