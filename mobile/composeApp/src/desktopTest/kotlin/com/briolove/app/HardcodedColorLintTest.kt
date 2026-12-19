package com.briolove.app

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Guarda estática anti-vazamento de cores claras hardcoded (t19 AC-04).
 *
 * Permite ocorrências apenas em:
 * - BrioTheme.kt (fonte única de verdade dos tokens)
 * - BrioAvatarCanvas.kt (pigmentos de pele/cabelo/olhos/roupa da ilustração)
 * - Linhas explicitamente marcadas com `// color-allow:` (ex.: texto sobre foto real com scrim)
 */
class HardcodedColorLintTest {

    private val allowedFiles = setOf(
        "theme/BrioTheme.kt",
        "ui/BrioAvatarCanvas.kt",
    )

    private val colorRegex = Regex("""\bColor\.White\b|\bColor\(0x[0-9A-Fa-f]{6,8}\)""")

    @Test
    fun noUnapprovedHardcodedColorsOutsideThemeAndAvatar() {
        val root = locateCommonMainAppDir()
        val violations = mutableListOf<String>()

        root.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .forEach { file ->
                val rel = file.relativeTo(root).invariantSeparatorsPath
                if (rel in allowedFiles) return@forEach

                file.readLines().forEachIndexed { idx, line ->
                    val trimmed = line.trim()
                    if (trimmed.startsWith("//") || trimmed.startsWith("*")) return@forEachIndexed
                    if (line.contains("color-allow:")) return@forEachIndexed
                    if (colorRegex.containsMatchIn(line)) {
                        violations += "$rel:${idx + 1}: $trimmed"
                    }
                }
            }

        assertTrue(
            violations.isEmpty(),
            "Found ${violations.size} unapproved hardcoded color(s):\n${violations.joinToString("\n")}",
        )
    }

    private fun locateCommonMainAppDir(): File {
        val candidates = listOf(
            File("src/commonMain/kotlin/com/briolove/app"),
            File("composeApp/src/commonMain/kotlin/com/briolove/app"),
            File("mobile/composeApp/src/commonMain/kotlin/com/briolove/app"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate commonMain app dir from ${File(".").absolutePath}")
    }
}
