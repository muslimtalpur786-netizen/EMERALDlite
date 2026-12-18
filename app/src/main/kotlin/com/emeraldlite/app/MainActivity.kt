package com.emeraldlite.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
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
