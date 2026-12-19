package com.briolove.app.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.ui.AuraBellStrokeIcon

private val nudgeTitles = mapOf(
    "chamego" to "Modo chamego",
    "convite" to "Convite secreto",
    "saudade" to "Saudade boa",
    "pausa" to "Pausa a dois",
    "beijo" to "Beijo pendente",
    "calma" to "Hoje no meu ritmo",
    "surpresa" to "Você escolhe",
    "sinal" to "Só um sinal",
)

@Composable
fun NotificationCenterScreen(controller: BrioAppController) {
    val overlay = controller.activeOverlay
    val nudges = controller.coupleChat.filterIsInstance<CoupleChatItem.Nudge>().filter { it.incoming }
    val photos = controller.coupleChat.filterIsInstance<CoupleChatItem.Photo>().filter { it.incoming }
    val inCenter = overlay == AppOverlay.NOTIFICATION_CENTER
    val inNudges = overlay == AppOverlay.NUDGE_INBOX
    val softRoseBg = LocalBrioPhaseColors.current.container
    val coralInk = if (controller.darkThemeEnabled) BrioPalette.NightCoral else BrioPalette.AccentCoralInk

    LaunchedEffect(overlay) {
        if (overlay == AppOverlay.NOTIFICATION_CENTER || overlay == AppOverlay.NUDGE_INBOX || overlay == AppOverlay.PHOTO_INBOX) {
            controller.markNotificationsSeen()
            controller.pollCoupleInbox()
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(BrioPalette.BgIvory)
            .padding(horizontal = 20.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(68.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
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
                    text = when {
                        inCenter -> "Novidades do casal"
                        inNudges -> "Cutucadas recebidas"
                        else -> "Fotos recebidas"
                    },
                    fontFamily = LocalBrioSerif.current,
                    fontSize = 22.sp,
                    color = BrioPalette.InkDark,
                )
                Text(
                    text = when {
                        inCenter -> "Seus sinais, guardados aqui"
                        inNudges -> "O carinho por trás de cada sinal"
                        else -> "Momentos compartilhados com você"
                    },
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    color = BrioPalette.InkMuted,
                )
            }
            if (inCenter) {
                AuraBellStrokeIcon(20.dp, BrioPalette.AccentCoral)
            }
        }

        if (inCenter) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(softRoseBg)
                    .border(1.dp, BrioPalette.CardHairline, RoundedCornerShape(20.dp))
                    .semantics {
                        contentDescription = "Mandar um carinho de volta"
                        role = Role.Button
                    }
                    .clickable(role = Role.Button) {
                        controller.activeOverlay = AppOverlay.PARTNER_NUDGES
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "♡",
                    fontSize = 24.sp,
                    color = BrioPalette.AccentCoral,
                    modifier = Modifier.padding(end = 12.dp),
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Mandar um carinho de volta",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrioPalette.InkDark,
                    )
                    Text(
                        text = "Envie uma cutucada ou foto para o Nosso cantinho",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        lineHeight = 14.5.sp,
                        color = BrioPalette.InkMuted,
                    )
                }
                Text("›", fontSize = 24.sp, color = BrioPalette.AccentCoral)
            }

            Text(
                text = "Recebidos",
                fontFamily = LocalBrioUi.current,
                fontSize = 12.sp,
                color = BrioPalette.InkMuted,
                modifier = Modifier.padding(top = 18.dp, bottom = 12.dp),
            )
            CategoryCard(
                title = "Cutucadas e indiretas",
                subtitle = "Veja o motivo e a mensagem recebida",
                count = nudges.size,
                kind = NotificationIconKind.NUDGE,
                iconBg = softRoseBg,
                badgeInk = coralInk,
                onClick = { controller.activeOverlay = AppOverlay.NUDGE_INBOX },
            )
            Spacer(Modifier.height(12.dp))
            CategoryCard(
                title = "Fotos",
                subtitle = "Reviva as imagens que chegaram",
                count = photos.size,
                kind = NotificationIconKind.PHOTO,
                iconBg = softRoseBg,
                badgeInk = coralInk,
                onClick = { controller.activeOverlay = AppOverlay.PHOTO_INBOX },
            )
            if (nudges.isEmpty() && photos.isEmpty()) {
                EmptyState(
                    title = "Ainda não chegou nada por aqui",
                    message = "Quando seu par enviar um sinal ou uma foto, você encontra tudo nesta tela.",
                )
            }
        } else if (inNudges) {
            if (nudges.isEmpty()) {
                EmptyState(
                    title = "Nenhuma cutucada ainda",
                    message = "As mensagens carinhosas recebidas vão aparecer aqui.",
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
                ) {
                    items(nudges.size, key = { nudges[it].id }) { index ->
                        val item = nudges[index]
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .clip(RoundedCornerShape(20.dp))
                                .background(BrioPalette.SurfaceCard)
                                .border(1.dp, BrioPalette.CardHairline, RoundedCornerShape(20.dp))
                                .padding(17.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "♡",
                                    fontSize = 21.sp,
                                    color = BrioPalette.AccentCoral,
                                    modifier = Modifier.padding(end = 10.dp),
                                )
                                Text(
                                    text = nudgeTitles[item.presetId] ?: "Um sinal carinhoso",
                                    fontFamily = LocalBrioUi.current,
                                    fontSize = 13.sp,
                                    color = BrioPalette.InkMuted,
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = item.timestamp.take(10),
                                    fontFamily = LocalBrioUi.current,
                                    fontSize = 11.sp,
                                    color = BrioPalette.InkMuted,
                                )
                            }
                            Text(
                                text = "“${item.preset}”",
                                fontFamily = LocalBrioSerif.current,
                                fontSize = 19.sp,
                                color = BrioPalette.InkDark,
                                modifier = Modifier.padding(start = 31.dp, top = 9.dp),
                            )
                        }
                    }
                }
            }
        } else {
            if (photos.isEmpty()) {
                EmptyState(
                    title = "Nenhuma foto ainda",
                    message = "As fotos que seu par compartilhar aparecem nesta galeria.",
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(photos, key = { it.id }) { item ->
                        Image(
                            bitmap = item.image,
                            contentDescription = "Abrir foto recebida",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(role = Role.Button) { controller.enlargedPhoto = item },
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    title: String,
    subtitle: String,
    count: Int,
    kind: NotificationIconKind,
    iconBg: Color,
    badgeInk: Color,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(BrioPalette.SurfaceCard)
            .border(1.dp, BrioPalette.CardHairline, RoundedCornerShape(20.dp))
            .semantics {
                contentDescription = "$title, $count recebidos"
                role = Role.Button
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center,
        ) {
            NotificationKindIcon(kind)
        }
        Column(Modifier.weight(1f).padding(horizontal = 13.dp)) {
            Text(
                text = title,
                fontFamily = LocalBrioUi.current,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = BrioPalette.InkDark,
            )
            Text(
                text = subtitle,
                fontFamily = LocalBrioUi.current,
                fontSize = 11.sp,
                color = BrioPalette.InkMuted,
                lineHeight = 14.sp,
            )
        }
        if (count > 0) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(iconBg)
                    .padding(horizontal = 9.dp, vertical = 5.dp),
            ) {
                Text(
                    text = count.toString(),
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeInk,
                )
            }
        }
        Text(
            text = "›",
            fontSize = 23.sp,
            color = BrioPalette.InkMuted,
            modifier = Modifier.padding(start = 7.dp),
        )
    }
}

private enum class NotificationIconKind { NUDGE, PHOTO }

@Composable
private fun NotificationKindIcon(kind: NotificationIconKind) {
    Canvas(Modifier.size(24.dp)) {
        val s = size.width / 24f
        val color = BrioPalette.AccentCoral
        val line = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        if (kind == NotificationIconKind.PHOTO) {
            drawRoundRect(
                color = color,
                topLeft = Offset(2f * s, 3f * s),
                size = Size(20f * s, 18f * s),
                cornerRadius = CornerRadius(3f * s),
                style = line,
            )
            drawCircle(color, 2f * s, Offset(8f * s, 9f * s), style = line)
            val hill = Path().apply {
                moveTo(4f * s, 18f * s)
                lineTo(10f * s, 12f * s)
                lineTo(13f * s, 15f * s)
                lineTo(16f * s, 11f * s)
                lineTo(21f * s, 17f * s)
            }
            drawPath(hill, color, style = line)
        } else {
            val heart = Path().apply {
                moveTo(12f * s, 20f * s)
                cubicTo(10f * s, 18f * s, 3f * s, 13f * s, 3f * s, 8f * s)
                cubicTo(3f * s, 3f * s, 9f * s, 2f * s, 12f * s, 7f * s)
                cubicTo(15f * s, 2f * s, 21f * s, 3f * s, 21f * s, 8f * s)
                cubicTo(21f * s, 13f * s, 14f * s, 18f * s, 12f * s, 20f * s)
            }
            drawPath(heart, color, style = line)
        }
    }
}

@Composable
private fun EmptyState(title: String, message: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 48.dp, start = 18.dp, end = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("♡", fontSize = 32.sp, color = BrioPalette.AccentCoral)
        Text(
            text = title,
            fontFamily = LocalBrioSerif.current,
            fontSize = 20.sp,
            color = BrioPalette.InkDark,
            modifier = Modifier.padding(top = 12.dp),
        )
        Text(
            text = message,
            fontFamily = LocalBrioUi.current,
            fontSize = 12.sp,
            color = BrioPalette.InkMuted,
            lineHeight = 18.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}
