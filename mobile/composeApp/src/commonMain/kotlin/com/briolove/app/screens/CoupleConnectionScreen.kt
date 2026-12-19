package com.briolove.app.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.state.AppOverlay
import com.briolove.app.state.BrioAppController
import com.briolove.app.state.CoupleChatItem
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioSurfaces
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.ui.iosSpringPress
import com.briolove.app.ui.rememberCameraCapture
import com.briolove.app.ui.rememberImagePicker
import kotlinx.coroutines.launch

private data class NudgeCard(val id: String, val title: String, val phrase: String, val glyph: String)

private val nudgeCards = listOf(
    NudgeCard("chamego", "Modo chamego", "Hoje eu aceito abraço demorado", "♡"),
    NudgeCard("convite", "Convite secreto", "Que tal nosso cantinho favorito?", "✦"),
    NudgeCard("saudade", "Saudade boa", "Meu dia fica melhor quando você chega", "☼"),
    NudgeCard("pausa", "Pausa a dois", "Dez minutinhos só nossos?", "⌁"),
    NudgeCard("beijo", "Beijo pendente", "Tem um beijo seu esperando por mim", "♥"),
    NudgeCard("calma", "Hoje no meu ritmo", "Quero carinho e calma, sem pressa", "☾"),
    NudgeCard("surpresa", "Você escolhe", "Surpreende a gente com um plano fofo", "✿"),
    NudgeCard("sinal", "Só um sinal", "Passei aqui pra dizer que pensei em você", "♡"),
)

@Composable
fun CoupleConnectionScreen(controller: BrioAppController) {
    val isChat = controller.activeOverlay == AppOverlay.COUPLE_CHAT
    val scope = rememberCoroutineScope()
    val softRoseBg = LocalBrioPhaseColors.current.container
    val coralAccentText = if (LocalBrioSurfaces.current.isDark) LocalBrioPhaseColors.current.ink else LocalBrioPhaseColors.current.primary
    val pickPhoto = rememberImagePicker { image -> image?.let { scope.launch { controller.sendPartnerPhoto(it) } } }
    val capturePhoto = rememberCameraCapture { image -> image?.let { scope.launch { controller.sendPartnerPhoto(it) } } }

    Column(
        Modifier
            .fillMaxSize()
            .background(BrioPalette.BgIvory)
            .padding(horizontal = 20.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .semantics {
                        contentDescription = "Voltar"
                        role = Role.Button
                    }
                    .clickable(role = Role.Button) { controller.handleBackPress() },
                contentAlignment = Alignment.Center,
            ) {
                Text("‹", fontSize = 32.sp, color = BrioPalette.InkDark)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (isChat) "Nosso cantinho" else "Um carinho de longe",
                    fontFamily = LocalBrioSerif.current,
                    fontSize = 21.sp,
                    color = BrioPalette.InkDark,
                )
                Text(
                    text = if (isChat) "Fotos e cutucadas" else "Escolha um sinal que combina com hoje",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    color = BrioPalette.InkMuted,
                )
            }
        }

        if (!isChat) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(softRoseBg)
                    .border(1.dp, BrioPalette.CardHairline, RoundedCornerShape(20.dp))
                    .clickable(role = Role.Button) { controller.activeOverlay = AppOverlay.COUPLE_CHAT }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "♡",
                    fontSize = 27.sp,
                    color = coralAccentText,
                    modifier = Modifier.padding(end = 12.dp),
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Abrir nosso chat",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrioPalette.InkDark,
                    )
                    Text(
                        text = "Compartilhe uma foto ou veja seus sinais",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        color = BrioPalette.InkMuted,
                    )
                }
                Text("›", fontSize = 25.sp, color = coralAccentText)
            }

            Text(
                text = "ESCOLHA SEU CUTUCO",
                fontFamily = LocalBrioUi.current,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = BrioPalette.InkMuted,
                modifier = Modifier.padding(top = 24.dp, bottom = 12.dp),
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(nudgeCards, key = { it.id }) { card ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .clip(RoundedCornerShape(18.dp))
                            .background(BrioPalette.SurfaceCard)
                            .border(1.dp, BrioPalette.CardHairline, RoundedCornerShape(18.dp))
                            .iosSpringPress()
                            .clickable(role = Role.Button) {
                                scope.launch { controller.sendPartnerNudge(card.phrase, card.id) }
                            }
                            .padding(15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(softRoseBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(card.glyph, fontSize = 23.sp, color = coralAccentText)
                        }
                        Column(Modifier.weight(1f).padding(start = 13.dp)) {
                            Text(
                                text = card.title,
                                fontFamily = LocalBrioUi.current,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BrioPalette.InkDark,
                            )
                            Text(
                                text = "“${card.phrase}”",
                                fontFamily = LocalBrioUi.current,
                                fontSize = 11.sp,
                                color = BrioPalette.InkMuted,
                            )
                        }
                        Text(
                            text = "Enviar  ›",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = coralAccentText,
                        )
                    }
                }
            }
        } else {
            if (controller.coupleChat.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("♡", fontSize = 30.sp, color = coralAccentText)
                        Text(
                            text = "Seu cantinho começa aqui",
                            fontFamily = LocalBrioSerif.current,
                            fontSize = 20.sp,
                            color = BrioPalette.InkDark,
                            modifier = Modifier.padding(top = 10.dp),
                        )
                        Text(
                            text = "Envie uma foto especial ou escolha uma cutucada carinhosa.",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 12.sp,
                            color = BrioPalette.InkMuted,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            } else {
                LazyColumn(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    reverseLayout = true,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 14.dp),
                ) {
                    items(
                        items = controller.coupleChat,
                        key = { item ->
                            when (item) {
                                is CoupleChatItem.Nudge -> "n_${item.id}"
                                is CoupleChatItem.Photo -> "p_${item.id}"
                            }
                        },
                    ) { item ->
                        when (item) {
                            is CoupleChatItem.Nudge -> Text(
                                text = "♡  ${item.preset}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(softRoseBg)
                                    .padding(16.dp),
                                fontFamily = LocalBrioUi.current,
                                fontSize = 13.sp,
                                color = BrioPalette.InkDark,
                            )
                            is CoupleChatItem.Photo -> Image(
                                bitmap = item.image,
                                contentDescription = "Foto compartilhada no Nosso cantinho",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem()
                                    .heightIn(max = 320.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .iosSpringPress()
                                    .clickable(role = Role.Button) { controller.enlargedPhoto = item },
                                contentScale = ContentScale.Crop,
                            )
                        }
                    }
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ActionPill("Câmera", Modifier.weight(1f), capturePhoto)
                ActionPill("Escolher foto", Modifier.weight(1f), pickPhoto)
            }
        }
    }
}

@Composable
private fun ActionPill(label: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(LocalBrioPhaseColors.current.primary)
            .iosSpringPress()
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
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
