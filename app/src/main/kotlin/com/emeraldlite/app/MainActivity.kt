package com.emeraldlite.app

import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.emeraldlite.app.ui.components.PatternStudio
import com.emeraldlite.app.ui.state.StudioState
import com.emeraldlite.app.ui.theme.EmeraldTheme
import com.emeraldlite.app.ui.theme.Night

class MainActivity : ComponentActivity() {
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
        setContent {
            EmeraldTheme {
                val studio: StudioState = viewModel()
                val state by studio.state.collectAsStateWithLifecycle()
                Box(
                    modifier = Modifier.fillMaxSize().background(Night)
                ) {
                    PatternStudio(
                        state = state,
                        onSelectRecipe = studio::selectRecipe,
                        onSelectCue = studio::selectCue,
                        onUpdateCue = studio::updateCue,
                        onAddCue = studio::addCue,
                        onRemoveCue = studio::removeSelectedCue,
                        onSaveRecipe = studio::saveRecipe,
                        onImportRecipe = studio::importRecipe,
                        onSelectMaterial = studio::selectMaterial,
                        onToggleSound = studio::toggleSound,
                        onPreview = studio::preview,
                        onOpenInspector = { studio.setInspectorOpen(true) },
                        onCloseInspector = { studio.setInspectorOpen(false) }
                    )
                }
            }
        }
    }
}
