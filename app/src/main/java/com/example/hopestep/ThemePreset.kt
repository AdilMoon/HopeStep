package com.example.hopestep

import androidx.compose.ui.graphics.Color

data class ThemePreset(
    val id: String,
    val name: String,
    val emoji: String,
    val price: Int, // 0 = бесплатная
    val gradientStart: Color,
    val gradientMiddle: Color,
    val gradientEnd: Color,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val isUnlocked: Boolean = false
)

object ThemePresets {
    val themes = listOf(
        // Бесплатные темы
        ThemePreset(
            id = "default",
            name = "По умолчанию",
            emoji = "🌈",
            price = 0,
            gradientStart = Color(0xFF6A11CB),
            gradientMiddle = Color(0xFF2575FC),
            gradientEnd = Color(0xFF00D4FF),
            primaryColor = Color(0xFF2575FC),
            secondaryColor = Color(0xFF6A11CB),
            accentColor = Color(0xFF00D4FF),
            isUnlocked = true
        ),
        ThemePreset(
            id = "ocean",
            name = "Океан",
            emoji = "🌊",
            price = 0,
            gradientStart = Color(0xFF1E3A8A),
            gradientMiddle = Color(0xFF3B82F6),
            gradientEnd = Color(0xFF60A5FA),
            primaryColor = Color(0xFF3B82F6),
            secondaryColor = Color(0xFF1E3A8A),
            accentColor = Color(0xFF60A5FA),
            isUnlocked = true
        ),
        ThemePreset(
            id = "forest",
            name = "Лес",
            emoji = "🌲",
            price = 0,
            gradientStart = Color(0xFF064E3B),
            gradientMiddle = Color(0xFF10B981),
            gradientEnd = Color(0xFF34D399),
            primaryColor = Color(0xFF10B981),
            secondaryColor = Color(0xFF064E3B),
            accentColor = Color(0xFF34D399),
            isUnlocked = true
        ),

        // Премиум темы
        ThemePreset(
            id = "sunset",
            name = "Закат",
            emoji = "🌅",
            price = 100,
            gradientStart = Color(0xFFFF6B6B),
            gradientMiddle = Color(0xFFFF8E53),
            gradientEnd = Color(0xFFFFD93D),
            primaryColor = Color(0xFFFF8E53),
            secondaryColor = Color(0xFFFF6B6B),
            accentColor = Color(0xFFFFD93D)
        ),
        ThemePreset(
            id = "sakura",
            name = "Сакура",
            emoji = "🌸",
            price = 150,
            gradientStart = Color(0xFFEC4899),
            gradientMiddle = Color(0xFFF472B6),
            gradientEnd = Color(0xFFFBBF24),
            primaryColor = Color(0xFFF472B6),
            secondaryColor = Color(0xFFEC4899),
            accentColor = Color(0xFFFBBF24)
        ),
        ThemePreset(
            id = "aurora",
            name = "Северное сияние",
            emoji = "🌌",
            price = 200,
            gradientStart = Color(0xFF8B5CF6),
            gradientMiddle = Color(0xFF06B6D4),
            gradientEnd = Color(0xFF10B981),
            primaryColor = Color(0xFF06B6D4),
            secondaryColor = Color(0xFF8B5CF6),
            accentColor = Color(0xFF10B981)
        ),
        ThemePreset(
            id = "fire",
            name = "Огонь",
            emoji = "🔥",
            price = 150,
            gradientStart = Color(0xFFDC2626),
            gradientMiddle = Color(0xFFF59E0B),
            gradientEnd = Color(0xFFFBBF24),
            primaryColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFFDC2626),
            accentColor = Color(0xFFFBBF24)
        ),
        ThemePreset(
            id = "galaxy",
            name = "Галактика",
            emoji = "✨",
            price = 250,
            gradientStart = Color(0xFF1E1B4B),
            gradientMiddle = Color(0xFF7C3AED),
            gradientEnd = Color(0xFFC084FC),
            primaryColor = Color(0xFF7C3AED),
            secondaryColor = Color(0xFF1E1B4B),
            accentColor = Color(0xFFC084FC)
        ),
        ThemePreset(
            id = "mint",
            name = "Мята",
            emoji = "🍃",
            price = 100,
            gradientStart = Color(0xFF059669),
            gradientMiddle = Color(0xFF34D399),
            gradientEnd = Color(0xFF6EE7B7),
            primaryColor = Color(0xFF34D399),
            secondaryColor = Color(0xFF059669),
            accentColor = Color(0xFF6EE7B7)
        ),
        ThemePreset(
            id = "lavender",
            name = "Лаванда",
            emoji = "💜",
            price = 150,
            gradientStart = Color(0xFF6B21A8),
            gradientMiddle = Color(0xFFA855F7),
            gradientEnd = Color(0xFFD8B4FE),
            primaryColor = Color(0xFFA855F7),
            secondaryColor = Color(0xFF6B21A8),
            accentColor = Color(0xFFD8B4FE)
        ),
        ThemePreset(
            id = "gold",
            name = "Золото",
            emoji = "👑",
            price = 300,
            gradientStart = Color(0xFFB45309),
            gradientMiddle = Color(0xFFFBBF24),
            gradientEnd = Color(0xFFFDE047),
            primaryColor = Color(0xFFFBBF24),
            secondaryColor = Color(0xFFB45309),
            accentColor = Color(0xFFFDE047)
        )
    )

    fun getThemeById(id: String): ThemePreset? {
        return themes.find { it.id == id }
    }

    fun getFreeThemes(): List<ThemePreset> {
        return themes.filter { it.price == 0 }
    }

    fun getPremiumThemes(): List<ThemePreset> {
        return themes.filter { it.price > 0 }
    }
}

