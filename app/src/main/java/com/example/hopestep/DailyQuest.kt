package com.example.hopestep

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "daily_quests")
data class DailyQuest(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val questType: QuestType,
    val title: String,
    val description: String,
    val targetValue: Int, // Целевое значение (например, 10 слов, 3 урока)
    val currentValue: Int = 0, // Текущий прогресс
    val rewardXP: Int, // Награда в XP
    val rewardGems: Int = 0, // Награда в кристаллах
    val date: String, // Дата задания (yyyy-MM-dd)
    val isCompleted: Boolean = false,
    val icon: String // Эмодзи для иконки
)

enum class QuestType {
    LEARN_NEW_WORDS,        // Выучить N новых слов
    COMPLETE_LESSONS,       // Пройти N уроков
    EARN_XP,               // Заработать N XP
    PRACTICE_WORDS,        // Повторить N слов
    PERFECT_QUIZ,          // Пройти викторину без ошибок
    SPEAKING_PRACTICE,     // Практиковать произношение N раз
    LISTENING_PRACTICE,    // Практиковать аудирование N раз
    DAILY_STREAK,          // Поддержать серию N дней
    REVIEW_OLD_WORDS,      // Повторить старые слова
    COMPLETE_ALL_MODES     // Пройти все режимы одного урока
}

data class QuestProgress(
    val quest: DailyQuest,
    val progressPercentage: Float
) {
    val isCompleted: Boolean
        get() = quest.isCompleted || quest.currentValue >= quest.targetValue
}

