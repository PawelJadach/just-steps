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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.NumberFormat
import java.util.Locale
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
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (tabs[tab]) {
                AppTab.Start -> StartScreen(model)
                AppTab.Stats -> StatsStub()
                AppTab.Challenges -> ChallengesStub()
                AppTab.Profile -> ProfileStub()
            }
        }
    }
}

@Composable
private fun StartScreen(model: StepViewModel) {
    val steps by model.todaySteps.collectAsState()
    val isMock by model.isMock.collectAsState()
    val goal = 10_000
    val progress = (steps.toFloat() / goal).coerceIn(0f, 1f)
    val distanceKm = steps * 0.00072
    val kcal = (steps * 0.055).toInt()
    val formatted = NumberFormat.getIntegerInstance(Locale.US).format(steps)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            JuststepsWordmark(size = 16.sp)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "DASHBOARD",
                fontFamily = MontserratFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 1.4.sp,
                color = JustepsColor.ink,
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { }, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Filled.Settings, contentDescription = null, tint = JustepsColor.muted)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(260.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 16.dp.toPx()
                val radius = (min(size.width, size.height) - stroke) / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(
                    color = JustepsColor.ringTrack,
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
                FootprintMark(size = 40.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = formatted,
                    fontSize = 48.sp,
                    fontFamily = MontserratFamily,
                    fontWeight = FontWeight.Bold,
                    color = JustepsColor.ink,
                )
                Text(
                    text = stringResource(R.string.steps_today),
                    fontFamily = MontserratFamily,
                    fontWeight = FontWeight.Bold,
                    color = JustepsColor.muted,
                    fontSize = 12.sp,
                    letterSpacing = 1.2.sp,
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = stringResource(R.string.daily_progress),
                    fontFamily = MontserratFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = JustepsColor.muted,
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    fontFamily = MontserratFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = JustepsColor.energy,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(JustepsColor.ringTrack, RoundedCornerShape(50)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceAtLeast(0.02f))
                        .fillMaxHeight()
                        .background(JustepsColor.energy, RoundedCornerShape(50)),
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                icon = { Icon(Icons.Filled.Map, null, tint = JustepsColor.energy) },
                label = stringResource(R.string.distance),
                value = String.format(Locale.US, "%.1f km", distanceKm),
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = {
                    Icon(
                        Icons.Filled.LocalFireDepartment,
                        null,
                        tint = Color(0xFFFF8C33),
                    )
                },
                label = stringResource(R.string.energy),
                value = "$kcal kcal",
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.slogan),
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            color = JustepsColor.muted,
            fontSize = 14.sp,
        )
        if (isMock) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { model.addMockSteps(100) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = JustepsColor.energy,
                    contentColor = JustepsColor.bg,
                ),
            ) {
                Text(
                    stringResource(R.string.add_demo),
                    fontFamily = MontserratFamily,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    label: String,
    value: String,
) {
    Column(
        modifier = modifier
            .background(JustepsColor.panel, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        icon()
        Text(
            text = label,
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            color = JustepsColor.muted,
        )
        Text(
            text = value,
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = JustepsColor.ink,
        )
    }
}

@Composable
private fun StatsStub() {
    StubScaffold(
        title = stringResource(R.string.nav_stats),
        detail = stringResource(R.string.stub_stats),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(JustepsColor.panel, RoundedCornerShape(18.dp))
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            listOf(0.45f, 0.7f, 0.55f, 0.9f, 0.6f, 0.8f, 0.75f).forEach { h ->
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .fillMaxHeight(h)
                        .background(JustepsColor.energy.copy(alpha = 0.35f + h * 0.65f), RoundedCornerShape(6.dp)),
                )
            }
        }
    }
}

@Composable
private fun ChallengesStub() {
    StubScaffold(
        title = stringResource(R.string.nav_challenges),
        detail = stringResource(R.string.stub_challenges),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ChallengeRow("10 000 kroków", "Cel dzienny", 0.75f)
            ChallengeRow("50 km w tygodniu", "Cel tygodniowy", 0.4f)
        }
    }
}

@Composable
private fun ChallengeRow(title: String, subtitle: String, progress: Float) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(JustepsColor.panel, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title, fontFamily = MontserratFamily, fontWeight = FontWeight.Bold, color = JustepsColor.ink, fontSize = 15.sp)
        Text(subtitle, fontFamily = MontserratFamily, color = JustepsColor.muted, fontSize = 12.sp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(JustepsColor.ringTrack, RoundedCornerShape(50)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .background(JustepsColor.energy, RoundedCornerShape(50)),
            )
        }
    }
}

@Composable
private fun ProfileStub() {
    StubScaffold(
        title = stringResource(R.string.nav_profile),
        detail = stringResource(R.string.stub_profile),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(JustepsColor.panel, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProfileRow("Cel dzienny", "10 000")
            ProfileRow("Jednostki", "km / kcal")
            ProfileRow("Powiadomienia", "Wkrótce")
        }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontFamily = MontserratFamily, color = JustepsColor.muted, fontSize = 14.sp)
        Spacer(modifier = Modifier.weight(1f))
        Text(value, fontFamily = MontserratFamily, fontWeight = FontWeight.Bold, color = JustepsColor.ink, fontSize = 14.sp)
    }
}

@Composable
private fun StubScaffold(
    title: String,
    detail: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(title, fontFamily = MontserratFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = JustepsColor.ink)
        Text(detail, fontFamily = MontserratFamily, color = JustepsColor.muted, fontSize = 14.sp)
        content()
    }
}
