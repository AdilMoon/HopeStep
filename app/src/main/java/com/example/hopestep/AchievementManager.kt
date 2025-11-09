package com.example.hopestep

import android.content.SharedPreferences
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium

object AchievementManager {

    // --- Список всех достижений в приложении ---
    val allAchievements = listOf(
        Achievement("first_lesson", "Первый шаг", "Пройти свой первый урок", Icons.Default.School),
        Achievement("five_lessons", "Ученик", "Пройти 5 уроков", Icons.Default.School),
        Achievement("ten_lessons", "Знаток", "Пройти 10 уроков", Icons.Default.MilitaryTech),
        Achievement("streak_3", "Огонек", "Достичь 3 дней ударного режима", Icons.Default.LocalFireDepartment),
        Achievement("streak_7", "Пожар", "Достичь 7 дней ударного режима", Icons.Default.LocalFireDepartment),
        Achievement("level_5", "Энтузиаст", "Достичь 5-го уровня", Icons.Default.WorkspacePremium),
        Achievement("level_10", "Мастер", "Достичь 10-го уровня", Icons.Default.WorkspacePremium)
    )

    private const val KEY_UNLOCKED_ACHIEVEMENTS = "unlocked_achievements"

    // Получаем набор ID разблокированных достижений
    fun getUnlockedAchievements(prefs: SharedPreferences): Set<String> {
        return prefs.getStringSet(KEY_UNLOCKED_ACHIEVEMENTS, emptySet()) ?: emptySet()
    }

    // Проверяем, не пора ли разблокировать новые достижения
    fun checkAndUnlockAchievements(prefs: SharedPreferences, completedLessons: Int, streak: Int, level: Int) {
        val unlocked = getUnlockedAchievements(prefs).toMutableSet()
        val initialSize = unlocked.size

        // Условия для разблокировки
        if (completedLessons >= 1) unlocked.add("first_lesson")
        if (completedLessons >= 5) unlocked.add("five_lessons")
        if (completedLessons >= 10) unlocked.add("ten_lessons")
        if (streak >= 3) unlocked.add("streak_3")
        if (streak >= 7) unlocked.add("streak_7")
        if (level >= 5) unlocked.add("level_5")
        if (level >= 10) unlocked.add("level_10")

        // Если что-то новое разблокировалось, сохраняем
        if (unlocked.size > initialSize) {
            prefs.edit().putStringSet(KEY_UNLOCKED_ACHIEVEMENTS, unlocked).apply()
        }
    }
}
