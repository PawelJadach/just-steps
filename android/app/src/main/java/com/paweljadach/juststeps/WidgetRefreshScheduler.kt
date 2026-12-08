package com.paweljadach.juststeps

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.LocalDate
import java.time.ZoneId

/** Schedules a local-midnight alarm so the widget can show 0 for the new day. */
object WidgetRefreshScheduler {
    const val ACTION_MIDNIGHT = "com.paweljadach.juststeps.action.WIDGET_MIDNIGHT"
    private const val REQUEST_CODE = 4_201

    fun nextMidnightEpochMillis(
        nowMillis: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Long {
        val today = java.time.Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
        return today.plusDays(1)
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()
    }

    fun scheduleMidnightAlarm(
        context: Context,
        nowMillis: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault(),
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val triggerAt = nextMidnightEpochMillis(nowMillis, zone)
        val pending = midnightPendingIntent(context)
        // Inexact / allow-while-idle: no SCHEDULE_EXACT_ALARM permission required.
        // Under Doze the fire time may slip past local midnight.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC, triggerAt, pending)
        } else {
            @Suppress("DEPRECATION")
            alarmManager.set(AlarmManager.RTC, triggerAt, pending)
        }
    }

    fun ensurePeriodicRefresh(context: Context) {
        StepCounterWorker.schedule(context)
        scheduleMidnightAlarm(context)
    }

    private fun midnightPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, StepsWidgetProvider::class.java).setAction(ACTION_MIDNIGHT)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

/**
 * Shared post-sample path used by WorkManager: persist when a counter reading exists,
 * then always refresh the widget (covers day rollover even when the sensor is missing).
 */
object StepSampleRefreshPipeline {
    data class Outcome(
        val persistedCounter: Boolean,
        val refreshedWidget: Boolean,
    )

    suspend fun run(
        readCounter: suspend () -> Float?,
        persistCounter: (Float) -> Unit,
        afterPersist: suspend () -> Unit = {},
        refreshWidget: () -> Unit,
    ): Outcome {
        val counter = readCounter()
        val persisted = if (counter != null) {
            persistCounter(counter)
            true
        } else {
            false
        }
        afterPersist()
        refreshWidget()
        return Outcome(persistedCounter = persisted, refreshedWidget = true)
    }

    /** Pure helper: after local midnight, [StepPrefs.todaySteps] must read as 0 until new steps arrive. */
    fun expectedWidgetStepsAfterDayRollover(
        history: Map<LocalDate, DayRecord>,
        lastDayKey: String?,
        lastCount: Int,
        today: LocalDate,
    ): Int {
        history[today]?.steps?.let { return it }
        return if (lastDayKey == today.toString()) lastCount else 0
    }
}
