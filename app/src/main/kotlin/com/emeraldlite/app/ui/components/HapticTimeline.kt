package com.emeraldlite.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectTapGestures
import com.emeraldlite.app.ui.theme.Accent
import com.emeraldlite.app.ui.theme.SurfaceElevated
import com.emeraldlite.haptics.HapticRecipe
import kotlin.math.max

@Composable
fun HapticTimeline(
    recipe: HapticRecipe,
    selectedCueIndex: Int,
    onSelectCue: (Int) -> Unit
) {
    val totalDuration = recipe.cues.sumOf { it.durationMs + it.gapAfterMs }.coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(122.dp)
                .semantics {
                    contentDescription =
                        "Haptic rhythm timeline, ${recipe.cues.size} cues, ${totalDuration} milliseconds total"
                }
                .pointerInput(recipe.cues) {
                    detectTapGestures { position ->
                        val elapsed = (position.x / size.width * totalDuration).toInt()
                        var cursor = 0
                        val selected = recipe.cues.indexOfFirst { cue ->
                            val end = cursor + cue.durationMs + cue.gapAfterMs
                            val hit = elapsed in cursor until end
                            cursor = end
                            hit
                        }
                        onSelectCue(if (selected < 0) recipe.cues.lastIndex else selected)
                    }
                }
        ) {
            val baseline = size.height * 0.81f
            val top = size.height * 0.12f
            val chartHeight = baseline - top
            for (division in 0..4) {
                val x = size.width * division / 4f
                drawLine(
                    color = Color.White.copy(alpha = if (division == 0) 0.18f else 0.07f),
                    start = Offset(x, top),
                    end = Offset(x, baseline + 5.dp.toPx()),
                    strokeWidth = 1.dp.toPx()
                )
            }
            drawLine(
                color = Color.White.copy(alpha = 0.18f),
                start = Offset(0f, baseline),
                end = Offset(size.width, baseline),
                strokeWidth = 1.dp.toPx()
            )

            var elapsed = 0
            recipe.cues.forEachIndexed { index, cue ->
                val left = size.width * elapsed / totalDuration
                val pulseWidth = max(size.width * cue.durationMs / totalDuration, 6.dp.toPx())
                val barHeight = (0.13f + cue.intensity / 255f * 0.72f) * chartHeight
                val color = if (index == selectedCueIndex) Accent else Accent.copy(alpha = 0.48f)
                drawRoundRect(
                    color = color.copy(alpha = 0.13f),
                    topLeft = Offset(left - 4.dp.toPx(), baseline - barHeight - 4.dp.toPx()),
                    size = Size(pulseWidth + 8.dp.toPx(), barHeight + 8.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(left, baseline - barHeight),
                    size = Size(pulseWidth, barHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx())
                )
                if (cue.gapAfterMs > 0) {
                    val gapX = size.width * (elapsed + cue.durationMs) / totalDuration
                    drawLine(
                        color = Color.White.copy(alpha = 0.22f),
                        start = Offset(gapX, baseline - 2.dp.toPx()),
                        end = Offset(gapX, baseline + 4.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                elapsed += cue.durationMs + cue.gapAfterMs
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            recipe.cues.forEachIndexed { index, cue ->
                Surface(
                    onClick = { onSelectCue(index) },
                    color = if (index == selectedCueIndex) Accent.copy(alpha = 0.18f) else SurfaceElevated,
                    contentColor = if (index == selectedCueIndex) Accent else MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = if (index == selectedCueIndex) {
                        androidx.compose.foundation.BorderStroke(1.dp, Accent.copy(alpha = 0.7f))
                    } else {
                        null
                    },
                    modifier = Modifier.semantics {
                        contentDescription =
                            "Cue ${index + 1}, ${cue.durationMs} milliseconds, ${cue.intensity} intensity"
                    }
                ) {
                    Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)) {
                        Text("CUE ${index + 1}", style = MaterialTheme.typography.labelSmall)
                        Text("${cue.durationMs}ms · ${cue.intensity}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
