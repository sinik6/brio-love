package com.briolove.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.BasicTextField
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
import com.briolove.app.ui.AuraSoftToggle
import com.briolove.app.ui.auraAmbientBackground
import com.briolove.app.ui.iosSpringPress
import com.briolove.shared.domain.ShareCategory
import kotlinx.coroutines.launch

/**
 * Casal e permissões — chaves opt-in (CA02), revogação silenciosa (CA03),
 * Modo Pausa (RF04.1) e vínculo por código único de 24h, no visual editorial Aura.
 */
@Composable
fun CouplePermissionsScreen(controller: BrioAppController) {
    val scope = rememberCoroutineScope()
    var partnerCodeInput by remember { mutableStateOf("") }
    val isPartner = controller.activeRole == "parceiro"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .auraAmbientBackground(),
    ) {
        AuraScreenTopBar(
            title = "Casal & privacidade",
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
            // Card escuro botânico
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF262820), Color(0xFF171814))))
                    .padding(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            Text(
                                text = controller.userName.take(1).uppercase().ifBlank { "A" },
                                fontFamily = LocalBrioUi.current,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB6B3A8),
                            )
                        }
                        Column {
                            Text(
                                text = controller.userEmail.ifBlank { "${controller.userName.ifBlank { "ana" }}@cicloadois.app" },
                                fontFamily = LocalBrioUi.current,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF4F1EA),
                            )
                            Text(
                                text = if (isPartner) "Visão Parceiro(a) · RLS filtrado" else "Titular dos dados · Opt-in granular",
                                fontFamily = LocalBrioUi.current,
                                fontSize = 11.sp,
                                color = Color(0xFFA3A096),
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = controller.inviteCode?.let { "Convite ativo: $it" } ?: "SQLCipher + Postgres 17",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            color = Color(0xFFD9D3C7),
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Brush.linearGradient(listOf(BrioPalette.AccentCoral, BrioPalette.AccentAmber)))
                                .padding(horizontal = 11.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "Privado a Dois",
                                fontFamily = LocalBrioUi.current,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF161412),
                            )
                        }
                    }
                }
            }

            AuraKicker("Vínculo do casal", modifier = Modifier.padding(bottom = 8.dp))
            AuraEditorialCard(modifier = Modifier.padding(bottom = 12.dp)) {
                Text(
                    text = "Código único de 24 horas",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrioPalette.InkDark,
                )
                Text(
                    text = "Compartilhe o código com seu par. Cada conta só pode ter um vínculo ativo por vez.",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 3.dp),
                )

                if (!isPartner) {
                    Box(modifier = Modifier.height(10.dp))
                    AuraPillButton(
                        label = "Gerar código de convite 24h",
                        background = BrioPalette.AccentTeal,
                        onClick = { scope.launch { controller.generateCoupleInvite() } },
                    )
                }

                Box(modifier = Modifier.height(10.dp))
                AuraTextField(
                    value = partnerCodeInput,
                    placeholder = "Inserir código recebido",
                    onValueChange = { partnerCodeInput = it.uppercase() },
                )
                Box(modifier = Modifier.height(8.dp))
                AuraOutlinePill(
                    label = "Vincular conta do casal",
                    onClick = {
                        controller.linkPartnerLocally(partnerCodeInput.ifBlank { controller.inviteCode.orEmpty() })
                    },
                )
            }

            AuraKicker("Permissões por categoria", modifier = Modifier.padding(bottom = 8.dp))
            AuraEditorialCard(modifier = Modifier.padding(bottom = 12.dp)) {
                Text(
                    text = "Todo compartilhamento nasce desligado. Revogações são silenciosas (CA03).",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = BrioPalette.InkMuted,
                )
                Box(modifier = Modifier.height(4.dp))
                ShareCategory.entries.forEach { category ->
                    val checked = controller.sharePermissions[category] == true
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp),
                    ) {
                        Text(
                            text = categoryLabelPtBr(category),
                            fontFamily = LocalBrioUi.current,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = BrioPalette.InkDark,
                        )
                        AuraSoftToggle(
                            checked = checked,
                            onCheckedChange = { allowed ->
                                if (!isPartner) scope.launch { controller.setCategoryPermission(category, allowed) }
                            },
                        )
                    }
                }
            }

            AuraEditorialCard(modifier = Modifier.padding(bottom = 18.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Modo Pausa temporário",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrioPalette.InkDark,
                        )
                        Text(
                            text = "Oculta atualizações em tempo real sem desfazer o vínculo.",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = BrioPalette.InkMuted,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                    AuraSoftToggle(
                        checked = controller.isLinkPaused,
                        onCheckedChange = { paused ->
                            if (!isPartner) scope.launch { controller.setPauseSharing(paused) }
                        },
                    )
                }

                if (controller.activeLinkId != null) {
                    Box(modifier = Modifier.height(10.dp))
                    AuraOutlinePill(
                        label = "Desfazer vínculo e limpar cache do parceiro",
                        onClick = { scope.launch { controller.unlinkCouple() } },
                    )
                }
            }
        }
    }
}

@Composable
private fun AuraPillButton(label: String, background: Color, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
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

@Composable
private fun AuraOutlinePill(label: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(999.dp))
            .border(1.dp, Color(0x338A663A), RoundedCornerShape(999.dp))
            .iosSpringPress()
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = BrioPalette.InkDark,
        )
    }
}

@Composable
private fun AuraTextField(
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

private fun categoryLabelPtBr(cat: ShareCategory): String = when (cat) {
    ShareCategory.FASES -> "Fases e previsões do ciclo"
    ShareCategory.SINTOMAS -> "Sintomas e dores físicas"
    ShareCategory.HUMOR -> "Humor e sentimentos"
    ShareCategory.DESEJO -> "Libido, desejos e vontades"
    ShareCategory.RELACOES -> "Registros de relação"
    ShareCategory.EXAMES -> "Exames hormonais"
}
