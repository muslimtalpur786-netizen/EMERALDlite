package com.emeraldlite.haptics

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import java.util.Random
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class ProceduralAudioEngine(
    private val onError: (Throwable) -> Unit = { Log.e(TAG, "Procedural audio playback failed", it) }
) : AutoCloseable {
    private val executor: ExecutorService = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "emerald-audio").apply { isDaemon = true }
    }
    private val closed = AtomicBoolean(false)

    fun play(profile: MaterialProfile) {
        if (closed.get()) return
        executor.execute {
            var track: AudioTrack? = null
            try {
                val pcm = synthesize(profile)
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.size * Short.SIZE_BYTES)
                    .build()
                if (track.state != AudioTrack.STATE_INITIALIZED) {
                    error("AudioTrack could not be initialized")
                }
                val written = track.write(pcm, 0, pcm.size)
                if (written != pcm.size) error("AudioTrack accepted $written of ${pcm.size} samples")
                track.play()
                Thread.sleep(pcm.size * 1_000L / SAMPLE_RATE + 50L)
            } catch (failure: Exception) {
                onError(failure)
            } finally {
                track?.release()
            }
        }
    }

    override fun close() {
        if (closed.compareAndSet(false, true)) executor.shutdownNow()
    }

    private fun synthesize(profile: MaterialProfile): ShortArray {
        val params = profile.params
        val durationSeconds = 0.075f + params.decay * 0.48f
        val count = (SAMPLE_RATE * durationSeconds).toInt().coerceAtLeast(1)
        val samples = ShortArray(count)
        val baseFrequency = 180.0 + params.pitch * 1_380.0
        val random = Random(System.nanoTime())
        var highPassState = 0.0
        var bandPassState = 0.0
        var previousInput = 0.0
        for (index in samples.indices) {
            val time = index.toDouble() / SAMPLE_RATE
            val progress = index.toDouble() / count
            val envelope = exp(-progress * (2.1 + (1f - params.decay) * 5.2))
            val raw = when (profile.type) {
                MaterialType.GLASS -> {
                    val ring = sin(2.0 * PI * baseFrequency * time) +
                        0.38 * sin(2.0 * PI * baseFrequency * 2.01 * time) +
                        0.16 * sin(2.0 * PI * baseFrequency * 3.97 * time)
                    ring * envelope
                }
                MaterialType.WATER -> {
                    val sweptFrequency = baseFrequency * (1.0 - 0.62 * progress)
                    sin(2.0 * PI * sweptFrequency * time) * envelope
                }
                MaterialType.METAL -> {
                    val modulator = sin(2.0 * PI * (baseFrequency * 1.41) * time) * 1.9
                    sin(2.0 * PI * baseFrequency * time + modulator) * envelope
                }
                MaterialType.PAPER -> {
                    val input = random.nextDouble() * 2.0 - 1.0
                    val highPassed = 0.94 * (highPassState + input - previousInput)
                    previousInput = input
                    highPassState = highPassed
                    bandPassState += (highPassed - bandPassState) * (0.18 + params.pitch * 0.32)
                    bandPassState * envelope * (0.35 + params.grain * 0.65)
                }
                MaterialType.CUSTOM -> sin(2.0 * PI * baseFrequency * time) * envelope
            }
            samples[index] = (raw.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.48).toInt().toShort()
        }
        return samples
    }

    companion object {
        private const val TAG = "EmeraldAudio"
        private const val SAMPLE_RATE = 44_100
    }
}
