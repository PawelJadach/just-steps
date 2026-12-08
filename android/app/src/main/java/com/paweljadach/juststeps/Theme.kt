package com.paweljadach.juststeps

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object JustepsColor {
    val energy = Color(0xFF39E75F)
    val bg = Color(0xFF101114)
    val ink = Color(0xFFFFFFFF)
    val muted = Color(0xFFA6A9B0)
    val panel = Color(0xFF181A1F)
    val ringTrack = Color(0xFF2A2E38)
}

val MontserratFamily = FontFamily(Font(R.font.montserrat_variable, FontWeight.Normal))

private val scheme = darkColorScheme(
    primary = JustepsColor.energy,
    onPrimary = JustepsColor.bg,
    background = JustepsColor.bg,
    onBackground = JustepsColor.ink,
    surface = JustepsColor.panel,
    onSurface = JustepsColor.ink,
    onSurfaceVariant = JustepsColor.muted,
)

private val type = Typography(
    headlineLarge = TextStyle(fontFamily = MontserratFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp),
    titleMedium = TextStyle(fontFamily = MontserratFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp),
    bodySmall = TextStyle(fontFamily = MontserratFamily, fontWeight = FontWeight.Normal, fontSize = 13.sp),
    labelLarge = TextStyle(fontFamily = MontserratFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp),
    labelSmall = TextStyle(fontFamily = MontserratFamily, fontWeight = FontWeight.Normal, fontSize = 10.sp),
)

@Composable
fun JustepsTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = type, content = content)
}
