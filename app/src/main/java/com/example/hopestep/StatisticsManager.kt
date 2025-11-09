package com.example.hopestep

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class StatisticsManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("statistics_prefs", Context.MODE_PRIVATE)
    
    companion object {
        private const val KEY_SESSION_START = "session_start_time"
        private const val DATE_FORMAT = "yyyy-MM-dd"
        
        fun getToday(): String {
            return LocalDate.now().format(DateTimeFormatter.ofPattern(DATE_FORMAT))
        }
        
        fun getDateDaysAgo(days: Int): String {
            return LocalDate.now().minusDays(days.toLong())
                .format(DateTimeFormatter.ofPattern(DATE_FORMAT))
        }
    }
    
    // Трекинг времени сессии
    fun startSession() {
        prefs.edit().putLong(KEY_SESSION_START, System.currentTimeMillis()).apply()
    }
    
    fun endSession(): Int {
        val startTime = prefs.getLong(KEY_SESSION_START, 0)
        if (startTime == 0L) return 0
        
        val duration = (System.currentTimeMillis() - startTime) / 1000 / 60 // минуты
        prefs.edit().remove(KEY_SESSION_START).apply()
        return duration.toInt().coerceAtLeast(1) // минимум 1 минута
    }
    
    // Создание или обновление статистики за день
    suspend fun updateDailyStatistics(
        dao: AppDao,
        userId: Int,
        date: String = getToday(),
        xpEarned: Int = 0,
        lessonsCompleted: Int = 0,
        wordsLearned: Int = 0,
        wordsPracticed: Int = 0,
        quizzesCompleted: Int = 0,
        quizAccuracy: Float? = null,
        speakingPractices: Int = 0,
        listeningPractices: Int = 0,
        studyTimeMinutes: Int = 0
    ) {
        val existing = dao.getStatisticsForDate(userId, date)
        
        val updated = if (existing != null) {
            existing.copy(
                xpEarned = existing.xpEarned + xpEarned,
                lessonsCompleted = existing.lessonsCompleted + lessonsCompleted,
                wordsLearned = existing.wordsLearned + wordsLearned,
                wordsPracticed = existing.wordsPracticed + wordsPracticed,
                quizzesCompleted = existing.quizzesCompleted + quizzesCompleted,
                quizAccuracy = if (quizAccuracy != null) {
                    // Средневзвешенная точность
                    val totalQuizzes = existing.quizzesCompleted + quizzesCompleted
                    if (totalQuizzes > 0) {
                        (existing.quizAccuracy * existing.quizzesCompleted + quizAccuracy * quizzesCompleted) / totalQuizzes
                    } else {
                        existing.quizAccuracy
                    }
                } else {
                    existing.quizAccuracy
                },
                speakingPractices = existing.speakingPractices + speakingPractices,
                listeningPractices = existing.listeningPractices + listeningPractices,
                studyTimeMinutes = existing.studyTimeMinutes + studyTimeMinutes
            )
        } else {
            UserStatistics(
                userId = userId,
                date = date,
                xpEarned = xpEarned,
                lessonsCompleted = lessonsCompleted,
                wordsLearned = wordsLearned,
                wordsPracticed = wordsPracticed,
                quizzesCompleted = quizzesCompleted,
                quizAccuracy = quizAccuracy ?: 0f,
                speakingPractices = speakingPractices,
                listeningPractices = listeningPractices,
                studyTimeMinutes = studyTimeMinutes
            )
        }
        
        dao.insertOrUpdateStatistics(updated)
    }
    
    // Получение агрегированной статистики
    suspend fun getAggregatedStatistics(
        dao: AppDao,
        userId: Int,
        currentStreak: Int
    ): AggregatedStatistics {
        val totalXP = dao.getTotalXPFromStats(userId) ?: 0
        val totalLessons = dao.getTotalLessonsFromStats(userId) ?: 0
        val totalWords = dao.getTotalWordsLearnedFromStats(userId) ?: 0
        val averageAccuracy = dao.getAverageQuizAccuracy(userId) ?: 0f
        val totalStudyMinutes = dao.getTotalStudyTime(userId) ?: 0
        val totalDaysActive = dao.getTotalActiveDays(userId)
        
        // Получаем данные за последние 7 дней для графика XP
        val sevenDaysAgo = getDateDaysAgo(6)
        val today = getToday()
        val recentStats = dao.getStatisticsInRange(userId, sevenDaysAgo, today)
        
        val last7DaysXP = mutableListOf<DayXP>()
        for (i in 6 downTo 0) {
            val date = getDateDaysAgo(i)
            val stats = recentStats.find { it.date == date }
            last7DaysXP.add(DayXP(date, stats?.xpEarned ?: 0))
        }
        
        // Получаем данные за последние 30 дней для активности
        val thirtyDaysAgo = getDateDaysAgo(29)
        val last30Stats = dao.getStatisticsInRange(userId, thirtyDaysAgo, today)
        
        val last30DaysActivity = mutableListOf<DayActivity>()
        for (i in 29 downTo 0) {
            val date = getDateDaysAgo(i)
            val stats = last30Stats.find { it.date == date }
            last30DaysActivity.add(
                DayActivity(
                    date = date,
                    lessonsCompleted = stats?.lessonsCompleted ?: 0,
                    wordsLearned = stats?.wordsLearned ?: 0,
                    isActive = stats != null && (stats.lessonsCompleted > 0 || stats.wordsLearned > 0)
                )
            )
        }
        
        // Вычисляем самую длинную серию
        val longestStreak = calculateLongestStreak(last30DaysActivity)
        
        return AggregatedStatistics(
            totalXP = totalXP,
            totalLessons = totalLessons,
            totalWords = totalWords,
            totalQuizzes = 0, // TODO: можно добавить если нужно
            averageAccuracy = averageAccuracy,
            totalStudyMinutes = totalStudyMinutes,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            totalDaysActive = totalDaysActive,
            last7DaysXP = last7DaysXP,
            last30DaysActivity = last30DaysActivity
        )
    }
    
    private fun calculateLongestStreak(activities: List<DayActivity>): Int {
        var maxStreak = 0
        var currentStreak = 0
        
        for (activity in activities.reversed()) {
            if (activity.isActive) {
                currentStreak++
                maxStreak = maxOf(maxStreak, currentStreak)
            } else {
                currentStreak = 0
            }
        }
        
        return maxStreak
    }
    
    // Форматирование времени
    fun formatStudyTime(minutes: Int): String {
        return when {
            minutes < 60 -> "$minutes мин"
            minutes < 1440 -> {
                val hours = minutes / 60
                val mins = minutes % 60
                if (mins > 0) "${hours}ч ${mins}м" else "${hours}ч"
            }
            else -> {
                val days = minutes / 1440
                val hours = (minutes % 1440) / 60
                if (hours > 0) "${days}д ${hours}ч" else "${days}д"
            }
        }
    }
    
    // Вычисление еженедельной цели
    suspend fun getWeeklyGoal(dao: AppDao, userId: Int): WeeklyGoal {
        val today = LocalDate.now()
        val startOfWeek = today.with(java.time.DayOfWeek.MONDAY)
        val endOfWeek = today.with(java.time.DayOfWeek.SUNDAY)
        
        val weekStats = dao.getStatisticsInRange(
            userId,
            startOfWeek.format(DateTimeFormatter.ofPattern(DATE_FORMAT)),
            endOfWeek.format(DateTimeFormatter.ofPattern(DATE_FORMAT))
        )
        
        val currentXP = weekStats.sumOf { it.xpEarned }
        val currentLessons = weekStats.sumOf { it.lessonsCompleted }
        
        val targetXP = 500 // Цель на неделю
        val targetLessons = 10
        
        val xpProgress = if (targetXP > 0) currentXP.toFloat() / targetXP else 0f
        val lessonsProgress = if (targetLessons > 0) currentLessons.toFloat() / targetLessons else 0f
        val overallProgress = ((xpProgress + lessonsProgress) / 2).coerceIn(0f, 1f)
        
        return WeeklyGoal(
            targetXP = targetXP,
            currentXP = currentXP,
            targetLessons = targetLessons,
            currentLessons = currentLessons,
            progressPercentage = overallProgress
        )
    }
}

