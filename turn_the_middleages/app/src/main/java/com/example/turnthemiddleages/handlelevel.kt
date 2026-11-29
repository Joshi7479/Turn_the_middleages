package com.example.turnthemiddleages

import android.content.Context
import android.content.SharedPreferences
import kotlin.math.asin

class levelhandler(
    context: Context,
    private val onLevelWon: () -> Unit = {}
) {
    private val preferences: SharedPreferences =
        context.getSharedPreferences("level", Context.MODE_PRIVATE)

    fun saveLevel(level: Int) {
        preferences.edit().putInt("level", level).apply()
    }

    fun saveTime(time: Int) {
        preferences.edit().putInt("time", time).apply()
    }

    fun saveBestTime() {
        val fulltime = loadTime()
        if (loadbesttime() > fulltime || loadbesttime() == 0) {
            preferences.edit().putInt("besttime", fulltime).apply()
        }
    }

    fun adddeath(deathnumber: Int) {
        var saveddeaths = loaddeathnumber()
        saveddeaths += deathnumber
        preferences.edit().putInt("death", saveddeaths).apply()
    }

    fun resetdeathcounter() {
        preferences.edit().putInt("death", 0).apply()
    }
    fun saveHardcore(hardcore: Boolean) {
        preferences.edit().putBoolean("hardcore", hardcore).apply()
    }

    fun loadLevel(level: Int? = null): Int {
        val savedLevel = preferences.getInt("level", 0)

        return if (level == null && savedLevel != 0) {
            savedLevel
        } else {
            level ?: 0
        }
    }

    fun loadHardcore(hardcore: Boolean? = null): Boolean {
        return hardcore ?: preferences.getBoolean("hardcore", false)
    }

    fun loadTime(): Int {
        return preferences.getInt("time", 0)
    }

    fun loadbesttime(): Int {
        return preferences.getInt("besttime", 0)
    }

    fun loaddeathnumber(): Int {
        return preferences.getInt("death", 0)
    }

    fun leveldone(win: Boolean) {
        if (win) {
            saveLevel(loadLevel() + 1)
            onLevelWon()
        } else {

        }
    }
}