package com.briolove.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

@Composable
expect fun rememberImagePicker(onPicked: (ImageBitmap?) -> Unit): () -> Unit

@Composable
expect fun rememberCameraCapture(onCaptured: (ImageBitmap?) -> Unit): () -> Unit
