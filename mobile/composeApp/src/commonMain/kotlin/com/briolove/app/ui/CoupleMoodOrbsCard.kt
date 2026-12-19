package com.briolove.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSurfaces
import com.briolove.app.theme.LocalBrioUi
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

internal const val LIBIDO_MATCH_TOLERANCE = 0.025f

fun shouldTriggerOrbKiss(
    leftMoodIndex: Int,
    rightMoodIndex: Int,
    leftLibido: Float,
    rightLibido: Float,
): Boolean =
    abs(leftMoodIndex - rightMoodIndex) <= 1 ||
        abs(leftLibido - rightLibido) <= LIBIDO_MATCH_TOLERANCE

fun orbHarmonyCaption(
    leftMoodIndex: Int,
    rightMoodIndex: Int,
    leftLibido: Float,
    rightLibido: Float,
): String? {
    val moodClose = abs(leftMoodIndex - rightMoodIndex) <= 1
    val libidoMatched = abs(leftLibido - rightLibido) <= LIBIDO_MATCH_TOLERANCE
    return when {
        moodClose && libidoMatched -> "Em sintonia"
        moodClose -> "Clima próximo"
        libidoMatched -> "Mesma sintonia"
        else -> null
    }
}

private val MOOD_LABELS = listOf("Sensível", "Ruim", "Tranquila", "Bem", "Radiante")

private data class GrainDot(val nx: Float, val ny: Float, val r: Float, val alpha: Float, val warm: Boolean)

private fun generateGrainDots(seed: Int, count: Int = 90): List<GrainDot> {
    val rng = Random(seed)
    return List(count) {
        val angle = rng.nextFloat() * (2f * PI.toFloat())
        val dist = kotlin.math.sqrt(rng.nextFloat()) * 0.94f
        GrainDot(
            nx = cos(angle) * dist,
            ny = sin(angle) * dist,
            r = 0.008f + rng.nextFloat() * 0.015f,
            alpha = 0.06f + rng.nextFloat() * 0.14f,
            warm = rng.nextFloat() > 0.45f,
        )
    }
}

private data class SparkDot(val angleRad: Float, val baseDist: Float, val size: Float, val phase: Float)

private fun generateSparks(seed: Int, count: Int = 14): List<SparkDot> {
    val rng = Random(seed)
    return List(count) { i ->
        val spread = (-0.82f + (i.toFloat() / (count - 1).coerceAtLeast(1)) * 1.64f) * PI.toFloat()
        SparkDot(
            angleRad = -PI.toFloat() / 2f + spread + (rng.nextFloat() - 0.5f) * 0.25f,
            baseDist = 1.04f + rng.nextFloat() * 0.22f,
            size = 0.016f + rng.nextFloat() * 0.022f,
            phase = rng.nextFloat(),
        )
    }
}

/**
 * Carinhas 3D luminosas e interativas do casal para a tela inicial.
 *
 * - Rastreiam o toque/arrasto com paralaxe facial 3D suave.
 * - Sem toque, se olham de cantinho com respiração, piscar natural e micro-sacadas humanas.
 * - Efeito de sol 3D SEM raios: apenas brilho volumétrico radial e faíscas delicadas
 *   que se intensificam proporcionalmente ao nível de libido.
 */
