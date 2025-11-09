package com.example.hopestep

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "user_statistics")
data class UserStatistics(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val date: String, // yyyy-MM-dd
    val xpEarned: Int = 0,
    val lessonsCompleted: Int = 0,
    val wordsLearned: Int = 0,
    val wordsPracticed: Int = 0,
    val quizzesCompleted: Int = 0,
    val quizAccuracy: Float = 0f, // 0.0 - 1.0
    val speakingPractices: Int = 0,
    val listeningPractices: Int = 0,
    val studyTimeMinutes: Int = 0
)

// Агрегированная статистика
data class AggregatedStatistics(
    val totalXP: Int,
    val totalLessons: Int,
    val totalWords: Int,
    val totalQuizzes: Int,
    val averageAccuracy: Float,
    val totalStudyMinutes: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val totalDaysActive: Int,
    val last7DaysXP: List<DayXP>,
    val last30DaysActivity: List<DayActivity>
)

data class DayXP(
    val date: String,
    val xp: Int
)

data class DayActivity(
    val date: String,
    val lessonsCompleted: Int,
    val wordsLearned: Int,
    val isActive: Boolean
)

data class LanguageProgress(
    val languageId: Int,
    val languageName: String,
    val flag: String,
    val completedLessons: Int,
    val totalLessons: Int,
    val wordsLearned: Int,
    val timeSpentMinutes: Int,
    val progressPercentage: Float
)

data class WeeklyGoal(
    val targetXP: Int,
    val currentXP: Int,
    val targetLessons: Int,
    val currentLessons: Int,
    val progressPercentage: Float
)

