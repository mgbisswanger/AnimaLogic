package com.example.animalogic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.animalogic.data.Preferences
import com.example.animalogic.game.GameState
import com.example.animalogic.game.PuzzleFactory
import kotlin.random.Random
import androidx.compose.runtime.LaunchedEffect

@Composable
fun PuzzleScreen(prefs: Preferences, onBack: () -> Unit) {
    var showNewGameDialog by rememberSaveable {mutableStateOf(false)}
//    var seed by rememberSaveable { mutableLongStateOf(Random.nextLong()) }
    // start from the saved puzzle's seed if there is one, otherwise a new random puzzle
    var seed by rememberSaveable {
        mutableLongStateOf(prefs.savedSeed ?: Random.nextLong()) }

    val game = rememberSaveable(seed,
        saver = listSaver(
            save = { state -> state.removed },   // keep only the removed piece ids
            restore = { removedIds -> GameState(PuzzleFactory.generate(seed),
                                                removedIds) }
        )
    ) {
        // load saved moves only if this is the saved puzzle
        val saved = if (seed == prefs.savedSeed) prefs.savedRemoved else emptyList()
        GameState(PuzzleFactory.generate(seed), saved)
    }

    // show the resume/restart popup only when a half-finished puzzle was loaded
    var askResume by rememberSaveable {
        mutableStateOf(game.removed.isNotEmpty() && !game.isComplete) }

    // auto-save after every move, undo or reset and clear the save once it's solved
    LaunchedEffect(seed, game.removed) {
        if (game.isComplete)
            prefs.clearPuzzle()
        else
            prefs.savePuzzle(seed, game.removed)
    }

    var hints by rememberSaveable(seed) { mutableStateOf<Pair<Int, Int>?>(null) }
    var message by rememberSaveable(seed) { mutableStateOf("") }
    var earnedCoins by rememberSaveable(seed) { mutableStateOf<Int?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Coins: ${prefs.totalCoins}")
        }
        BoardView(game, hints) { r, c ->
            if ( earnedCoins != null) return@BoardView
            hints = null
            when (val result = game.tryRemove(r, c)) {
                is GameState.MoveResult.Invalid -> message = result.reason
                    GameState.MoveResult.Ok -> {
                        message = ""
                        if (game.isComplete) earnedCoins = prefs.completePuzzle() // checks if puzzle is complete and gives coins
                    }
            }
        }

        Text(message, color = Color(0xFFC62828), modifier = Modifier.padding(horizontal = 8.dp))
        RemovedStrip(game) // shows removed pieces, FR-09

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { hints = null; message = ""; game.undo() }) { Text("Undo") }
            OutlinedButton(onClick = { hints = null; message = ""; game.reset() }) { Text("Reset") }
            Button(onClick = {
                if (hints == null) {
                    val hint = game.hint()
                    when {
                        prefs.totalCoins < Preferences.HINTCOST ->
                            message = "A hint costs ${Preferences.HINTCOST} coins. Solve puzzles to earn more!"
                        hint == null ->
                            message = "No safe move from here. Try Undo."
                        else -> {
                            prefs.spendCoins(Preferences.HINTCOST)   // charged only when a hint is shown, FR-13
                            hints = hint
                            message = ""
                        }
                    }
                }

            }) { Text("Hint (${Preferences.HINTCOST} coins)") }

            // alerts for solving puzzle
            earnedCoins?.let { coins ->
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text("Solved!") },
                    text = { Text("You earned $coins coins.") },
                    confirmButton = {
                        TextButton(onClick = { seed = Random.nextLong() }) { Text("Next puzzle") }
                    },
                    dismissButton = { TextButton(onClick = onBack) { Text("Main menu") } }
                )
            }
        }
        if (showNewGameDialog) {
            AlertDialog(
                onDismissRequest = {showNewGameDialog = false},
                title = { Text("New Game") },
                text = { Text("Are you sure you want to start a new game. Your current work will be lost.") },
                confirmButton = {
                    TextButton(onClick = { seed = Random.nextLong(); showNewGameDialog = false }) { Text("New Game") }
                },
                dismissButton = { TextButton(onClick = {showNewGameDialog = false}) { Text("Keep Playing") } }
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton (
                onClick = { showNewGameDialog = true }
            ) { Text("New Game")}
            OutlinedButton(onClick = onBack) {
                Text("Main Menu")
            }
        }

    }

    // asks whether to continue the saved puzzle or start it over
    if (askResume) {
        AlertDialog(
            onDismissRequest = {},   // must pick an option
            title = { Text("Puzzle in progress") },
            text = { Text("Do you want to resume your last puzzle or restart it?") },
            confirmButton = {
                TextButton(onClick = { askResume = false }) { Text("Resume") }
            },
            dismissButton = {
                // clears all moves on the same puzzle (auto-save picks this up)
                TextButton(onClick = { game.reset(); askResume = false }) { Text("Restart") }
            }
        )
    }
}