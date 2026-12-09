package com.paweljadach.juststeps

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

class StepViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {
    private val repo = StepCounterRepository.create(application)
    private val healthReader = HealthConnectStepsReader(application)
    private val healthImporter = HealthConnectImporter(
        provider = healthReader,
        repo = repo,
        hasReadPermission = { healthReader.hasReadStepsPermission() },
        hasHistoryPermission = { healthReader.hasHistoryPermission() },
        historyFeatureAvailable = { healthReader.capability().historyReadAvailable },
        availability = { healthReader.capability().availability },
    )
    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val stepCounter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

    private val _todaySteps = MutableStateFlow(0)
    val todaySteps: StateFlow<Int> = _todaySteps.asStateFlow()

    private val _isMock = MutableStateFlow(false)
    val isMock: StateFlow<Boolean> = _isMock.asStateFlow()

    private val _statusLabel = MutableStateFlow(application.getString(R.string.status_loading))
    val statusLabel: StateFlow<String> = _statusLabel.asStateFlow()

    private val _dailyGoal = MutableStateFlow(StatsCalculations.DEFAULT_GOAL)
    val dailyGoal: StateFlow<Int> = _dailyGoal.asStateFlow()

    private val _history = MutableStateFlow<Map<LocalDate, DayRecord>>(emptyMap())
    val history: StateFlow<Map<LocalDate, DayRecord>> = _history.asStateFlow()

    private val _goalStreak = MutableStateFlow(0)
    val goalStreak: StateFlow<Int> = _goalStreak.asStateFlow()

    private val _weekStats = MutableStateFlow(StatsCalculations.weekStats(emptyMap(), LocalDate.now()))
    val weekStats: StateFlow<WeekStats> = _weekStats.asStateFlow()

    private val _healthCapability = MutableStateFlow(healthReader.capability())
    val healthCapability: StateFlow<HealthConnectCapability> = _healthCapability.asStateFlow()

    private val _healthImportMessage = MutableStateFlow<String?>(null)
    val healthImportMessage: StateFlow<String?> = _healthImportMessage.asStateFlow()

    private val _healthImportBusy = MutableStateFlow(false)
    val healthImportBusy: StateFlow<Boolean> = _healthImportBusy.asStateFlow()

    init {
        publishFromRepo()
        StepCounterWorker.schedule(application)
        startSensing()
        sampleCounterOnce()
    }

    /** App open / foreground: one-shot delta read, then live listener while visible. */
    fun onForeground() {
        sampleCounterOnce()
        startSensing()
        refreshHealthCapability()
        silentHealthRefresh()
    }

    fun onBackground() {
        sensorManager.unregisterListener(this)
    }

    fun restartSensing() {
        sensorManager.unregisterListener(this)
        startSensing()
        sampleCounterOnce()
    }

    fun addMockSteps(delta: Int) {
        if (!_isMock.value) return
        val next = (_todaySteps.value + delta).coerceAtLeast(0)
        repo.setMockTodaySteps(next)
        publishFromRepo()
        _statusLabel.value = applicationContext().getString(R.string.status_mock)
    }

    fun setDailyGoal(goal: Int): Boolean {
        if (!StatsCalculations.isValidGoal(goal)) return false
        repo.setDailyGoal(goal)
        publishFromRepo()
        return true
    }

    fun refreshHealthCapability() {
        _healthCapability.value = healthReader.capability()
    }

    fun healthPermissionsToRequest(): Set<String> {
        val capability = healthReader.capability()
        return healthReader.requiredPermissions(includeHistory = capability.historyReadAvailable)
    }

    fun importFromHealthConnect() {
        if (_healthImportBusy.value) return
        viewModelScope.launch {
            _healthImportBusy.value = true
            _healthImportMessage.value = null
            val outcome = withContext(Dispatchers.IO) {
                healthImporter.importDays(HealthConnectImporter.MANUAL_DAY_COUNT)
            }
            _healthImportMessage.value = messageFor(outcome)
            publishFromRepo()
            _healthImportBusy.value = false
        }
    }

