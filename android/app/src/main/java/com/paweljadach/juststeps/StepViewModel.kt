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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class StepViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {
    private val prefs = application.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val stepCounter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

    private val _todaySteps = MutableStateFlow(0)
    val todaySteps: StateFlow<Int> = _todaySteps.asStateFlow()

    private val _isMock = MutableStateFlow(false)
    val isMock: StateFlow<Boolean> = _isMock.asStateFlow()

    private val _statusLabel = MutableStateFlow("Ładowanie…")
    val statusLabel: StateFlow<String> = _statusLabel.asStateFlow()

    /** Cumulative hardware counter at the start of today (or first reading). */
    private var baseline: Float? = null
    private val dayFmt = DateTimeFormatter.ISO_LOCAL_DATE

    init {
        loadPersisted()
        startSensing()
    }

    fun restartSensing() {
        sensorManager.unregisterListener(this)
        startSensing()
    }

    fun addMockSteps(delta: Int) {
        if (!_isMock.value) return
        val next = (_todaySteps.value + delta).coerceAtLeast(0)
        _todaySteps.value = next
        persist(next)
        _statusLabel.value = applicationContext().getString(R.string.status_mock)
    }

    private fun startSensing() {
        val app = getApplication<Application>()
        if (!hasActivityPermission(app)) {
            _isMock.value = true
            _statusLabel.value = app.getString(R.string.status_permission)
            if (_todaySteps.value == 0) {
                _todaySteps.value = 7_524
                persist(7_524)
            }
            return
        }
        if (stepCounter == null) {
            _isMock.value = true
            _statusLabel.value = app.getString(R.string.status_mock)
            if (_todaySteps.value == 0) {
                _todaySteps.value = 7_524
                persist(7_524)
            }
            return
        }
        _isMock.value = false
        _statusLabel.value = app.getString(R.string.status_sensor)
        sensorManager.registerListener(this, stepCounter, SensorManager.SENSOR_DELAY_NORMAL)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_STEP_COUNTER) return
        val total = event.values.firstOrNull() ?: return
        viewModelScope.launch {
            val day = todayKey()
            val savedDay = prefs.getString(KEY_DAY, null)
            val savedBaseline = prefs.getFloat(KEY_BASELINE, -1f)

            if (savedDay == day && savedBaseline >= 0f) {
                baseline = savedBaseline
            } else {
                baseline = total
                prefs.edit()
                    .putString(KEY_DAY, day)
                    .putFloat(KEY_BASELINE, total)
                    .apply()
            }

            val base = baseline ?: total
            val today = (total - base).toInt().coerceAtLeast(0)
            _todaySteps.value = today
            persist(today)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onCleared() {
        sensorManager.unregisterListener(this)
        super.onCleared()
    }

    private fun loadPersisted() {
        val savedDay = prefs.getString(KEY_DAY, null)
        if (savedDay == todayKey()) {
            _todaySteps.value = prefs.getInt(KEY_COUNT, 0)
        } else {
            _todaySteps.value = 0
        }
    }

    private fun persist(count: Int) {
        prefs.edit()
            .putInt(KEY_COUNT, count)
            .putString(KEY_DAY, todayKey())
            .apply()
    }

    private fun todayKey(): String = LocalDate.now().format(dayFmt)

    private fun applicationContext(): Context = getApplication()

    private fun hasActivityPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACTIVITY_RECOGNITION,
        ) == PackageManager.PERMISSION_GRANTED
    }

    companion object {
        private const val PREFS = "just_steps"
        private const val KEY_COUNT = "last_count"
        private const val KEY_DAY = "last_day"
        private const val KEY_BASELINE = "step_baseline"
    }
}
