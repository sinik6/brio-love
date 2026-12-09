package com.briolove.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.briolove.app.state.BrioAppController
import com.briolove.app.state.UiFeedbackBanner
import kotlinx.coroutines.launch

/**
 * Tela 1 (Seção 9): Onboarding, verificação 18+, escolha de perfil e consentimento LGPD Art. 11.
 */
@Composable
fun OnboardingScreen(controller: BrioAppController) {
    val scope = rememberCoroutineScope()
    var selectedRole by remember { mutableStateOf("titular") }
    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("1996-05-10") }
    var lgpdAccepted by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Ciclo a Dois",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "Acompanhamento de ciclo e bem-estar a dois. Seus dados permanecem cifrados no seu aparelho e todo compartilhamento começa desligado.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text(
            text = "Escolha seu perfil",
            style = MaterialTheme.typography.titleMedium,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            FilterChip(
                selected = selectedRole == "titular",
                onClick = { selectedRole = "titular" },
                label = { Text("Titular (dona do ciclo)") },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            )
            FilterChip(
                selected = selectedRole == "parceiro",
                onClick = { selectedRole = "parceiro" },
                label = { Text("Parceiro(a)") },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            )
        }

        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            label = { Text("Como você quer ser chamado(a)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("E-mail") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Senha (mínimo 8 caracteres)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = birthDate,
            onValueChange = { birthDate = it },
            label = { Text("Data de nascimento (AAAA-MM-DD, 18+)") },
            supportingText = { Text("Uso restrito a pessoas maiores de 18 anos.") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Consentimento LGPD (Art. 5º, II e Art. 11)",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = "Dados de saúde, ciclo e vida sexual são sensíveis. Não exibimos anúncios, não vendemos dados e não usamos rastreadores. Você pode exportar ou excluir tudo definitivamente a qualquer momento. Este aplicativo não serve como método contraceptivo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Checkbox(
                        checked = lgpdAccepted,
                        onCheckedChange = { lgpdAccepted = it },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    )
                    Text(
                        text = "Confirmo ter 18 anos ou mais e aceito o tratamento dos meus dados sensíveis nos termos acima.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        when (val b = controller.banner) {
            is UiFeedbackBanner.Error -> Text(
                text = b.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
            is UiFeedbackBanner.Success -> Text(
                text = b.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            else -> Unit
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = {
                scope.launch {
                    controller.completeOnboarding(
                        nome = nome,
                        email = email,
                        password = password,
                        birthDateText = birthDate,
                        role = selectedRole,
                        lgpdConsentAccepted = lgpdAccepted,
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp),
        ) {
            Text("Criar conta com privacidade")
        }
    }
}
