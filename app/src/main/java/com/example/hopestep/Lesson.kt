package com.example.hopestep

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "lessons",
    foreignKeys = [ForeignKey(
        entity = Language::class,
        parentColumns = ["id"],
        childColumns = ["languageId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Lesson(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val languageId: Int,
    val title: String,
    val description: String,
    val content: String, // Основной теоретический материал урока
    val isCompleted: Boolean = false,
    val isWriting: Boolean = false,
    val isListening: Boolean = false,
    val isSpeaking: Boolean = false,
    val isSentenceBuilder: Boolean = false, // Составление предложений
    val isDialogue: Boolean = false, // Диалоги
    val isGrammar: Boolean = false // Грамматические упражнения
)
