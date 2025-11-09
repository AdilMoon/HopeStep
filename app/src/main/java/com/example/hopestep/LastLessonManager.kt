package com.example.hopestep

import android.content.SharedPreferences

object LastLessonManager {
    private const val KEY_LAST_LESSON_ID = "last_lesson_id"

    fun setLastLessonId(prefs: SharedPreferences, lessonId: Int) {
        prefs.edit().putInt(KEY_LAST_LESSON_ID, lessonId).apply()
    }

    fun getLastLessonId(prefs: SharedPreferences): Int? {
        val id = prefs.getInt(KEY_LAST_LESSON_ID, -1)
        return if (id == -1) null else id
    }
}
