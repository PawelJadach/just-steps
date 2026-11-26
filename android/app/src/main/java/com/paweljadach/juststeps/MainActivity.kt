package com.paweljadach.juststeps

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    private var stepModel: StepViewModel? = null

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {
        stepModel?.restartSensing()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ensureActivityPermission()
        setContent {
            val model: StepViewModel = viewModel()
            stepModel = model
            val steps by model.todaySteps.collectAsState()
            val isMock by model.isMock.collectAsState()
            val status by model.statusLabel.collectAsState()

            JustepsTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = JustepsColor.bg) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        JustepsMark(size = 40.sp)
                        Text(
                            text = stringResource(R.string.tagline),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = SyneFamily,
                            fontWeight = FontWeight.Bold,
                            color = JustepsColor.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                        Text(
                            text = stringResource(R.string.today_steps),
                            style = MaterialTheme.typography.titleMedium,
                            color = JustepsColor.muted,
                            modifier = Modifier.padding(top = 16.dp),
                        )
                        Text(
                            text = steps.toString(),
                            fontSize = 64.sp,
                            fontFamily = SyneFamily,
                            fontWeight = FontWeight.Bold,
                            color = JustepsColor.ink,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                        Text(
                            text = status,
                            style = MaterialTheme.typography.bodySmall,
                            color = JustepsColor.muted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        if (isMock) {
                            Button(
                                onClick = { model.addMockSteps(100) },
                                modifier = Modifier.padding(top = 24.dp),
                            ) {
                                Text(stringResource(R.string.add_demo))
                            }
                        }
                    }
                }
            }
        }
    }

    private fun ensureActivityPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACTIVITY_RECOGNITION,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
        }
    }
}
