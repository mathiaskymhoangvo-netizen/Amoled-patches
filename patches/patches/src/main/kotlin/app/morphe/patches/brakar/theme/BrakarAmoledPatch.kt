package app.morphe.patches.brakar.theme

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

@Suppress("unused")
val brakarAmoledPatch = resourcePatch(
    name = "Brakar AMOLED theme",
    description = "Replaces dark theme background and surface colors with pure black (#000000) for Brakar."
) {
    compatibleWith(
        "no.brakar.brakarbillett",
        "no.brakar.app"
    )

    execute {
        val colorFiles = listOf(
            "res/values/colors.xml",
            "res/values-night/colors.xml"
        )

        val darkHexTargets = setOf(
            "#121212", "#141414", "#161616", "#181818", "#1a1a1a",
            "#1c1c1c", "#1e1e1e", "#202020", "#212121", "#242424",
            "#ff121212", "#ff181818", "#ff1e1e1e", "#ff212121"
        )

        val targetKeywords = listOf(
            "background",
            "surface",
            "windowbackground",
            "dark_bg",
            "night_bg"
        )

        colorFiles.forEach { path ->
            try {
                document(path).use { doc ->
                    val colors = doc.getElementsByTagName("color")
                    for (i in 0 until colors.length) {
                        val node = colors.item(i) as? Element ?: continue
                        val nameAttr = node.getAttribute("name").lowercase()
                        val hexValue = node.textContent.trim().lowercase()

                        if (nameAttr.contains("ticket") || nameAttr.contains("billett")) {
                            continue
                        }

                        val isTargetHex = hexValue in darkHexTargets
                        val isDarkName = targetKeywords.any { nameAttr.contains(it) } &&
                            (nameAttr.contains("dark") || nameAttr.contains("night") || path.contains("night"))

                        if (isTargetHex || isDarkName) {
                            node.textContent = if (hexValue.length == 9) "#ff000000" else "#000000"
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }
    }
}
