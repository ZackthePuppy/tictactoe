package com.zackthepuppy.tictactoe
// KEEP your own "package ..." line here, above the imports

import android.os.Bundle
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}

enum class Screen { MENU, PLAY, LOCAL, CPU, ONLINE, OPTIONS }
enum class Difficulty { EASY, MEDIUM, HARD }

@Composable
fun App() {
    var screen by rememberSaveable { mutableStateOf(Screen.MENU) }
    val context = LocalContext.current
    var settings by remember { mutableStateOf(loadSettings(context)) }
    val goTo: (Screen) -> Unit = { screen = it }

    // The phone's back button goes up one level
    BackHandler(enabled = screen != Screen.MENU) {
        screen = if (screen == Screen.LOCAL || screen == Screen.CPU) Screen.PLAY else Screen.MENU
    }

    val dark = when (settings.theme) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val colors = base.copy(primary = settings.accent.color, onPrimary = Color.White)

    MaterialTheme(colorScheme = colors) {
        Surface(modifier = Modifier.fillMaxSize()) {
            when (screen) {
                Screen.MENU -> MainMenu(goTo)
                Screen.PLAY -> PlayMenu(goTo)
                Screen.LOCAL, Screen.CPU -> Game(
                    vsComputer = screen == Screen.CPU,
                    difficulty = settings.difficulty,
                    playerName = settings.name,
                    onBack = { goTo(Screen.MENU) }
                )
                Screen.ONLINE -> OnlineScreen(settings.name, onBack = { goTo(Screen.MENU) })
                Screen.OPTIONS -> OptionsScreen(settings, {
                    settings = it
                    saveSettings(context, it)
                }, goTo)
            }
        }
    }
}