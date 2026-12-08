package com.paweljadach.juststeps

import java.time.LocalDate

sealed interface HealthImportOutcome {
    data class Success(val importedDayCount: Int, val historyLimitedTo30Days: Boolean) : HealthImportOutcome
    data object NoData : HealthImportOutcome
    data object PermissionDenied : HealthImportOutcome
    data object Unavailable : HealthImportOutcome
    data object UpdateRequired : HealthImportOutcome
    data class Failed(val message: String) : HealthImportOutcome
}

class HealthConnectImporter(
    private val provider: DailyStepsProvider,
    private val repo: StepCounterRepository,
    private val hasReadPermission: suspend () -> Boolean,
    private val hasHistoryPermission: suspend () -> Boolean = { false },
    private val historyFeatureAvailable: () -> Boolean = { false },
    private val availability: () -> HealthConnectAvailability = { HealthConnectAvailability.Available },
) {
    suspend fun importDays(
        dayCount: Int,
        today: LocalDate = LocalDate.now(),
    ): HealthImportOutcome {
        when (availability()) {
            HealthConnectAvailability.Unavailable -> return HealthImportOutcome.Unavailable
            HealthConnectAvailability.UpdateRequired -> return HealthImportOutcome.UpdateRequired
            HealthConnectAvailability.Available -> Unit
        }
        if (!hasReadPermission()) return HealthImportOutcome.PermissionDenied

        val historyLimited = historyFeatureAvailable() && !hasHistoryPermission()
        val effectiveDays = if (historyLimited) {
            dayCount.coerceAtMost(30)
        } else {
            dayCount
        }.coerceAtLeast(1)

        return try {
            val from = today.minusDays(effectiveDays.toLong())
            val imported = provider.dailyTotals(fromInclusive = from, toExclusive = today)
            if (imported.isEmpty()) return HealthImportOutcome.NoData

            val state = repo.loadState()
            val merged = HealthHistoryMerge.mergePastDays(
                existing = state.history,
                imported = imported,
                today = today,
                currentGoal = state.dailyGoal,
            )
            if (merged.importedDayCount == 0) return HealthImportOutcome.NoData
            repo.replaceHistory(merged.history)
            HealthImportOutcome.Success(
                importedDayCount = merged.importedDayCount,
                historyLimitedTo30Days = historyLimited,
            )
        } catch (t: Throwable) {
            HealthImportOutcome.Failed(t.message ?: t::class.java.simpleName)
        }
    }

    /** Cheap silent refresh used on app open / WorkManager when access was already granted. */
    suspend fun silentRefreshRecent(
        today: LocalDate = LocalDate.now(),
        dayCount: Int = SILENT_DAY_COUNT,
    ): HealthImportOutcome {
        if (availability() != HealthConnectAvailability.Available) return HealthImportOutcome.Unavailable
        if (!hasReadPermission()) return HealthImportOutcome.PermissionDenied
        return importDays(dayCount = dayCount, today = today)
    }

    companion object {
        const val MANUAL_DAY_COUNT = 365
        const val SILENT_DAY_COUNT = 14
    }
}
