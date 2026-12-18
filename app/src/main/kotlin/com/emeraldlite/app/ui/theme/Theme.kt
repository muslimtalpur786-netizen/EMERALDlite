package com.emeraldlite.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Night = Color(0xFF080D0B)
val Panel = Color(0xFF111A17)
val SurfaceElevated = Color(0xFF14201B)
val Accent = Color(0xFF72E8B4)
val Muted = Color(0xFF95A69F)
private val Sky = Color(0xFF77C8F3)

private val EmeraldColors = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF062015),
    secondary = Sky,
    onSecondary = Color(0xFF082117),
    background = Night,
    onBackground = Color(0xFFE6F0EB),
    surface = Panel,
    onSurface = Color(0xFFE6F0EB),
    surfaceVariant = Color(0xFF1B2923),
    onSurfaceVariant = Muted,
    outline = Color(0xFF35443D)
)

@Composable
fun EmeraldTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EmeraldColors,
        content = content
    )
}
