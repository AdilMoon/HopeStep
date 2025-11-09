package com.example.hopestep

import android.content.SharedPreferences

// Enum для описания возможных настроек темы
enum class ThemeSetting {
    LIGHT, DARK, SYSTEM
}

object ThemeManager {
    private const val KEY_THEME = "theme_setting"

    fun getThemeSetting(prefs: SharedPreferences): ThemeSetting {
        // По умолчанию используем системную тему
        val themeName = prefs.getString(KEY_THEME, ThemeSetting.SYSTEM.name)
        return ThemeSetting.valueOf(themeName ?: ThemeSetting.SYSTEM.name)
    }

    fun setThemeSetting(prefs: SharedPreferences, theme: ThemeSetting) {
        prefs.edit().putString(KEY_THEME, theme.name).apply()
    }
}
