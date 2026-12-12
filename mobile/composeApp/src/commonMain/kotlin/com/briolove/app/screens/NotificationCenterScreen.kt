package com.briolove.app.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.briolove.app.ui.AuraBreadStrokeIcon

private val nudgeTitles = mapOf(
    "chamego" to "Modo chamego", "convite" to "Convite secreto", "saudade" to "Saudade boa",
    "pausa" to "Pausa a dois", "beijo" to "Beijo pendente", "calma" to "Hoje no meu ritmo",
    "surpresa" to "Você escolhe", "sinal" to "Só um sinal",
)

@Composable
fun NotificationCenterScreen(controller: BrioAppController) {
    val overlay = controller.activeOverlay
    val nudges = controller.coupleChat.filterIsInstance<CoupleChatItem.Nudge>().filter { it.incoming }
    val photos = controller.coupleChat.filterIsInstance<CoupleChatItem.Photo>().filter { it.incoming }
    val inCenter = overlay == AppOverlay.NOTIFICATION_CENTER
    val inNudges = overlay == AppOverlay.NUDGE_INBOX

    Dialog(onDismissRequest = { controller.activeOverlay = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxSize().background(BrioPalette.BgIvory)
                .windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 20.dp),
        ) {
            Row(Modifier.fillMaxWidth().height(68.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clickable {
                    controller.activeOverlay = if (inCenter) null else AppOverlay.NOTIFICATION_CENTER
                }, contentAlignment = Alignment.Center) {
                    Text("‹", fontSize = 32.sp, color = BrioPalette.InkDark)
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        when { inCenter -> "Novidades do casal"; inNudges -> "Cutucadas recebidas"; else -> "Fotos recebidas" },
                        fontFamily = LocalBrioSerif.current, fontSize = 22.sp, color = BrioPalette.InkDark,
                    )
                    Text(
                        when { inCenter -> "Seus sinais, guardados aqui"; inNudges -> "O carinho por trás de cada sinal"; else -> "Momentos compartilhados com você" },
                        fontFamily = LocalBrioUi.current, fontSize = 11.sp, color = BrioPalette.InkMuted,
                    )
                }
                if (inCenter) AuraBreadStrokeIcon(22.dp, BrioPalette.AccentCoral)
            }

            if (inCenter) {
                Text("Recebidos", fontFamily = LocalBrioUi.current, fontSize = 12.sp, color = BrioPalette.InkMuted, modifier = Modifier.padding(top = 14.dp, bottom = 12.dp))
                CategoryCard(
                    title = "Cutucadas e indiretas", subtitle = "Veja o motivo e a mensagem recebida",
                    count = nudges.size, symbol = "♡", onClick = { controller.activeOverlay = AppOverlay.NUDGE_INBOX },
                )
                Spacer(Modifier.height(12.dp))
                CategoryCard(
                    title = "Fotos", subtitle = "Reviva as imagens que chegaram",
                    count = photos.size, symbol = "▧", onClick = { controller.activeOverlay = AppOverlay.PHOTO_INBOX },
                )
                if (nudges.isEmpty() && photos.isEmpty()) EmptyState("Ainda não chegou nada por aqui", "Quando seu par enviar um sinal ou uma foto, você encontra tudo nesta tela.")
            } else if (inNudges) {
                if (nudges.isEmpty()) EmptyState("Nenhuma cutucada ainda", "As mensagens carinhosas recebidas vão aparecer aqui.")
                else androidx.compose.foundation.lazy.LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp)) {
                    items(nudges.size) { index ->
                        val item = nudges[index]
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(BrioPalette.SurfaceCard).padding(17.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("♡", fontSize = 21.sp, color = BrioPalette.AccentCoral, modifier = Modifier.padding(end = 10.dp))
                                Text(nudgeTitles[item.presetId] ?: "Um sinal carinhoso", fontFamily = LocalBrioUi.current, fontSize = 13.sp, color = BrioPalette.InkMuted)
                                Spacer(Modifier.weight(1f))
                                Text(item.timestamp.take(10), fontFamily = LocalBrioUi.current, fontSize = 10.sp, color = BrioPalette.InkMuted)
                            }
                            Text("“${item.preset}”", fontFamily = LocalBrioSerif.current, fontSize = 19.sp, color = BrioPalette.InkDark, modifier = Modifier.padding(start = 31.dp, top = 9.dp))
                        }
                    }
                }
            } else {
                if (photos.isEmpty()) EmptyState("Nenhuma foto ainda", "As fotos que seu par compartilhar aparecem nesta galeria.")
                else LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(photos) { item ->
                        Image(item.image, "Foto recebida", Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(18.dp)), contentScale = ContentScale.Crop)
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(title: String, subtitle: String, count: Int, symbol: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(BrioPalette.SurfaceCard)
            .clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(BrioPalette.AccentCoralSoft), contentAlignment = Alignment.Center) {
            Text(symbol, fontSize = 24.sp, color = BrioPalette.AccentCoral)
        }
        Column(Modifier.weight(1f).padding(horizontal = 13.dp)) {
            Text(title, fontFamily = LocalBrioUi.current, fontSize = 13.sp, color = BrioPalette.InkDark)
            Text(subtitle, fontFamily = LocalBrioUi.current, fontSize = 10.sp, color = BrioPalette.InkMuted, lineHeight = 14.sp)
        }
        if (count > 0) Box(Modifier.clip(RoundedCornerShape(99.dp)).background(BrioPalette.AccentCoralSoft).padding(horizontal = 9.dp, vertical = 5.dp)) {
            Text(count.toString(), fontFamily = LocalBrioUi.current, fontSize = 11.sp, color = BrioPalette.AccentCoralInk)
        }
        Text("›", fontSize = 23.sp, color = BrioPalette.InkMuted, modifier = Modifier.padding(start = 7.dp))
    }
}

@Composable
private fun EmptyState(title: String, message: String) {
    Column(Modifier.fillMaxWidth().padding(top = 56.dp, start = 18.dp, end = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("♡", fontSize = 32.sp, color = BrioPalette.AccentCoral)
        Text(title, fontFamily = LocalBrioSerif.current, fontSize = 20.sp, color = BrioPalette.InkDark, modifier = Modifier.padding(top = 12.dp))
        Text(message, fontFamily = LocalBrioUi.current, fontSize = 12.sp, color = BrioPalette.InkMuted, lineHeight = 18.sp, modifier = Modifier.padding(top = 6.dp))
    }
}
