package com.example.hopestep

import android.content.SharedPreferences

object ShopManager {
    private const val KEY_CRYSTALS = "key_crystals"
    private const val KEY_STREAK_FREEZE_ACTIVE = "key_streak_freeze_active"
    private const val KEY_XP_DOUBLER_EXPIRATION = "key_xp_doubler_expiration"

    fun getCrystals(sharedPreferences: SharedPreferences): Int {
        return sharedPreferences.getInt(KEY_CRYSTALS, 0)
    }

    fun addCrystals(sharedPreferences: SharedPreferences, amount: Int) {
        if (amount <= 0) return
        val currentCrystals = getCrystals(sharedPreferences)
        sharedPreferences.edit().putInt(KEY_CRYSTALS, currentCrystals + amount).apply()
    }

    fun spendCrystals(sharedPreferences: SharedPreferences, amount: Int): Boolean {
        val currentCrystals = getCrystals(sharedPreferences)
        if (amount <= 0 || currentCrystals < amount) {
            return false
        }
        sharedPreferences.edit().putInt(KEY_CRYSTALS, currentCrystals - amount).apply()
        return true
    }

    fun hasStreakFreeze(sharedPreferences: SharedPreferences): Boolean {
        return sharedPreferences.getBoolean(KEY_STREAK_FREEZE_ACTIVE, false)
    }

    fun activateStreakFreeze(sharedPreferences: SharedPreferences) {
        sharedPreferences.edit().putBoolean(KEY_STREAK_FREEZE_ACTIVE, true).apply()
    }

    fun useStreakFreeze(sharedPreferences: SharedPreferences) {
        sharedPreferences.edit().putBoolean(KEY_STREAK_FREEZE_ACTIVE, false).apply()
    }

    fun isXpDoublerActive(sharedPreferences: SharedPreferences): Boolean {
        val expirationTime = sharedPreferences.getLong(KEY_XP_DOUBLER_EXPIRATION, 0)
        return System.currentTimeMillis() < expirationTime
    }

    fun activateXpDoubler(sharedPreferences: SharedPreferences) {
        val expirationTime = System.currentTimeMillis() + 20 * 60 * 1000 // 20 minutes
        sharedPreferences.edit().putLong(KEY_XP_DOUBLER_EXPIRATION, expirationTime).apply()
    }
}
