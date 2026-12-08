package com.paweljadach.juststeps

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Settings
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.NumberFormat
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.delay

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

    override fun onResume() {
        super.onResume()
        stepModel?.onForeground()
    }

    override fun onPause() {
        stepModel?.onBackground()
        super.onPause()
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

private enum class AppTab { Start, Stats, Calendar }

private sealed interface AppDestination {
    data object Tabs : AppDestination
    data object Settings : AppDestination
}

@Composable
private fun JuststepsApp(model: StepViewModel) {
    var destination by remember { mutableStateOf<AppDestination>(AppDestination.Tabs) }
    var tab by remember { mutableIntStateOf(0) }
    val tabs = AppTab.entries

    when (destination) {
        AppDestination.Settings -> {
            Scaffold(containerColor = JustepsColor.bg) { padding ->
                Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                    SettingsScreen(
                        model = model,
                        onBack = { destination = AppDestination.Tabs },
                    )
                }
            }
        }
        AppDestination.Tabs -> {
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
                            icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_calendar), fontFamily = MontserratFamily) },
                            colors = colors,
                        )
                    }
                },
            ) { padding ->
                Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                    when (tabs[tab]) {
                        AppTab.Start -> StartScreen(
                            model = model,
                            onOpenSettings = { destination = AppDestination.Settings },
                        )
                        AppTab.Stats -> StatsScreen(model)
                        AppTab.Calendar -> CalendarScreen(model)
                    }
                }
            }
        }
    }
}

@Composable
private fun StartScreen(
    model: StepViewModel,
    onOpenSettings: () -> Unit,
) {
    val steps by model.todaySteps.collectAsState()
    val isMock by model.isMock.collectAsState()
    val goal by model.dailyGoal.collectAsState()
    val goalStreak by model.goalStreak.collectAsState()
    val progress = if (goal > 0) (steps.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val distanceKm = steps * 0.00072
    val kcal = (steps * 0.055).toInt()
    val formatted = NumberFormat.getIntegerInstance(Locale.forLanguageTag("pl-PL")).format(steps)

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
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(40.dp)) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.nav_settings),
                    tint = JustepsColor.muted,
                )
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
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = JustepsColor.energy,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.goal_streak_days, goalStreak),
                    fontFamily = MontserratFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = JustepsColor.ink,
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

        if (isMock) {
            Spacer(modifier = Modifier.height(20.dp))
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
private fun StatsScreen(model: StepViewModel) {
    val stats by model.weekStats.collectAsState()
    val pl = Locale.forLanguageTag("pl-PL")
    val number = NumberFormat.getIntegerInstance(pl)
    val days = StatsCalculations.lastSevenDays(java.time.LocalDate.now())
    val maxBar = max(1, stats.sevenDaySteps.maxOrNull() ?: 1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.nav_stats),
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = JustepsColor.ink,
        )

        if (!stats.hasHistory) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(JustepsColor.panel, RoundedCornerShape(18.dp))
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.stats_empty_title),
                    fontFamily = MontserratFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = JustepsColor.ink,
                )
                Text(
                    text = stringResource(R.string.stats_empty_body),
                    fontFamily = MontserratFamily,
                    fontSize = 14.sp,
                    color = JustepsColor.muted,
                )
            }
            return
        }

        MetricBlock(
            label = stringResource(R.string.stats_today),
            value = number.format(stats.todaySteps),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(JustepsColor.panel, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.stats_week_chart),
                fontFamily = MontserratFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = JustepsColor.muted,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom,
            ) {
                stats.sevenDaySteps.forEachIndexed { index, value ->
                    val fraction = if (value == 0) 0.04f else (value.toFloat() / maxBar).coerceIn(0.08f, 1f)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .weight(1f),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(fraction)
                                    .background(
                                        if (value == 0) JustepsColor.ringTrack else JustepsColor.energy,
                                        RoundedCornerShape(6.dp),
                                    ),
                            )
                        }
                        Text(
                            text = days[index].dayOfWeek.getDisplayName(JavaTextStyle.NARROW, pl),
                            fontFamily = MontserratFamily,
                            fontSize = 11.sp,
                            color = JustepsColor.muted,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricBlock(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.stats_average),
                value = number.format(stats.averagePerDay),
            )
            MetricBlock(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.stats_best),
                value = number.format(stats.bestDaySteps),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricBlock(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.stats_week_total),
                value = number.format(stats.weekTotal),
            )
            MetricBlock(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.stats_seria),
                value = stringResource(R.string.stats_streak_value, stats.goalStreak),
            )
        }

        MetricBlock(
            label = stringResource(R.string.stats_longest_seria),
            value = stringResource(R.string.stats_streak_value, stats.longestGoalStreak),
        )
    }
}

@Composable
private fun MetricBlock(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(JustepsColor.panel, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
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
            fontSize = 22.sp,
            color = JustepsColor.ink,
        )
    }
}

