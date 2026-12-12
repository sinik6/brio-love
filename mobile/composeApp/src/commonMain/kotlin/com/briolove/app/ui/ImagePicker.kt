package com.briolove.app.ui

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.runtime.Composable

@Composable
expect fun rememberImagePicker(onPicked: (ImageBitmap?) -> Unit): () -> Unit

@Composable
expect fun rememberCameraCapture(onCaptured: (ImageBitmap?) -> Unit): () -> Unit

expect fun imageBitmapDataUri(image: ImageBitmap): String?

expect fun decodeImageBitmapDataUri(dataUri: String): ImageBitmap?

@Composable
expect fun rememberCoupleNotifier(): (String) -> Unit
