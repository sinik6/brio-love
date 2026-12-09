package com.briolove.shared.domain

import kotlinx.serialization.Serializable

/**
 * Categorias granulares de compartilhamento opt-in (RF03 / CA02).
 * Uso de enum/sealed exaustivo garante cobertura em tempo de compilação.
 */
@Serializable
enum class ShareCategory(val key: String) {
    FASES("fases"),
    SINTOMAS("sintomas"),
    HUMOR("humor"),
    DESEJO("desejo"),
    RELACOES("relacoes"),
    EXAMES("exames");

    companion object {
        /** CA02: Todo compartilhamento nasce desligado (false). */
        fun defaultPermissions(): Map<ShareCategory, Boolean> =
            entries.associateWith { false }
    }
}

object LgpdConsentPolicy {
    const val CURRENT_VERSION: String = "1.0.0"
    const val HEALTH_AND_SEXUAL_SCOPE: String = "saude_vida_sexual_art11"
}
