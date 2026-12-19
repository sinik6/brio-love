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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioSurfaces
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
 * Conexão e permissões do casal — convite de 24h, compartilhamento por categoria,
 * revogação silenciosa, Modo Pausa e prévia local da visão do par.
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
            title = "Conexão & Permissões",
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
            // Card acolhedor de status da conexão e alternância de visão local
            AuraEditorialCard(modifier = Modifier.padding(bottom = 14.dp)) {
                Text(
                    text = if (controller.activeLinkId != null) {
                        "Conectados no Nosso Espaço"
                    } else {
                        "Segredos protegidos só entre vocês"
                    },
                    fontFamily = LocalBrioSerif.current,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrioPalette.InkDark,
                )
                Text(
                    text = if (isPartner) {
                        "Visão do seu par · Só o que foi compartilhado"
                    } else {
                        "Seu ciclo, seu ritmo · Você escolhe o que dividir"
                    },
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 3.dp),
                )

                controller.inviteCode?.let { code ->
                    val badgeBg = LocalBrioPhaseColors.current.container
                    val badgeInk = if (LocalBrioSurfaces.current.isDark) LocalBrioPhaseColors.current.ink else LocalBrioPhaseColors.current.primary
                    Box(
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(badgeBg)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "Convite 24h ativo: $code",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeInk,
                        )
                    }
                }

                Text(
                    text = "Alternar visão neste aparelho",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 12.dp, bottom = 7.dp),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    RolePreviewPill(
                        label = "Meu ciclo (Titular)",
                        selected = !isPartner,
                        onClick = { controller.switchRolePreview("titular") },
                        modifier = Modifier.weight(1f),
                    )
                    RolePreviewPill(
                        label = "Visão do par",
                        selected = isPartner,
                        onClick = { controller.switchRolePreview("parceiro") },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            AuraKicker("Conexão do casal", modifier = Modifier.padding(bottom = 8.dp))
            AuraEditorialCard(modifier = Modifier.padding(bottom = 12.dp)) {
                Text(
                    text = "Código único de 24 horas",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrioPalette.InkDark,
                )
                Text(
                    text = "Compartilhe o código com seu par. Cada conta só pode ter uma conexão ativa por vez.",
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
                    label = "Conectar contas do casal",
                    onClick = {
                        controller.linkPartnerLocally(partnerCodeInput.ifBlank { controller.inviteCode.orEmpty() })
                    },
                )
            }

            AuraKicker("Permissões por categoria", modifier = Modifier.padding(bottom = 8.dp))
            AuraEditorialCard(modifier = Modifier.padding(bottom = 12.dp)) {
                Text(
                    text = "Todo compartilhamento nasce desligado. Qualquer ajuste acontece de forma silenciosa.",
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

            AuraEditorialCard(modifier = Modifier.padding(bottom = 22.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Modo Pausa temporário",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrioPalette.InkDark,
                        )
                        Text(
                            text = "Oculta atualizações em tempo real sem desfazer a conexão de vocês.",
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
                        label = "Encerrar conexão do casal",
                        onClick = { scope.launch { controller.unlinkCouple() } },
                    )
                }
            }
        }
    }
}

@Composable
private fun RolePreviewPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) LocalBrioPhaseColors.current.primary else LocalBrioSurfaces.current.surfaceChip)
            .border(
                width = 1.dp,
                color = if (selected) LocalBrioPhaseColors.current.primary else LocalBrioSurfaces.current.borderHairline,
                shape = RoundedCornerShape(999.dp),
            )
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 10.dp),
    ) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) LocalBrioPhaseColors.current.onPrimary else LocalBrioSurfaces.current.inkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = LocalBrioPhaseColors.current.onPrimary,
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
            .border(1.dp, BrioPalette.DividerWarm, RoundedCornerShape(999.dp))
            .iosSpringPress()
            .clickable(role = Role.Button, onClick = onClick),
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

private fun categoryLabelPtBr(cat: ShareCategory): String = when (cat) {
    ShareCategory.FASES -> "Fases e previsões do ciclo"
    ShareCategory.SINTOMAS -> "Sintomas e dores físicas"
    ShareCategory.HUMOR -> "Humor e sentimentos"
    ShareCategory.DESEJO -> "Libido, desejos e vontades"
    ShareCategory.RELACOES -> "Registros de relação"
    ShareCategory.EXAMES -> "Exames hormonais"
}
