package com.briolove.app.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap

@Composable
actual fun rememberImagePicker(onPicked: (ImageBitmap?) -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val bmp = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val bytes = stream.readBytes()
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }
        }.getOrNull()
        onPicked(bmp)
    }
    return { launcher.launch("image/*") }
}

@Composable
actual fun rememberCameraCapture(onCaptured: (ImageBitmap?) -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        onCaptured(bitmap?.asImageBitmap())
    }
    return { launcher.launch(null) }
}

actual fun imageBitmapDataUri(image: ImageBitmap): String? = runCatching {
    val original = image.asAndroidBitmap()
    val ratio = minOf(1f, 1280f / maxOf(original.width, original.height))
    val scaled = if (ratio < 1f) android.graphics.Bitmap.createScaledBitmap(
        original, (original.width * ratio).toInt(), (original.height * ratio).toInt(), true,
    ) else original
    val bytes = java.io.ByteArrayOutputStream().use { output ->
        scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 68, output)
        output.toByteArray()
    }
    require(bytes.size <= 2_000_000) { "Imagem excede o limite após compressão" }
    "data:image/jpeg;base64," + java.util.Base64.getEncoder().encodeToString(bytes)
}.getOrNull()

actual fun decodeImageBitmapDataUri(dataUri: String): ImageBitmap? = runCatching {
    val bytes = java.util.Base64.getDecoder().decode(dataUri.substringAfter(','))
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
}.getOrNull()
