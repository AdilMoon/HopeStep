package com.example.hopestep

data class LessonCompletionResult(
    val xpGained: Int,
    val crystalsGained: Int,
    val newlyUnlockedAchievement: Achievement? = null
)
