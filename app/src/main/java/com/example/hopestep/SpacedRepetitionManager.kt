package com.example.hopestep

import java.util.Calendar
import java.util.Date

// Enum для оценки качества ответа
enum class ReviewQuality { AGAIN, HARD, GOOD }

/**
 * Управляет логикой интервальных повторений (Spaced Repetition).
 * Алгоритм основан на упрощенной версии SM-2.
 */
object SpacedRepetitionManager {

    // Интервалы в днях для каждого этапа (stage)
    private val intervals = listOf(1, 3, 7, 14, 30, 60, 120, 240, 365)

    /**
     * Вычисляет следующую дату повторения и новый этап для слова.
     *
     * @param word Слово для повторения.
     * @param quality Качество ответа (насколько хорошо пользователь помнит слово).
     * @return Обновленное слово с новой датой повторения и этапом.
     */
    fun calculateNextReview(word: ReviewWord, quality: ReviewQuality): ReviewWord {
        val newStage: Int
        val calendar = Calendar.getInstance()
        calendar.time = Date() // Начинаем с сегодняшнего дня

        when (quality) {
            ReviewQuality.AGAIN -> {
                // Пользователь не помнит слово. Сбрасываем прогресс.
                newStage = 0
                // Показать снова завтра.
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            ReviewQuality.HARD -> {
                // Пользователь вспомнил с трудом. Оставляем на том же этапе.
                newStage = word.stage
                // Используем текущий интервал.
                val currentInterval = getIntervalForStage(newStage)
                calendar.add(Calendar.DAY_OF_YEAR, currentInterval)
            }
            ReviewQuality.GOOD -> {
                // Пользователь хорошо помнит слово. Переводим на следующий этап.
                newStage = word.stage + 1
                 // Используем следующий, более длинный интервал.
                val nextInterval = getIntervalForStage(newStage)
                calendar.add(Calendar.DAY_OF_YEAR, nextInterval)
            }
        }

        // Устанавливаем время на полночь, чтобы не было проблем с часовыми поясами
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        return word.copy(stage = newStage, nextReviewDate = calendar.time)
    }

    /**
     * Возвращает интервал в днях для указанного этапа.
     */
    private fun getIntervalForStage(stage: Int): Int {
        return if (stage >= intervals.size) {
            // Если этап превышает наш список, используем последний доступный интервал.
            intervals.last()
        } else {
            intervals[stage]
        }
    }
}
