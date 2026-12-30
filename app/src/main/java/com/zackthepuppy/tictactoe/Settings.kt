package com.zackthepuppy.tictactoe

import android.content.Context
import androidx.compose.ui.graphics.Color

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class Accent(val color: Color) {
    PURPLE(Color(0xFF6750A4)),
    BLUE(Color(0xFF1565C0)),
    RED(Color(0xFFC62828)),
    ORANGE(Color(0xFFD84315))
}

data class Settings(
    val name: String = "",
    val accent: Accent = Accent.PURPLE,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val difficulty: Difficulty = Difficulty.MEDIUM
)

fun loadSettings(context: Context): Settings {
    val p = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    return Settings(
        name = p.getString("name", "") ?: "",
        accent = Accent.valueOf(p.getString("accent", null) ?: "PURPLE"),
        theme = ThemeMode.valueOf(p.getString("theme", null) ?: "SYSTEM"),
        difficulty = Difficulty.valueOf(p.getString("difficulty", null) ?: "MEDIUM")
    )
}

fun saveSettings(context: Context, s: Settings) {
    context.getSharedPreferences("settings", Context.MODE_PRIVATE).edit()
        .putString("name", s.name)
        .putString("accent", s.accent.name)
        .putString("theme", s.theme.name)
        .putString("difficulty", s.difficulty.name)
        .apply()
}