package com.paweljadach.juststeps

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Minimal Justeps wordmark: Ju + stacked st/st + eps. */
@Composable
fun JustepsMark(size: TextUnit = 36.sp) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics { contentDescription = "Justeps" },
    ) {
        Text(
            text = "Ju",
            fontSize = size,
            fontFamily = SyneFamily,
            fontWeight = FontWeight.Bold,
            color = JustepsColor.ink,
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 2.dp),
        ) {
            Text(
                text = "st",
                fontSize = size * 0.45f,
                fontFamily = SyneFamily,
                fontWeight = FontWeight.Bold,
                color = JustepsColor.primary,
                lineHeight = size * 0.5f,
            )
            Text(
                text = "st",
                fontSize = size * 0.45f,
                fontFamily = SyneFamily,
                fontWeight = FontWeight.Bold,
                color = JustepsColor.primary,
                lineHeight = size * 0.5f,
            )
        }
        Text(
            text = "eps",
            fontSize = size,
            fontFamily = SyneFamily,
            fontWeight = FontWeight.Bold,
            color = JustepsColor.ink,
        )
    }
}
