package com.example.hopestep

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "review_words")
data class ReviewWord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val originalWord: String,
    val translatedWord: String,
    var nextReviewDate: Date, // Дата следующего повторения
    var stage: Int = 0 // Этап изучения (0 - новое, 1 - день, 2 - три дня и т.д.)
)
