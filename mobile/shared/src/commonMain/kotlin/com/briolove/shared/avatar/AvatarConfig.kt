package com.briolove.shared.avatar

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class AvatarHair(val key: String, val labelPtBr: String) {
    CURTO("curto", "Curto"),
    TOPETE("topete", "Topete"),
    CRESPO("crespo", "Crespo"),
    ONDULADO("ondulado", "Ondulado"),
    COQUE("coque", "Coque"),
    FRANJA("franja", "Franja"),
    RABO_CAVALO("rabo_cavalo", "Rabo de Cavalo"),
    CHANEL("chanel", "Chanel"),
    TRANCAS("trancas", "Tranças"),
    BLACK_POWER("black_power", "Black Power"),
    CARECA("careca", "Careca"),
}

enum class AvatarFaceShape(val key: String, val labelPtBr: String) {
    OVAL("oval", "Oval"),
    REDONDO("redondo", "Redondo"),
    CORACAO("coracao", "Coração"),
    QUADRADO("quadrado", "Marcante"),
}

enum class AvatarExpression(val key: String, val labelPtBr: String) {
    SORRISO("sorriso", "Sorriso"),
    TRANQUILO("tranquilo", "Tranquilo"),
    ALEGRE("alegre", "Alegre"),
    PISCANDO("piscando", "Piscando"),
    SERIO("serio", "Sério"),
}

enum class AvatarBeard(val key: String, val labelPtBr: String) {
    NENHUMA("nenhuma", "Nenhuma"),
    BIGODE("bigode", "Bigode"),
    CAVANHAQUE("cavanhaque", "Cavanhaque"),
    CHEIA("cheia", "Cheia"),
}

enum class AvatarAccessory(val key: String, val labelPtBr: String) {
    NENHUM("nenhum", "Nenhum"),
    OCULOS_REDONDO("oculos_redondo", "Óculos Redondo"),
    OCULOS_QUADRADO("oculos_quadrado", "Óculos Quadrado"),
    FONE("fone", "Fone"),
}

@Serializable
data class AvatarConfig(
    val presetId: String? = null,
    val bg: String,
    val skin: String,
    val hairColor: String,
    val outfitColor: String,
    val hair: AvatarHair,
    val faceShape: AvatarFaceShape = AvatarFaceShape.OVAL,
    val expression: AvatarExpression,
    val beard: AvatarBeard = AvatarBeard.NENHUMA,
    val accessory: AvatarAccessory = AvatarAccessory.NENHUM,
)

object AvatarConfigCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val hexRegex = Regex("^#[0-9A-Fa-f]{6}$")

    fun isValidHex(hex: String): Boolean = hexRegex.matches(hex.trim())

    fun sanitize(config: AvatarConfig, fallback: AvatarConfig = AvatarPresets.defaultTitular()): AvatarConfig =
        config.copy(
            bg = config.bg.takeIf(::isValidHex) ?: fallback.bg,
            skin = config.skin.takeIf(::isValidHex) ?: fallback.skin,
            hairColor = config.hairColor.takeIf(::isValidHex) ?: fallback.hairColor,
            outfitColor = config.outfitColor.takeIf(::isValidHex) ?: fallback.outfitColor,
        )

    fun encode(config: AvatarConfig): String = json.encodeToString(sanitize(config))

    fun decodeOrDefault(
        rawJson: String?,
        fallback: AvatarConfig = AvatarPresets.defaultTitular(),
    ): AvatarConfig {
        if (rawJson.isNullOrBlank()) return fallback
        return runCatching {
            val decoded = json.decodeFromString<AvatarConfig>(rawJson)
            sanitize(decoded, fallback)
        }.getOrElse { fallback }
    }
}
