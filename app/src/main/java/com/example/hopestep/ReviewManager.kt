package com.example.hopestep

import java.util.Calendar
import java.util.Date

object ReviewManager {

    /**
     * Создает список слов для повторения из готового списка слов.
     */
    fun createReviewWords(words: List<Word>): List<ReviewWord> {
        if (words.isEmpty()) return emptyList()

        val tomorrow = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
        }.time

        return words.map { word ->
            ReviewWord(
                originalWord = word.original,
                translatedWord = word.translation,
                nextReviewDate = tomorrow,
                stage = 0
            )
        }
    }

    /**
     * Возвращает сегодняшнюю дату (начало дня) для запроса к базе данных.
     */
    fun getToday(): Date {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
    }
}
