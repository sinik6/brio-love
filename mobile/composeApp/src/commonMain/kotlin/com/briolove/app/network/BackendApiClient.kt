package com.briolove.app.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.HttpURLConnection
import java.net.URI

data class ApiResult(
    val ok: Boolean,
    val statusCode: Int,
    val body: String,
)

expect val defaultBrioBackendUrl: String

/**
 * Cliente HTTP leve compatível com Android e Desktop JVM sem dependências pesadas.
 * Em falha de rede, retorna ok=false sem lançar exceção não tratada para preservar operação offline-first (Constituição 5).
 */
class BackendApiClient(
    private val baseUrl: String = defaultBrioBackendUrl,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun register(
        nome: String,
        email: String,
        password: String,
        birthDateIso: String,
        perfil: String,
        lgpdAccepted: Boolean,
    ): Pair<ApiResult, String?> {
        val payload = buildJsonObject {
            put("nome", nome)
            put("email", email)
            put("password", password)
            put("birth_date", birthDateIso)
            put("perfil", perfil)
            put("lgpd_consent_accepted", lgpdAccepted)
        }.toString()

        val res = request("POST", "/api/v1/auth/register", payload, null)
        val token = extractField(res.body, "access_token")
        return res to token
    }

    suspend fun createInvite(token: String): Pair<ApiResult, String?> {
        val res = request("POST", "/api/v1/invites", null, token)
        return res to extractField(res.body, "code")
    }

    suspend fun acceptInvite(token: String, code: String): Pair<ApiResult, String?> {
        val payload = buildJsonObject { put("code", code) }.toString()
        val res = request("POST", "/api/v1/invites/accept", payload, token)
        return res to extractField(res.body, "link_id")
    }

    suspend fun updatePermission(
        token: String,
        linkId: String,
        categoryKey: String,
        allowed: Boolean,
    ): ApiResult {
        val payload = buildJsonObject { put(categoryKey, allowed) }.toString()
        return request("PUT", "/api/v1/links/$linkId/permissions", payload, token)
    }

    suspend fun setPause(token: String, linkId: String, paused: Boolean): ApiResult {
        val payload = buildJsonObject { put("paused", paused) }.toString()
        return request("PATCH", "/api/v1/links/$linkId/pause", payload, token)
    }

    suspend fun revokeLink(token: String, linkId: String): ApiResult =
        request("DELETE", "/api/v1/links/$linkId", null, token)

    suspend fun pushMutationJson(token: String, rawJsonBody: String): ApiResult =
        request("POST", "/api/v1/sync/push", rawJsonBody, token)

    suspend fun sendCoupleNudge(token: String, messageId: String, presetId: String): ApiResult =
        request("POST", "/api/v1/couple/messages", buildJsonObject {
            put("id", messageId); put("kind", "nudge"); put("preset_id", presetId)
        }.toString(), token)

    suspend fun sendCouplePhoto(token: String, messageId: String, dataUri: String): ApiResult =
        request("POST", "/api/v1/couple/messages", buildJsonObject {
            put("id", messageId); put("kind", "photo"); put("photo_data", dataUri)
        }.toString(), token)

    suspend fun coupleInbox(token: String, after: String?): ApiResult =
        request("GET", "/api/v1/couple/messages" + (after?.let { "?after=$it" } ?: ""), null, token)

    suspend fun exportData(token: String, format: String): ApiResult =
        request("GET", "/api/v1/me/export?format=$format", null, token)

    suspend fun deleteAccount(token: String): ApiResult =
        request("DELETE", "/api/v1/me", null, token)

    private fun extractField(raw: String, key: String): String? = runCatching {
        val obj: JsonObject = json.parseToJsonElement(raw).jsonObject
        obj[key]?.jsonPrimitive?.content
    }.getOrNull()

    private suspend fun request(
        method: String,
        path: String,
        jsonBody: String?,
        bearerToken: String?,
    ): ApiResult = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URI.create("$baseUrl$path").toURL().openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 2500
                readTimeout = 15_000
                setRequestProperty("Accept", "application/json")
                if (bearerToken != null) {
                    setRequestProperty("Authorization", "Bearer $bearerToken")
                }
                if (jsonBody != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    outputStream.use { it.write(jsonBody.encodeToByteArray()) }
                }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val responseText = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            ApiResult(ok = code in 200..299, statusCode = code, body = responseText)
        }.getOrElse {
            ApiResult(ok = false, statusCode = 0, body = "Modo offline ativo (servidor local indisponível).")
        }
    }
}
