package com.example.hopestep

import android.content.SharedPreferences

object XPManager {
    private const val KEY_TOTAL_XP = "total_xp"

    fun getXP(prefs: SharedPreferences): Int {
        return prefs.getInt(KEY_TOTAL_XP, 0)
    }

    fun addXP(prefs: SharedPreferences, points: Int) {
        val finalPoints = if (ShopManager.isXpDoublerActive(prefs)) points * 2 else points
        val currentXP = getXP(prefs)
        prefs.edit().putInt(KEY_TOTAL_XP, currentXP + finalPoints).apply()
    }
}
