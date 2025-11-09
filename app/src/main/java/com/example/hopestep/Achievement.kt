package com.example.hopestep

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.ui.graphics.vector.ImageVector

// Data class для описания одного достижения
data class Achievement(
    val id: String, // Уникальный идентификатор для сохранения
    val name: String,
    val description: String,
    val icon: ImageVector
)
