package com.emeraldlite.app

import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.emeraldlite.app.ui.components.ControlPanel
import com.emeraldlite.app.ui.components.EmeraldOrb
import com.emeraldlite.app.ui.components.HapticInspectorSheet
import com.emeraldlite.app.ui.state.PlaygroundState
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
                val playground: PlaygroundState = viewModel()
                val state by playground.state.collectAsStateWithLifecycle()
                Box(
                    modifier = androidx.compose.ui.Modifier
                        .fillMaxSize()
                        .background(Night)
                ) {
                    EmeraldOrb(
                        profile = state.profile,
                        magneticDetents = state.magneticDetents,
                        onFeedback = playground::playFeedback,
                        onDetent = playground::playDetentTick
                    )
                    ControlPanel(
                        state = state,
                        onMaterialSelected = playground::selectMaterial,
                        onParameterChanged = playground::setParameter,
                        onMutate = playground::mutate,
                        onToggleDetents = playground::toggleDetents,
                        onOpenInspector = { playground.setInspectorOpen(true) }
                    )
                    if (state.inspectorOpen) {
                        HapticInspectorSheet(
                            state = state,
                            onDismiss = { playground.setInspectorOpen(false) },
                            onQuickTest = playground::playFeedback
                        )
                    }
                }
            }
        }
    }
}
