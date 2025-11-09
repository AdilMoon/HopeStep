package com.example.hopestep

import android.content.SharedPreferences
import java.util.Calendar

object DailyGoalManager {
    private const val KEY_LAST_GOAL_COMPLETED_DATE = "last_goal_completed_date"

    fun isGoalCompletedToday(prefs: SharedPreferences): Boolean {
        val lastGoalTime = prefs.getLong(KEY_LAST_GOAL_COMPLETED_DATE, 0)
        if (lastGoalTime == 0L) return false

        val today = Calendar.getInstance()
        val lastGoalDay = Calendar.getInstance().apply { timeInMillis = lastGoalTime }

        return today.get(Calendar.YEAR) == lastGoalDay.get(Calendar.YEAR) &&
               today.get(Calendar.DAY_OF_YEAR) == lastGoalDay.get(Calendar.DAY_OF_YEAR)
    }

    fun markGoalAsCompleted(prefs: SharedPreferences) {
        prefs.edit().putLong(KEY_LAST_GOAL_COMPLETED_DATE, System.currentTimeMillis()).apply()
    }
}
