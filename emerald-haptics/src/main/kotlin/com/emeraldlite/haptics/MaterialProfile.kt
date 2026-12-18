package com.emeraldlite.haptics

import org.json.JSONException
import org.json.JSONObject

enum class MaterialType {
    GLASS,
    WATER,
    METAL,
    PAPER,
    CUSTOM
}

data class MaterialParams(
    val tension: Float,
    val grain: Float,
    val decay: Float,
    val pitch: Float,
    val colorHex: Long
) {
    init {
        require(tension in 0f..1f) { "tension must be normalized to 0..1" }
        require(grain in 0f..1f) { "grain must be normalized to 0..1" }
        require(decay in 0f..1f) { "decay must be normalized to 0..1" }
        require(pitch in 0f..1f) { "pitch must be normalized to 0..1" }
        require(colorHex in 0x000000L..0xFFFFFFL) { "colorHex must be an RGB color" }
    }
}

data class MaterialProfile(
    val type: MaterialType,
    val name: String,
    val params: MaterialParams
) {
    fun toJson(): String = JSONObject()
        .put("type", type.name)
        .put("name", name)
        .put("tension", params.tension.toDouble())
        .put("grain", params.grain.toDouble())
        .put("decay", params.decay.toDouble())
        .put("pitch", params.pitch.toDouble())
        .put("colorHex", params.colorHex.toString(16).padStart(6, '0'))
        .toString()

    companion object {
        @Throws(JSONException::class, IllegalArgumentException::class)
        fun fromJson(json: String): MaterialProfile {
            val value = JSONObject(json)
            val color = value.getString("colorHex").removePrefix("#").toLong(16)
            return MaterialProfile(
                type = MaterialType.valueOf(value.getString("type")),
                name = value.getString("name"),
                params = MaterialParams(
                    tension = value.getDouble("tension").toFloat(),
                    grain = value.getDouble("grain").toFloat(),
                    decay = value.getDouble("decay").toFloat(),
                    pitch = value.getDouble("pitch").toFloat(),
                    colorHex = color
                )
            )
        }
    }
}