    fun onHealthPermissionsResult(granted: Set<String>) {
        val stepsPermission =
            androidx.health.connect.client.permission.HealthPermission.getReadPermission(
                androidx.health.connect.client.records.StepsRecord::class,
            )
        if (stepsPermission !in granted) {
            _healthImportMessage.value = applicationContext().getString(R.string.hc_denied)
            return
        }
        importFromHealthConnect()
    }

    private fun silentHealthRefresh() {
        viewModelScope.launch {
            val outcome = withContext(Dispatchers.IO) {
                healthImporter.silentRefreshRecent()
            }
            if (outcome is HealthImportOutcome.Success) {
                publishFromRepo()
            }
        }
    }

    private fun messageFor(outcome: HealthImportOutcome): String {
        val app = applicationContext()
        return when (outcome) {
            is HealthImportOutcome.Success -> {
                val base = app.getString(R.string.hc_imported_days, outcome.importedDayCount)
                if (outcome.historyLimitedTo30Days) {
                    "$base ${app.getString(R.string.hc_history_limited)}"
                } else {
                    base
                }
            }
            HealthImportOutcome.NoData -> app.getString(R.string.hc_no_data)
            HealthImportOutcome.PermissionDenied -> app.getString(R.string.hc_denied)
            HealthImportOutcome.Unavailable -> app.getString(R.string.hc_unavailable)
            HealthImportOutcome.UpdateRequired -> app.getString(R.string.hc_update_required)
            is HealthImportOutcome.Failed -> app.getString(R.string.hc_failed, outcome.message)
        }
    }

    private fun startSensing() {
        val app = getApplication<Application>()
        if (!hasActivityPermission(app)) {
            _isMock.value = true
            _statusLabel.value = app.getString(R.string.status_permission)
            if (_todaySteps.value == 0) {
                repo.setMockTodaySteps(7_524)
                publishFromRepo()
            }
            return
        }
        if (stepCounter == null) {
            _isMock.value = true
            _statusLabel.value = app.getString(R.string.status_mock)
            if (_todaySteps.value == 0) {
                repo.setMockTodaySteps(7_524)
                publishFromRepo()
            }
            return
        }
        _isMock.value = false
        _statusLabel.value = app.getString(R.string.status_sensor)
        sensorManager.registerListener(this, stepCounter, SensorManager.SENSOR_DELAY_NORMAL)
    }

    private fun sampleCounterOnce() {
        viewModelScope.launch {
            val counter = withContext(Dispatchers.Default) {
                StepCounterSampler.readCounterOrNull(getApplication())
            } ?: return@launch
            applyCounter(counter)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_STEP_COUNTER) return
        val total = event.values.firstOrNull() ?: return
        viewModelScope.launch { applyCounter(total) }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onCleared() {
        sensorManager.unregisterListener(this)
        super.onCleared()
    }

    private fun applyCounter(total: Float) {
        repo.applyAndPersist(total)
        publishFromRepo()
    }

    private fun publishFromRepo() {
        val state = repo.loadState()
        val today = LocalDate.now()
        _dailyGoal.value = state.dailyGoal
        _history.value = state.history
        _todaySteps.value = state.history[today]?.steps ?: 0
        refreshDerived(state.history, today)
        StepsWidgetProvider.refreshAll(getApplication())
    }

    private fun refreshDerived(history: Map<LocalDate, DayRecord>, today: LocalDate) {
        _weekStats.value = StatsCalculations.weekStats(history, today)
        _goalStreak.value = StatsCalculations.goalStreak(history, today)
    }

    private fun applicationContext(): Context = getApplication()

    private fun hasActivityPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACTIVITY_RECOGNITION,
        ) == PackageManager.PERMISSION_GRANTED
    }

}
