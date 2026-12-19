package com.briolove.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSurfaces
import com.briolove.app.theme.LocalBrioUi
import com.briolove.shared.avatar.AvatarAccessory
import com.briolove.shared.avatar.AvatarBeard
import com.briolove.shared.avatar.AvatarConfig
import com.briolove.shared.avatar.AvatarExpression
import com.briolove.shared.avatar.AvatarFaceShape
import com.briolove.shared.avatar.AvatarHair
import com.briolove.shared.avatar.AvatarPalettes
import com.briolove.shared.avatar.AvatarPresets

private val EditorialInk = Color(0xFF18181B)

private fun parseHexColor(hex: String, fallback: Color = Color(0xFFFDEAF0)): Color {
    val clean = hex.trim().removePrefix("#")
    val value = clean.toLongOrNull(16) ?: return fallback
    return if (clean.length == 6) Color(0xFF000000L or value) else fallback
}

/**
 * Renderizador modular em camadas no estilo Open Peeps / Notion Editorial Cute.
 * Coordenadas unificadas em 200x200 (cy=92 olhos, y=124 base do pescoço).
 */
@Composable
fun BrioAvatarCanvas(
    config: AvatarConfig,
    size: Dp = 56.dp,
    customPhoto: ImageBitmap? = null,
    modifier: Modifier = Modifier,
) {
    if (customPhoto != null) {
        Image(
            bitmap = customPhoto,
            contentDescription = "Avatar personalizado",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .border(1.5.dp, Color(0x3318181B), CircleShape),
        )
        return
    }
    val bgColor = parseHexColor(config.bg, Color(0xFFFDEAF0))
    val skinColor = parseHexColor(config.skin, Color(0xFFF2CCB2))
    val hairColor = parseHexColor(config.hairColor, Color(0xFF4A3228))
    val outfitColor = parseHexColor(config.outfitColor, Color(0xFFE05D86))

    Canvas(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(1.5.dp, Color(0x2618181B), CircleShape),
    ) {
        val s = this.size.width / 200f
        fun px(v: Float) = v * s
        val stroke = Stroke(width = 3.5f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // 1) Fundo circular fosco
        drawRect(color = bgColor)

        // 2) Roupa / Ombros
        val outfitPath = Path().apply {
            moveTo(px(40f), px(202f))
            cubicTo(px(44f), px(148f), px(72f), px(138f), px(100f), px(138f))
            cubicTo(px(128f), px(138f), px(156f), px(148f), px(160f), px(202f))
            close()
        }
        drawPath(outfitPath, color = outfitColor)
        drawPath(outfitPath, color = EditorialInk, style = stroke)

        // 3) Pescoço, Orelhas & Cabeça (âncora y=124)
        val neckPath = Path().apply {
            moveTo(px(86f), px(120f))
            lineTo(px(86f), px(144f))
            quadraticTo(px(100f), px(152f), px(114f), px(144f))
            lineTo(px(114f), px(120f))
            close()
        }
        drawPath(neckPath, color = skinColor)
        drawPath(neckPath, color = EditorialInk, style = stroke)

        // Orelhas
        drawCircle(color = skinColor, radius = px(9f), center = Offset(px(62f), px(96f)))
        drawCircle(color = EditorialInk, radius = px(9f), center = Offset(px(62f), px(96f)), style = stroke)
        drawCircle(color = skinColor, radius = px(9f), center = Offset(px(138f), px(96f)))
        drawCircle(color = EditorialInk, radius = px(9f), center = Offset(px(138f), px(96f)), style = stroke)

        // Cabeça conforme formato de rosto escolhido
        drawAvatarHead(config.faceShape, skinColor, s, stroke)

        // 4) Expressão Facial (olhos em cy=92)
        drawAvatarExpression(config.expression, s, stroke)

        // 5) Barba
        drawAvatarBeard(config.beard, hairColor, s, stroke)

        // 6) Cabelo
        drawAvatarHair(config.hair, hairColor, s, stroke)

        // 7) Acessórios
        drawAvatarAccessory(config.accessory, s, stroke)
    }
}

private fun DrawScope.drawAvatarHead(
    faceShape: AvatarFaceShape,
    skinColor: Color,
    s: Float,
    stroke: Stroke,
) {
    fun px(v: Float) = v * s
    val headPath = when (faceShape) {
        AvatarFaceShape.OVAL -> null
        AvatarFaceShape.REDONDO -> Path().apply {
            moveTo(px(59f), px(92f))
            cubicTo(px(59f), px(48f), px(141f), px(48f), px(141f), px(92f))
            cubicTo(px(141f), px(129f), px(120f), px(135f), px(100f), px(135f))
            cubicTo(px(80f), px(135f), px(59f), px(129f), px(59f), px(92f))
            close()
        }
        AvatarFaceShape.CORACAO -> Path().apply {
            moveTo(px(60f), px(84f))
            cubicTo(px(60f), px(48f), px(140f), px(48f), px(140f), px(84f))
            cubicTo(px(140f), px(112f), px(114f), px(132f), px(100f), px(134f))
            cubicTo(px(86f), px(132f), px(60f), px(112f), px(60f), px(84f))
            close()
        }
        AvatarFaceShape.QUADRADO -> Path().apply {
            moveTo(px(62f), px(84f))
            cubicTo(px(62f), px(48f), px(138f), px(48f), px(138f), px(84f))
            lineTo(px(136f), px(116f))
            quadraticTo(px(134f), px(131f), px(114f), px(133f))
            lineTo(px(86f), px(133f))
            quadraticTo(px(66f), px(131f), px(64f), px(116f))
            close()
        }
    }
    if (headPath == null) {
        drawOval(
            color = skinColor,
            topLeft = Offset(px(62f), px(50f)),
            size = Size(px(76f), px(82f)),
        )
        drawOval(
            color = EditorialInk,
            topLeft = Offset(px(62f), px(50f)),
            size = Size(px(76f), px(82f)),
            style = stroke,
        )
    } else {
        drawPath(headPath, color = skinColor)
        drawPath(headPath, color = EditorialInk, style = stroke)
    }
}

private fun DrawScope.drawAvatarExpression(
    expression: AvatarExpression,
    s: Float,
    stroke: Stroke,
) {
    fun px(v: Float) = v * s
    // Sobrancelhas suaves
    drawLine(EditorialInk, Offset(px(78f), px(80f)), Offset(px(90f), px(79f)), strokeWidth = 3f * s, cap = StrokeCap.Round)
    drawLine(EditorialInk, Offset(px(110f), px(79f)), Offset(px(122f), px(80f)), strokeWidth = 3f * s, cap = StrokeCap.Round)

    when (expression) {
        AvatarExpression.SORRISO -> {
            drawCircle(EditorialInk, radius = px(3.2f), center = Offset(px(85f), px(92f)))
            drawCircle(EditorialInk, radius = px(3.2f), center = Offset(px(115f), px(92f)))
            val smile = Path().apply {
                moveTo(px(89f), px(108f))
                quadraticTo(px(100f), px(117f), px(111f), px(108f))
            }
            drawPath(smile, color = EditorialInk, style = stroke)
        }
        AvatarExpression.TRANQUILO -> {
            val leftEye = Path().apply {
                moveTo(px(79f), px(92f))
                quadraticTo(px(85f), px(96f), px(91f), px(92f))
            }
            val rightEye = Path().apply {
                moveTo(px(109f), px(92f))
                quadraticTo(px(115f), px(96f), px(121f), px(92f))
            }
            drawPath(leftEye, color = EditorialInk, style = stroke)
            drawPath(rightEye, color = EditorialInk, style = stroke)
            val mouth = Path().apply {
                moveTo(px(92f), px(109f))
                quadraticTo(px(100f), px(114f), px(108f), px(109f))
            }
            drawPath(mouth, color = EditorialInk, style = stroke)
        }
        AvatarExpression.ALEGRE -> {
            val leftArc = Path().apply {
                moveTo(px(79f), px(93f))
                quadraticTo(px(85f), px(87f), px(91f), px(93f))
            }
            val rightArc = Path().apply {
                moveTo(px(109f), px(93f))
                quadraticTo(px(115f), px(87f), px(121f), px(93f))
            }
            drawPath(leftArc, color = EditorialInk, style = stroke)
            drawPath(rightArc, color = EditorialInk, style = stroke)
            val mouth = Path().apply {
                moveTo(px(87f), px(106f))
                lineTo(px(113f), px(106f))
                quadraticTo(px(100f), px(120f), px(87f), px(106f))
                close()
            }
            drawPath(mouth, color = Color.White)
            drawPath(mouth, color = EditorialInk, style = stroke)
        }
        AvatarExpression.PISCANDO -> {
            drawCircle(EditorialInk, radius = px(3.2f), center = Offset(px(85f), px(92f)))
            val wink = Path().apply {
                moveTo(px(109f), px(92f))
                quadraticTo(px(115f), px(87f), px(121f), px(92f))
            }
            drawPath(wink, color = EditorialInk, style = stroke)
            val mouth = Path().apply {
                moveTo(px(90f), px(108f))
                quadraticTo(px(102f), px(117f), px(112f), px(105f))
            }
            drawPath(mouth, color = EditorialInk, style = stroke)
        }
        AvatarExpression.SERIO -> {
            drawCircle(EditorialInk, radius = px(3.2f), center = Offset(px(85f), px(92f)))
            drawCircle(EditorialInk, radius = px(3.2f), center = Offset(px(115f), px(92f)))
            drawLine(EditorialInk, Offset(px(92f), px(110f)), Offset(px(108f), px(110f)), strokeWidth = 3.2f * s, cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawAvatarBeard(
    beard: AvatarBeard,
    hairColor: Color,
    s: Float,
    stroke: Stroke,
) {
    fun px(v: Float) = v * s
    when (beard) {
        AvatarBeard.NENHUMA -> Unit
        AvatarBeard.BIGODE -> {
            val stache = Path().apply {
                moveTo(px(86f), px(104f))
                quadraticTo(px(94f), px(99f), px(100f), px(103f))
                quadraticTo(px(106f), px(99f), px(114f), px(104f))
            }
            drawPath(stache, color = hairColor, style = Stroke(width = 4.6f * s, cap = StrokeCap.Round))
        }
        AvatarBeard.CAVANHAQUE -> {
            val goatee = Path().apply {
                moveTo(px(88f), px(115f))
                quadraticTo(px(100f), px(133f), px(112f), px(115f))
                quadraticTo(px(100f), px(123f), px(88f), px(115f))
                close()
            }
            drawPath(goatee, color = hairColor)
            drawPath(goatee, color = EditorialInk, style = stroke)
        }
        AvatarBeard.CHEIA -> {
            val full = Path().apply {
                moveTo(px(64f), px(98f))
                cubicTo(px(62f), px(134f), px(82f), px(140f), px(100f), px(140f))
                cubicTo(px(118f), px(140f), px(138f), px(134f), px(136f), px(98f))
                quadraticTo(px(122f), px(114f), px(100f), px(116f))
                quadraticTo(px(78f), px(114f), px(64f), px(98f))
                close()
            }
            drawPath(full, color = hairColor)
            drawPath(full, color = EditorialInk, style = stroke)
        }
    }
}

private fun DrawScope.drawAvatarHair(
    hair: AvatarHair,
    hairColor: Color,
    s: Float,
    stroke: Stroke,
) {
    fun px(v: Float) = v * s
    val strandStroke = Stroke(width = 2.4f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val detailInk = Color(0x4D18181B)

    when (hair) {
        AvatarHair.CARECA -> Unit
        AvatarHair.CURTO -> {
            val p = Path().apply {
                moveTo(px(62f), px(86f))
                cubicTo(px(58f), px(42f), px(142f), px(42f), px(138f), px(86f))
                quadraticTo(px(126f), px(66f), px(106f), px(68f))
                lineTo(px(100f), px(61f))
                lineTo(px(92f), px(68f))
                quadraticTo(px(74f), px(66f), px(62f), px(86f))
                close()
            }
            drawPath(p, color = hairColor)
            drawPath(p, color = EditorialInk, style = stroke)
        }
        AvatarHair.TOPETE -> {
            val p = Path().apply {
                moveTo(px(62f), px(84f))
                cubicTo(px(58f), px(42f), px(102f), px(22f), px(136f), px(44f))
                cubicTo(px(148f), px(53f), px(142f), px(72f), px(137f), px(84f))
                quadraticTo(px(118f), px(62f), px(96f), px(66f))
                quadraticTo(px(74f), px(64f), px(62f), px(84f))
                close()
            }
            drawPath(p, color = hairColor)
            drawPath(p, color = EditorialInk, style = stroke)
            val wave = Path().apply {
                moveTo(px(82f), px(52f))
                quadraticTo(px(108f), px(38f), px(128f), px(52f))
            }
            drawPath(wave, color = detailInk, style = strandStroke)
        }
        AvatarHair.CRESPO -> {
            val centers = listOf(
                Offset(px(66f), px(62f)) to px(19f),
                Offset(px(86f), px(47f)) to px(21f),
                Offset(px(114f), px(47f)) to px(21f),
                Offset(px(134f), px(62f)) to px(19f),
                Offset(px(58f), px(82f)) to px(14f),
                Offset(px(142f), px(82f)) to px(14f),
            )
            centers.forEach { (c, r) ->
                drawCircle(hairColor, radius = r, center = c)
                drawCircle(EditorialInk, radius = r, center = c, style = stroke)
            }
        }
        AvatarHair.ONDULADO -> {
            val p = Path().apply {
                moveTo(px(56f), px(136f))
                cubicTo(px(44f), px(96f), px(54f), px(38f), px(100f), px(38f))
                cubicTo(px(146f), px(38f), px(156f), px(96f), px(144f), px(136f))
                cubicTo(px(133f), px(116f), px(138f), px(82f), px(124f), px(68f))
                quadraticTo(px(100f), px(74f), px(76f), px(68f))
                cubicTo(px(62f), px(82f), px(67f), px(116f), px(56f), px(136f))
                close()
            }
            drawPath(p, color = hairColor)
            drawPath(p, color = EditorialInk, style = stroke)
            val leftWave = Path().apply {
                moveTo(px(62f), px(88f))
                quadraticTo(px(54f), px(104f), px(62f), px(120f))
            }
            val rightWave = Path().apply {
                moveTo(px(138f), px(88f))
                quadraticTo(px(146f), px(104f), px(138f), px(120f))
            }
            drawPath(leftWave, color = detailInk, style = strandStroke)
            drawPath(rightWave, color = detailInk, style = strandStroke)
        }
        AvatarHair.COQUE -> {
            drawCircle(hairColor, radius = px(19f), center = Offset(px(100f), px(33f)))
            drawCircle(EditorialInk, radius = px(19f), center = Offset(px(100f), px(33f)), style = stroke)
            // Prendedor de cabelo sutil
            drawLine(Color(0xFFE05D86), Offset(px(86f), px(46f)), Offset(px(114f), px(46f)), strokeWidth = 4f * s, cap = StrokeCap.Round)
            val front = Path().apply {
                moveTo(px(62f), px(84f))
                cubicTo(px(60f), px(46f), px(140f), px(46f), px(138f), px(84f))
                quadraticTo(px(116f), px(66f), px(100f), px(68f))
                quadraticTo(px(84f), px(66f), px(62f), px(84f))
                close()
            }
            drawPath(front, color = hairColor)
            drawPath(front, color = EditorialInk, style = stroke)
        }
        AvatarHair.FRANJA -> {
            val p = Path().apply {
                moveTo(px(59f), px(124f))
                cubicTo(px(50f), px(82f), px(62f), px(40f), px(100f), px(40f))
                cubicTo(px(138f), px(40f), px(150f), px(82f), px(141f), px(124f))
                lineTo(px(134f), px(80f))
                lineTo(px(114f), px(80f))
                lineTo(px(106f), px(72f))
                lineTo(px(98f), px(80f))
                lineTo(px(66f), px(80f))
                close()
            }
            drawPath(p, color = hairColor)
            drawPath(p, color = EditorialInk, style = stroke)
        }
        AvatarHair.RABO_CAVALO -> {
            // Rabo lateral atrás da cabeça
            val tail = Path().apply {
                moveTo(px(130f), px(64f))
                cubicTo(px(158f), px(60f), px(164f), px(98f), px(148f), px(126f))
                quadraticTo(px(136f), px(114f), px(132f), px(88f))
                close()
            }
            drawPath(tail, color = hairColor)
            drawPath(tail, color = EditorialInk, style = stroke)
            val front = Path().apply {
                moveTo(px(62f), px(84f))
                cubicTo(px(60f), px(44f), px(140f), px(44f), px(138f), px(84f))
                quadraticTo(px(118f), px(64f), px(100f), px(66f))
                quadraticTo(px(82f), px(64f), px(62f), px(84f))
                close()
            }
            drawPath(front, color = hairColor)
            drawPath(front, color = EditorialInk, style = stroke)
            drawCircle(Color(0xFFE05D86), radius = px(5f), center = Offset(px(132f), px(68f)))
        }
        AvatarHair.CHANEL -> {
            val p = Path().apply {
                moveTo(px(56f), px(116f))
                cubicTo(px(52f), px(74f), px(64f), px(40f), px(100f), px(40f))
                cubicTo(px(136f), px(40f), px(148f), px(74f), px(144f), px(116f))
                quadraticTo(px(136f), px(118f), px(132f), px(102f))
                lineTo(px(130f), px(74f))
                quadraticTo(px(100f), px(64f), px(70f), px(74f))
                lineTo(px(68f), px(102f))
                quadraticTo(px(64f), px(118f), px(56f), px(116f))
                close()
            }
            drawPath(p, color = hairColor)
            drawPath(p, color = EditorialInk, style = stroke)
        }
        AvatarHair.TRANCAS -> {
            val top = Path().apply {
                moveTo(px(62f), px(84f))
                cubicTo(px(60f), px(44f), px(140f), px(44f), px(138f), px(84f))
                quadraticTo(px(116f), px(66f), px(100f), px(68f))
                quadraticTo(px(84f), px(66f), px(62f), px(84f))
                close()
            }
            drawPath(top, color = hairColor)
            drawPath(top, color = EditorialInk, style = stroke)
            // Tranças laterais em gomos arredondados
            listOf(px(64f), px(136f)).forEach { bx ->
                listOf(px(98f), px(114f), px(130f)).forEach { by ->
                    drawCircle(hairColor, radius = px(8.5f), center = Offset(bx, by))
                    drawCircle(EditorialInk, radius = px(8.5f), center = Offset(bx, by), style = stroke)
                }
            }
        }
        AvatarHair.BLACK_POWER -> {
            drawCircle(hairColor, radius = px(48f), center = Offset(px(100f), px(68f)))
            drawCircle(EditorialInk, radius = px(48f), center = Offset(px(100f), px(68f)), style = stroke)
        }
    }
}

private fun DrawScope.drawAvatarAccessory(
    accessory: AvatarAccessory,
    s: Float,
    stroke: Stroke,
) {
    fun px(v: Float) = v * s
    when (accessory) {
        AvatarAccessory.NENHUM -> Unit
        AvatarAccessory.OCULOS_REDONDO -> {
            drawCircle(EditorialInk, radius = px(12f), center = Offset(px(84f), px(92f)), style = stroke)
            drawCircle(EditorialInk, radius = px(12f), center = Offset(px(116f), px(92f)), style = stroke)
            drawLine(EditorialInk, Offset(px(96f), px(92f)), Offset(px(104f), px(92f)), strokeWidth = 3.2f * s)
        }
        AvatarAccessory.OCULOS_QUADRADO -> {
            drawRoundRect(
                color = EditorialInk,
                topLeft = Offset(px(71f), px(82f)),
                size = Size(px(24f), px(18f)),
                cornerRadius = CornerRadius(px(4f), px(4f)),
                style = stroke,
            )
            drawRoundRect(
                color = EditorialInk,
                topLeft = Offset(px(105f), px(82f)),
                size = Size(px(24f), px(18f)),
                cornerRadius = CornerRadius(px(4f), px(4f)),
                style = stroke,
            )
            drawLine(EditorialInk, Offset(px(95f), px(90f)), Offset(px(105f), px(90f)), strokeWidth = 3.2f * s)
        }
        AvatarAccessory.FONE -> {
            val arc = Path().apply {
                moveTo(px(56f), px(90f))
                cubicTo(px(56f), px(34f), px(144f), px(34f), px(144f), px(90f))
            }
            drawPath(arc, color = EditorialInk, style = Stroke(width = 4.2f * s, cap = StrokeCap.Round))
            drawRoundRect(
                color = Color(0xFF3F3F46),
                topLeft = Offset(px(48f), px(82f)),
                size = Size(px(12f), px(26f)),
                cornerRadius = CornerRadius(px(6f), px(6f)),
            )
            drawRoundRect(
                color = EditorialInk,
                topLeft = Offset(px(48f), px(82f)),
                size = Size(px(12f), px(26f)),
                cornerRadius = CornerRadius(px(6f), px(6f)),
                style = stroke,
            )
            drawRoundRect(
                color = Color(0xFF3F3F46),
                topLeft = Offset(px(140f), px(82f)),
                size = Size(px(12f), px(26f)),
                cornerRadius = CornerRadius(px(6f), px(6f)),
            )
            drawRoundRect(
                color = EditorialInk,
                topLeft = Offset(px(140f), px(82f)),
                size = Size(px(12f), px(26f)),
                cornerRadius = CornerRadius(px(6f), px(6f)),
                style = stroke,
            )
        }
    }
}

@Composable
fun BrioAbstractCoverCanvas(
    presetKey: String,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val ink = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (presetKey) {
            "ondas" -> {
                drawRect(Color(0xFFFDF1EB))
                val wave1 = Path().apply {
                    moveTo(0f, h * 0.62f)
                    cubicTo(w * 0.28f, h * 0.36f, w * 0.65f, h * 0.85f, w, h * 0.45f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(wave1, Color(0xFFF4B6A0))
                drawPath(wave1, EditorialInk.copy(alpha = 0.72f), style = ink)
                val arc = Path().apply {
                    moveTo(0f, h * 0.28f)
                    cubicTo(w * 0.35f, h * 0.08f, w * 0.7f, h * 0.48f, w, h * 0.20f)
                }
                drawPath(arc, EditorialInk.copy(alpha = 0.65f), style = ink)
                drawCircle(Color(0xFFE57F54), radius = h * 0.14f, center = Offset(w * 0.82f, h * 0.28f))
                drawCircle(EditorialInk.copy(alpha = 0.72f), radius = h * 0.14f, center = Offset(w * 0.82f, h * 0.28f), style = ink)
            }
            "coracoes" -> {
                drawRect(Color(0xFFFDEAF0))
                drawCircle(Color(0xFFF9C8D9), radius = h * 0.34f, center = Offset(w * 0.85f, h * 0.32f))
                val heart = Path().apply {
                    val cx = w * 0.82f
                    val cy = h * 0.45f
                    val hs = h * 0.22f
                    moveTo(cx, cy + hs)
                    cubicTo(cx - hs * 1.3f, cy + hs * 0.1f, cx - hs, cy - hs, cx, cy - hs * 0.3f)
                    cubicTo(cx + hs, cy - hs, cx + hs * 1.3f, cy + hs * 0.1f, cx, cy + hs)
                    close()
                }
                drawPath(heart, Color(0xFFE05D86))
                drawPath(heart, EditorialInk.copy(alpha = 0.75f), style = ink)
                drawCircle(Color(0xFFE57F54), radius = h * 0.06f, center = Offset(w * 0.62f, h * 0.24f))
            }
            "botanico" -> {
                drawRect(Color(0xFFEBF5EE))
                val leaf = Path().apply {
                    moveTo(w * 0.72f, h * 0.92f)
                    cubicTo(w * 0.74f, h * 0.45f, w * 0.88f, h * 0.18f, w * 0.96f, h * 0.12f)
                    cubicTo(w * 0.98f, h * 0.48f, w * 0.88f, h * 0.80f, w * 0.72f, h * 0.92f)
                    close()
                }
                drawPath(leaf, Color(0xFFB7DEC4))
                drawPath(leaf, EditorialInk.copy(alpha = 0.75f), style = ink)
                drawCircle(Color(0xFFF4D0B5), radius = h * 0.18f, center = Offset(w * 0.66f, h * 0.22f))
                drawCircle(EditorialInk.copy(alpha = 0.68f), radius = h * 0.18f, center = Offset(w * 0.66f, h * 0.22f), style = ink)
            }
            "formas" -> {
                drawRect(Color(0xFFF4ECF7))
                drawRoundRect(
                    color = Color(0xFFD9C5E8),
                    topLeft = Offset(w * 0.62f, h * 0.16f),
                    size = Size(w * 0.32f, h * 0.64f),
                    cornerRadius = CornerRadius(h * 0.24f, h * 0.24f),
                )
                drawRoundRect(
                    color = EditorialInk.copy(alpha = 0.70f),
                    topLeft = Offset(w * 0.62f, h * 0.16f),
                    size = Size(w * 0.32f, h * 0.64f),
                    cornerRadius = CornerRadius(h * 0.24f, h * 0.24f),
                    style = ink,
                )
                drawCircle(Color(0xFFE05D86), radius = h * 0.11f, center = Offset(w * 0.88f, h * 0.74f))
                drawCircle(EditorialInk.copy(alpha = 0.75f), radius = h * 0.11f, center = Offset(w * 0.88f, h * 0.74f), style = ink)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AvatarCustomizerSheet(
    title: String,
    initialConfig: AvatarConfig,
    customPhoto: ImageBitmap? = null,
    onPickPhoto: () -> Unit = {},
    onClearPhoto: () -> Unit = {},
    onSave: (AvatarConfig) -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by remember(initialConfig) { mutableStateOf(initialConfig) }
    val ui = LocalBrioUi.current
    val surfaces = LocalBrioSurfaces.current
    val phase = LocalBrioPhaseColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = surfaces.surfaceElevated,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
        ) {
            Text(
                text = title,
                fontFamily = ui,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = surfaces.inkPrimary,
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
            ) {
                BrioAvatarCanvas(config = draft, size = 96.dp, customPhoto = customPhoto)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(surfaces.surfaceChip)
                            .border(1.dp, surfaces.borderHairline, RoundedCornerShape(999.dp))
                            .clickable(onClick = onPickPhoto)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = if (customPhoto == null) "Usar foto própria" else "Trocar foto",
                            fontFamily = ui,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = surfaces.inkPrimary,
                        )
                    }
                    if (customPhoto != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(phase.container)
                                .border(1.dp, phase.primary.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                                .clickable(onClick = onClearPhoto)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = "Usar personagem",
                                fontFamily = ui,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = phase.ink,
                            )
                        }
                    }
                }
            }

            Text(
                text = "PRESETS RÁPIDOS",
                fontFamily = ui,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = surfaces.inkMuted,
                modifier = Modifier.padding(bottom = 6.dp),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 12.dp),
            ) {
                AvatarPresets.all.forEach { preset ->
                    val on = draft.presetId == preset.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (on) phase.primary else surfaces.surfaceChip)
                            .border(
                                width = 1.dp,
                                color = if (on) phase.primary else surfaces.borderHairline,
                                shape = RoundedCornerShape(999.dp),
                            )
                            .clickable { draft = preset.config }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = preset.labelPtBr,
                            fontFamily = ui,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (on) phase.onPrimary else surfaces.inkPrimary,
                        )
                    }
                }
            }

            AvatarEnumRow(
                label = "FORMATO DE ROSTO",
                items = AvatarFaceShape.entries.map { it to it.labelPtBr },
                selected = draft.faceShape,
                onSelect = { draft = draft.copy(presetId = null, faceShape = it) },
            )
            AvatarEnumRow(
                label = "CABELO",
                items = AvatarHair.entries.map { it to it.labelPtBr },
                selected = draft.hair,
                onSelect = { draft = draft.copy(presetId = null, hair = it) },
            )
            AvatarEnumRow(
                label = "EXPRESSÃO",
                items = AvatarExpression.entries.map { it to it.labelPtBr },
                selected = draft.expression,
                onSelect = { draft = draft.copy(presetId = null, expression = it) },
            )
            AvatarEnumRow(
                label = "BARBA",
                items = AvatarBeard.entries.map { it to it.labelPtBr },
                selected = draft.beard,
                onSelect = { draft = draft.copy(presetId = null, beard = it) },
            )
            AvatarEnumRow(
                label = "ACESSÓRIO",
                items = AvatarAccessory.entries.map { it to it.labelPtBr },
                selected = draft.accessory,
                onSelect = { draft = draft.copy(presetId = null, accessory = it) },
            )

            AvatarColorRow(
                label = "COR DE FUNDO",
                colors = AvatarPalettes.backgrounds,
                selected = draft.bg,
                onSelect = { draft = draft.copy(presetId = null, bg = it) },
            )
            AvatarColorRow(
                label = "TOM DE PELE",
                colors = AvatarPalettes.skins,
                selected = draft.skin,
                onSelect = { draft = draft.copy(presetId = null, skin = it) },
            )
            AvatarColorRow(
                label = "COR DO CABELO E BARBA",
                colors = AvatarPalettes.hairColors,
                selected = draft.hairColor,
                onSelect = { draft = draft.copy(presetId = null, hairColor = it) },
            )
            AvatarColorRow(
                label = "COR DA ROUPA",
                colors = AvatarPalettes.outfitColors,
                selected = draft.outfitColor,
                onSelect = { draft = draft.copy(presetId = null, outfitColor = it) },
            )

            Spacer(Modifier.height(10.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(phase.primary)
                    .clickable {
                        onSave(draft)
                        onDismiss()
                    },
            ) {
                Text(
                    text = "Salvar avatar",
                    fontFamily = ui,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = phase.onPrimary,
                )
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> AvatarEnumRow(
    label: String,
    items: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    val ui = LocalBrioUi.current
    val surfaces = LocalBrioSurfaces.current
    val phase = LocalBrioPhaseColors.current
    Text(
        text = label,
        fontFamily = ui,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = surfaces.inkMuted,
        modifier = Modifier.padding(top = 6.dp, bottom = 5.dp),
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(bottom = 6.dp),
    ) {
        items.forEach { (item, title) ->
            val on = item == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (on) phase.primary else surfaces.surfaceChip)
                    .border(
                        width = 1.dp,
                        color = if (on) phase.primary else surfaces.borderHairline,
                        shape = RoundedCornerShape(999.dp),
                    )
                    .clickable { onSelect(item) }
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = title,
                    fontFamily = ui,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (on) phase.onPrimary else surfaces.inkPrimary,
                )
            }
        }
    }
}

@Composable
private fun AvatarColorRow(
    label: String,
    colors: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    val ui = LocalBrioUi.current
    val surfaces = LocalBrioSurfaces.current
    val phase = LocalBrioPhaseColors.current
    Text(
        text = label,
        fontFamily = ui,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = surfaces.inkMuted,
        modifier = Modifier.padding(top = 6.dp, bottom = 5.dp),
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 6.dp),
    ) {
        colors.forEach { hex ->
            val on = hex.equals(selected, ignoreCase = true)
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(hex))
                    .border(
                        width = if (on) 2.5.dp else 1.dp,
                        color = if (on) phase.primary else surfaces.borderStrong,
                        shape = CircleShape,
                    )
                    .clickable { onSelect(hex) },
            )
        }
    }
}
