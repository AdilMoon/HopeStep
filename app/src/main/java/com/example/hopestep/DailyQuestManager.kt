package com.example.hopestep

import android.content.Context
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class DailyQuestManager(private val context: Context) {

    companion object {
        private const val PREFS_NAME = "daily_quests_prefs"
        private const val KEY_LAST_QUEST_DATE = "last_quest_date"
        private const val DATE_FORMAT = "yyyy-MM-dd"
        
        // Награды
        private const val XP_REWARD_SMALL = 20
        private const val XP_REWARD_MEDIUM = 50
        private const val XP_REWARD_LARGE = 100
        private const val GEMS_REWARD_SMALL = 5
        private const val GEMS_REWARD_MEDIUM = 10
        private const val GEMS_REWARD_LARGE = 20
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getTodayDate(): String {
        return LocalDate.now().format(DateTimeFormatter.ofPattern(DATE_FORMAT))
    }

    fun getLastQuestDate(): String {
        return prefs.getString(KEY_LAST_QUEST_DATE, "") ?: ""
    }

    fun setLastQuestDate(date: String) {
        prefs.edit().putString(KEY_LAST_QUEST_DATE, date).apply()
    }

    fun shouldGenerateNewQuests(): Boolean {
        val lastDate = getLastQuestDate()
        val today = getTodayDate()
        return lastDate != today
    }

    fun generateDailyQuests(userId: Int): List<DailyQuest> {
        val today = getTodayDate()
        val quests = mutableListOf<DailyQuest>()

        // Задание 1: Выучить новые слова
        quests.add(
            DailyQuest(
                userId = userId,
                questType = QuestType.LEARN_NEW_WORDS,
                title = "Новые слова",
                description = "Выучи 10 новых слов",
                targetValue = 10,
                currentValue = 0,
                rewardXP = XP_REWARD_MEDIUM,
                rewardGems = GEMS_REWARD_SMALL,
                date = today,
                icon = "📚"
            )
        )

        // Задание 2: Пройти уроки
        quests.add(
            DailyQuest(
                userId = userId,
                questType = QuestType.COMPLETE_LESSONS,
                title = "Уроки",
                description = "Пройди 3 урока",
                targetValue = 3,
                currentValue = 0,
                rewardXP = XP_REWARD_LARGE,
                rewardGems = GEMS_REWARD_MEDIUM,
                date = today,
                icon = "🎓"
            )
        )

        // Задание 3: Заработать XP
        quests.add(
            DailyQuest(
                userId = userId,
                questType = QuestType.EARN_XP,
                title = "Опыт",
                description = "Заработай 100 XP",
                targetValue = 100,
                currentValue = 0,
                rewardXP = XP_REWARD_MEDIUM,
                rewardGems = GEMS_REWARD_SMALL,
                date = today,
                icon = "⭐"
            )
        )

        // Задание 4: Повторить слова
        quests.add(
            DailyQuest(
                userId = userId,
                questType = QuestType.PRACTICE_WORDS,
                title = "Повторение",
                description = "Повтори 20 слов",
                targetValue = 20,
                currentValue = 0,
                rewardXP = XP_REWARD_SMALL,
                rewardGems = GEMS_REWARD_SMALL,
                date = today,
                icon = "🔄"
            )
        )

        // Задание 5: Практика говорения (рандомное)
        if ((0..1).random() == 0) {
            quests.add(
                DailyQuest(
                    userId = userId,
                    questType = QuestType.SPEAKING_PRACTICE,
                    title = "Говорение",
                    description = "Практикуй произношение 5 раз",
                    targetValue = 5,
                    currentValue = 0,
                    rewardXP = XP_REWARD_MEDIUM,
                    rewardGems = GEMS_REWARD_MEDIUM,
                    date = today,
                    icon = "🎤"
                )
            )
        } else {
            // Альтернатива: Практика аудирования
            quests.add(
                DailyQuest(
                    userId = userId,
                    questType = QuestType.LISTENING_PRACTICE,
                    title = "Аудирование",
                    description = "Практикуй слушание 5 раз",
                    targetValue = 5,
                    currentValue = 0,
                    rewardXP = XP_REWARD_MEDIUM,
                    rewardGems = GEMS_REWARD_MEDIUM,
                    date = today,
                    icon = "🎧"
                )
            )
        }

        setLastQuestDate(today)
        return quests
    }

    fun updateQuestProgress(
        quest: DailyQuest,
        increment: Int = 1
    ): DailyQuest {
        val newValue = (quest.currentValue + increment).coerceAtMost(quest.targetValue)
        val isCompleted = newValue >= quest.targetValue
        
        return quest.copy(
            currentValue = newValue,
            isCompleted = isCompleted
        )
    }

    fun getQuestProgress(quest: DailyQuest): QuestProgress {
        val progress = if (quest.targetValue > 0) {
            quest.currentValue.toFloat() / quest.targetValue.toFloat()
        } else {
            0f
        }
        return QuestProgress(quest, progress.coerceIn(0f, 1f))
    }

    fun calculateTotalRewards(completedQuests: List<DailyQuest>): Pair<Int, Int> {
        var totalXP = 0
        var totalGems = 0
        
        completedQuests.forEach { quest ->
            if (quest.isCompleted) {
                totalXP += quest.rewardXP
                totalGems += quest.rewardGems
            }
        }
        
        return Pair(totalXP, totalGems)
    }

    fun getCompletionPercentage(quests: List<DailyQuest>): Int {
        if (quests.isEmpty()) return 0
        val completedCount = quests.count { it.isCompleted }
        return (completedCount.toFloat() / quests.size.toFloat() * 100).toInt()
    }
}

