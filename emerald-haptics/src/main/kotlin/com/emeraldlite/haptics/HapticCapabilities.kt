package com.emeraldlite.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

data class HapticCapabilities(
    val hasVibrator: Boolean,
    val hasAmplitudeControl: Boolean,
    val apiLevel: Int,
    val supportedPrimitives: Set<Int>
) {
    companion object {
        fun probe(context: Context): HapticCapabilities {
            val vibrator = vibratorFor(context)
            val supported = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && vibrator != null) {
                val candidates = primitiveIds()
                candidates.filter { vibrator.areAllPrimitivesSupported(it) }.toSet()
            } else {
                emptySet()
            }
            return HapticCapabilities(
                hasVibrator = vibrator?.hasVibrator() == true,
                hasAmplitudeControl = vibrator?.hasAmplitudeControl() == true,
                apiLevel = Build.VERSION.SDK_INT,
                supportedPrimitives = supported
            )
        }

        internal fun vibratorFor(context: Context): Vibrator? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

        internal fun primitiveIds(): List<Int> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            listOf(
                VibrationEffect.Composition.PRIMITIVE_CLICK,
                VibrationEffect.Composition.PRIMITIVE_TICK,
                VibrationEffect.Composition.PRIMITIVE_THUD,
                VibrationEffect.Composition.PRIMITIVE_LOW_TICK
            )
        } else {
            emptyList()
        }
    }
}
