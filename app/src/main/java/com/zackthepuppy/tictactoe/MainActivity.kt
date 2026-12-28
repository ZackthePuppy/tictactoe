package com.zackthepuppy.tictactoe
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) { Game() }
            }
        }
    }
}

@Composable
fun Game() {
    val board = List(9) { "" }   // 9 empty cells

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Tic Tac Toe", fontSize = 32.sp)
        Spacer(Modifier.height(24.dp))

        for (row in 0..2) {
            Row {
                for (col in 0..2) {
                    Button(
                        onClick = { },
                        modifier = Modifier.size(100.dp).padding(4.dp)
                    ) {
                        Text(board[row * 3 + col], fontSize = 32.sp)
                    }
                }
            }
        }
    }
}