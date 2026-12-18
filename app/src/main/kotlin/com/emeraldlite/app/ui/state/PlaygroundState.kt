package com.emeraldlite.app.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.emeraldlite.haptics.DefaultMaterials
import com.emeraldlite.haptics.HapticCapabilities
import com.emeraldlite.haptics.HapticEngine
import com.emeraldlite.haptics.MaterialProfile
import com.emeraldlite.haptics.MaterialType
import com.emeraldlite.haptics.ProceduralAudioEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

data class PlaygroundUiState(
    val profile: MaterialProfile = DefaultMaterials.glass,
    val magneticDetents: Boolean = false,
    val inspectorOpen: Boolean = false,
    val fallbackPath: String = "Not played",
    val capabilities: HapticCapabilities? = null
)

class PlaygroundState(application: Application) : AndroidViewModel(application) {
    private val haptics = HapticEngine(application)
    private val audio = ProceduralAudioEngine()
    private val _state = MutableStateFlow(PlaygroundUiState())
    val state: StateFlow<PlaygroundUiState> = _state.asStateFlow()

    fun selectMaterial(type: MaterialType) {
        val selected = DefaultMaterials.forType(type)
        _state.update { it.copy(profile = selected) }
    }

    fun setParameter(parameter: Parameter, value: Float) {
        val normalized = value.coerceIn(0f, 1f)
        _state.update { current ->
            val params = current.profile.params
            val updated = when (parameter) {
                Parameter.TENSION -> params.copy(tension = normalized)
                Parameter.GRAIN -> params.copy(grain = normalized)
                Parameter.DECAY -> params.copy(decay = normalized)
                Parameter.PITCH -> params.copy(pitch = normalized)
            }
            current.copy(profile = current.profile.copy(params = updated))
        }
    }

    fun mutate() {
        _state.update { current ->
            val params = current.profile.params
            fun variation(value: Float): Float = (value + Random.nextFloat() * 0.42f - 0.21f).coerceIn(0f, 1f)
            current.copy(
                profile = current.profile.copy(
                    params = params.copy(
                        tension = variation(params.tension),
                        grain = variation(params.grain),
                        decay = variation(params.decay),
                        pitch = variation(params.pitch)
                    )
                )
            )
        }
    }

    fun toggleDetents() {
        _state.update { it.copy(magneticDetents = !it.magneticDetents) }
    }

    fun setInspectorOpen(open: Boolean) {
        _state.update { it.copy(inspectorOpen = open) }
        if (open) _state.update { it.copy(capabilities = haptics.capabilities()) }
    }

    fun playFeedback() {
        val profile = _state.value.profile
        haptics.play(profile)
        audio.play(profile)
        _state.update { it.copy(fallbackPath = haptics.lastPlaybackPath) }
    }

    fun playDetentTick() {
        haptics.playTick()
        _state.update { it.copy(fallbackPath = haptics.lastPlaybackPath) }
    }

    override fun onCleared() {
        audio.close()
        super.onCleared()
    }

    enum class Parameter {
        TENSION,
        GRAIN,
        DECAY,
        PITCH
    }
}
