package com.example.hopestep

// Data class для хранения информации о прогрессе уровня
data class LevelProgress(    val level: Int,                // Текущий уровень
    val progress: Float,           // Прогресс до следующего уровня (от 0.0 до 1.0)
    val xpInCurrentLevel: Int,   // Сколько XP набрано на текущем уровне
    val xpForNextLevel: Int      // Сколько XP нужно для перехода на следующий уровень
)

object LevelManager {
    // Определяем, сколько опыта нужно для каждого уровня. Можно усложнить формулу.
    private const val XP_PER_LEVEL = 100

    fun calculateLevelProgress(totalXp: Int): LevelProgress {
        val level = (totalXp / XP_PER_LEVEL) + 1
        val xpInCurrentLevel = totalXp % XP_PER_LEVEL
        val progress = xpInCurrentLevel.toFloat() / XP_PER_LEVEL

        return LevelProgress(
            level = level,
            progress = progress,
            xpInCurrentLevel = xpInCurrentLevel,
            xpForNextLevel = XP_PER_LEVEL
        )
    }

    fun getLevelFromXP(totalXp: Int): Int {
        return (totalXp / XP_PER_LEVEL) + 1
    }
}
