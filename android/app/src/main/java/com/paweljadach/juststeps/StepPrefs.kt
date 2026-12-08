package com.paweljadach.juststeps

import android.content.Context
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** SharedPreferences keys used by the app and the home-screen widget. */
object StepPrefs {
    const val PREFS = "just_steps"
    const val KEY_COUNT = "last_count"
    const val KEY_DAY = "last_day"
    const val KEY_BASELINE = "step_baseline"
    const val KEY_GOAL = "daily_goal"
    const val KEY_HISTORY = "day_history"

    private val dayFmt = DateTimeFormatter.ISO_LOCAL_DATE

    fun todayKey(): String = LocalDate.now().format(dayFmt)

    fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Today's step count from the same store the app writes. */
    fun todaySteps(context: Context): Int {
        val prefs = prefs(context)
        return if (prefs.getString(KEY_DAY, null) == todayKey()) {
            prefs.getInt(KEY_COUNT, 0)
        } else {
            0
        }
    }
}