@Composable
fun CoupleMoodOrbsCard(
    leftName: String,
    rightName: String,
    leftMoodIndex: Int,
    rightMoodIndex: Int,
    leftLibido: Float,
    rightLibido: Float,
    onLeftMoodChange: (Int) -> Unit,
    onRightMoodChange: (Int) -> Unit,
    onLeftLibidoChange: (Float) -> Unit,
    onRightLibidoChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaces = LocalBrioSurfaces.current
    val phaseColors = LocalBrioPhaseColors.current
    val ui = LocalBrioUi.current

    var touchPoint by remember { mutableStateOf<Offset?>(null) }
    var stageSize by remember { mutableStateOf(IntSize.Zero) }
    var isTouching by remember { mutableStateOf(false) }

    // Pausa suave após soltar o dedo antes de voltarem a se olhar de cantinho
    LaunchedEffect(isTouching) {
        if (!isTouching && touchPoint != null) {
            delay(950)
            if (!isTouching) touchPoint = null
        }
    }

    // Movimento contínuo de respiração humana e micro-sacadas
    val infinite = rememberInfiniteTransition(label = "coupleOrbsLife")
    val leftBreath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "leftBreath",
    )
    val rightBreath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "rightBreath",
    )
    val leftSaccade by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "leftSaccade",
    )
    val rightSaccade by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(6400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "rightSaccade",
    )
    val sparkClock by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sparkClock",
    )

    // Piscar natural assíncrono para cada carinha
    val leftBlink = remember { Animatable(0f) }
    val rightBlink = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(1200)
        while (true) {
            leftBlink.animateTo(1f, tween(75))
            leftBlink.animateTo(0f, tween(135))
            delay(Random.nextLong(2700L, 5200L))
        }
    }
    LaunchedEffect(Unit) {
        delay(2400)
        while (true) {
            rightBlink.animateTo(1f, tween(70))
            rightBlink.animateTo(0f, tween(130))
            delay(Random.nextLong(3100L, 5800L))
        }
    }

    val leftGrain = remember { generateGrainDots(seed = 19, count = 95) }
    val rightGrain = remember { generateGrainDots(seed = 42, count = 95) }
    val leftSparks = remember { generateSparks(seed = 7, count = 14) }
    val rightSparks = remember { generateSparks(seed = 23, count = 16) }
    val sphereScratchPath = remember { Path() }
    val featureScratchPath = remember { Path() }

    val animLeftLibido by animateFloatAsState(
        targetValue = leftLibido.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "animLeftLibido",
    )
    val animRightLibido by animateFloatAsState(
        targetValue = rightLibido.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "animRightLibido",
    )

    // Beijinho quando diff de humor <= 1 OU libidos iguais (repete ao abrir a Home enquanto válido)
    val libidoMatched = abs(leftLibido - rightLibido) <= LIBIDO_MATCH_TOLERANCE
    val shouldKiss = shouldTriggerOrbKiss(leftMoodIndex, rightMoodIndex, leftLibido, rightLibido)
    val harmonyCaption = orbHarmonyCaption(leftMoodIndex, rightMoodIndex, leftLibido, rightLibido)
    val kissProgress = remember { Animatable(0f) }
    val kissHeartFloat = remember { Animatable(0f) }
    LaunchedEffect(leftMoodIndex, rightMoodIndex, libidoMatched) {
        if (shouldKiss) {
            delay(260)
            kissHeartFloat.snapTo(0f)
            kissProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            )
            kissHeartFloat.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            )
            delay(240)
            kissProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
            )
        } else {
            kissHeartFloat.snapTo(0f)
            kissProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
            )
        }
    }

    // Alvo de olhar: se houver toque, acompanha o toque; senão, se olham de cantinho!
    fun idleGlance(phase: Float, towardX: Float): Pair<Float, Float> {
        val wave = sin(phase * 2f * PI.toFloat())
        val micro = sin(phase * 4f * PI.toFloat()) * 0.12f
        val x = when {
            wave > -0.35f -> towardX * (0.68f + micro) // olhando de cantinho para o par
            else -> towardX * 0.18f + micro            // breve olhadinha suave para frente
        }
        val y = sin(phase * 2f * PI.toFloat() + 1.1f) * 0.14f
        return x.coerceIn(-1f, 1f) to y.coerceIn(-1f, 1f)
    }

    val stageW = stageSize.width.toFloat().coerceAtLeast(1f)
    val stageH = stageSize.height.toFloat().coerceAtLeast(1f)
    val leftCenter = Offset(stageW * 0.31f, stageH * 0.52f)
    val rightCenter = Offset(stageW * 0.69f, stageH * 0.52f)

    fun touchLook(center: Offset, touch: Offset): Pair<Float, Float> {
        val dx = touch.x - center.x
        val dy = touch.y - center.y
        val dist = hypot(dx, dy).coerceAtLeast(1f)
        val norm = (dist / (stageW * 0.34f)).coerceIn(0f, 1f)
        return (dx / dist) * norm to (dy / dist) * norm
    }

    val (leftIdleX, leftIdleY) = idleGlance(leftSaccade, towardX = 1f)
    val (rightIdleX, rightIdleY) = idleGlance(rightSaccade, towardX = -1f)
    val (rawLeftX, rawLeftY) = touchPoint?.let { touchLook(leftCenter, it) } ?: (leftIdleX to leftIdleY)
    val (rawRightX, rawRightY) = touchPoint?.let { touchLook(rightCenter, it) } ?: (rightIdleX to rightIdleY)

    val leftLookX by animateFloatAsState(rawLeftX, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow), label = "llx")
    val leftLookY by animateFloatAsState(rawLeftY, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow), label = "lly")
    val rightLookX by animateFloatAsState(rawRightX, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow), label = "rlx")
    val rightLookY by animateFloatAsState(rawRightY, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow), label = "rly")

    // Orbe esquerda (dela): SEMPRE rosa suave e luminosa
    val leftCoreLight = if (surfaces.isDark) Color(0xFFFFF2F6) else Color(0xFFFFF7FA) // color-allow: pigmento rosa fixo da carinha dela
    val leftCoreMid = if (surfaces.isDark) Color(0xFFE8B4C6) else Color(0xFFF2BACD) // color-allow: pigmento rosa fixo da carinha dela
    val leftCoreEdge = if (surfaces.isDark) Color(0xFFB57C91) else Color(0xFFDF8EAA) // color-allow: pigmento rosa fixo da carinha dela
    val leftSunGlow = if (surfaces.isDark) Color(0xFFFF8CB2) else Color(0xFFF46494) // color-allow: brilho solar rosa intenso

    // Orbe direita (parceiro): acompanha a cor da fase atual com pigmento solar vibrante (sem marrom escuro no claro!)
    val vibrantPartnerSun = if (surfaces.isDark) {
        phaseColors.primary
    } else {
        lerp(phaseColors.softAccent, Color(0xFFFF9B4E), 0.28f) // color-allow: reforço solar luminoso no modo claro
    }
    val rightCoreLight = Color(0xFFFFFAF2) // color-allow: núcleo incandescente 3D da fase do parceiro
    val rightCoreMid = if (surfaces.isDark) {
        lerp(Color(0xFFFFEFE0), vibrantPartnerSun, 0.58f) // color-allow: tom principal 3D da fase do parceiro
    } else {
        lerp(Color(0xFFFFEDD8), vibrantPartnerSun, 0.68f) // color-allow: tom principal 3D luminoso no claro
    }
    val rightCoreEdge = if (surfaces.isDark) {
        lerp(Color(0xFF6E4B3A), vibrantPartnerSun, 0.76f) // color-allow: borda quente 3D no escuro
    } else {
        lerp(vibrantPartnerSun, phaseColors.primary, 0.38f) // color-allow: borda solar saturada sem marrom no claro
    }
    val rightSunGlow = if (surfaces.isDark) {
        lerp(phaseColors.primary, phaseColors.softAccent, 0.25f)
    } else {
        lerp(phaseColors.softAccent, phaseColors.primary, 0.30f)
    }

    val cardBg = surfaces.surfaceCard
    val amberAccent = phaseColors.primary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(cardBg)
            .border(1.dp, surfaces.borderHairline, RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        // Palco interativo das duas carinhas 3D (apenas o rostinho, sem corpo)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(166.dp)
                .onSizeChanged { stageSize = it }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        isTouching = true
                        touchPoint = down.position
                        do {
                            val event = awaitPointerEvent()
                            val active = event.changes.firstOrNull { it.pressed }
                            if (active != null) {
                                touchPoint = active.position
                            }
                        } while (event.changes.any { it.pressed })
                        isTouching = false
                    }
                }
                .semantics {
                    contentDescription = "Carinhas interativas do casal. Toque ou arraste para elas olharem; sem toque, se olham de cantinho."
                },
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val r = (size.height * 0.34f).coerceAtMost(size.width * 0.19f)
                val kiss = kissProgress.value
                val restLeft = size.width * 0.31f
                val restRight = size.width * 0.69f
                val meetOffset = ((restRight - restLeft) - r * 1.82f).coerceAtLeast(0f) * 0.5f * kiss
                val cxLeft = restLeft + meetOffset
                val cxRight = restRight - meetOffset
                val cyBase = size.height * 0.52f

                val leftFloatY = sin(leftBreath * PI.toFloat()) * (-3.2.dp.toPx())
                val rightFloatY = sin(rightBreath * PI.toFloat() + 0.7f) * (-3.2.dp.toPx())
                val leftScale = 0.986f + leftBreath * 0.026f + kiss * 0.03f
                val rightScale = 0.986f + rightBreath * 0.026f + kiss * 0.03f
                val leftTilt = (leftLookX * 2.8f) + (leftBreath - 0.5f) * 1.8f + kiss * 8.5f
                val rightTilt = (rightLookX * 2.8f) - (rightBreath - 0.5f) * 1.8f - kiss * 8.5f
                val isKissing = kiss > 0.55f

                // Orbe esquerda (SEMPRE rosa suave)
                drawGlowingFaceOrb(
                    center = Offset(cxLeft, cyBase + leftFloatY),
                    radius = r * leftScale,
                    coreLight = lerp(leftCoreLight, Color(0xFFFFEBF0), animLeftLibido * 0.35f), // color-allow: aquecimento solar libido
                    coreMid = leftCoreMid,
                    coreEdge = leftCoreEdge,
                    sunGlowColor = leftSunGlow,
                    libido = (animLeftLibido + kiss * 0.22f).coerceIn(0f, 1f),
                    moodIndex = if (isKissing) 4 else leftMoodIndex,
                    lookX = if (isKissing) 0.92f else leftLookX,
                    lookY = if (isKissing) -0.05f else leftLookY,
                    tiltDeg = leftTilt,
                    blink = if (isKissing) 0f else leftBlink.value,
                    breath = leftBreath,
                    sparkClock = sparkClock,
                    grain = leftGrain,
                    sparks = leftSparks,
                    showGlassRing = animLeftLibido < 0.45f,
                    isDarkSurface = surfaces.isDark,
                    spherePath = sphereScratchPath,
                    featurePath = featureScratchPath,
                )

                // Orbe direita (acompanha a cor da fase atual da companheira)
                drawGlowingFaceOrb(
                    center = Offset(cxRight, cyBase + rightFloatY),
                    radius = r * rightScale,
                    coreLight = rightCoreLight,
                    coreMid = lerp(rightCoreMid, phaseColors.softAccent, animRightLibido * 0.42f),
                    coreEdge = rightCoreEdge,
                    sunGlowColor = rightSunGlow,
                    libido = (animRightLibido + kiss * 0.22f).coerceIn(0f, 1f),
                    moodIndex = if (isKissing) 4 else rightMoodIndex,
                    lookX = if (isKissing) -0.92f else rightLookX,
                    lookY = if (isKissing) -0.05f else rightLookY,
                    tiltDeg = rightTilt,
                    blink = if (isKissing) 0f else rightBlink.value,
                    breath = rightBreath,
                    sparkClock = (sparkClock + 0.35f) % 1f,
                    grain = rightGrain,
                    sparks = rightSparks,
                    showGlassRing = animRightLibido < 0.25f,
                    isDarkSurface = surfaces.isDark,
                    spherePath = sphereScratchPath,
                    featurePath = featureScratchPath,
                )

                // Coração flutuante delicado subindo entre os dois durante o beijo
                val hf = kissHeartFloat.value
                if (hf > 0.01f && hf < 0.99f) {
                    val heartAlpha = sin(hf * PI.toFloat()).coerceIn(0f, 1f)
                    val hx = size.width * 0.5f
                    val hy = cyBase - r * (0.48f + hf * 0.72f)
                    val hs = (8.dp.toPx() + 5.dp.toPx() * heartAlpha)
                    featureScratchPath.reset()
                    featureScratchPath.moveTo(hx, hy + hs * 0.55f)
                    featureScratchPath.cubicTo(hx - hs * 1.1f, hy - hs * 0.1f, hx - hs * 0.8f, hy - hs * 0.95f, hx, hy - hs * 0.35f)
                    featureScratchPath.cubicTo(hx + hs * 0.8f, hy - hs * 0.95f, hx + hs * 1.1f, hy - hs * 0.1f, hx, hy + hs * 0.55f)
                    featureScratchPath.close()
                    drawPath(
                        path = featureScratchPath,
                        color = lerp(leftSunGlow, phaseColors.primary, 0.35f).copy(alpha = heartAlpha * 0.95f),
                    )
                }
            }
        }

        // Micro-linha editorial discreta e integrada (substitui pílula flutuante sobre as carinhas)
        if (harmonyCaption != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .height(1.dp)
                        .background(surfaces.divider),
                )
                Canvas(
                    modifier = Modifier
                        .padding(start = 8.dp, end = 5.dp)
                        .size(9.dp),
                ) {
                    val w = size.width
                    val h = size.height
                    featureScratchPath.reset()
                    featureScratchPath.moveTo(w * 0.5f, h * 0.88f)
                    featureScratchPath.cubicTo(w * 0.05f, h * 0.52f, w * 0.12f, h * 0.10f, w * 0.5f, h * 0.34f)
                    featureScratchPath.cubicTo(w * 0.88f, h * 0.10f, w * 0.95f, h * 0.52f, w * 0.5f, h * 0.88f)
                    featureScratchPath.close()
                    drawPath(featureScratchPath, color = leftSunGlow)
                }
                Text(
                    text = harmonyCaption,
                    fontFamily = ui,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.4.sp,
                    color = surfaces.inkSecondary,
                )
                Box(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .width(22.dp)
                        .height(1.dp)
                        .background(surfaces.divider),
                )
            }
        } else {
            Spacer(Modifier.height(4.dp))
        }

        // Cabeçalhos e humor lado a lado (fiel à foto)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Coluna esquerda — humor do par (toque para alternar)
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClickLabel = "Alterar humor de $leftName") {
                        onLeftMoodChange((leftMoodIndex + 1) % MOOD_LABELS.size)
                    }
                    .padding(vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = leftName.uppercase(),
                        fontFamily = ui,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        color = surfaces.inkPrimary,
                        maxLines = 1,
                    )
                    Text(
                        text = "agora",
                        fontFamily = ui,
                        fontSize = 10.sp,
                        color = surfaces.inkMuted,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MoodMiniIcon(
                        moodIndex = leftMoodIndex,
                        tint = amberAccent,
                        selected = false,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        text = MOOD_LABELS.getOrElse(leftMoodIndex) { "Tranquila" },
                        fontFamily = ui,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = surfaces.inkPrimary,
                    )
                }
            }

            // Coluna direita — seletor de 5 humores
            Column(
                modifier = Modifier.weight(1.25f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = rightName.uppercase(),
                        fontFamily = ui,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        color = surfaces.inkPrimary,
                        maxLines = 1,
                    )
                    Text(
                        text = "ao vivo",
                        fontFamily = ui,
                        fontSize = 10.sp,
                        color = surfaces.inkMuted,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (idx in MOOD_LABELS.indices) {
                        val isSelected = idx == rightMoodIndex
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(if (isSelected) 30.dp else 24.dp)
                                .clip(CircleShape)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(1.4.dp, amberAccent, CircleShape)
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable(role = Role.Button, onClickLabel = "Humor ${MOOD_LABELS[idx]}") {
                                    onRightMoodChange(idx)
                                },
                        ) {
                            MoodMiniIcon(
                                moodIndex = idx,
                                tint = if (isSelected) amberAccent else surfaces.inkMuted.copy(alpha = 0.72f),
                                selected = isSelected,
                                modifier = Modifier.size(if (isSelected) 20.dp else 18.dp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Sliders de libido que controlam a intensidade do brilho solar 3D
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OrbLibidoSlider(
                ownerName = leftName,
                value = leftLibido,
                onValueChange = onLeftLibidoChange,
                accent = lerp(leftSunGlow, amberAccent, 0.35f),
                trackBg = surfaces.waveTrack,
                labelColor = surfaces.inkMuted,
                modifier = Modifier.weight(0.95f),
            )
            OrbLibidoSlider(
                ownerName = rightName,
                value = rightLibido,
                onValueChange = onRightLibidoChange,
                accent = amberAccent,
                trackBg = surfaces.waveTrack,
                labelColor = surfaces.inkMuted,
                modifier = Modifier.weight(1.25f),
            )
        }
    }
}

private fun DrawScope.drawGlowingFaceOrb(
    center: Offset,
    radius: Float,
    coreLight: Color,
    coreMid: Color,
    coreEdge: Color,
    sunGlowColor: Color,
    libido: Float,
    moodIndex: Int,
    lookX: Float,
    lookY: Float,
    tiltDeg: Float,
    blink: Float,
    breath: Float,
    sparkClock: Float,
    grain: List<GrainDot>,
    sparks: List<SparkDot>,
    showGlassRing: Boolean,
    isDarkSurface: Boolean,
    spherePath: Path,
    featurePath: Path,
) {
    val glowPulse = 0.94f + sin(breath * PI.toFloat()) * 0.12f
    val l = libido.coerceIn(0f, 1f)

    // 1. Efeito Sol 3D SEM raios — brilho reforçado no escuro e ainda mais intenso no modo claro!
    val outerGlowAlpha = if (isDarkSurface) {
        (0.22f + l * 0.54f) * glowPulse
    } else {
        (0.36f + l * 0.56f) * glowPulse
    }
    val outerGlowRadius = radius * (if (isDarkSurface) (1.56f + l * 0.76f) else (1.66f + l * 0.84f))
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to sunGlowColor.copy(alpha = outerGlowAlpha),
                0.42f to sunGlowColor.copy(alpha = outerGlowAlpha * (if (isDarkSurface) 0.56f else 0.66f)),
                0.74f to sunGlowColor.copy(alpha = outerGlowAlpha * (if (isDarkSurface) 0.20f else 0.28f)),
                1.0f to Color.Transparent,
            ),
            center = center,
            radius = outerGlowRadius,
        ),
        radius = outerGlowRadius,
        center = center,
    )

    // Halo solar intermediário (volume luminoso intenso ao redor da esfera)
    val midHaloAlpha = if (isDarkSurface) {
        (0.28f + l * 0.56f) * glowPulse
    } else {
        (0.44f + l * 0.52f) * glowPulse
    }
    val midHaloRadius = radius * (1.24f + l * 0.34f)
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to sunGlowColor.copy(alpha = midHaloAlpha),
                0.68f to sunGlowColor.copy(alpha = midHaloAlpha * 0.52f),
                1.0f to Color.Transparent,
            ),
            center = center,
            radius = midHaloRadius,
        ),
        radius = midHaloRadius,
        center = center,
    )

    // Corona incandescente colada à borda do orbe
    val coronaAlpha = if (isDarkSurface) {
        (0.34f + l * 0.62f) * glowPulse
    } else {
        (0.52f + l * 0.46f) * glowPulse
    }
    val coronaRadius = radius * (1.11f + l * 0.16f)
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.62f to Color.Transparent, // color-allow: anel corona solar
                0.86f to sunGlowColor.copy(alpha = coronaAlpha),
                1.0f to Color.Transparent,
            ),
            center = center,
            radius = coronaRadius,
        ),
        radius = coronaRadius,
        center = center,
    )

    // Faíscas/partículas delicadas flutuando no topo (saturadas no modo claro para aparecerem sobre o branco!)
    if (l > 0.14f) {
        val sparkStrength = ((l - 0.14f) / 0.86f).coerceIn(0f, 1f)
        val countVisible = (5 + (sparkStrength * (sparks.size - 5)).toInt()).coerceAtMost(sparks.size)
        val sparkCoreColor = if (isDarkSurface) {
            lerp(coreLight, sunGlowColor, 0.22f)
        } else {
            sunGlowColor
        }
        for (i in 0 until countVisible) {
            val sp = sparks[i]
            val cycle = (sparkClock + sp.phase) % 1f
            val rise = cycle * radius * (0.20f + sparkStrength * 0.24f)
            val dist = radius * sp.baseDist + rise
            val px = center.x + cos(sp.angleRad) * dist
            val py = center.y + sin(sp.angleRad) * dist
            val twinkle = sin(cycle * PI.toFloat()).coerceIn(0f, 1f)
            val sparkR = radius * sp.size * (0.85f + 0.55f * twinkle)
            val sparkAlpha = twinkle * (0.45f + 0.55f * sparkStrength)
            drawCircle(
                color = sunGlowColor.copy(alpha = sparkAlpha * 0.42f),
                radius = sparkR * 2.1f,
                center = Offset(px, py),
            )
            drawCircle(
                color = sparkCoreColor.copy(alpha = sparkAlpha),
                radius = sparkR,
                center = Offset(px, py),
            )
        }
    }

    // 2. Anel de vidro translúcido suave (como na orbe esquerda da foto quando mais calma)
    if (showGlassRing) {
        val ringAlpha = (1f - l * 1.4f).coerceIn(0.18f, 0.72f)
        val ringR = radius * 1.13f
        drawCircle(
            color = (if (isDarkSurface) Color(0xFFFFFFFF) else Color(0xFF4A3F42)).copy(alpha = 0.08f * ringAlpha), // color-allow: anel de vidro 3D
            radius = ringR,
            center = center,
            style = Stroke(width = radius * 0.14f),
        )
        drawCircle(
            color = (if (isDarkSurface) Color(0xFFFFFFFF) else Color(0xFF7D6B71)).copy(alpha = 0.28f * ringAlpha), // color-allow: borda do anel de vidro 3D
            radius = ringR + radius * 0.06f,
            center = center,
            style = Stroke(width = 1.2.dp.toPx()),
        )
    }

    // 3. Corpo esférico 3D com iluminação volumétrica deslocada pelo olhar
    val lightOffset = Offset(
        center.x - radius * 0.24f + lookX * radius * 0.08f,
        center.y - radius * 0.30f + lookY * radius * 0.08f,
    )
    spherePath.reset()
    spherePath.addOval(androidx.compose.ui.geometry.Rect(center, radius))
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0f to coreLight,
                0.56f to coreMid,
                1f to coreEdge,
            ),
            center = lightOffset,
            radius = radius * 1.42f,
        ),
        radius = radius,
        center = center,
    )

    // 4. Textura orgânica sutil (acabamento aveludado/pontilhado 3D idêntico à foto)
    clipPath(spherePath) {
        grain.forEach { dot ->
            val gx = center.x + dot.nx * radius
            val gy = center.y + dot.ny * radius
            drawCircle(
                color = (if (dot.warm) Color(0xFFFFFFFF) else Color(0xFF5A3E36)).copy(alpha = dot.alpha * (0.65f + l * 0.35f)), // color-allow: textura aveludada 3D
                radius = radius * dot.r,
                center = Offset(gx, gy),
            )
        }
        // Brilho especular quente no topo-esquerdo + brilho de borda solar interno (efeito 3D auto-iluminado)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFFFFF).copy(alpha = 0.34f + l * 0.24f), // color-allow: highlight especular 3D
                    Color.Transparent,
                ),
                center = lightOffset,
                radius = radius * 0.62f,
            ),
            radius = radius * 0.62f,
            center = lightOffset,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.52f to Color.Transparent,
                    1.0f to sunGlowColor.copy(alpha = 0.16f + l * 0.36f),
                ),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
    }

    // 5. Rostinho com paralaxe 3D (move mais que a esfera ao acompanhar o toque!)
    val faceOffset = Offset(
        x = center.x + lookX * radius * 0.22f,
        y = center.y + lookY * radius * 0.16f,
    )
    rotate(degrees = tiltDeg, pivot = faceOffset) {
        val eyeSpacing = radius * 0.27f
        val eyeY = faceOffset.y - radius * 0.06f
        val leftEye = Offset(faceOffset.x - eyeSpacing, eyeY)
        val rightEye = Offset(faceOffset.x + eyeSpacing, eyeY)
        val eyeColor = Color(0xFFFFFFFF) // color-allow: olhos brancos sobre orbe 3D

        // Bochechas rosadas suaves (mais coradas quando feliz ou com libido alta)
        val blushAlpha = (0.14f + (moodIndex / 4f) * 0.18f + l * 0.18f).coerceIn(0f, 0.44f)
        val blushColor = Color(0xFFE86C72).copy(alpha = blushAlpha) // color-allow: blush das carinhas
        val blushR = radius * 0.19f
        drawCircle(
            brush = Brush.radialGradient(listOf(blushColor, Color.Transparent), center = Offset(leftEye.x - radius * 0.11f, eyeY + radius * 0.22f), radius = blushR),
            radius = blushR,
            center = Offset(leftEye.x - radius * 0.11f, eyeY + radius * 0.22f),
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(blushColor, Color.Transparent), center = Offset(rightEye.x + radius * 0.11f, eyeY + radius * 0.22f), radius = blushR),
            radius = blushR,
            center = Offset(rightEye.x + radius * 0.11f, eyeY + radius * 0.22f),
        )

        // Olhos com piscar suave e expressão por humor
        val eyeOpenScale = (1f - blink).coerceIn(0.08f, 1f)
        val strokeW = (radius * 0.065f).coerceAtLeast(1.8.dp.toPx())
        if (moodIndex <= 1) {
            // Olhinhos caidinhos/sensíveis (como na orbe esquerda da foto)
            val eyeLen = radius * 0.105f
            drawLine(
                color = eyeColor,
                start = Offset(leftEye.x - eyeLen, leftEye.y + radius * 0.02f * eyeOpenScale),
                end = Offset(leftEye.x + eyeLen * 0.9f, leftEye.y - radius * 0.02f * eyeOpenScale),
                strokeWidth = strokeW * (0.75f + 0.25f * eyeOpenScale),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = eyeColor,
                start = Offset(rightEye.x - eyeLen * 0.9f, rightEye.y - radius * 0.02f * eyeOpenScale),
                end = Offset(rightEye.x + eyeLen, rightEye.y + radius * 0.02f * eyeOpenScale),
                strokeWidth = strokeW * (0.75f + 0.25f * eyeOpenScale),
                cap = StrokeCap.Round,
            )
        } else if (moodIndex == 4 && blink < 0.5f) {
            // Olhinhos felizes em arco ^ ^ (sem alocar Path por frame)
            val arcR = radius * 0.085f
            listOf(leftEye, rightEye).forEach { eye ->
                featurePath.reset()
                featurePath.moveTo(eye.x - arcR, eye.y + arcR * 0.3f)
                featurePath.quadraticTo(eye.x, eye.y - arcR * 0.95f, eye.x + arcR, eye.y + arcR * 0.3f)
                drawPath(featurePath, color = eyeColor, style = Stroke(width = strokeW * 0.85f, cap = StrokeCap.Round))
            }
        } else {
            // Olhinhos redondos luminosos (como na orbe direita da foto)
            val rx = radius * 0.068f
            val ry = radius * 0.072f * eyeOpenScale
            listOf(leftEye, rightEye).forEach { eye ->
                drawOval(
                    color = eyeColor,
                    topLeft = Offset(eye.x - rx, eye.y - ry),
                    size = Size(rx * 2f, ry * 2f),
                )
            }
        }

        // Boquinha por humor (reaproveita featurePath — zero alocação por frame)
        val mouthY = faceOffset.y + radius * 0.23f
        val mouthHalf = radius * 0.16f
        featurePath.reset()
        when (moodIndex) {
            0 -> {
                featurePath.moveTo(faceOffset.x - mouthHalf * 0.95f, mouthY + radius * 0.06f)
                featurePath.quadraticTo(faceOffset.x, mouthY - radius * 0.10f, faceOffset.x + mouthHalf * 0.95f, mouthY + radius * 0.06f)
            }
            1 -> {
                featurePath.moveTo(faceOffset.x - mouthHalf * 0.85f, mouthY + radius * 0.04f)
                featurePath.quadraticTo(faceOffset.x, mouthY - radius * 0.07f, faceOffset.x + mouthHalf * 0.85f, mouthY + radius * 0.04f)
            }
            2 -> {
                featurePath.moveTo(faceOffset.x - mouthHalf * 0.70f, mouthY)
                featurePath.quadraticTo(faceOffset.x, mouthY + radius * 0.02f, faceOffset.x + mouthHalf * 0.70f, mouthY)
            }
            3 -> {
                featurePath.moveTo(faceOffset.x - mouthHalf * 0.95f, mouthY - radius * 0.01f)
                featurePath.quadraticTo(faceOffset.x, mouthY + radius * 0.11f, faceOffset.x + mouthHalf * 0.95f, mouthY - radius * 0.01f)
            }
            else -> {
                featurePath.moveTo(faceOffset.x - mouthHalf * 1.05f, mouthY - radius * 0.03f)
                featurePath.quadraticTo(faceOffset.x, mouthY + radius * 0.17f, faceOffset.x + mouthHalf * 1.05f, mouthY - radius * 0.03f)
            }
        }
        drawPath(
            path = featurePath,
            color = eyeColor,
            style = Stroke(width = (radius * 0.056f).coerceAtLeast(1.6.dp.toPx()), cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun OrbLibidoSlider(
    ownerName: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    accent: Color,
    trackBg: Color,
    labelColor: Color,
    modifier: Modifier = Modifier,
) {
    val ui = LocalBrioUi.current
    val flamePath = remember { Path() }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "LIBIDO",
            fontFamily = ui,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
            color = labelColor,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Ícone chama minimalista
            Canvas(modifier = Modifier.size(16.dp)) {
                val w = size.width
                val h = size.height
                flamePath.reset()
                flamePath.moveTo(w * 0.52f, h * 0.10f)
                flamePath.cubicTo(w * 0.72f, h * 0.34f, w * 0.86f, h * 0.54f, w * 0.80f, h * 0.74f)
                flamePath.cubicTo(w * 0.74f, h * 0.92f, w * 0.28f, h * 0.94f, w * 0.20f, h * 0.72f)
                flamePath.cubicTo(w * 0.14f, h * 0.52f, w * 0.32f, h * 0.34f, w * 0.52f, h * 0.10f)
                flamePath.close()
                drawPath(flamePath, color = accent, style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round))
            }

            // Trilho arrastável suave
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(28.dp)
                    .semantics {
                        contentDescription = "Libido de $ownerName: ${(value * 100f).roundToInt()} por cento"
                    }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            onValueChange((offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f))
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            onValueChange((change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f))
                        }
                    },
            ) {
                val cy = size.height / 2f
                val r = 6.dp.toPx()
                val startX = r
                val endX = size.width - r
                val tx = startX + value.coerceIn(0f, 1f) * (endX - startX)
                drawLine(trackBg, Offset(startX, cy), Offset(endX, cy), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
                drawLine(accent, Offset(startX, cy), Offset(tx, cy), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
                if (value > 0.35f) {
                    drawCircle(accent.copy(alpha = 0.28f * value), radius = r * 1.9f, center = Offset(tx, cy))
                }
                drawCircle(Color(0xFFFFFFFF), radius = r, center = Offset(tx, cy)) // color-allow: thumb pérola do slider
                drawCircle(accent, radius = r, center = Offset(tx, cy), style = Stroke(width = 1.8.dp.toPx()))
            }
        }
    }
}

