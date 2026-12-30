package com.zackthepuppy.tictactoe

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun Game(
    vsComputer: Boolean,
    difficulty: Difficulty = Difficulty.MEDIUM,
    playerName: String = "",
    onBack: () -> Unit
) {
    val xName = playerName.ifBlank { "X" }
    val oName = if (vsComputer) "CPU" else "O"
    val board = rememberSaveable(
        saver = listSaver<SnapshotStateList<String>, String>(
            save = { it.toList() },
            restore = { it.toMutableStateList() }
        )
    ) { mutableStateListOf("", "", "", "", "", "", "", "", "") }
    var xTurn by rememberSaveable { mutableStateOf(true) }

    // Scoreboard
    var xScore by rememberSaveable { mutableStateOf(0) }
    var oScore by rememberSaveable { mutableStateOf(0) }
    var draws by rememberSaveable { mutableStateOf(0) }

    val winLine = findWinningLine(board)
    val winner = winLine?.let { board[it[0]] }
    val isDraw = winner == null && board.none { it == "" }

    // Used by both the player and the computer
    fun play(i: Int) {
        if (board[i] != "" || findWinningLine(board) != null) return
        val mark = if (xTurn) "X" else "O"
        board[i] = mark
        xTurn = !xTurn

        if (findWinningLine(board) != null) {
            if (mark == "X") xScore++ else oScore++
        } else if (board.none { it == "" }) {
            draws++
        }
    }

    fun restart() {
        for (i in 0..8) board[i] = ""
        xTurn = true
    }

    // The computer plays O after a short pause
    LaunchedEffect(xTurn, vsComputer) {
        if (vsComputer && !xTurn && winner == null && !isDraw) {
            delay(500)
            play(computerMove(board, difficulty))
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Tic Tac Toe", fontSize = 32.sp)
        Spacer(Modifier.height(12.dp))
        Text("$xName: $xScore    $oName: $oScore    Draws: $draws", fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))

        val status = when {
            winner != null -> "${if (winner == "X") xName else oName} wins!"
            isDraw -> "It's a draw!"
            else -> "Turn: ${if (xTurn) xName else oName}"
        }
        Text(status, fontSize = 20.sp)
        Spacer(Modifier.height(12.dp))

        for (row in 0..2) {
            Row {
                for (col in 0..2) {
                    val i = row * 3 + col
                    val highlighted = winLine != null && i in winLine
                    Button(
                        onClick = {
                            // Ignore taps while the computer is thinking
                            if (!vsComputer || xTurn) play(i)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (highlighted) Color(0xFF2E7D32)
                            else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.size(100.dp).padding(4.dp)
                    ) {
                        Text(board[i], fontSize = 32.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(onClick = { restart() }) { Text("Restart") }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onBack) { Text("Main Menu") }
    }
}

val winningLines = listOf(
    listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // rows
    listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // columns
    listOf(0, 4, 8), listOf(2, 4, 6)                   // diagonals
)

// Returns the 3 winning cells, or null if nobody has won
fun findWinningLine(b: List<String>): List<Int>? =
    winningLines.find { (x, y, z) -> b[x] != "" && b[x] == b[y] && b[y] == b[z] }

// Easy: random. Medium: win or block. Hard: looks at every possible game.
fun computerMove(b: List<String>, difficulty: Difficulty): Int {
    val free = (0..8).filter { b[it] == "" }
    val test = b.toMutableList()

    if (difficulty == Difficulty.EASY) return free.random()

    if (difficulty == Difficulty.HARD) {
        return free.shuffled().maxBy {
            test[it] = "O"
            val score = -minimax(test, "X")
            test[it] = ""
            score
        }
    }

    for (mark in listOf("O", "X")) {
        for (i in free) {
            test[i] = mark
            val wins = findWinningLine(test) != null
            test[i] = ""
            if (wins) return i
        }
    }
    return if (4 in free) 4 else free.random()
}

// Scores the board for the player whose turn it is: positive is good
fun minimax(b: MutableList<String>, mark: String): Int {
    val free = (0..8).filter { b[it] == "" }
    if (findWinningLine(b) != null) return -(free.size + 1) // the other player just won
    if (free.isEmpty()) return 0

    val other = if (mark == "X") "O" else "X"
    return free.maxOf {
        b[it] = mark
        val score = -minimax(b, other)
        b[it] = ""
        score
    }
}