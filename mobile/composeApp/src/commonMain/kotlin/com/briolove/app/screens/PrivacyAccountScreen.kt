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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import kotlinx.coroutines.launch

/**
 * Tela 8 (Seção 9): Avisos, privacidade e conta — Modo Discreto (CA09), contraceptivo hormonal (CA05),
 * PIN/biometria e exclusão definitiva LGPD em duas etapas (CA10).
 */
@Composable
fun PrivacyAccountScreen(controller: BrioAppController) {
    val scope = rememberCoroutineScope()
    var confirmDeletionStep by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Avisos, privacidade e conta", style = MaterialTheme.typography.headlineSmall)

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToggleSettingRow(
                    title = "Modo Discreto nas notificações (padrão)",
                    subtitle = "Oculta palavras como menstruação, ovulação, sexo e TPM na tela bloqueada (CA09).",
                    checked = controller.discreetNotificationsEnabled,
                    onCheckedChange = { controller.setDiscreetMode(it) },
                )

                ToggleSettingRow(
                    title = "Contraceptivo hormonal que suprime ovulação",
                    subtitle = "Oculta marcações e avisos de ovulação e janela fértil (CA05).",
                    checked = controller.hormonalSuppressed,
                    onCheckedChange = { controller.setHormonalContraceptive(it) },
                )

                ToggleSettingRow(
                    title = "Bloqueio do aplicativo por PIN ou biometria",
                    subtitle = "Exige desbloqueio ao abrir o aplicativo.",
                    checked = controller.pinLockEnabled,
                    onCheckedChange = { controller.setPinLock(it) },
                )
            }
        }

        // Prévia real das notificações agendadas pelo DiscreetScheduler (T5 / CA09)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Agenda local de avisos (${controller.scheduledNotifications.size})",
                    style = MaterialTheme.typography.titleMedium,
                )
                if (controller.scheduledNotifications.isEmpty()) {
                    Text(
                        text = "Nenhum aviso agendado para o perfil e permissões atuais.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else {
                    controller.scheduledNotifications.take(5).forEach { notif ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "${notif.scheduledDate} · ${notif.hour.toString().padStart(2, '0')}:${notif.minute.toString().padStart(2, '0')} — ${notif.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(notif.body, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }

        // CA10 / LGPD: Exclusão definitiva em duas etapas
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Zona de exclusão definitiva (LGPD)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                Text(
                    text = "Remove irreversivelmente sua conta, todos os registros locais e remotos e encerra o vínculo do casal (CA10).",
                    style = MaterialTheme.typography.bodySmall,
                )

                if (!confirmDeletionStep) {
                    OutlinedButton(
                        onClick = { confirmDeletionStep = true },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text("Solicitar exclusão total da conta")
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                confirmDeletionStep = false
                                scope.launch { controller.deleteAccountPermanently() }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError,
                            ),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text("Confirmar exclusão permanente")
                        }
                        OutlinedButton(
                            onClick = { confirmDeletionStep = false },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text("Cancelar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp),
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
