package com.briolove.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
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
