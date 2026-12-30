package com.zackthepuppy.tictactoe

import android.app.Activity
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MainMenu(goTo: (Screen) -> Unit) {
    val activity = LocalContext.current as? Activity

    MenuLayout("Tic Tac Toe") {
        MenuButton("Play") { goTo(Screen.PLAY) }
        MenuButton("Options") { goTo(Screen.OPTIONS) }
        MenuButton("Quit") { activity?.finish() }
    }
}

@Composable
fun PlayMenu(goTo: (Screen) -> Unit) {
    MenuLayout("Play") {
        MenuButton("Local (2 players)") { goTo(Screen.LOCAL) }
        MenuButton("vs CPU") { goTo(Screen.CPU) }
        MenuButton("Multiplayer (coming soon)", enabled = false) { }
        MenuButton("Back") { goTo(Screen.MENU) }
    }
}

@Composable
fun OptionsScreen(
    settings: Settings,
    onChange: (Settings) -> Unit,
    goTo: (Screen) -> Unit
) {
    MenuLayout("Options") {
        OutlinedTextField(
            value = settings.name,
            onValueChange = { onChange(settings.copy(name = it.take(12))) },
            label = { Text("Your name") },
            singleLine = true
        )
        Choices("Color", Accent.entries, settings.accent) { onChange(settings.copy(accent = it)) }
        Choices("Theme", ThemeMode.entries, settings.theme) { onChange(settings.copy(theme = it)) }
        Choices("CPU difficulty", Difficulty.entries, settings.difficulty) {
            onChange(settings.copy(difficulty = it))
        }
        MenuButton("Back") { goTo(Screen.MENU) }
    }
}

// A titled group of buttons for picking one value of an enum
@Composable
fun <T : Enum<T>> Choices(title: String, options: List<T>, selected: T, onPick: (T) -> Unit) {
    Text(title)
    for (option in options) {
        val label = option.name.lowercase().replaceFirstChar { it.uppercase() }
        MenuButton(if (option == selected) "✓ $label" else label) { onPick(option) }
    }
}

// Reusable pieces, like Blade components
@Composable
fun MenuLayout(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, fontSize = 32.sp)
        content()
    }
}

@Composable
fun MenuButton(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.width(260.dp)) {
        Text(label)
    }
}