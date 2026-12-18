package com.emeraldlite.haptics

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

data class HapticCue(
    val durationMs: Int,
    val gapAfterMs: Int,
    val intensity: Int
) {
    init {
        require(durationMs in MIN_DURATION_MS..MAX_DURATION_MS) {
            "durationMs must be between $MIN_DURATION_MS and $MAX_DURATION_MS"
        }
        require(gapAfterMs in 0..MAX_GAP_MS) { "gapAfterMs must be between 0 and $MAX_GAP_MS" }
        require(intensity in 0..255) { "intensity must be between 0 and 255" }
    }

    companion object {
        const val MIN_DURATION_MS = 8
        const val MAX_DURATION_MS = 1_600
        const val MAX_GAP_MS = 1_000
    }
}

data class HapticRecipe(
    val name: String,
    val cues: List<HapticCue>
) {
    init {
        require(name.isNotBlank()) { "A recipe name is required" }
        require(name.length <= 40) { "Recipe names cannot exceed 40 characters" }
        require(cues.isNotEmpty()) { "A recipe must contain at least one cue" }
        require(cues.size <= MAX_CUES) { "A recipe cannot contain more than $MAX_CUES cues" }
    }

    fun toJson(): String = JSONObject()
        .put("schemaVersion", SCHEMA_VERSION)
        .put("name", name)
        .put(
            "cues",
            JSONArray().apply {
                cues.forEach { cue ->
                    put(
                        JSONObject()
                            .put("durationMs", cue.durationMs)
                            .put("gapAfterMs", cue.gapAfterMs)
                            .put("intensity", cue.intensity)
                    )
                }
            }
        )
        .toString(2)

    fun toKotlinSnippet(): String = buildString {
        appendLine("import com.emeraldlite.haptics.HapticCue")
        appendLine("import com.emeraldlite.haptics.HapticEngine")
        appendLine("import com.emeraldlite.haptics.HapticRecipe")
        appendLine()
        appendLine("val haptics = HapticEngine(context)")
        appendLine("val recipe = HapticRecipe(")
        appendLine("    name = ${name.quoteKotlin()},")
        appendLine("    cues = listOf(")
        cues.forEachIndexed { index, cue ->
            append("        HapticCue(durationMs = ${cue.durationMs}, gapAfterMs = ${cue.gapAfterMs}, intensity = ${cue.intensity})")
            if (index != cues.lastIndex) append(',')
            appendLine()
        }
        appendLine("    )")
        appendLine(")")
        append("haptics.play(recipe)")
    }

    companion object {
        const val SCHEMA_VERSION = 1
        const val MAX_CUES = 16

        @Throws(JSONException::class, IllegalArgumentException::class)
        fun fromJson(json: String): HapticRecipe {
            val root = JSONObject(json)
            require(root.getInt("schemaVersion") == SCHEMA_VERSION) {
                "Unsupported recipe schema version"
            }
            val cueArray = root.getJSONArray("cues")
            val cues = buildList {
                for (index in 0 until cueArray.length()) {
                    val cue = cueArray.getJSONObject(index)
                    add(
                        HapticCue(
                            durationMs = cue.getInt("durationMs"),
                            gapAfterMs = cue.getInt("gapAfterMs"),
                            intensity = cue.getInt("intensity")
                        )
                    )
                }
            }
            return HapticRecipe(root.getString("name"), cues)
        }
    }
}

private fun String.quoteKotlin(): String = buildString {
    append('"')
    for (character in this@quoteKotlin) {
        when (character) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(character)
        }
    }
    append('"')
}