@Composable
private fun MoodMiniIcon(
    moodIndex: Int,
    tint: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = (w.coerceAtMost(h) / 2f) - 1.dp.toPx()
        val sw = if (selected) 1.6.dp.toPx() else 1.25.dp.toPx()

        drawCircle(color = tint, radius = r, center = Offset(cx, cy), style = Stroke(width = sw))
        drawCircle(color = tint, radius = r * 0.11f, center = Offset(cx - r * 0.34f, cy - r * 0.18f))
        drawCircle(color = tint, radius = r * 0.11f, center = Offset(cx + r * 0.34f, cy - r * 0.18f))

        val mp = Path().apply {
            when (moodIndex) {
                0, 1 -> {
                    moveTo(cx - r * 0.38f, cy + r * 0.42f)
                    quadraticTo(cx, cy + r * 0.08f, cx + r * 0.38f, cy + r * 0.42f)
                }
                2 -> {
                    moveTo(cx - r * 0.34f, cy + r * 0.26f)
                    lineTo(cx + r * 0.34f, cy + r * 0.26f)
                }
                else -> {
                    moveTo(cx - r * 0.40f, cy + r * 0.18f)
                    quadraticTo(cx, cy + r * 0.56f, cx + r * 0.40f, cy + r * 0.18f)
                }
            }
        }
        drawPath(mp, color = tint, style = Stroke(width = sw, cap = StrokeCap.Round))
    }
}
