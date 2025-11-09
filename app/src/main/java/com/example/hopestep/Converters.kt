package com.example.hopestep

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import java.util.Date

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: String?): ImmutableList<String>? {
        if (value == null) {
            return null
        }
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson<List<String>>(value, listType).toImmutableList()
    }

    @TypeConverter
    fun fromImmutableList(list: ImmutableList<String>?): String? {
        if (list == null) {
            return null
        }
        return gson.toJson(list)
    }

    // --- НОВЫЕ КОНВЕРТЕРЫ ДЛЯ ДАТЫ ---
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }

    // --- КОНВЕРТЕР ДЛЯ FRIENDSTATUS ---
    @TypeConverter
    fun fromFriendStatus(value: FriendStatus): String {
        return value.name
    }

    @TypeConverter
    fun toFriendStatus(value: String): FriendStatus {
        return FriendStatus.valueOf(value)
    }
}
