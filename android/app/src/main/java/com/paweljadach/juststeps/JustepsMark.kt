package com.paweljadach.juststeps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

@Composable
fun FootprintMark(size: Dp = 36.dp) {
    Canvas(
        modifier = Modifier
            .size(size)
            .semantics { contentDescription = "juststeps" },
    ) {
        val s = min(this.size.width, this.size.height)
        rotate(-28f, pivot = Offset(s / 2f, s / 2f)) {
            fun oval(x: Float, y: Float, w: Float, h: Float) {
                drawRoundRect(
                    color = JustepsColor.energy,
                    topLeft = Offset(x, y),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(w / 2f, h / 2f),
                )
            }
            oval(s * 0.22f, s * 0.52f, s * 0.22f, s * 0.28f)
            oval(s * 0.18f, s * 0.22f, s * 0.28f, s * 0.34f)
            oval(s * 0.56f, s * 0.46f, s * 0.22f, s * 0.28f)
            oval(s * 0.52f, s * 0.16f, s * 0.28f, s * 0.34f)
        }
    }
}

@Composable
fun JuststepsWordmark(size: TextUnit = 22.sp) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics { contentDescription = "juststeps" },
    ) {
        Text(
            text = "just",
            fontSize = size,
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            color = JustepsColor.ink,
        )
        Text(
            text = "steps",
            fontSize = size,
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            color = JustepsColor.energy,
        )
    }
}
