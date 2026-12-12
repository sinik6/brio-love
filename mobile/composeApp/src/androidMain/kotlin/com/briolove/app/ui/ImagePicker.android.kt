package com.briolove.app.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.app.PendingIntent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalContext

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

@Composable
actual fun rememberCoupleNotifier(): (String) -> Unit {
    val context = LocalContext.current
    var pending by androidx.compose.runtime.remember { mutableStateOf<String?>(null) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) pending?.let { postCoupleNotification(context, it) }
        pending = null
    }
    return { message ->
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            pending = message
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else postCoupleNotification(context, message)
    }
}

private fun postCoupleNotification(context: Context, message: String) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val channelId = "couple_messages"
    if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(
        NotificationChannel(channelId, "Mensagens do casal", NotificationManager.IMPORTANCE_DEFAULT),
    )
    val builder = if (Build.VERSION.SDK_INT >= 26) android.app.Notification.Builder(context, channelId)
        else android.app.Notification.Builder(context)
    manager.notify(System.currentTimeMillis().toInt(), builder
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("Mensagem do casal")
        .setContentText(message)
        .setContentIntent(PendingIntent.getActivity(
            context, 0, context.packageManager.getLaunchIntentForPackage(context.packageName),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        ))
        .setAutoCancel(true)
        .build())
}
