package com.briolove.app.network

actual val defaultBrioBackendUrl: String =
    System.getProperty("brio.api.url") ?: System.getenv("BRIO_API_URL") ?: "http://127.0.0.1:8090"
