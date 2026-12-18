package com.emeraldlite.app.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.emeraldlite.haptics.DefaultMaterials
import com.emeraldlite.haptics.DefaultRecipes
import com.emeraldlite.haptics.HapticCapabilities
import com.emeraldlite.haptics.HapticCue
import com.emeraldlite.haptics.HapticEngine
import com.emeraldlite.haptics.HapticRecipe
import com.emeraldlite.haptics.MaterialProfile
import com.emeraldlite.haptics.MaterialType
import com.emeraldlite.haptics.ProceduralAudioEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONException

data class StudioUiState(
    val recipe: HapticRecipe = DefaultRecipes.all.first(),
    val selectedCueIndex: Int = 0,
    val savedRecipes: List<HapticRecipe> = emptyList(),
    val material: MaterialProfile = DefaultMaterials.glass,
    val soundEnabled: Boolean = true,
    val inspectorOpen: Boolean = false,
    val capabilities: HapticCapabilities? = null,
    val playbackPath: String = "Preview a recipe to inspect the playback path.",
    val message: String? = null
) {
    val selectedCue: HapticCue
        get() = recipe.cues[selectedCueIndex.coerceIn(recipe.cues.indices)]
}

class StudioState(application: Application) : AndroidViewModel(application) {
    private val haptics = HapticEngine(application)
    private val audio = ProceduralAudioEngine()
    private val preferences = application.getSharedPreferences(PREFERENCES_NAME, 0)
    private val savedLoad = loadSavedRecipes()
    private val _state = MutableStateFlow(
        StudioUiState(
            savedRecipes = savedLoad.recipes,
            message = savedLoad.message
        )
    )
    val state: StateFlow<StudioUiState> = _state.asStateFlow()

    fun selectRecipe(recipe: HapticRecipe) {
        _state.update { it.copy(recipe = recipe, selectedCueIndex = 0, message = null) }
    }

    fun selectCue(index: Int) {
        _state.update { current ->
            current.copy(selectedCueIndex = index.coerceIn(current.recipe.cues.indices))
        }
    }

    fun updateCue(index: Int, cue: HapticCue) {
        _state.update { current ->
            if (index !in current.recipe.cues.indices) current
            else current.copy(recipe = current.recipe.copy(cues = current.recipe.cues.toMutableList().apply {
                this[index] = cue
            }))
        }
    }

    fun addCue() {
        _state.update { current ->
            if (current.recipe.cues.size >= HapticRecipe.MAX_CUES) {
                current.copy(message = "A recipe can contain up to ${HapticRecipe.MAX_CUES} cues.")
            } else {
                val nextIndex = current.recipe.cues.size
                current.copy(
                    recipe = current.recipe.copy(
                        cues = current.recipe.cues + HapticCue(durationMs = 28, gapAfterMs = 72, intensity = 160)
                    ),
                    selectedCueIndex = nextIndex,
                    message = null
                )
            }
        }
    }

    fun removeSelectedCue() {
        _state.update { current ->
            if (current.recipe.cues.size <= 1) {
                current.copy(message = "Keep at least one cue in a recipe.")
            } else {
                val cues = current.recipe.cues.toMutableList().apply {
                    removeAt(current.selectedCueIndex)
                }
                current.copy(
                    recipe = current.recipe.copy(cues = cues),
                    selectedCueIndex = current.selectedCueIndex.coerceAtMost(cues.lastIndex),
                    message = null
                )
            }
        }
    }

    fun saveRecipe(name: String) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            _state.update { it.copy(message = "Give your recipe a name before saving.") }
            return
        }
        if (trimmedName.length > 40) {
            _state.update { it.copy(message = "Recipe names can be up to 40 characters.") }
            return
        }

        val current = _state.value
        val recipe = current.recipe.copy(name = trimmedName)
        val saved = listOf(recipe) + current.savedRecipes.filterNot { it.name.equals(trimmedName, ignoreCase = true) }
        val encoded = JSONArray().apply { saved.forEach { put(it.toJson()) } }.toString()
        if (!preferences.edit().putString(SAVED_RECIPES_KEY, encoded).commit()) {
            _state.update { it.copy(message = "Could not save this recipe on this device.") }
            return
        }
        _state.update {
            it.copy(recipe = recipe, savedRecipes = saved, message = "\"$trimmedName\" saved on this device.")
        }
    }

    fun importRecipe(json: String) {
        try {
            val imported = HapticRecipe.fromJson(json)
            _state.update {
                it.copy(recipe = imported, selectedCueIndex = 0, message = "\"${imported.name}\" imported.")
            }
        } catch (failure: JSONException) {
            _state.update { it.copy(message = "That file is not a valid Emerald recipe: ${failure.message ?: "invalid JSON"}.") }
        } catch (failure: IllegalArgumentException) {
            _state.update { it.copy(message = "That recipe is not supported: ${failure.message ?: "invalid recipe"}.") }
        }
    }

    fun selectMaterial(type: MaterialType) {
        _state.update { it.copy(material = DefaultMaterials.forType(type)) }
    }

    fun toggleSound() {
        _state.update { it.copy(soundEnabled = !it.soundEnabled) }
    }

    fun preview() {
        val current = _state.value
        haptics.play(current.recipe)
        if (current.soundEnabled) audio.play(current.material)
        _state.update { it.copy(playbackPath = haptics.lastPlaybackPath, message = null) }
    }

    fun setInspectorOpen(open: Boolean) {
        if (!open) {
            _state.update { it.copy(inspectorOpen = false) }
            return
        }
        _state.update {
            it.copy(inspectorOpen = true, capabilities = haptics.capabilities())
        }
    }

    override fun onCleared() {
        audio.close()
        super.onCleared()
    }

    private fun loadSavedRecipes(): SavedRecipeLoad {
        val encoded = preferences.getString(SAVED_RECIPES_KEY, null) ?: return SavedRecipeLoad(emptyList())
        return try {
            val array = JSONArray(encoded)
            val recipes = buildList {
                for (index in 0 until array.length()) {
                    add(HapticRecipe.fromJson(array.getString(index)))
                }
            }
            SavedRecipeLoad(recipes)
        } catch (failure: JSONException) {
            SavedRecipeLoad(emptyList(), "Saved recipes could not be read: ${failure.message ?: "invalid JSON"}.")
        } catch (failure: IllegalArgumentException) {
            SavedRecipeLoad(emptyList(), "Saved recipes contain invalid data: ${failure.message ?: "invalid recipe"}.")
        }
    }

    private data class SavedRecipeLoad(val recipes: List<HapticRecipe>, val message: String? = null)

    companion object {
        private const val PREFERENCES_NAME = "emerald_haptic_studio"
        private const val SAVED_RECIPES_KEY = "saved_recipes_v1"
    }
}
