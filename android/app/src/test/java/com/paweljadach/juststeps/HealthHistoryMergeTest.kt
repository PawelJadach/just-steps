package com.paweljadach.juststeps

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HealthHistoryMergeTest {
    private val today = LocalDate.of(2026, 5, 8)

    @Test
    fun mergePastDays_setsImportedValuesWithoutAdding() {
        val existing = mapOf(
            today.minusDays(2) to DayRecord(steps = 1_000, goal = 8_000),
            today to DayRecord(steps = 4_000, goal = 10_000),
        )
        val imported = mapOf(
            today.minusDays(2) to 9_500,
            today.minusDays(1) to 7_200,
            today to 99_999, // must be ignored
        )
        val result = HealthHistoryMerge.mergePastDays(
            existing = existing,
            imported = imported,
            today = today,
            currentGoal = 10_000,
        )
        assertEquals(2, result.importedDayCount)
        assertEquals(9_500, result.history[today.minusDays(2)]?.steps)
        assertEquals(8_000, result.history[today.minusDays(2)]?.goal)
        assertEquals(7_200, result.history[today.minusDays(1)]?.steps)
        assertEquals(10_000, result.history[today.minusDays(1)]?.goal)
        assertEquals(4_000, result.history[today]?.steps)
    }

    @Test
    fun mergePastDays_usesCurrentGoalWhenDayHadNone() {
        val result = HealthHistoryMerge.mergePastDays(
            existing = emptyMap(),
            imported = mapOf(today.minusDays(3) to 3_000),
            today = today,
            currentGoal = 12_000,
        )
        assertEquals(DayRecord(3_000, 12_000), result.history[today.minusDays(3)])
    }

    @Test
    fun importer_withFakeProvider_writesPastDaysOnly() = runBlocking {
        val now = LocalDate.now()
        val prefs = InMemoryPrefs()
        val repo = StepCounterRepository(prefs)
        repo.setDailyGoal(10_000)
        repo.setMockTodaySteps(2_500)

        val fake = DailyStepsProvider { from, toExclusive ->
            buildMap {
                var day = from
                while (day.isBefore(toExclusive)) {
                    put(day, 1_111)
                    day = day.plusDays(1)
                }
            }
        }
        val importer = HealthConnectImporter(
            provider = fake,
            repo = repo,
            hasReadPermission = { true },
            hasHistoryPermission = { true },
            historyFeatureAvailable = { true },
            availability = { HealthConnectAvailability.Available },
        )
        val outcome = importer.importDays(dayCount = 3, today = now)
        assertTrue(outcome is HealthImportOutcome.Success)
        val success = outcome as HealthImportOutcome.Success
        assertEquals(3, success.importedDayCount)
        val history = repo.loadState().history
        assertEquals(1_111, history[now.minusDays(1)]?.steps)
        assertEquals(2_500, history[now]?.steps)
    }

    @Test
    fun importer_deniedPermission_returnsDenied() = runBlocking {
        val importer = HealthConnectImporter(
            provider = DailyStepsProvider { _, _ -> mapOf(LocalDate.now().minusDays(1) to 100) },
            repo = StepCounterRepository(InMemoryPrefs()),
            hasReadPermission = { false },
            availability = { HealthConnectAvailability.Available },
        )
        assertEquals(HealthImportOutcome.PermissionDenied, importer.importDays(7, LocalDate.now()))
    }
}

/** Minimal SharedPreferences stand-in for JVM unit tests. */
private class InMemoryPrefs : android.content.SharedPreferences {
    private val data = mutableMapOf<String, Any?>()

    override fun getAll(): MutableMap<String, *> = data
    override fun getString(key: String?, defValue: String?): String? =
        data[key] as String? ?: defValue
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
        @Suppress("UNCHECKED_CAST")
        (data[key] as MutableSet<String>?) ?: defValues
    override fun getInt(key: String?, defValue: Int): Int = data[key] as Int? ?: defValue
    override fun getLong(key: String?, defValue: Long): Long = data[key] as Long? ?: defValue
    override fun getFloat(key: String?, defValue: Float): Float = data[key] as Float? ?: defValue
    override fun getBoolean(key: String?, defValue: Boolean): Boolean = data[key] as Boolean? ?: defValue
    override fun contains(key: String?): Boolean = data.containsKey(key)
    override fun edit(): android.content.SharedPreferences.Editor = Editor()
    override fun registerOnSharedPreferenceChangeListener(
        listener: android.content.SharedPreferences.OnSharedPreferenceChangeListener?,
    ) = Unit
    override fun unregisterOnSharedPreferenceChangeListener(
        listener: android.content.SharedPreferences.OnSharedPreferenceChangeListener?,
    ) = Unit

    private inner class Editor : android.content.SharedPreferences.Editor {
        private val pending = mutableMapOf<String, Any?>()
        private val removals = mutableSetOf<String>()
        private var clearAll = false

        override fun putString(key: String?, value: String?): android.content.SharedPreferences.Editor {
            pending[key!!] = value
            return this
        }
        override fun putStringSet(
            key: String?,
            values: MutableSet<String>?,
        ): android.content.SharedPreferences.Editor {
            pending[key!!] = values
            return this
        }
        override fun putInt(key: String?, value: Int): android.content.SharedPreferences.Editor {
            pending[key!!] = value
            return this
        }
        override fun putLong(key: String?, value: Long): android.content.SharedPreferences.Editor {
            pending[key!!] = value
            return this
        }
        override fun putFloat(key: String?, value: Float): android.content.SharedPreferences.Editor {
            pending[key!!] = value
            return this
        }
        override fun putBoolean(key: String?, value: Boolean): android.content.SharedPreferences.Editor {
            pending[key!!] = value
            return this
        }
        override fun remove(key: String?): android.content.SharedPreferences.Editor {
            removals += key!!
            return this
        }
        override fun clear(): android.content.SharedPreferences.Editor {
            clearAll = true
            return this
        }
        override fun commit(): Boolean {
            apply()
            return true
        }
        override fun apply() {
            if (clearAll) data.clear()
            removals.forEach { data.remove(it) }
            data.putAll(pending)
        }
    }
}
