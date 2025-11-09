package com.example.hopestep

data class AvatarPreset(
    val id: String,
    val emoji: String,
    val name: String,
    val price: Int, // 0 = бесплатный
    val category: AvatarCategory
)

enum class AvatarCategory {
    ANIMALS, FOOD, NATURE, OBJECTS, EMOJI
}

data class AvatarFrame(
    val id: String,
    val name: String,
    val emoji: String,
    val price: Int,
    val rarity: FrameRarity
)

enum class FrameRarity {
    COMMON, RARE, EPIC, LEGENDARY
}

object AvatarPresets {
    val avatars = listOf(
        // Бесплатные животные
        AvatarPreset("default", "😊", "По умолчанию", 0, AvatarCategory.EMOJI),
        AvatarPreset("cat", "🐱", "Кот", 0, AvatarCategory.ANIMALS),
        AvatarPreset("dog", "🐶", "Собака", 0, AvatarCategory.ANIMALS),
        AvatarPreset("fox", "🦊", "Лиса", 50, AvatarCategory.ANIMALS),
        AvatarPreset("panda", "🐼", "Панда", 50, AvatarCategory.ANIMALS),
        AvatarPreset("koala", "🐨", "Коала", 75, AvatarCategory.ANIMALS),
        AvatarPreset("lion", "🦁", "Лев", 100, AvatarCategory.ANIMALS),
        AvatarPreset("tiger", "🐯", "Тигр", 100, AvatarCategory.ANIMALS),
        AvatarPreset("bear", "🐻", "Медведь", 75, AvatarCategory.ANIMALS),
        AvatarPreset("rabbit", "🐰", "Кролик", 50, AvatarCategory.ANIMALS),
        AvatarPreset("monkey", "🐵", "Обезьяна", 75, AvatarCategory.ANIMALS),

        // Еда
        AvatarPreset("pizza", "🍕", "Пицца", 50, AvatarCategory.FOOD),
        AvatarPreset("burger", "🍔", "Бургер", 50, AvatarCategory.FOOD),
        AvatarPreset("sushi", "🍣", "Суши", 75, AvatarCategory.FOOD),
        AvatarPreset("cake", "🍰", "Торт", 60, AvatarCategory.FOOD),

        // Природа
        AvatarPreset("flower", "🌸", "Цветок", 40, AvatarCategory.NATURE),
        AvatarPreset("sun", "☀️", "Солнце", 60, AvatarCategory.NATURE),
        AvatarPreset("moon", "🌙", "Луна", 60, AvatarCategory.NATURE),
        AvatarPreset("star", "⭐", "Звезда", 80, AvatarCategory.NATURE),

        // Объекты
        AvatarPreset("crown", "👑", "Корона", 200, AvatarCategory.OBJECTS),
        AvatarPreset("gem", "💎", "Алмаз", 150, AvatarCategory.OBJECTS),
        AvatarPreset("fire", "🔥", "Огонь", 100, AvatarCategory.OBJECTS),
        AvatarPreset("rocket", "🚀", "Ракета", 120, AvatarCategory.OBJECTS)
    )

    val frames = listOf(
        AvatarFrame("default", "Обычная", "⬜", 0, FrameRarity.COMMON),
        AvatarFrame("blue", "Синяя", "🔷", 50, FrameRarity.COMMON),
        AvatarFrame("green", "Зелёная", "🟩", 50, FrameRarity.COMMON),
        AvatarFrame("gold", "Золотая", "🟨", 150, FrameRarity.RARE),
        AvatarFrame("rainbow", "Радужная", "🌈", 200, FrameRarity.EPIC),
        AvatarFrame("diamond", "Алмазная", "💎", 300, FrameRarity.LEGENDARY)
    )

    fun getAvatarById(id: String) = avatars.find { it.id == id }
    fun getFrameById(id: String) = frames.find { it.id == id }
}

