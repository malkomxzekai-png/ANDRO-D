package com.tetris.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.tetris.game.model.GameState
import com.tetris.game.model.TetrominoColors
import com.tetris.game.model.Tetromino

@Composable
fun GameBoard(
    gameState: GameState,
    ghostPiece: Tetromino,
    modifier: Modifier = Modifier
) {
    val board = gameState.board

    Box(
        modifier = modifier
            .aspectRatio(board.width.toFloat() / board.height.toFloat())
            .border(2.dp, Color(0xFF0F3460), RoundedCornerShape(4.dp))
            .background(Color(0xFF0A0A1A), RoundedCornerShape(4.dp))
            .padding(2.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellWidth = size.width / board.width
            val cellHeight = size.height / board.height

            // Draw grid lines
            drawGrid(cellWidth, cellHeight, board.width, board.height)

            // Draw placed cells on the board
            for (row in 0 until board.height) {
                for (col in 0 until board.width) {
                    val color = board.cells[row][col]
                    if (color != null) {
                        drawCell(col, row, cellWidth, cellHeight, color)
                    }
                }
            }

            // Draw ghost piece
            val ghostColor = TetrominoColors.getColor(ghostPiece.shape).copy(alpha = 0.2f)
            ghostPiece.getCells().forEach { pos ->
                if (pos.row in 0 until board.height && pos.col in 0 until board.width) {
                    drawCell(pos.col, pos.row, cellWidth, cellHeight, ghostColor)
                }
            }

            // Draw current piece
            val pieceColor = TetrominoColors.getColor(gameState.currentPiece.shape)
            gameState.currentPiece.getCells().forEach { pos ->
                if (pos.row in 0 until board.height && pos.col in 0 until board.width) {
                    drawCell(pos.col, pos.row, cellWidth, cellHeight, pieceColor)
                }
            }
        }
    }
}

private fun DrawScope.drawGrid(cellWidth: Float, cellHeight: Float, cols: Int, rows: Int) {
    val gridColor = Color(0xFF1A1A3A)
    for (i in 0..cols) {
        drawLine(
            color = gridColor,
            start = Offset(i * cellWidth, 0f),
            end = Offset(i * cellWidth, size.height),
            strokeWidth = 1f
        )
    }
    for (i in 0..rows) {
        drawLine(
            color = gridColor,
            start = Offset(0f, i * cellHeight),
            end = Offset(size.width, i * cellHeight),
            strokeWidth = 1f
        )
    }
}

private fun DrawScope.drawCell(
    col: Int,
    row: Int,
    cellWidth: Float,
    cellHeight: Float,
    color: Color
) {
    val padding = 1f
    val x = col * cellWidth + padding
    val y = row * cellHeight + padding
    val w = cellWidth - 2 * padding
    val h = cellHeight - 2 * padding

    // Main fill
    drawRect(
        color = color,
        topLeft = Offset(x, y),
        size = Size(w, h)
    )

    // Highlight (lighter top-left)
    drawRect(
        color = Color.White.copy(alpha = 0.3f),
        topLeft = Offset(x, y),
        size = Size(w, h * 0.15f)
    )
    drawRect(
        color = Color.White.copy(alpha = 0.15f),
        topLeft = Offset(x, y),
        size = Size(w * 0.15f, h)
    )

    // Border
    drawRect(
        color = color.copy(alpha = 0.5f),
        topLeft = Offset(x, y),
        size = Size(w, h),
        style = Stroke(width = 1f)
    )
}

@Composable
fun NextPiecePreview(
    piece: Tetromino,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .border(2.dp, Color(0xFF0F3460), RoundedCornerShape(4.dp))
            .background(Color(0xFF0A0A1A), RoundedCornerShape(4.dp))
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val previewSize = 4
            val cellSize = minOf(size.width, size.height) / previewSize
            val color = TetrominoColors.getColor(piece.shape)
            val pattern = Tetromino.getRotationPattern(piece.shape, 0)

            // Center the piece in the preview
            val minRow = pattern.minOf { it.row }
            val maxRow = pattern.maxOf { it.row }
            val minCol = pattern.minOf { it.col }
            val maxCol = pattern.maxOf { it.col }
            val pieceHeight = maxRow - minRow + 1
            val pieceWidth = maxCol - minCol + 1
            val offsetRow = (previewSize - pieceHeight) / 2f - minRow
            val offsetCol = (previewSize - pieceWidth) / 2f - minCol

            pattern.forEach { pos ->
                val col = pos.col + offsetCol.toInt()
                val row = pos.row + offsetRow.toInt()
                val padding = 1f
                val x = col * cellSize + padding
                val y = row * cellSize + padding
                val w = cellSize - 2 * padding
                val h = cellSize - 2 * padding

                drawRect(
                    color = color,
                    topLeft = Offset(x, y),
                    size = Size(w, h)
                )
                drawRect(
                    color = Color.White.copy(alpha = 0.3f),
                    topLeft = Offset(x, y),
                    size = Size(w, h * 0.15f)
                )
                drawRect(
                    color = color.copy(alpha = 0.5f),
                    topLeft = Offset(x, y),
                    size = Size(w, h),
                    style = Stroke(width = 1f)
                )
            }
        }
    }
}
