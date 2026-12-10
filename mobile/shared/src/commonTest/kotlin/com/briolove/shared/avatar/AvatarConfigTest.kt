package com.briolove.shared.avatar

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AvatarConfigTest {

    @Test
    fun ac01_serializesAndFallsBackSafelyOnCorruptJson() {
        val original = AvatarConfig(
            presetId = "custom",
            bg = "#FDEAF0",
            skin = "#DFAA85",
            hairColor = "#4A3228",
            outfitColor = "#E05D86",
            hair = AvatarHair.COQUE,
            expression = AvatarExpression.PISCANDO,
            beard = AvatarBeard.NENHUMA,
            accessory = AvatarAccessory.FONE,
        )

        val encoded = AvatarConfigCodec.encode(original)
        val decoded = AvatarConfigCodec.decodeOrDefault(encoded)
        assertEquals(original, decoded)

        val fallback = AvatarPresets.defaultTitular()
        assertEquals(fallback, AvatarConfigCodec.decodeOrDefault("{invalid-json", fallback))
        assertEquals(fallback, AvatarConfigCodec.decodeOrDefault(null, fallback))
    }

    @Test
    fun ac02_allPalettesHaveValidHexAndEnumsAreCovered() {
        assertEquals(11, AvatarHair.entries.size)
        assertEquals(4, AvatarFaceShape.entries.size)
        assertEquals(5, AvatarExpression.entries.size)
        assertEquals(4, AvatarBeard.entries.size)
        assertEquals(4, AvatarAccessory.entries.size)

        val allHexes = AvatarPalettes.backgrounds +
            AvatarPalettes.skins +
            AvatarPalettes.hairColors +
            AvatarPalettes.outfitColors
        assertTrue(allHexes.all { AvatarConfigCodec.isValidHex(it) })
        assertTrue(AvatarPresets.all.isNotEmpty())
    }
}
