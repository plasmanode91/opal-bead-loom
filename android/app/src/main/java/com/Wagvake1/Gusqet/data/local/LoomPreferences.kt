package com.Wagvake1.Gusqet.data.local

import android.content.Context
import android.content.SharedPreferences
import com.Wagvake1.Gusqet.core.config.GameConfig

class LoomPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun bestAccuracy(): List<Int> =
        (0 until GameConfig.PATTERN_COUNT).map { prefs.getInt(KEY_BEST + it, 0) }

    fun saveBestAccuracy(patternIndex: Int, accuracy: Int) {
        prefs.edit().putInt(KEY_BEST + patternIndex, accuracy).apply()
    }

    fun unlockedCount(): Int =
        prefs.getInt(KEY_UNLOCKED, 1).coerceIn(1, GameConfig.PATTERN_COUNT)

    fun saveUnlockedCount(count: Int) {
        prefs.edit().putInt(KEY_UNLOCKED, count).apply()
    }

    fun guideEnabled(): Boolean = prefs.getBoolean(KEY_GUIDE, true)

    fun saveGuideEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_GUIDE, enabled).apply()
    }

    fun beadsWoven(): Int = prefs.getInt(KEY_BEADS, 0)

    fun saveBeadsWoven(total: Int) {
        prefs.edit().putInt(KEY_BEADS, total).apply()
    }

    fun bestStreak(): Int = prefs.getInt(KEY_STREAK, 0)

    fun saveBestStreak(streak: Int) {
        prefs.edit().putInt(KEY_STREAK, streak).apply()
    }

    private companion object {
        const val STORE = "opal_bead_loom"
        const val KEY_BEST = "best_accuracy_"
        const val KEY_UNLOCKED = "unlocked_count"
        const val KEY_GUIDE = "guide_enabled"
        const val KEY_BEADS = "beads_woven"
        const val KEY_STREAK = "best_streak"
    }
}
