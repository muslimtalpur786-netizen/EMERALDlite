package com.emeraldlite.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

class HapticEngine(context: Context) {
    private val contextRef = context.applicationContext
    private val vibrator: Vibrator? = HapticCapabilities.vibratorFor(context.applicationContext)

    @Volatile
    var lastPlaybackPath: String = "Not played"
        private set

    fun capabilities(): HapticCapabilities = HapticCapabilities.probe(context = contextRef)

    fun play(profile: MaterialProfile) {
        val target = vibrator
        if (target == null || !target.hasVibrator()) {
            lastPlaybackPath = "No vibrator available"
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && playPrimitives(target, profile)) {
            lastPlaybackPath = "Android composition primitives"
        } else {
            playWaveform(target, profile)
        }
    }

    fun play(recipe: HapticRecipe) {
        val target = vibrator
        if (target == null || !target.hasVibrator()) {
            lastPlaybackPath = "No vibrator available"
            return
        }

        val timings = LongArray(recipe.cues.size * 2)
        val amplitudes = IntArray(recipe.cues.size * 2)
        recipe.cues.forEachIndexed { index, cue ->
            timings[index * 2] = cue.durationMs.toLong()
            timings[index * 2 + 1] = cue.gapAfterMs.toLong()
            amplitudes[index * 2] = cue.intensity
            amplitudes[index * 2 + 1] = 0
        }
        val effect = if (target.hasAmplitudeControl()) {
            VibrationEffect.createWaveform(timings, amplitudes, -1)
        } else {
            VibrationEffect.createWaveform(timings, -1)
        }
        target.vibrate(effect)
        lastPlaybackPath = if (target.hasAmplitudeControl()) {
            "Recipe waveform with amplitude control"
        } else {
            "Recipe timing waveform (motor has no amplitude control)"
        }
    }

    fun playTick() {
        val target = vibrator
        if (target == null || !target.hasVibrator()) {
            lastPlaybackPath = "No vibrator available"
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            target.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK)
        ) {
            target.vibrate(
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.45f)
                    .compose()
            )
            lastPlaybackPath = "Android tick primitive"
        } else {
            val effect = if (target.hasAmplitudeControl()) {
                VibrationEffect.createWaveform(longArrayOf(0, 14), intArrayOf(0, 82), -1)
            } else {
                VibrationEffect.createWaveform(longArrayOf(0, 14), -1)
            }
            target.vibrate(effect)
            lastPlaybackPath = if (target.hasAmplitudeControl()) "Amplitude waveform fallback" else "Timing waveform fallback"
        }
    }

    private fun playPrimitives(target: Vibrator, profile: MaterialProfile): Boolean {
        val composition = primitivePattern(profile.type)
        val ids = composition.map { it.first }.toIntArray()
        if (ids.isEmpty() || !target.areAllPrimitivesSupported(*ids)) return false

        val builder = VibrationEffect.startComposition()
        val strength = 0.35f + profile.params.tension * 0.65f
        val spacing = (18f + profile.params.decay * 42f).toInt()
        composition.forEachIndexed { index, (primitive, scale) ->
            builder.addPrimitive(primitive, (scale * strength).coerceIn(0.1f, 1f), if (index == 0) 0 else spacing)
        }
        target.vibrate(builder.compose())
        return true
    }

    private fun primitivePattern(type: MaterialType): List<Pair<Int, Float>> {
        return when (type) {
            MaterialType.GLASS -> listOf(
                VibrationEffect.Composition.PRIMITIVE_CLICK to 0.8f,
                VibrationEffect.Composition.PRIMITIVE_TICK to 0.45f
            )
            MaterialType.WATER -> listOf(
                VibrationEffect.Composition.PRIMITIVE_LOW_TICK to 0.65f,
                VibrationEffect.Composition.PRIMITIVE_TICK to 0.32f
            )
            MaterialType.METAL -> listOf(
                VibrationEffect.Composition.PRIMITIVE_THUD to 0.82f,
                VibrationEffect.Composition.PRIMITIVE_CLICK to 0.55f
            )
            MaterialType.PAPER -> listOf(
                VibrationEffect.Composition.PRIMITIVE_TICK to 0.35f,
                VibrationEffect.Composition.PRIMITIVE_LOW_TICK to 0.24f
            )
            MaterialType.CUSTOM -> listOf(VibrationEffect.Composition.PRIMITIVE_CLICK to 0.55f)
        }
    }

    private fun playWaveform(target: Vibrator, profile: MaterialProfile) {
        val grainPulse = (profile.params.grain * 2f).toInt().coerceIn(0, 2)
        val timings = when (profile.type) {
            MaterialType.GLASS -> longArrayOf(0, 18, 22, 12)
            MaterialType.WATER -> longArrayOf(0, 24, 35, 18)
            MaterialType.METAL -> longArrayOf(0, 42, 24, 30, 36, 24)
            MaterialType.PAPER -> longArrayOf(0, 13, 16, 11, 12, 9)
            MaterialType.CUSTOM -> longArrayOf(0, 20, 20, 14)
        }
        val shapedTimings = if (grainPulse == 0 && profile.type == MaterialType.PAPER) {
            longArrayOf(0, 13, 14, 10)
        } else {
            timings
        }
        val effect = if (target.hasAmplitudeControl()) {
            val strength = 0.35f + profile.params.tension * 0.65f
            val amplitudes = when (profile.type) {
                MaterialType.GLASS -> intArrayOf(0, 205, 0, 142)
                MaterialType.WATER -> intArrayOf(0, 125, 0, 88)
                MaterialType.METAL -> intArrayOf(0, 225, 0, 170, 0, 138)
                MaterialType.PAPER -> intArrayOf(0, 92, 0, 76, 0, 64)
                MaterialType.CUSTOM -> intArrayOf(0, 170, 0, 115)
            }.let { values ->
                if (values.size == shapedTimings.size) values else IntArray(shapedTimings.size) { index ->
                    if (index == 0 || index % 2 == 0) 0 else 110
                }
            }.map { amplitude -> (amplitude * strength).toInt().coerceIn(0, 255) }.toIntArray()
            VibrationEffect.createWaveform(shapedTimings, amplitudes, -1)
        } else {
            VibrationEffect.createWaveform(shapedTimings, -1)
        }
        target.vibrate(effect)
        lastPlaybackPath = if (target.hasAmplitudeControl()) {
            "Amplitude waveform fallback"
        } else {
            "Timing waveform fallback"
        }
    }
}
