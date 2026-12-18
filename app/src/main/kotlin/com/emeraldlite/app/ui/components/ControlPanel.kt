package com.emeraldlite.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.emeraldlite.app.ui.state.PlaygroundState
import com.emeraldlite.app.ui.state.PlaygroundUiState
import com.emeraldlite.app.ui.theme.Muted
import com.emeraldlite.haptics.DefaultMaterials
import com.emeraldlite.haptics.MaterialType

@Composable
fun BoxScope.ControlPanel(
    state: PlaygroundUiState,
    onMaterialSelected: (MaterialType) -> Unit,
    onParameterChanged: (PlaygroundState.Parameter, Float) -> Unit,
    onMutate: () -> Unit,
    onToggleDetents: () -> Unit,
    onOpenInspector: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
            .align(Alignment.BottomCenter),
        color = Color(0xF2111A17),
        shape = RoundedCornerShape(28.dp),
        tonalElevation = 8.dp,
        shadowElevation = 18.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("EMERALD LITE", style = MaterialTheme.typography.labelSmall, color = Muted)
                    Text(state.profile.name, style = MaterialTheme.typography.titleLarge)
                }
                TextButton(onClick = onOpenInspector) {
                    Text("HARDWARE")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DefaultMaterials.all.forEach { profile ->
                    FilterChip(
                        selected = state.profile.type == profile.type,
                        onClick = { onMaterialSelected(profile.type) },
                        label = { Text(profile.name) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                TuningSlider("Tension", state.profile.params.tension) {
                    onParameterChanged(PlaygroundState.Parameter.TENSION, it)
                }
                TuningSlider("Grain", state.profile.params.grain) {
                    onParameterChanged(PlaygroundState.Parameter.GRAIN, it)
                }
                TuningSlider("Decay", state.profile.params.decay) {
                    onParameterChanged(PlaygroundState.Parameter.DECAY, it)
                }
                TuningSlider("Pitch", state.profile.params.pitch) {
                    onParameterChanged(PlaygroundState.Parameter.PITCH, it)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = onMutate, modifier = Modifier.weight(1f)) {
                    Text("MUTATE")
                }
                Spacer(Modifier.width(14.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text("MAGNETIC DETENTS", style = MaterialTheme.typography.labelSmall)
                    Text(
                        if (state.magneticDetents) "Snap points on" else "Free movement",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted
                    )
                }
                Spacer(Modifier.width(8.dp))
                Switch(checked = state.magneticDetents, onCheckedChange = { onToggleDetents() })
            }
        }
    }
}

@Composable
private fun TuningSlider(
    label: String,
    value: Float,
    onValueChanged: (Float) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.width(58.dp), style = MaterialTheme.typography.labelMedium)
        Slider(
            value = value,
            onValueChange = onValueChanged,
            modifier = Modifier.weight(1f),
            valueRange = 0f..1f
        )
        Text(
            (value * 100).toInt().toString().padStart(2, '0'),
            modifier = Modifier.width(32.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Muted
        )
    }
}
