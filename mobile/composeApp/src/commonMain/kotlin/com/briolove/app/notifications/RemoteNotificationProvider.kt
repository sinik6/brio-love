package com.briolove.app.notifications

/** Tipo de aviso que poderá ser roteado por FCM/APNs após configuração do provedor. */
enum class RemoteNotificationKind { NUDGE, PHOTO }

/** Payload deliberadamente discreto: nunca transporta texto afetivo, imagem ou dados de saúde. */
data class PushNotificationPayload(
    val messageId: String,
    val coupleLinkId: String,
    val kind: RemoteNotificationKind,
    val createdAt: String,
)

/** Token de instalação recebido do SDK da plataforma; deve ser enviado somente ao backend autenticado. */
data class RegisteredInstallation(
    val platform: String,
    val token: String,
)

/**
 * Ponto de extensão para registrar a instalação e entregar avisos remotos.
 * O app atual não instancia nem chama um provider; o inbox autenticado continua sendo a fonte
 * de verdade e a central in-app funciona sem FCM/APNs ou credenciais.
 */
interface RemoteNotificationProvider {
    suspend fun registerInstallation(): Result<RegisteredInstallation>
    fun setNotificationHandler(handler: ((PushNotificationPayload) -> Unit)?)
    suspend fun unregisterInstallation(): Result<Unit>
}
