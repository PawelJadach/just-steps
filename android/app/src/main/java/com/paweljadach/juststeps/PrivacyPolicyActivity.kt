package com.paweljadach.juststeps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Shown from the Health Connect permissions privacy-policy link. */
class PrivacyPolicyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JustepsTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(JustepsColor.bg)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                ) {
                    Text(
                        text = stringResource(R.string.privacy_title),
                        fontFamily = MontserratFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = JustepsColor.ink,
                    )
                    Text(
                        text = stringResource(R.string.privacy_body),
                        modifier = Modifier.padding(top = 16.dp),
                        fontFamily = MontserratFamily,
                        fontSize = 15.sp,
                        color = JustepsColor.muted,
                        lineHeight = 22.sp,
                    )
                }
            }
        }
    }
}
