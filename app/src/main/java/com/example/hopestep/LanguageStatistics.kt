package com.example.hopestep

// Data class для хранения статистики по одному языку
data class LanguageStatistics(
    val languageId: Int,
    val languageName: String,
    val flag: String,
    val completedLessons: Int,
    val totalLessons: Int
)
