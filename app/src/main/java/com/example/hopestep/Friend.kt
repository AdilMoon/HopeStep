package com.example.hopestep

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "friends")
data class Friend(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int, // ID пользователя, у которого есть этот друг
    val friendUserId: Int, // ID друга
    val friendUsername: String,
    val friendLevel: Int = 1,
    val friendXP: Int = 0,
    val friendAvatar: String = "default", // ID аватара друга
    val addedDate: String, // Дата добавления в друзья
    val status: FriendStatus = FriendStatus.ACCEPTED
)

enum class FriendStatus {
    PENDING,    // Запрос отправлен, ожидает подтверждения
    ACCEPTED,   // Запрос принят, друзья
    BLOCKED     // Заблокирован
}

// Данные для отображения в лидерборде
data class LeaderboardEntry(
    val userId: Int,
    val username: String,
    val level: Int,
    val totalXP: Int,
    val avatar: String,
    val rank: Int,
    val isFriend: Boolean = false,
    val isCurrentUser: Boolean = false
)

