package com.briolove.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.state.BrioAppController
import com.briolove.app.state.UiFeedbackBanner
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.ui.AuraCheckIcon
import com.briolove.app.ui.AuraKicker
import com.briolove.app.ui.BrioSelectablePill
import com.briolove.app.ui.BrioVectorGlyph
import com.briolove.app.ui.auraAmbientBackground
import com.briolove.app.ui.iosSpringPress
import com.briolove.shared.cycle.BrioGlyphKey
import kotlinx.coroutines.launch

/**
 * Onboarding — boas-vindas editoriais Aura × Flo, escolha de papel,
 * acesso privado e consentimento LGPD Art. 11 em card musgo.
 * Nenhum componente Material genérico: tudo com os tokens do design system.
 */
@OptIn(ExperimentalLayoutApi::class)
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
            .auraAmbientBackground()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Hero editorial
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 4.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(58.dp)
                    .background(Color.White, CircleShape)
                    .border(1.dp, BrioPalette.CardHairline, CircleShape),
            ) {
                BrioVectorGlyph(
                    key = BrioGlyphKey.LOTUS,
                    tint = BrioPalette.AccentAmberInk,
                    size = 28.dp,
                    contentDesc = "Símbolo botânico do Ciclo a Dois",
                )
            }
            Text(
                text = "Ciclo a Dois",
                fontFamily = LocalBrioSerif.current,
                fontSize = 40.sp,
                lineHeight = 42.sp,
                letterSpacing = (-0.4).sp,
                fontWeight = FontWeight.SemiBold,
                color = BrioPalette.InkDark,
                modifier = Modifier.padding(top = 12.dp),
            )
            Text(
                text = "Seu ciclo, com cuidado compartilhado.",
                fontFamily = LocalBrioUi.current,
                fontSize = 11.5.sp,
                lineHeight = 15.sp,
                color = BrioPalette.InkMuted,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        Text(
            text = "Acompanhamento de ciclo e bem-estar a dois. Seus dados ficam cifrados no aparelho e todo compartilhamento começa desligado.",
            fontFamily = LocalBrioUi.current,
            fontSize = 11.5.sp,
            lineHeight = 17.sp,
            color = BrioPalette.InkMuted,
            modifier = Modifier.padding(horizontal = 2.dp),
        )

        AuraKicker("Escolha seu perfil", modifier = Modifier.padding(start = 2.dp, top = 2.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            BrioSelectablePill(
                label = "Titular do ciclo",
                selected = selectedRole == "titular",
                onClick = { selectedRole = "titular" },
                glyph = BrioGlyphKey.LOTUS,
            )
            BrioSelectablePill(
                label = "Parceiro(a)",
                selected = selectedRole == "parceiro",
                onClick = { selectedRole = "parceiro" },
                glyph = BrioGlyphKey.HEART_PULSE,
                selectedAccent = BrioPalette.AccentTealInk,
                selectedContainer = BrioPalette.AccentTealSoft,
            )
        }

        // Card de acesso privado
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White)
                .border(1.dp, BrioPalette.CardHairline, RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Criar seu acesso privado",
                fontFamily = LocalBrioSerif.current,
                fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold,
                color = BrioPalette.InkDark,
            )
            AuraField(
                label = "Como você quer ser chamado(a)",
                value = nome,
                onValueChange = { nome = it },
            )
            AuraField(
                label = "E-mail",
                value = email,
                onValueChange = { email = it },
            )
            AuraField(
                label = "Senha (mínimo 8 caracteres)",
                value = password,
                onValueChange = { password = it },
                visualTransformation = PasswordVisualTransformation(),
            )
            AuraField(
                label = "Data de nascimento (AAAA-MM-DD, 18+)",
                value = birthDate,
                onValueChange = { birthDate = it },
            )
            Text(
                text = "Uso restrito a pessoas maiores de 18 anos.",
                fontFamily = LocalBrioUi.current,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                color = BrioPalette.InkMuted,
            )
        }

        // Card musgo de consentimento
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(BrioPalette.BgMoss)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                BrioVectorGlyph(
                    key = BrioGlyphKey.SHIELD_SPACE,
                    tint = Color(0xFFF2CEA0),
                    size = 22.dp,
                )
                Text(
                    text = "Consentimento LGPD (Art. 5º, II e Art. 11)",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF4F0E6),
                )
            }
            Text(
                text = "Dados de saúde, ciclo e vida sexual são sensíveis. Não exibimos anúncios, não vendemos dados e não usamos rastreadores. Você pode exportar ou excluir tudo definitivamente a qualquer momento. Este aplicativo não serve como método contraceptivo.",
                fontFamily = LocalBrioUi.current,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = Color(0xD9F4F0E6),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .iosSpringPress()
                    .clickable { lgpdAccepted = !lgpdAccepted }
                    .padding(vertical = 2.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (lgpdAccepted) BrioPalette.AccentAmber else Color.Transparent)
                        .border(
                            width = if (lgpdAccepted) 0.dp else 1.2.dp,
                            color = if (lgpdAccepted) BrioPalette.AccentAmber else Color(0x66F4F0E6),
                            shape = RoundedCornerShape(7.dp),
                        ),
                ) {
                    if (lgpdAccepted) AuraCheckIcon(size = 13.dp, tint = Color.White)
                }
                Text(
                    text = "Confirmo ter 18 anos ou mais e aceito o tratamento dos meus dados sensíveis nos termos acima.",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 10.5.sp,
                    lineHeight = 15.sp,
                    color = Color(0xFFF4F0E6),
                )
            }
        }

        when (val b = controller.banner) {
            is UiFeedbackBanner.Error -> Text(
                text = b.message,
                fontFamily = LocalBrioUi.current,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = BrioPalette.AccentCoralInk,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            is UiFeedbackBanner.Success -> Text(
                text = b.message,
                fontFamily = LocalBrioUi.current,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = BrioPalette.AccentTealInk,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            else -> Unit
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(BrioPalette.AccentCoral)
                .iosSpringPress()
                .clickable {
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
        ) {
            Text(
                text = "Criar conta com privacidade",
                fontFamily = LocalBrioUi.current,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun AuraField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 10.sp,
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
                .border(1.dp, Color(0xFFDED5C8), RoundedCornerShape(999.dp))
                .padding(horizontal = 14.dp),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                visualTransformation = visualTransformation,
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
