package com.emeraldlite.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.emeraldlite.app.ui.state.PlaygroundUiState
import com.emeraldlite.app.ui.theme.Muted
import android.os.Build
import android.os.VibrationEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HapticInspectorSheet(
    state: PlaygroundUiState,
    onDismiss: () -> Unit,
    onQuickTest: () -> Unit
) {
    val capabilities = state.capabilities
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Text("Haptic inspector", style = MaterialTheme.typography.headlineSmall)
            Text("Hardware and Android capabilities affect every effect.", color = Muted)
            InspectorRow("Vibrator", if (capabilities?.hasVibrator == true) "Available" else "Unavailable")
            InspectorRow(
                "Amplitude control",
                if (capabilities?.hasAmplitudeControl == true) "Supported" else "Not supported"
            )
            InspectorRow("Android API", capabilities?.apiLevel?.toString() ?: "Unknown")
            InspectorRow("Playback path", state.fallbackPath)
            Text("Supported primitives", style = MaterialTheme.typography.titleMedium)
            val primitiveNames = capabilities?.supportedPrimitives.orEmpty().map(::primitiveName)
            Text(primitiveNames.takeIf { it.isNotEmpty() }?.joinToString(" · ") ?: "None reported; waveform fallback is used.", color = Muted)
            Button(onClick = onQuickTest, modifier = Modifier.fillMaxWidth()) {
                Text("PLAY MATERIAL TEST")
            }
        }
    }
}

@Composable
private fun InspectorRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Muted)
        Text(value)
    }
}

private fun primitiveName(id: Int): String = when {
    Build.VERSION.SDK_INT < Build.VERSION_CODES.R -> "Primitive $id"
    id == VibrationEffect.Composition.PRIMITIVE_CLICK -> "Click"
    id == VibrationEffect.Composition.PRIMITIVE_TICK -> "Tick"
    id == VibrationEffect.Composition.PRIMITIVE_THUD -> "Thud"
    id == VibrationEffect.Composition.PRIMITIVE_LOW_TICK -> "Low tick"
    else -> "Primitive $id"
}
