package com.example.animalogic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

import androidx.compose.ui.platform.LocalContext

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults


import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.text.style.TextAlign

import com.example.animalogic.data.Preferences

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun MainScreen(
    soloPlay: () -> Unit, versusPlay: () -> Unit, stats: () -> Unit, modifier: Modifier = Modifier) {

    // rules popup window, boolean for whether displayed
    var showRules by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8BBD0))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    )  {
        Text(
            text = "Animalogic",
            fontSize = 50.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 80.dp)

        )
        Card(
            modifier = Modifier.padding(top = 80.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Text(
                text = "Select a Playing mode Single-Player or Multi-Player",
                fontSize = 30.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

        }


        Spacer(Modifier.weight(1f))
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = soloPlay, modifier = Modifier.width(220.dp)) {
                Text("Single Player")
            }
            Button(onClick = versusPlay, modifier = Modifier.width(220.dp)) {
                Text("Multi Player")
            }
            Button(onClick = stats, modifier = Modifier.width(220.dp)) {
                Text("View Stats")
            }
            // button for rule popup
            Button(
                onClick = { showRules = true },
                modifier = Modifier.width(220.dp)
            ) {
                Text("Rules")
            }
        }
        Spacer(Modifier.weight(1f))
    }
    // display the rules popup when showRules is true
    if (showRules) {
        AlertDialog(

            // close popup when tapping outside of it
            onDismissRequest = { showRules = false },

            // title of popup
            title = {
                Text("How to Play")
            },

            // display the game rules
            text = {
                Text(
                    text = "Essentially there are only 3 rules to follow:\n\n" +

                            "1. Only the animal “meeple” nearest to the river in each " +
                            "row can go over the bridge (animals are not allowed to " +
                            "shift rows or jump over each other). Also, only one " +
                            "animal meeple can cross the river at a time (to make " +
                            "sure there’s no stampede).\n\n" +

                            "2. The next animal meeple to follow the last animal " +
                            "meeple to cross the river has to be the same species " +
                            "or the same color. For example, a green “Lion” animal " +
                            "meeple could follow any other coloured “Lion” animal " +
                            "meeple, or any green animal meeple.\n\n" +

                            "3. As long as these simple rules are followed, players " +
                            "can take as long as they like to move each animal " +
                            "meeple across the river, one at a time, until " +
                            "everyone is safe.",

                    // enables scrolling for rule window
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            },

            // button to close the popup
            confirmButton = {
                TextButton(
                    onClick = { showRules = false }
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    MainScreen(
        soloPlay = {},
        versusPlay = {},
        stats = {},
    )
}
