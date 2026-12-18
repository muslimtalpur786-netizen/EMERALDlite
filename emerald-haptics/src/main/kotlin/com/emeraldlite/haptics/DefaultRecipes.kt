package com.emeraldlite.haptics

object DefaultRecipes {
    val all = listOf(
        HapticRecipe(
            name = "Soft tap",
            cues = listOf(HapticCue(durationMs = 24, gapAfterMs = 0, intensity = 110))
        ),
        HapticRecipe(
            name = "Double tap",
            cues = listOf(
                HapticCue(durationMs = 28, gapAfterMs = 90, intensity = 175),
                HapticCue(durationMs = 32, gapAfterMs = 0, intensity = 205)
            )
        ),
        HapticRecipe(
            name = "Heartbeat",
            cues = listOf(
                HapticCue(durationMs = 58, gapAfterMs = 75, intensity = 220),
                HapticCue(durationMs = 42, gapAfterMs = 220, intensity = 150),
                HapticCue(durationMs = 58, gapAfterMs = 75, intensity = 220),
                HapticCue(durationMs = 42, gapAfterMs = 0, intensity = 150)
            )
        ),
        HapticRecipe(
            name = "Urgent",
            cues = listOf(
                HapticCue(durationMs = 42, gapAfterMs = 65, intensity = 255),
                HapticCue(durationMs = 42, gapAfterMs = 65, intensity = 255),
                HapticCue(durationMs = 110, gapAfterMs = 0, intensity = 220)
            )
        ),
        HapticRecipe(
            name = "Soft texture",
            cues = listOf(
                HapticCue(durationMs = 14, gapAfterMs = 34, intensity = 76),
                HapticCue(durationMs = 20, gapAfterMs = 26, intensity = 106),
                HapticCue(durationMs = 12, gapAfterMs = 41, intensity = 68),
                HapticCue(durationMs = 18, gapAfterMs = 0, intensity = 94)
            )
        )
    )
}
