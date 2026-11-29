package com.example.turnthemiddleages

import android.content.Context
import android.content.SharedPreferences

class levelhandler(
    context: Context,
    private val onLevelWon: () -> Unit = {}
) {
    private val preferences: SharedPreferences =
        context.getSharedPreferences("level", Context.MODE_PRIVATE)

    fun saveLevel(level: Int) {
        preferences.edit().putInt("level", level).apply()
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

    fun leveldone(win: Boolean) {
        if (win) {
            saveLevel(loadLevel() + 1)
            onLevelWon()
        } else {

        }
    }
}