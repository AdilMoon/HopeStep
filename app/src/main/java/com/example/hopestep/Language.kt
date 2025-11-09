package com.example.hopestep

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "languages")
data class Language(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val flag: String, // Эмодзи флага
    val localeCode: String // Код для Text-to-Speech
)
