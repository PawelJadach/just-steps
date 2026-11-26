package com.paweljadach.juststeps

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Justeps tokens — match site CSS variables. */
object JustepsColor {
    val bg = Color(0xFFF3F6F4)
    val ink = Color(0xFF1A2420)
    val muted = Color(0xFF5A6A62)
    val primary = Color(0xFF1F6B56)
    val accent = Color(0xFFC8F04D)
    val panel = Color(0xFFFFFFFF)
}

private val scheme = lightColorScheme(
    primary = JustepsColor.primary,
    onPrimary = Color.White,
    secondary = JustepsColor.accent,
    onSecondary = JustepsColor.ink,
    background = JustepsColor.bg,
    onBackground = JustepsColor.ink,
    surface = JustepsColor.bg,
    onSurface = JustepsColor.ink,
    onSurfaceVariant = JustepsColor.muted,
)

@Composable
fun JustepsTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
