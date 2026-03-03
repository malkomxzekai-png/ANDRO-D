package com.tetris.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tetris.game.model.GameAction
import com.tetris.game.viewmodel.TetrisViewModel
import kotlinx.coroutines.delay

@Composable
fun GameScreen(viewModel: TetrisViewModel) {
    val gameState by viewModel.gameState.collectAsState()

    // Game loop
    LaunchedEffect(gameState.isGameOver, gameState.isPaused, gameState.level) {
        while (!gameState.isGameOver && !gameState.isPaused) {
            delay(gameState.dropInterval)
            viewModel.tick()
        }
    }

    val ghostPiece = remember(gameState.currentPiece, gameState.board) {
        viewModel.getGhostPosition()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1A2E))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            Text(
                text = "TETRIS",
                color = Color(0xFF00F0F0),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 8.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Game area: board + side panel
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Top
            ) {
                // Game Board
                GameBoard(
                    gameState = gameState,
                    ghostPiece = ghostPiece,
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(0.65f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Side panel: score, level, next piece
                Column(
                    modifier = Modifier
                        .weight(0.35f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    InfoBox(label = "SCORE", value = gameState.score.toString())
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoBox(label = "LEVEL", value = gameState.level.toString())
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoBox(label = "LINES", value = gameState.linesCleared.toString())
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "NEXT",
                        color = Color(0xFF8888AA),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    NextPiecePreview(
                        piece = gameState.nextPiece,
                        modifier = Modifier.width(80.dp)
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    // Pause button
                    ActionButton(
                        text = if (gameState.isPaused) "RESUME" else "PAUSE",
                        color = Color(0xFFA000F0),
                        onClick = { viewModel.onAction(GameAction.TogglePause) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Controls
            GameControls(
                onAction = { viewModel.onAction(it) },
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Game Over overlay
        if (gameState.isGameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "GAME OVER",
                        color = Color(0xFFF00000),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Score: ${gameState.score}",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    ActionButton(
                        text = "PLAY AGAIN",
                        color = Color(0xFF00F0F0),
                        onClick = { viewModel.onAction(GameAction.Restart) }
                    )
                }
            }
        }

        // Paused overlay
        if (gameState.isPaused && !gameState.isGameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "PAUSED",
                    color = Color(0xFF00F0F0),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun InfoBox(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF0F3460), RoundedCornerShape(4.dp))
            .background(Color(0xFF0A0A1A), RoundedCornerShape(4.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = Color(0xFF8888AA),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun ActionButton(
    text: String,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.2f))
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(horizontal = 24.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )
    }
}