@Composable
private fun SettingsScreen(
    model: StepViewModel,
    onBack: () -> Unit,
) {
    val goal by model.dailyGoal.collectAsState()
    var draft by remember { mutableStateOf(goal.toString()) }
    var errorVisible by remember { mutableStateOf(false) }
    var savedVisible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val invalidMessage = stringResource(R.string.settings_goal_invalid)

    LaunchedEffect(goal) {
        draft = goal.toString()
    }

    LaunchedEffect(savedVisible) {
        if (savedVisible) {
            delay(1_600)
            savedVisible = false
        }
    }

    val parsed = StatsCalculations.parseGoalInput(draft)
    val draftEmpty = draft.filter { it.isDigit() }.isEmpty()
    val draftInvalid = !draftEmpty && (parsed == null || !StatsCalculations.isValidGoal(parsed))
    val canSave = parsed != null && StatsCalculations.isValidGoal(parsed) && parsed != goal

    fun dismissKeyboard() {
        keyboardController?.hide()
        focusManager.clearFocus(force = true)
    }

    fun saveGoal() {
        val value = StatsCalculations.parseGoalInput(draft)
        if (value == null || !StatsCalculations.isValidGoal(value)) {
            errorVisible = true
            savedVisible = false
            return
        }
        if (value == goal) return
        if (!model.setDailyGoal(value)) {
            errorVisible = true
            savedVisible = false
            return
        }
        draft = value.toString()
        errorVisible = false
        savedVisible = true
        dismissKeyboard()
    }

    val capability by model.healthCapability.collectAsState()
    val importMessage by model.healthImportMessage.collectAsState()
    val importBusy by model.healthImportBusy.collectAsState()
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract(),
    ) { granted ->
        model.onHealthPermissionsResult(granted)
    }

    LaunchedEffect(Unit) {
        model.refreshHealthCapability()
    }

    fun openHealthConnectStore() {
        try {
            context.startActivity(HealthConnectStepsReader.playStoreIntent())
        } catch (_: ActivityNotFoundException) {
            context.startActivity(HealthConnectStepsReader.playStoreWebFallback())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = JustepsColor.ink,
                )
            }
            Text(
                text = stringResource(R.string.nav_settings),
                fontFamily = MontserratFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = JustepsColor.ink,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(JustepsColor.panel, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_daily_goal),
                fontFamily = MontserratFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = JustepsColor.muted,
            )
            OutlinedTextField(
                value = draft,
                onValueChange = { next ->
                    draft = next.filter { it.isDigit() }.take(6)
                    errorVisible = false
                    savedVisible = false
                },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(
                    fontFamily = MontserratFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = JustepsColor.ink,
                ),
                suffix = {
                    Text(
                        text = stringResource(R.string.settings_goal_suffix),
                        fontFamily = MontserratFamily,
                        fontWeight = FontWeight.Bold,
                        color = JustepsColor.muted,
                        fontSize = 14.sp,
                    )
                },
                singleLine = true,
                isError = errorVisible || draftInvalid,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { dismissKeyboard() },
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = JustepsColor.ink,
                    unfocusedTextColor = JustepsColor.ink,
                    cursorColor = JustepsColor.energy,
                    focusedBorderColor = JustepsColor.energy,
                    unfocusedBorderColor = JustepsColor.ringTrack,
                    errorBorderColor = Color(0xFFFF6B6B),
                    focusedContainerColor = JustepsColor.bg,
                    unfocusedContainerColor = JustepsColor.bg,
                    errorContainerColor = JustepsColor.bg,
                ),
                shape = RoundedCornerShape(14.dp),
            )
            when {
                errorVisible || draftInvalid -> Text(
                    text = invalidMessage,
                    fontFamily = MontserratFamily,
                    fontSize = 12.sp,
                    color = Color(0xFFFF6B6B),
                )
                savedVisible -> Text(
                    text = stringResource(R.string.settings_goal_saved),
                    fontFamily = MontserratFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = JustepsColor.energy,
                )
            }
            Button(
                onClick = { saveGoal() },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = JustepsColor.energy,
                    contentColor = JustepsColor.bg,
                    disabledContainerColor = JustepsColor.ringTrack,
                    disabledContentColor = JustepsColor.muted,
                ),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(
                    text = stringResource(R.string.settings_goal_save),
                    fontFamily = MontserratFamily,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(JustepsColor.panel, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.hc_section_title),
                fontFamily = MontserratFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = JustepsColor.muted,
            )
            when (capability.availability) {
                HealthConnectAvailability.Unavailable -> {
                    Text(
                        text = stringResource(R.string.hc_unavailable),
                        fontFamily = MontserratFamily,
                        fontSize = 13.sp,
                        color = JustepsColor.ink,
                    )
                }
                HealthConnectAvailability.UpdateRequired -> {
                    Text(
                        text = stringResource(R.string.hc_update_required),
                        fontFamily = MontserratFamily,
                        fontSize = 13.sp,
                        color = JustepsColor.ink,
                    )
                    OutlinedButton(
                        onClick = { openHealthConnectStore() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = JustepsColor.energy),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.hc_open_play),
                            fontFamily = MontserratFamily,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                HealthConnectAvailability.Available -> {
                    if (capability.historyReadAvailable) {
                        Text(
                            text = stringResource(R.string.hc_history_hint),
                            fontFamily = MontserratFamily,
                            fontSize = 12.sp,
                            color = JustepsColor.muted,
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.hc_history_limited),
                            fontFamily = MontserratFamily,
                            fontSize = 12.sp,
                            color = JustepsColor.muted,
                        )
                    }
                    Button(
                        onClick = {
                            permissionLauncher.launch(model.healthPermissionsToRequest())
                        },
                        enabled = !importBusy,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = JustepsColor.energy,
                            contentColor = JustepsColor.bg,
                            disabledContainerColor = JustepsColor.ringTrack,
                            disabledContentColor = JustepsColor.muted,
                        ),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(
                            text = if (importBusy) {
                                stringResource(R.string.hc_importing)
                            } else {
                                stringResource(R.string.hc_import_button)
                            },
                            fontFamily = MontserratFamily,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            importMessage?.let { message ->
                Text(
                    text = message,
                    fontFamily = MontserratFamily,
                    fontSize = 13.sp,
                    color = JustepsColor.energy,
                )
            }
        }
    }
}
