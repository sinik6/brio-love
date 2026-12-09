package com.briolove.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.briolove.app.state.BrioAppController
import com.briolove.shared.domain.ShareCategory
import kotlinx.coroutines.launch

/**
 * Tela 7 (Seção 9): Casal e permissões — convite 24h, chaves opt-in desligadas por padrão (CA02),
 * revogação silenciosa (CA03), Modo Pausa (RF04.1) e desvincular (RF04).
 */
@Composable
fun CouplePermissionsScreen(controller: BrioAppController) {
    val scope = rememberCoroutineScope()
    var partnerCodeInput by remember { mutableStateOf("") }
    val isPartner = controller.activeRole == "parceiro"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Casal e permissões", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Todo compartilhamento nasce desligado. Qualquer alteração ou revogação ocorre sem notificar o parceiro.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Vínculo por código único (24 horas)", style = MaterialTheme.typography.titleMedium)

                if (!isPartner) {
                    Button(
                        onClick = { scope.launch { controller.generateCoupleInvite() } },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text("Gerar código de convite 24h")
                    }
                    controller.inviteCode?.let { code ->
                        Text(
                            text = "Código ativo: $code",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                OutlinedTextField(
                    value = partnerCodeInput,
                    onValueChange = { partnerCodeInput = it.uppercase() },
                    label = { Text("Inserir código recebido") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(
                    onClick = { controller.linkPartnerLocally(partnerCodeInput.ifBlank { controller.inviteCode.orEmpty() }) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text("Vincular conta do casal")
                }
            }
        }

        // Chaves granulares por categoria (RF03 / CA02 / CA03)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Permissões por categoria (opt-in)", style = MaterialTheme.typography.titleMedium)

                ShareCategory.entries.forEach { category ->
                    val checked = controller.sharePermissions[category] == true
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(
                            text = categoryLabelPtBr(category),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Switch(
                            checked = checked,
                            enabled = !isPartner,
                            onCheckedChange = { allowed ->
                                scope.launch { controller.setCategoryPermission(category, allowed) }
                            },
                        )
                    }
                }
            }
        }

        // Modo Pausa (RF04.1) e Desvincular (RF04)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Modo Pausa temporário", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Oculta atualizações em tempo real sem desfazer o vínculo.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Switch(
                        checked = controller.isLinkPaused,
                        enabled = !isPartner,
                        onCheckedChange = { paused ->
                            scope.launch { controller.setPauseSharing(paused) }
                        },
                    )
                }

                if (controller.activeLinkId != null) {
                    OutlinedButton(
                        onClick = { scope.launch { controller.unlinkCouple() } },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text("Desfazer vínculo e limpar cache do parceiro")
                    }
                }
            }
        }
    }
}

private fun categoryLabelPtBr(cat: ShareCategory): String = when (cat) {
    ShareCategory.FASES -> "Fases e previsões do ciclo"
    ShareCategory.SINTOMAS -> "Sintomas e dores físicas"
    ShareCategory.HUMOR -> "Humor do dia"
    ShareCategory.DESEJO -> "Desejo e vontades"
    ShareCategory.RELACOES -> "Registros de relação"
    ShareCategory.EXAMES -> "Exames hormonais"
}
