package com.example.juego.presentation

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.juego.R
import com.example.juego.presentation.theme.JuegoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JuegoTheme {
                GameApp()
            }
        }
    }
}

@Composable
fun GameApp() {
    var gameStarted by remember { mutableStateOf(false) }
    var gridSize by remember { mutableStateOf(3) }

    if (!gameStarted) {
        SelectionScreen { selectedSize ->
            gridSize = selectedSize
            gameStarted = true
        }
    } else {
        PuzzleGame(gridSize) {
            gameStarted = false
        }
    }
}

@Composable
fun SelectionScreen(onStart: (Int) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFEBEE), Color(0xFFF8BBD0))
                )
            )
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🧩 Puzzle",
                fontSize = 28.sp,
                color = Color(0xFF880E4F),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Text(
                text = "Selecciona el número de piezas",
                fontSize = 10.sp,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            listOf(3, 4,5).forEach { size ->
                Button(
                    onClick = { onStart(size) },
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .width(100.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC0CB))
                ) {
                    Text(text = "${size} x $size", color = Color.Black, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun PuzzleGame(gridSize: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val originalBitmap = remember {
        BitmapFactory.decodeResource(context.resources, R.drawable.puzzle_image)
    }

    var puzzleState by remember { mutableStateOf(createPuzzleState(originalBitmap, gridSize)) }
    var moves by remember { mutableStateOf(0) }
    var gameCompleted by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }

    fun restartGame() {
        puzzleState = createPuzzleState(originalBitmap, gridSize)
        moves = 0
        gameCompleted = false
        showDialog = false
    }

    fun movePiece(x: Int, y: Int) {
        if (gameCompleted) return

        val emptyPositions = puzzleState.emptyPositions
        val target = emptyPositions.firstOrNull { (ex, ey) ->
            (x == ex && kotlin.math.abs(y - ey) == 1) || (y == ey && kotlin.math.abs(x - ex) == 1)
        } ?: return

        val newPieces = puzzleState.pieces.copyOf()
        val clickedIndex = y * gridSize + x
        val emptyIndex = target.second * gridSize + target.first

        newPieces[emptyIndex] = newPieces[clickedIndex]
        newPieces[clickedIndex] = null

        val newEmptyPos = emptyPositions.toMutableList().apply {
            remove(target)
            add(x to y)
        }

        puzzleState = puzzleState.copy(
            pieces = newPieces,
            emptyPositions = newEmptyPos
        )
        moves++

        if (isPuzzleComplete(newPieces, originalBitmap, gridSize)) {
            gameCompleted = true
            showDialog = true
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            "Movimientos: $moves",
            color = Color.White,
            fontSize = 18.sp,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .aspectRatio(1f)
        ) {
            for (y in 0 until gridSize) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    for (x in 0 until gridSize) {
                        val piece = puzzleState.pieces[y * gridSize + x]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .pointerInput(Unit) {
                                    detectTapGestures { movePiece(x, y) }
                                }
                        ) {
                            if (piece != null) {
                                Image(
                                    bitmap = piece.asImageBitmap(),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Spacer(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.DarkGray)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Botón pequeño "Volver"
        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC0CB)),
            modifier = Modifier
                .defaultMinSize(minWidth = 10.dp, minHeight = 10.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            Text("Volver", fontSize = 10.sp, color = Color.Black)
        }
    }

    // Diálogo de felicitación con texto centrado y sin recorte
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(30.dp)
                )
            },
            title = {
                Text(
                    "¡Felicidades!",
                    fontSize = 18.sp,
                    color = Color(0xFF4CAF50),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "🎉 Completaste el rompecabezas en $moves movimientos. ¡Muy bien hecho!",
                    fontSize = 14.sp,
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(horizontal = 24.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = { restartGame() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF81C784)),
                    modifier = Modifier.defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                ) {
                    Text("Jugar otra vez", fontSize = 13.sp)
                }
            },
            containerColor = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 5.dp)
        )
    }
}


data class PuzzleState(
    val pieces: Array<Bitmap?>,
    val emptyPositions: List<Pair<Int, Int>>
)

fun createPuzzleState(originalBitmap: Bitmap, gridSize: Int): PuzzleState {
    val pieceWidth = originalBitmap.width / gridSize
    val pieceHeight = originalBitmap.height / gridSize
    val pieces = mutableListOf<Bitmap?>()

    for (y in 0 until gridSize) {
        for (x in 0 until gridSize) {
            if ((x == gridSize - 1 && y == gridSize - 1) || (x == gridSize - 2 && y == gridSize - 1)) {
                pieces.add(null)
            } else {
                val rect = Rect(
                    x * pieceWidth,
                    y * pieceHeight,
                    (x + 1) * pieceWidth,
                    (y + 1) * pieceHeight
                )
                pieces.add(Bitmap.createBitmap(originalBitmap, rect.left, rect.top, rect.width(), rect.height()))
            }
        }
    }

    pieces.subList(0, pieces.size - 2).shuffle()
    val emptyPositions = pieces.mapIndexedNotNull { i, p ->
        if (p == null) i % gridSize to i / gridSize else null
    }

    return PuzzleState(pieces.toTypedArray(), emptyPositions)
}

fun isPuzzleComplete(pieces: Array<Bitmap?>, originalBitmap: Bitmap, gridSize: Int): Boolean {
    val pieceWidth = originalBitmap.width / gridSize
    val pieceHeight = originalBitmap.height / gridSize

    for (i in 0 until pieces.size - 2) {
        val x = i % gridSize
        val y = i / gridSize
        val piece = pieces[i] ?: return false

        val rect = Rect(
            x * pieceWidth,
            y * pieceHeight,
            (x + 1) * pieceWidth,
            (y + 1) * pieceHeight
        )

        val correctPiece = Bitmap.createBitmap(originalBitmap, rect.left, rect.top, rect.width(), rect.height())
        if (!piece.sameAs(correctPiece)) return false
    }
    return pieces.takeLast(2).all { it == null }
}
