package com.emeraldlite.app.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.emeraldlite.app.ui.state.StudioUiState
import com.emeraldlite.app.ui.theme.Accent
import com.emeraldlite.app.ui.theme.Muted
import com.emeraldlite.app.ui.theme.SurfaceElevated
import com.emeraldlite.haptics.DefaultMaterials
import com.emeraldlite.haptics.DefaultRecipes
import com.emeraldlite.haptics.HapticCue
import com.emeraldlite.haptics.HapticRecipe
import com.emeraldlite.haptics.MaterialType
import java.io.IOException

@Composable
fun PatternStudio(
    state: StudioUiState,
    onSelectRecipe: (HapticRecipe) -> Unit,
    onSelectCue: (Int) -> Unit,
    onUpdateCue: (Int, HapticCue) -> Unit,
    onAddCue: () -> Unit,
    onRemoveCue: () -> Unit,
    onSaveRecipe: (String) -> Unit,
    onImportRecipe: (String) -> Unit,
    onSelectMaterial: (MaterialType) -> Unit,
    onToggleSound: () -> Unit,
    onPreview: () -> Unit,
    onOpenInspector: () -> Unit,
    onCloseInspector: () -> Unit
) {
    val context = LocalContext.current
    var saveDialogOpen by remember { mutableStateOf(false) }
    var recipeName by remember(state.recipe.name) { mutableStateOf(state.recipe.name) }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val json = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader()
                    ?.use { it.readText() }
                    ?: throw IOException("The selected file could not be opened.")
                onImportRecipe(json)
            } catch (failure: IOException) {
                Toast.makeText(context, "Could not read recipe: ${failure.message}", Toast.LENGTH_LONG).show()
            } catch (failure: SecurityException) {
                Toast.makeText(context, "Permission to read that file was denied.", Toast.LENGTH_LONG).show()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0B1511), MaterialTheme.colorScheme.background, Color(0xFF080D0B))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Header(onOpenInspector)
            Intro()
            RecipeLibrary(
                selected = state.recipe,
                savedRecipes = state.savedRecipes,
                onSelect = onSelectRecipe
            )
            TimelineCard(
                recipe = state.recipe,
                selectedCueIndex = state.selectedCueIndex,
                onSelectCue = onSelectCue,
                onAddCue = onAddCue,
                onRemoveCue = onRemoveCue
            )
            CueTuning(
                cue = state.selectedCue,
                cueNumber = state.selectedCueIndex + 1,
                onChange = { onUpdateCue(state.selectedCueIndex, it) }
            )
            SoundLayer(
                selected = state.material.type,
                enabled = state.soundEnabled,
                onSelect = onSelectMaterial,
                onToggle = onToggleSound
            )
            PreviewActions(
                recipe = state.recipe,
                onPreview = onPreview,
                onSave = { saveDialogOpen = true },
                onExportJson = { shareJson(context, state.recipe) },
                onImportJson = { importLauncher.launch(arrayOf("application/json")) },
                onCopyKotlin = { copyKotlin(context, state.recipe) }
            )
            state.message?.let { message ->
                Text(message, style = MaterialTheme.typography.bodySmall, color = Accent)
            }
            Text(
                "LOCAL BY DESIGN  ·  NO ACCOUNTS  ·  NO NETWORK",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                style = MaterialTheme.typography.labelSmall,
                color = Muted
            )
        }
    }

    if (saveDialogOpen) {
        AlertDialog(
            onDismissRequest = { saveDialogOpen = false },
            title = { Text("Save recipe") },
            text = {
                OutlinedTextField(
                    value = recipeName,
                    onValueChange = { recipeName = it.take(40) },
                    label = { Text("Recipe name") },
                    singleLine = true,
                    supportingText = { Text("Saved only on this device.") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveRecipe(recipeName)
                        saveDialogOpen = false
                    }
                ) {
                    Text("SAVE")
                }
            },
            dismissButton = {
                TextButton(onClick = { saveDialogOpen = false }) {
                    Text("CANCEL")
                }
            }
        )
    }

    if (state.inspectorOpen) {
        HapticInspectorSheet(
            state = state,
            onDismiss = onCloseInspector,
            onQuickTest = onPreview
        )
    }
}

@Composable
private fun Header(onOpenInspector: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Accent.copy(alpha = 0.12f))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("E", color = Accent, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 11.dp)
        ) {
            Text("EMERALD", style = MaterialTheme.typography.labelMedium, color = Accent)
            Text("TACTILE DESIGN WORKBENCH", style = MaterialTheme.typography.labelSmall, color = Muted)
        }
        TextButton(onClick = onOpenInspector) {
            Text("DEVICE")
        }
    }
}

@Composable
private fun Intro() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White.copy(alpha = 0.035f),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 17.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text("HAPTIC DESIGN · OFFLINE", style = MaterialTheme.typography.labelSmall, color = Accent)
            Text("Design the feel.", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
            Text(
                "Shape a rhythm, feel it on your device, then share a recipe ready to ship.",
                style = MaterialTheme.typography.bodyMedium,
                color = Muted
            )
        }
    }
}

