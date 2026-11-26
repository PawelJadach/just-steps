package com.paweljadach.juststeps

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Justeps tokens — match site CSS / docs/brand.md. */
object JustepsColor {
    val bg = Color(0xFFF3F6F4)
    val ink = Color(0xFF1A2420)
    val muted = Color(0xFF5A6A62)
    val primary = Color(0xFF1F6B56)
    val accent = Color(0xFFC8F04D)
    val panel = Color(0xFFFFFFFF)
}

val SyneFamily = FontFamily(Font(R.font.syne_variable, FontWeight.Normal))
val ManropeFamily = FontFamily(Font(R.font.manrope_variable, FontWeight.Normal))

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

private val type = Typography(
    headlineLarge = TextStyle(
        fontFamily = SyneFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
    ),
)

@Composable
fun JustepsTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = type, content = content)
}
