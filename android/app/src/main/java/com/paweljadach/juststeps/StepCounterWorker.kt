package com.paweljadach.juststeps

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/**
 * Battery-friendly periodic sample of [android.hardware.Sensor.TYPE_STEP_COUNTER].
 * Minimum interval is 15 minutes; no foreground service and no wake locks.
 * WorkManager reschedules after reboot by default. The system may delay runs under Doze.
 *
 * After writing history, always refreshes the home-screen widget via
 * [StepsWidgetProvider.refreshAll].
 */
class StepCounterWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val repo = StepCounterRepository.create(applicationContext)
        StepSampleRefreshPipeline.run(
            readCounter = { StepCounterSampler.readCounterOrNull(applicationContext) },
            persistCounter = { counter -> repo.applyAndPersist(counter) },
            afterPersist = {
                // Cheap Health Connect refresh of the last 14 days when read access was already granted.
                runCatching {
                    val reader = HealthConnectStepsReader(applicationContext)
                    val importer = HealthConnectImporter(
                        provider = reader,
                        repo = repo,
                        hasReadPermission = { reader.hasReadStepsPermission() },
                        hasHistoryPermission = { reader.hasHistoryPermission() },
                        historyFeatureAvailable = { reader.capability().historyReadAvailable },
                        availability = { reader.capability().availability },
                    )
                    importer.silentRefreshRecent()
                }
            },
            refreshWidget = { StepsWidgetProvider.refreshAll(applicationContext) },
        )
        return Result.success()
    }

    companion object {
        const val UNIQUE_NAME = "juststeps_step_counter_periodic"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<StepCounterWorker>(15, TimeUnit.MINUTES)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiresBatteryNotLow(false)
                        .build(),
                )
                .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }
}
