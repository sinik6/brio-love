package com.briolove.shared.avatar

data class AvatarPreset(
    val id: String,
    val labelPtBr: String,
    val config: AvatarConfig,
)

object AvatarPalettes {
    val backgrounds: List<String> = listOf(
        "#FDEAF0", // Rosa suave
        "#FDF1EB", // Pêssego claro
        "#EDF4FD", // Azul nuvem
        "#F3EFEA", // Areia editorial
        "#EBF5EE", // Menta fosca
        "#F4ECF7", // Lavanda suave
    )

    val skins: List<String> = listOf(
        "#F9DFD0", // Claro rosado
        "#F2CCB2", // Claro quente
        "#DFAA85", // Dourado médio
        "#BA7D54", // Bronzeado
        "#8E5536", // Castanho
        "#5D3622", // Retinto
    )

    val hairColors: List<String> = listOf(
        "#18181B", // Preto editorial
        "#4A3228", // Castanho escuro
        "#7D5137", // Castanho mel
        "#C88D4E", // Louro dourado
        "#A64434", // Ruivo
        "#9A948D", // Prateado
    )

    val outfitColors: List<String> = listOf(
        "#E05D86", // Rosa Brio
        "#E57F54", // Salmão
        "#4C8EDB", // Azul sereno
        "#3B3F2D", // Musgo
        "#2A2725", // Grafite
        "#D47686", // Malva
    )
}

object AvatarPresets {
    fun defaultTitular(): AvatarConfig = AvatarConfig(
        presetId = "titular_padrao",
        bg = "#FDEAF0",
        skin = "#F2CCB2",
        hairColor = "#4A3228",
        outfitColor = "#E05D86",
        hair = AvatarHair.ONDULADO,
        expression = AvatarExpression.SORRISO,
        beard = AvatarBeard.NENHUMA,
        accessory = AvatarAccessory.NENHUM,
    )

    fun defaultPartner(): AvatarConfig = AvatarConfig(
        presetId = "parceiro_padrao",
        bg = "#EDF4FD",
        skin = "#DFAA85",
        hairColor = "#18181B",
        outfitColor = "#4C8EDB",
        hair = AvatarHair.TOPETE,
        expression = AvatarExpression.TRANQUILO,
        beard = AvatarBeard.CAVANHAQUE,
        accessory = AvatarAccessory.OCULOS_REDONDO,
    )

    val all: List<AvatarPreset> = listOf(
        AvatarPreset("titular_padrao", "Delicada", defaultTitular()),
        AvatarPreset("parceiro_padrao", "Parceiro", defaultPartner()),
        AvatarPreset(
            "coque_fofo",
            "Coque",
            AvatarConfig(
                presetId = "coque_fofo",
                bg = "#FDF1EB",
                skin = "#F9DFD0",
                hairColor = "#7D5137",
                outfitColor = "#E57F54",
                hair = AvatarHair.COQUE,
                expression = AvatarExpression.ALEGRE,
                accessory = AvatarAccessory.OCULOS_REDONDO,
            ),
        ),
        AvatarPreset(
            "crespo_sol",
            "Crespo",
            AvatarConfig(
                presetId = "crespo_sol",
                bg = "#EBF5EE",
                skin = "#8E5536",
                hairColor = "#18181B",
                outfitColor = "#3B3F2D",
                hair = AvatarHair.CRESPO,
                expression = AvatarExpression.PISCANDO,
                accessory = AvatarAccessory.FONE,
            ),
        ),
        AvatarPreset(
            "franja_serena",
            "Franja",
            AvatarConfig(
                presetId = "franja_serena",
                bg = "#F4ECF7",
                skin = "#F9DFD0",
                hairColor = "#A64434",
                outfitColor = "#D47686",
                hair = AvatarHair.FRANJA,
                expression = AvatarExpression.SORRISO,
                accessory = AvatarAccessory.OCULOS_QUADRADO,
            ),
        ),
    )
}
