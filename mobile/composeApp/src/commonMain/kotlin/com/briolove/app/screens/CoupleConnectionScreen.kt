package com.briolove.app.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.briolove.app.state.AppOverlay
import com.briolove.app.state.BrioAppController
import com.briolove.app.state.CoupleChatItem
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioUi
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
    val pickPhoto = rememberImagePicker { image -> image?.let { scope.launch { controller.sendPartnerPhoto(it) } } }
    val capturePhoto = rememberCameraCapture { image -> image?.let { scope.launch { controller.sendPartnerPhoto(it) } } }

    Dialog(
        onDismissRequest = { controller.activeOverlay = null },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            Modifier.fillMaxSize().background(BrioPalette.BgIvory).windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 20.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().height(64.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .clickable { controller.activeOverlay = if (isChat) AppOverlay.PARTNER_NUDGES else null },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("‹", fontSize = 32.sp, color = BrioPalette.InkDark)
                }
                Column(Modifier.weight(1f)) {
                    Text(if (isChat) "Nosso cantinho" else "Um carinho de longe", fontFamily = LocalBrioSerif.current, fontSize = 21.sp, color = BrioPalette.InkDark)
                    Text(if (isChat) "Fotos e cutucadas" else "Escolha um sinal que combina com hoje", fontFamily = LocalBrioUi.current, fontSize = 11.sp, color = BrioPalette.InkMuted)
                }
            }
            if (!isChat) {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFFF8E9ED)).clickable { controller.activeOverlay = AppOverlay.COUPLE_CHAT }.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("♡", fontSize = 27.sp, color = BrioPalette.AccentCoral, modifier = Modifier.padding(end = 12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Abrir nosso chat", fontFamily = LocalBrioUi.current, fontSize = 14.sp, color = BrioPalette.InkDark)
                        Text("Compartilhe uma foto ou veja seus sinais", fontFamily = LocalBrioUi.current, fontSize = 11.sp, color = BrioPalette.InkMuted)
                    }
                    Text("›", fontSize = 25.sp, color = BrioPalette.AccentCoral)
                }
                Text("ESCOLHA SEU CUTUCO", fontFamily = LocalBrioUi.current, fontSize = 10.sp, color = BrioPalette.InkMuted, modifier = Modifier.padding(top = 24.dp, bottom = 12.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(nudgeCards) { card ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(BrioPalette.SurfaceCard)
                                .clickable { scope.launch { controller.sendPartnerNudge(card.phrase, card.id) } }.padding(15.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(Color(0xFFFBE8ED)), contentAlignment = Alignment.Center) {
                                Text(card.glyph, fontSize = 23.sp, color = BrioPalette.AccentCoral)
                            }
                            Column(Modifier.weight(1f).padding(start = 13.dp)) {
                                Text(card.title, fontFamily = LocalBrioUi.current, fontSize = 13.sp, color = BrioPalette.InkDark)
                                Text("“${card.phrase}”", fontFamily = LocalBrioUi.current, fontSize = 11.sp, color = BrioPalette.InkMuted)
                            }
                            Text("Enviar  ›", fontFamily = LocalBrioUi.current, fontSize = 10.sp, color = BrioPalette.AccentCoral)
                        }
                    }
                }
            } else {
                LazyColumn(Modifier.weight(1f).fillMaxWidth(), reverseLayout = true, verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 14.dp)) {
                    items(controller.coupleChat) { item ->
                        when (item) {
                            is CoupleChatItem.Nudge -> Text("♡  ${item.preset}", Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFFF8E9ED)).padding(16.dp), fontFamily = LocalBrioUi.current, fontSize = 13.sp, color = BrioPalette.InkDark)
                            is CoupleChatItem.Photo -> Image(item.image, null, Modifier.fillMaxWidth().heightIn(max = 320.dp).clip(RoundedCornerShape(20.dp)), contentScale = ContentScale.Crop)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionPill("Câmera", Modifier.weight(1f), capturePhoto)
                    ActionPill("Escolher foto", Modifier.weight(1f), pickPhoto)
                }
            }
        }
    }
}

@Composable
private fun ActionPill(label: String, modifier: Modifier, onClick: () -> Unit) {
    Box(modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(16.dp)).background(BrioPalette.AccentCoral).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(label, fontFamily = LocalBrioUi.current, fontSize = 12.sp, color = Color.White)
    }
}
