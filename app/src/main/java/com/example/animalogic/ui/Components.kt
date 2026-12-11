package com.example.animalogic.ui

import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.animalogic.game.GameState
import com.example.animalogic.game.Piece
import com.example.animalogic.game.PieceColor
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.example.animalogic.R
import com.example.animalogic.game.Animal

// piece tile for board, shows animal image and colorblind accessibility shape
@Composable
fun PieceTile(
    piece: Piece,
    size: Dp,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    val animalImage = when (piece.animal) {
        Animal.HIPPO -> R.drawable.animal_hippo
        Animal.GIRAFFE -> R.drawable.animal_giraffe
        Animal.CAMEL -> R.drawable.animal_camel
        Animal.LION -> R.drawable.animal_lion
    }

    val border = if (highlighted)
        BorderStroke(4.dp, Color.Black)
    else
        BorderStroke(2.dp, Color.Black)

    Box(
        modifier = modifier
            .size(size)
            .background(piece.color.color)
            .border(border)
            .semantics {
                contentDescription = piece.description +
                        if (highlighted) " (highlighted)" else ""
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = animalImage),
                contentDescription = null,
                modifier = Modifier.size((size.value * .62f).dp)
            )

            Text(
                piece.color.symbol,
                color = Color.Black,
                fontSize = (size.value * .26f).sp,
                lineHeight = (size.value * .30f).sp,
                modifier = Modifier.clearAndSetSemantics { }
            )
        }
    }
}
// 4x4 board holds the pieces and is clickable, shows colored and empty tiles, FR-05
@Composable
fun BoardView(game: GameState, hintCell: Pair<Int, Int>?, onCellTap: (row: Int, col: Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (row in game.rows.indices) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (col in game.rows[row].indices) {
                    val piece = game.pieceAt(row, col)
                    if (piece != null) {
                        PieceTile(
                            piece = piece,
                            size = 72.dp,
                            highlighted = hintCell == (row to col),
                            modifier = Modifier.clickable(onClick = { onCellTap(row, col) })
                        )
                    } else {
                        Box(modifier = Modifier.size(70.dp).background(Color.LightGray))
                    }
                }
            }
        }
    }
}


// used to display the removed pieces below board in order of removal, doesn't look to good
// was requested in FR9
@Composable
fun RemovedStrip(game: GameState) {
    Column {
        Text("Removed (${game.removed.size}/16)", style = MaterialTheme.typography.labelLarge)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.clickable {game.undo()}
        ) {
            game.removed.forEach { PieceTile(Piece(it), 36.dp) }
        }
    }
}