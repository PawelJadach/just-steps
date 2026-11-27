package com.paweljadach.juststeps

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.min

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
            JustepsTheme {
                JuststepsApp(model)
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

private enum class AppTab { Start, Stats, Challenges, Profile }

@Composable
private fun JuststepsApp(model: StepViewModel) {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = AppTab.entries

    Scaffold(
        containerColor = JustepsColor.bg,
        bottomBar = {
            NavigationBar(containerColor = JustepsColor.panel) {
                val colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = JustepsColor.energy,
                    selectedTextColor = JustepsColor.energy,
                    unselectedIconColor = JustepsColor.muted,
                    unselectedTextColor = JustepsColor.muted,
                    indicatorColor = JustepsColor.bg,
                )
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_start), fontFamily = MontserratFamily) },
                    colors = colors,
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Filled.BarChart, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_stats), fontFamily = MontserratFamily) },
                    colors = colors,
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.Filled.EmojiEvents, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_challenges), fontFamily = MontserratFamily) },
                    colors = colors,
                )
                NavigationBarItem(
                    selected = tab == 3,
                    onClick = { tab = 3 },
                    icon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_profile), fontFamily = MontserratFamily) },
                    colors = colors,
                )
            }
        },
    ) { padding ->
        Box(Modifier = Modifier.padding(padding).fillMaxSize()) {
            when (tabs[tab]) {
                AppTab.Start -> StartScreen(model)
                AppTab.Stats -> StubScreen(
                    title = stringResource(R.string.nav_stats),
                    detail = stringResource(R.string.stub_stats),
                )
                AppTab.Challenges -> StubScreen(
                    title = stringResource(R.string.nav_challenges),
                    detail = stringResource(R.string.stub_challenges),
                )
                AppTab.Profile -> StubScreen(
                    title = stringResource(R.string.nav_profile),
                    detail = stringResource(R.string.stub_profile),
                )
            }
        }
    }
}

@Composable
private fun StartScreen(model: StepViewModel) {
    val steps by model.todaySteps.collectAsState()
    val isMock by model.isMock.collectAsState()
    val status by model.statusLabel.collectAsState()
    val goal = 10_000
    val progress = (steps.toFloat() / goal).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            JuststepsWordmark(size = 18.sp)
            Spacer(Modifier = Modifier.weight(1f))
            IconButton(onClick = { }) {
                Icon(Icons.Filled.Settings, contentDescription = null, tint = JustepsColor.muted)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(240.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 14.dp.toPx()
                val radius = (min(size.width, size.height) - stroke) / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(
                    color = JustepsColor.panel,
                    radius = radius,
                    center = center,
                    style = Stroke(width = stroke),
                )
                drawArc(
                    color = JustepsColor.energy,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FootprintMark(size = 36.dp)
                Text(
                    text = steps.toString(),
                    fontSize = 44.sp,
                    fontFamily = MontserratFamily,
                    fontWeight = FontWeight.Bold,
                    color = JustepsColor.ink,
                )
                Text(
                    text = stringResource(R.string.steps_label),
                    fontFamily = MontserratFamily,
                    color = JustepsColor.muted,
                    fontSize = 14.sp,
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.slogan),
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            color = JustepsColor.muted,
            fontSize = 15.sp,
        )
        Text(
            text = status,
            fontFamily = MontserratFamily,
            color = JustepsColor.muted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        if (isMock) {
            Button(onClick = { model.addMockSteps(100) }) {
                Text(stringResource(R.string.add_demo), fontFamily = MontserratFamily, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun StubScreen(title: String, detail: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = JustepsColor.ink,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = detail,
            fontFamily = MontserratFamily,
            color = JustepsColor.muted,
            textAlign = TextAlign.Center,
        )
    }
}
