package com.emeraldlite.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.emeraldlite.haptics.MaterialProfile
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun EmeraldOrb(
    profile: MaterialProfile,
    magneticDetents: Boolean,
    onFeedback: () -> Unit,
    onDetent: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val translation = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val ripples = remember { mutableStateListOf<Ripple>() }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val accent = Color(profile.params.colorHex.toInt() or 0xFF000000.toInt())
    val springStiffness = Spring.StiffnessLow +
        profile.params.tension * (Spring.StiffnessHigh - Spring.StiffnessLow)

    fun addRipple(center: Offset) {
        val ripple = Ripple(center, mutableStateOf(0f))
        ripples.add(ripple)
        scope.launch {
            val start = withFrameNanos { it }
            var value = 0f
            while (value < 1f) {
                val now = withFrameNanos { it }
                value = ((now - start) / 620_000_000f).coerceIn(0f, 1f)
                ripple.progress.value = value
            }
            ripples.remove(ripple)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .pointerInput(magneticDetents, profile.params.tension, canvasSize) {
                    detectTapGestures {
                        onFeedback()
                        addRipple(Offset(size.width * 0.5f, size.height * 0.42f) + translation.value)
                    }
                }
                .pointerInput(magneticDetents, profile.params.tension, canvasSize) {
                    val velocityTracker = VelocityTracker()
                    var previousDetent = -1
                    detectDragGestures(
                        onDragStart = {
                            velocityTracker.resetTracking()
                            onFeedback()
                            addRipple(Offset(size.width * 0.5f, size.height * 0.42f) + translation.value)
                        },
                        onDragEnd = {
                            if (!magneticDetents) {
                                val velocity = velocityTracker.calculateVelocity()
                                val extent = minOf(size.width, size.height) * 0.29f
                                val flingTarget = (
                                    translation.value + Offset(velocity.x, velocity.y) * 0.055f
                                    ).limitedTo(extent)
                                scope.launch {
                                    translation.animateTo(
                                        flingTarget,
                                        animationSpec = spring(stiffness = springStiffness, dampingRatio = 0.72f)
                                    )
                                    translation.animateTo(
                                        Offset.Zero,
                                        animationSpec = spring(stiffness = springStiffness, dampingRatio = 0.72f)
                                    )
                                }
                            }
                            previousDetent = -1
                        },
                        onDragCancel = { previousDetent = -1 },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                            val extent = minOf(size.width, size.height) * 0.29f
                            val desired = (translation.value + dragAmount).limitedTo(extent)
                            if (magneticDetents) {
                                val step = minOf(size.width, size.height) * 0.13f
                                val points = detentPoints(step, extent)
                                val nearestIndex = points.indices.minByOrNull { index ->
                                    (points[index] - desired).getDistance()
                                } ?: 0
                                val snapped = points[nearestIndex]
                                if (nearestIndex != previousDetent) {
                                    previousDetent = nearestIndex
                                    onDetent()
                                    addRipple(Offset(size.width * 0.5f, size.height * 0.42f) + snapped)
                                }
                                scope.launch { translation.snapTo(snapped) }
                            } else {
                                scope.launch { translation.snapTo(desired) }
                            }
                        }
                    )
                }
        ) {
            val center = Offset(size.width * 0.5f, size.height * 0.42f) + translation.value
            val radius = minOf(size.width, size.height) * 0.205f

            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF12251D), Color(0xFF080D0B), Color(0xFF070A09)),
                    center = Offset(size.width * 0.5f, size.height * 0.43f),
                    radius = size.maxDimension * 0.82f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.23f), accent.copy(alpha = 0.04f), Color.Transparent),
                    center = center,
                    radius = radius * 2.45f
                ),
                center = center,
                radius = radius * 2.45f
            )
            ripples.forEach { ripple ->
                val progress = ripple.progress.value
                drawCircle(
                    color = accent.copy(alpha = (1f - progress) * 0.38f),
                    center = ripple.center,
                    radius = radius * (1.08f + progress * 0.72f),
                    style = Stroke(width = 1.5f + progress * 2f)
                )
                val particleOrbit = radius * (1.1f + progress * 0.72f)
                repeat(6) { particle ->
                    val angle = particle * (2.0 * PI / 6.0) + progress * 1.6
                    drawCircle(
                        color = accent.copy(alpha = (1f - progress) * 0.72f),
                        center = Offset(
                            ripple.center.x + cos(angle).toFloat() * particleOrbit,
                            ripple.center.y + sin(angle).toFloat() * particleOrbit
                        ),
                        radius = 2.2f * density
                    )
                }
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFC9FFE5).copy(alpha = 0.96f),
                        accent.copy(alpha = 0.94f),
                        accent.copy(alpha = 0.63f),
                        Color(0xFF123629)
                    ),
                    center = Offset(center.x - radius * 0.33f, center.y - radius * 0.42f),
                    radius = radius * 1.75f
                ),
                center = center,
                radius = radius
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.19f),
                center = Offset(center.x - radius * 0.29f, center.y - radius * 0.47f),
                radius = radius * 0.11f
            )
            drawCircle(
                color = accent.copy(alpha = 0.45f),
                center = center,
                radius = radius * 1.045f,
                style = Stroke(width = 1.5f * density)
            )
        }
    }
}

private data class Ripple(val center: Offset, val progress: MutableState<Float>)

private fun Offset.limitedTo(maximum: Float): Offset {
    val distance = hypot(x, y)
    return if (distance <= maximum || distance == 0f) this else this * (maximum / distance)
}

private fun detentPoints(step: Float, maximum: Float): List<Offset> =
    (-1..1).flatMap { row ->
        (-1..1).map { column -> Offset(column * step, row * step) }
    }.filter { hypot(it.x, it.y) <= maximum }

