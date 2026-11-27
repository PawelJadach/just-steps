package com.paweljadach.juststeps

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FootprintMark(size: Dp = 36.dp) {
    Image(
        painter = painterResource(id = R.drawable.logo_mark),
        contentDescription = "juststeps",
        modifier = Modifier.size(size),
    )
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
