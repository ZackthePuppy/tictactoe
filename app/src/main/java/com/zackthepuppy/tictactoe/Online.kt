package com.zackthepuppy.tictactoe

// KEEP your own "package ..." line here, above the imports

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

private const val EMPTY = "---------"

data class Room(
    val board: String, val turn: String,
    val xName: String, val oName: String,
    val xHere: Boolean, val oHere: Boolean
)

private fun DataSnapshot.text(key: String) = child(key).getValue(String::class.java) ?: ""
private fun MutableData.text(key: String) = child(key).getValue(String::class.java) ?: ""
private fun roomRef(code: String) = FirebaseDatabase.getInstance().getReference("rooms/$code")

// A transaction changes data safely when two phones write at once
private fun DatabaseReference.change(
    edit: (MutableData) -> Boolean,
    done: (error: String?, data: DataSnapshot?) -> Unit = { _, _ -> }
) {
    runTransaction(object : Transaction.Handler {
        override fun doTransaction(data: MutableData): Transaction.Result =
            if (edit(data)) Transaction.success(data) else Transaction.abort()

        override fun onComplete(e: DatabaseError?, ok: Boolean, snap: DataSnapshot?) {
            done(e?.message ?: if (ok) null else "Not possible", snap)
        }
    })
}

@Composable
fun OnlineScreen(playerName: String, onBack: () -> Unit) {
    var code by rememberSaveable { mutableStateOf("") }
    var mark by rememberSaveable { mutableStateOf("") }
    var typed by rememberSaveable { mutableStateOf("") }
    var message by remember { mutableStateOf("Connecting...") }
    var ready by remember { mutableStateOf(false) }
    val name = playerName.ifBlank { "Player" }

    LaunchedEffect(Unit) {
        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser != null) {
            ready = true
            message = ""
        } else {
            auth.signInAnonymously()
                .addOnSuccessListener { ready = true; message = "" }
                .addOnFailureListener { message = "Sign-in failed: ${it.message}" }
        }
    }

    fun create() {
        val newCode = (1..5).map { "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".random() }.joinToString("")
        message = "Creating room..."
        roomRef(newCode).change({ d ->
            if (d.value != null) false else {
                d.child("board").value = EMPTY
                d.child("turn").value = "X"
                d.child("xName").value = name
                true
            }
        }) { error, _ ->
            if (error == null) { mark = "X"; code = newCode; message = "" }
            else message = error
        }
    }

    fun join() {
        val wanted = typed
        message = "Joining..."
        var joined = false
        roomRef(wanted).change({ d ->
            joined = false
            when {
                d.value == null -> true // not loaded yet, or no such room
                d.text("oName") != "" -> false
                else -> { d.child("oName").value = name; joined = true; true }
            }
        }) { error, _ ->
            if (error == null && joined) { mark = "O"; code = wanted; message = "" }
            else message = "Room not found or full. ${error ?: ""}"
        }
    }

    if (code == "") {
        MenuLayout("Multiplayer") {
            MenuButton("Create room", enabled = ready) { create() }
            OutlinedTextField(
                value = typed,
                onValueChange = { typed = it.uppercase().trim().take(5) },
                label = { Text("Room code") },
                singleLine = true
            )
            MenuButton("Join room", enabled = ready && typed.length == 5) { join() }
            if (message != "") Text(message)
            MenuButton("Back") { onBack() }
        }
    } else {
        OnlineGame(code, mark, onBack)
    }
}

@Composable
private fun OnlineGame(code: String, mark: String, onBack: () -> Unit) {
    var room by remember { mutableStateOf<Room?>(null) }
    var error by remember { mutableStateOf("") }

    // Listen for changes while this screen is open
    DisposableEffect(code) {
        val ref = roomRef(code)
        val here = ref.child(if (mark == "X") "xHere" else "oHere")
        val connected = FirebaseDatabase.getInstance().getReference(".info/connected")

        val roomListener = object : ValueEventListener {
            override fun onDataChange(s: DataSnapshot) {
                room = Room(
                    s.text("board").ifEmpty { EMPTY }, s.text("turn"),
                    s.text("xName"), s.text("oName"),
                    s.child("xHere").value == true, s.child("oHere").value == true
                )
            }
            override fun onCancelled(e: DatabaseError) { error = e.message }
        }
        val presence = object : ValueEventListener {
            override fun onDataChange(s: DataSnapshot) {
                if (s.value == true) {
                    here.onDisconnect().setValue(false)
                    here.setValue(true)
                }
            }
            override fun onCancelled(e: DatabaseError) {}
        }
        ref.addValueEventListener(roomListener)
        connected.addValueEventListener(presence)

        onDispose {
            ref.removeEventListener(roomListener)
            connected.removeEventListener(presence)
            here.setValue(false)
        }
    }

    val r = room
    if (r == null) {
        MenuLayout("Loading...") {
            Text(error)
            MenuButton("Main Menu") { onBack() }
        }
        return
    }

    val cells = r.board.map { if (it == '-') "" else it.toString() }
    val line = findWinningLine(cells)
    val over = line != null || cells.none { it == "" }
    val otherHere = if (mark == "X") r.oHere else r.xHere
    fun nameOf(m: String) = if (m == "X") r.xName else r.oName

    val status = when {
        error != "" -> error
        r.oName == "" -> "Share this code with your friend"
        line != null -> "${nameOf(cells[line[0]])} wins!"
        over -> "It's a draw!"
        !otherHere -> "Your friend is disconnected"
        r.turn == mark -> "Your turn ($mark)"
        else -> "Waiting for ${nameOf(r.turn)}..."
    }

    fun tap(i: Int) {
        roomRef(code).change({ d ->
            val board = d.text("board")
            val current = board.map { if (it == '-') "" else it.toString() }
            when {
                d.value == null -> true
                d.text("turn") != mark || d.text("oName") == "" -> false
                board[i] != '-' || findWinningLine(current) != null -> false
                else -> {
                    d.child("board").value = board.substring(0, i) + mark + board.substring(i + 1)
                    d.child("turn").value = if (mark == "X") "O" else "X"
                    true
                }
            }
        })
    }

    MenuLayout("Room $code") {
        Text("${r.xName} (X) vs ${r.oName.ifEmpty { "..." }} (O)")
        Text(status, fontSize = 20.sp)
        Column {
            for (row in 0..2) {
                Row {
                    for (col in 0..2) {
                        val i = row * 3 + col
                        Button(
                            onClick = { tap(i) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (line != null && i in line) {
                                    MaterialTheme.colorScheme.tertiary
                                } else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.size(100.dp).padding(4.dp)
                        ) { Text(cells[i], fontSize = 32.sp) }
                    }
                }
            }
        }
        if (over) {
            MenuButton("Play again") {
                roomRef(code).updateChildren(mapOf("board" to EMPTY, "turn" to "X"))
            }
        }
        MenuButton("Main Menu") { onBack() }
    }
}