package com.briolove.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.graphics.toComposeImageBitmap
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import org.jetbrains.skia.Image as SkiaImage

@Composable
actual fun rememberImagePicker(onPicked: (ImageBitmap?) -> Unit): () -> Unit {
    return remember(onPicked) {
        {
            val dialog = FileDialog(null as Frame?, "Selecionar imagem", FileDialog.LOAD).apply {
                isVisible = true
            }
            val dir = dialog.directory
            val file = dialog.file
            if (dir != null && file != null) {
                val bytes = runCatching { File(dir, file).readBytes() }.getOrNull()
                val bmp = bytes?.let {
                    runCatching { SkiaImage.makeFromEncoded(it).toComposeImageBitmap() }.getOrNull()
                }
                onPicked(bmp)
            }
        }
    }
}

@Composable
actual fun rememberCameraCapture(onCaptured: (ImageBitmap?) -> Unit): () -> Unit = rememberImagePicker(onCaptured)

actual fun imageBitmapDataUri(image: ImageBitmap): String? = runCatching {
    val original = image.toAwtImage()
    val ratio = minOf(1.0, 1280.0 / maxOf(original.width, original.height))
    val resized = java.awt.image.BufferedImage(
        (original.width * ratio).toInt().coerceAtLeast(1),
        (original.height * ratio).toInt().coerceAtLeast(1),
        java.awt.image.BufferedImage.TYPE_INT_RGB,
    )
    val graphics = resized.createGraphics()
    graphics.drawImage(original, 0, 0, resized.width, resized.height, null)
    graphics.dispose()
    val output = java.io.ByteArrayOutputStream()
    javax.imageio.ImageIO.write(resized, "jpeg", output)
    require(output.size() <= 2_000_000)
    "data:image/jpeg;base64," + java.util.Base64.getEncoder().encodeToString(output.toByteArray())
}.getOrNull()

actual fun decodeImageBitmapDataUri(dataUri: String): ImageBitmap? = runCatching {
    val bytes = java.util.Base64.getDecoder().decode(dataUri.substringAfter(','))
    SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap()
}.getOrNull()

@Composable
actual fun rememberCoupleNotifier(): (String) -> Unit = { }
