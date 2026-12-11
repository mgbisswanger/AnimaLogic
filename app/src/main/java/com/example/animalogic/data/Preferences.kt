package com.example.animalogic.data

import android.content.Context
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.core.content.edit
import kotlin.random.Random

class Preferences(context: Context) {
    private val sp = context.getSharedPreferences("AnimaLogic", Context.MODE_PRIVATE)


    // randomly generated username from scope
    val username: String = sp.getString("username", null) ?: run {
        val adjectives = listOf("Fast", "Smart", "Brave", "Happy")
        val animals = listOf("Hippo", "Giraffe", "Camel", "Lion")
        val name = "${adjectives.random()}${animals.random()}${Random.nextInt(100, 1000)}"
        sp.edit { putString("username", name) }
        name
    }


    // total coins earned in the game
    var totalCoins by mutableIntStateOf(sp.getInt("coins", 0))
        private set

    // single player puzzle completions
    var completed by mutableIntStateOf(sp.getInt("completed", 0))
        private set

    // used to display bluetooth wins
    var wins by mutableIntStateOf(sp.getInt("wins", 0))
        private set

    // call when puzzle is solved, deals coin to player
    fun completePuzzle(): Int {
        completed += 1
        totalCoins += COINSPERWIN
        save()
        return COINSPERWIN
    }

    // call when spending hint, subtracts coin if valid
    fun spendCoins(amount: Int): Boolean {
        if (totalCoins < amount) return false
        totalCoins -= amount
        save()
        return true
    }
    private fun save() {
        sp.edit {
            putInt("coins", totalCoins)
                .putInt("wins", wins)
                .putInt("completed", completed)
        }
    }

    fun addWin() {
        wins += 1
        save()
    }

    // seed of the last solo puzzle, null if nothing has been saved yet
    val savedSeed: Long?
        get() =
            if (sp.contains("savedSeed"))
                sp.getLong("savedSeed", 0L)
            else null

    // place ids removed so far in the saved puzzle
    val savedRemoved: List<Int>
        get() = sp.getString("savedRemoved", "").orEmpty()
            .split(",")
            .filter { part -> part.isNotEmpty() }
            .map { part -> part.toInt() }

    // store the current solo puzzle so it can be resumed after leaving the screen
    fun savePuzzle(seed: Long, removed: List<Int>) {
        sp.edit {
            putLong("savedSeed", seed)
            putString("savedRemoved", removed.joinToString(","))
        }
    }

    // forget the saved puzzle once its solved
    fun clearPuzzle() {
        sp.edit {
            remove("savedSeed")
            remove("savedRemoved")
        }
    }
    companion object {
        const val COINSPERWIN = 10
        const val HINTCOST = 5
    }
}