@Composable
private fun RecipeLibrary(
    selected: HapticRecipe,
    savedRecipes: List<HapticRecipe>,
    onSelect: (HapticRecipe) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SectionHeading("START WITH A RHYTHM", "${selected.cues.size} CUES")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            DefaultRecipes.all.take(3).forEach { recipe ->
                FilterChip(
                    selected = selected.name == recipe.name,
                    onClick = { onSelect(recipe) },
                    label = { Text(recipe.name) }
                )
            }
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            DefaultRecipes.all.drop(3).forEach { recipe ->
                FilterChip(
                    selected = selected.name == recipe.name,
                    onClick = { onSelect(recipe) },
                    label = { Text(recipe.name) }
                )
            }
            savedRecipes.take(2).forEach { recipe ->
                FilterChip(
                    selected = selected.name == recipe.name,
                    onClick = { onSelect(recipe) },
                    label = { Text(recipe.name) }
                )
            }
        }
        if (savedRecipes.size > 2) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                savedRecipes.drop(2).forEach { recipe ->
                    FilterChip(
                        selected = selected.name == recipe.name,
                        onClick = { onSelect(recipe) },
                        label = { Text(recipe.name) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineCard(
    recipe: HapticRecipe,
    selectedCueIndex: Int,
    onSelectCue: (Int) -> Unit,
    onAddCue: () -> Unit,
    onRemoveCue: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceElevated.copy(alpha = 0.88f),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(recipe.name, style = MaterialTheme.typography.titleMedium)
                    Text("TAP A CUE TO EDIT", style = MaterialTheme.typography.labelSmall, color = Muted)
                }
                TextButton(onClick = onRemoveCue, enabled = recipe.cues.size > 1) {
                    Text("REMOVE")
                }
                TextButton(onClick = onAddCue, enabled = recipe.cues.size < HapticRecipe.MAX_CUES) {
                    Text("+ CUE")
                }
            }
            HapticTimeline(recipe, selectedCueIndex, onSelectCue)
        }
    }
}

@Composable
private fun CueTuning(
    cue: HapticCue,
    cueNumber: Int,
    onChange: (HapticCue) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeading("CUE $cueNumber · TUNE THE HIT", "8–1600 MS")
        TuningSlider("Intensity", cue.intensity.toFloat(), "${cue.intensity} / 255") {
            onChange(cue.copy(intensity = it.toInt().coerceIn(0, 255)))
        }
        TuningSlider("Pulse", cue.durationMs.toFloat(), "${cue.durationMs} ms", 8f..1_600f) {
            onChange(cue.copy(durationMs = it.toInt().coerceIn(8, 1_600)))
        }
        TuningSlider("Gap after", cue.gapAfterMs.toFloat(), "${cue.gapAfterMs} ms", 0f..1_000f) {
            onChange(cue.copy(gapAfterMs = it.toInt().coerceIn(0, 1_000)))
        }
    }
}

@Composable
private fun TuningSlider(
    label: String,
    value: Float,
    valueLabel: String,
    range: ClosedFloatingPointRange<Float> = 0f..255f,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(valueLabel, style = MaterialTheme.typography.labelMedium, color = Accent)
        }
        Slider(
            value = value.coerceIn(range),
            onValueChange = onValueChange,
            valueRange = range
        )
    }
}

@Composable
private fun SoundLayer(
    selected: MaterialType,
    enabled: Boolean,
    onSelect: (MaterialType) -> Unit,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF142029).copy(alpha = 0.84f),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Color(0xFF83CFF2).copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("SOUND REFERENCE", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "Generated material tone, paired with your haptic",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted
                    )
                }
                Switch(checked = enabled, onCheckedChange = { onToggle() })
            }
            if (enabled) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DefaultMaterials.all.forEach { profile ->
                        FilterChip(
                            selected = selected == profile.type,
                            onClick = { onSelect(profile.type) },
                            label = { Text(profile.name) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewActions(
    recipe: HapticRecipe,
    onPreview: () -> Unit,
    onSave: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onCopyKotlin: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Button(
            onClick = onPreview,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text("▶   PREVIEW ON DEVICE", style = MaterialTheme.typography.titleMedium)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            FilledTonalButton(onClick = onSave, modifier = Modifier.weight(1f)) {
                Text("SAVE LOCAL")
            }
            OutlinedButton(onClick = onExportJson, modifier = Modifier.weight(1f)) {
                Text("SHARE JSON")
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            OutlinedButton(onClick = onImportJson, modifier = Modifier.weight(1f)) {
                Text("IMPORT JSON")
            }
            OutlinedButton(onClick = onCopyKotlin, modifier = Modifier.weight(1f)) {
                Text("COPY KOTLIN")
            }
        }
        Text(
            "${recipe.cues.size} cues · ${recipe.cues.sumOf { it.durationMs + it.gapAfterMs }} ms · JSON schema v1",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelSmall,
            color = Muted
        )
    }
}

@Composable
private fun SectionHeading(title: String, detail: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = Muted)
        Text(detail, style = MaterialTheme.typography.labelSmall, color = Accent)
    }
}

private fun shareJson(context: Context, recipe: HapticRecipe) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/json"
        putExtra(Intent.EXTRA_SUBJECT, "Emerald haptic recipe: ${recipe.name}")
        putExtra(Intent.EXTRA_TEXT, recipe.toJson())
    }
    context.startActivity(Intent.createChooser(intent, "Share haptic recipe"))
}

private fun copyKotlin(context: Context, recipe: HapticRecipe) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Haptic recipe Kotlin", recipe.toKotlinSnippet()))
    Toast.makeText(context, "Kotlin snippet copied", Toast.LENGTH_SHORT).show()
}
