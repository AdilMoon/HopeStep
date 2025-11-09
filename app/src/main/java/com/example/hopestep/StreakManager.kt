package com.example.hopestep

import android.content.SharedPreferences
import java.util.Calendar

object StreakManager {
    private const val KEY_STREAK_COUNT = "streak_count"
    private const val KEY_LAST_LESSON_DATE = "last_lesson_date" // Long: System.currentTimeMillis()

    fun getStreak(prefs: SharedPreferences): Int {
        return prefs.getInt(KEY_STREAK_COUNT, 0)
    }

    fun updateStreak(prefs: SharedPreferences) {
        val lastLessonTime = prefs.getLong(KEY_LAST_LESSON_DATE, 0)
        val streak = getStreak(prefs)

        val today = Calendar.getInstance()
        val lastLessonDay = Calendar.getInstance().apply {
            timeInMillis = lastLessonTime
        }

        if (lastLessonTime == 0L) {
            // Первый урок в истории
            prefs.edit()
                .putInt(KEY_STREAK_COUNT, 1)
                .putLong(KEY_LAST_LESSON_DATE, today.timeInMillis)
                .apply()
            return
        }

        // Проверяем, был ли последний урок пройден в тот же день
        val isSameDay = today.get(Calendar.YEAR) == lastLessonDay.get(Calendar.YEAR) &&
                        today.get(Calendar.DAY_OF_YEAR) == lastLessonDay.get(Calendar.DAY_OF_YEAR)

        if (isSameDay) {
            // Урок пройден в тот же день, ничего не меняем
            return
        }

        // Проверяем, был ли последний урок вчера
        lastLessonDay.add(Calendar.DAY_OF_YEAR, 1)
        val isYesterday = today.get(Calendar.YEAR) == lastLessonDay.get(Calendar.YEAR) &&
                          today.get(Calendar.DAY_OF_YEAR) == lastLessonDay.get(Calendar.DAY_OF_YEAR)

        if (isYesterday) {
            val newStreak = streak + 1
            prefs.edit()
                .putInt(KEY_STREAK_COUNT, newStreak)
                .putLong(KEY_LAST_LESSON_DATE, today.timeInMillis)
                .apply()
        } else {
            // Если не вчера, проверяем заморозку
            if (ShopManager.hasStreakFreeze(prefs)) {
                ShopManager.useStreakFreeze(prefs) // Используем заморозку
                // Ударный режим не сбрасывается, но и не увеличивается
                // Просто обновляем дату, чтобы отсчет шел с сегодняшнего дня
                prefs.edit().putLong(KEY_LAST_LESSON_DATE, today.timeInMillis).apply()
            } else {
                // Заморозки нет, сбрасываем серию
                prefs.edit()
                    .putInt(KEY_STREAK_COUNT, 1) 
                    .putLong(KEY_LAST_LESSON_DATE, today.timeInMillis)
                    .apply()
            }
        }
    }
}
