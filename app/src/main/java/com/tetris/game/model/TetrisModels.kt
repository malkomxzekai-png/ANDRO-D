package com.tetris.game.model

import androidx.compose.ui.graphics.Color

/**
 * Represents a position on the game board.
 */
data class Position(val row: Int, val col: Int)

/**
 * The seven standard Tetromino shapes.
 */
enum class TetrominoShape {
    I, O, T, S, Z, J, L
}

/**
 * Colors for each tetromino type.
 */
object TetrominoColors {
    val colors: Map<TetrominoShape, Color> = mapOf(
        TetrominoShape.I to Color(0xFF00F0F0), // Cyan
        TetrominoShape.O to Color(0xFFF0F000), // Yellow
        TetrominoShape.T to Color(0xFFA000F0), // Purple
        TetrominoShape.S to Color(0xFF00F000), // Green
        TetrominoShape.Z to Color(0xFFF00000), // Red
        TetrominoShape.J to Color(0xFF0000F0), // Blue
        TetrominoShape.L to Color(0xFFF0A000), // Orange
    )

    fun getColor(shape: TetrominoShape): Color = colors[shape] ?: Color.White
}

/**
 * Represents a Tetromino piece with its shape, rotation state, and position.
 */
data class Tetromino(
    val shape: TetrominoShape,
    val rotation: Int = 0,
    val position: Position = Position(0, 3)
) {
    /**
     * Returns the cells occupied by this tetromino relative to its position.
     */
    fun getCells(): List<Position> {
        val basePattern = getRotationPattern(shape, rotation)
        return basePattern.map { Position(position.row + it.row, position.col + it.col) }
    }

    companion object {
        /**
         * Gets the cell pattern for a given shape and rotation.
         * Rotation is 0-3 representing 0, 90, 180, 270 degrees.
         */
        fun getRotationPattern(shape: TetrominoShape, rotation: Int): List<Position> {
            val patterns = when (shape) {
                TetrominoShape.I -> listOf(
                    listOf(Position(0, 0), Position(0, 1), Position(0, 2), Position(0, 3)),
                    listOf(Position(0, 2), Position(1, 2), Position(2, 2), Position(3, 2)),
                    listOf(Position(2, 0), Position(2, 1), Position(2, 2), Position(2, 3)),
                    listOf(Position(0, 1), Position(1, 1), Position(2, 1), Position(3, 1)),
                )
                TetrominoShape.O -> listOf(
                    listOf(Position(0, 0), Position(0, 1), Position(1, 0), Position(1, 1)),
                    listOf(Position(0, 0), Position(0, 1), Position(1, 0), Position(1, 1)),
                    listOf(Position(0, 0), Position(0, 1), Position(1, 0), Position(1, 1)),
                    listOf(Position(0, 0), Position(0, 1), Position(1, 0), Position(1, 1)),
                )
                TetrominoShape.T -> listOf(
                    listOf(Position(0, 1), Position(1, 0), Position(1, 1), Position(1, 2)),
                    listOf(Position(0, 1), Position(1, 1), Position(1, 2), Position(2, 1)),
                    listOf(Position(1, 0), Position(1, 1), Position(1, 2), Position(2, 1)),
                    listOf(Position(0, 1), Position(1, 0), Position(1, 1), Position(2, 1)),
                )
                TetrominoShape.S -> listOf(
                    listOf(Position(0, 1), Position(0, 2), Position(1, 0), Position(1, 1)),
                    listOf(Position(0, 0), Position(1, 0), Position(1, 1), Position(2, 1)),
                    listOf(Position(1, 1), Position(1, 2), Position(2, 0), Position(2, 1)),
                    listOf(Position(0, 0), Position(1, 0), Position(1, 1), Position(2, 1)),
                )
                TetrominoShape.Z -> listOf(
                    listOf(Position(0, 0), Position(0, 1), Position(1, 1), Position(1, 2)),
                    listOf(Position(0, 2), Position(1, 1), Position(1, 2), Position(2, 1)),
                    listOf(Position(1, 0), Position(1, 1), Position(2, 1), Position(2, 2)),
                    listOf(Position(0, 1), Position(1, 0), Position(1, 1), Position(2, 0)),
                )
                TetrominoShape.J -> listOf(
                    listOf(Position(0, 0), Position(1, 0), Position(1, 1), Position(1, 2)),
                    listOf(Position(0, 1), Position(0, 2), Position(1, 1), Position(2, 1)),
                    listOf(Position(1, 0), Position(1, 1), Position(1, 2), Position(2, 2)),
                    listOf(Position(0, 1), Position(1, 1), Position(2, 0), Position(2, 1)),
                )
                TetrominoShape.L -> listOf(
                    listOf(Position(0, 2), Position(1, 0), Position(1, 1), Position(1, 2)),
                    listOf(Position(0, 1), Position(1, 1), Position(2, 1), Position(2, 2)),
                    listOf(Position(1, 0), Position(1, 1), Position(1, 2), Position(2, 0)),
                    listOf(Position(0, 0), Position(0, 1), Position(1, 1), Position(2, 1)),
                )
            }
            return patterns[rotation % 4]
        }

        fun random(): Tetromino {
            val shape = TetrominoShape.entries.random()
            return Tetromino(shape = shape, rotation = 0, position = Position(0, 3))
        }
    }
}

/**
 * Represents the game board state.
 */
data class Board(
    val width: Int = 10,
    val height: Int = 20,
    val cells: Array<Array<Color?>> = Array(height) { Array<Color?>(width) { null } }
) {
    /**
     * Check if a tetromino can be placed at its current position.
     */
    fun isValidPosition(tetromino: Tetromino): Boolean {
        return tetromino.getCells().all { pos ->
            pos.row in 0 until height &&
                pos.col in 0 until width &&
                cells[pos.row][pos.col] == null
        }
    }

    /**
     * Place a tetromino on the board permanently.
     */
    fun placeTetromino(tetromino: Tetromino): Board {
        val newCells = cells.map { it.copyOf() }.toTypedArray()
        val color = TetrominoColors.getColor(tetromino.shape)
        tetromino.getCells().forEach { pos ->
            if (pos.row in 0 until height && pos.col in 0 until width) {
                newCells[pos.row][pos.col] = color
            }
        }
        return copy(cells = newCells)
    }

    /**
     * Clear completed lines and return the new board and number of lines cleared.
     */
    fun clearLines(): Pair<Board, Int> {
        val newCells = cells.filter { row -> row.any { it == null } }.toMutableList()
        val linesCleared = height - newCells.size
        while (newCells.size < height) {
            newCells.add(0, Array<Color?>(width) { null })
        }
        return Pair(copy(cells = newCells.toTypedArray()), linesCleared)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Board) return false
        if (width != other.width || height != other.height) return false
        return cells.contentDeepEquals(other.cells)
    }

    override fun hashCode(): Int {
        var result = width
        result = 31 * result + height
        result = 31 * result + cells.contentDeepHashCode()
        return result
    }
}

/**
 * Possible game actions the player can take.
 */
enum class GameAction {
    MoveLeft, MoveRight, MoveDown, Rotate, Drop, TogglePause, Restart
}

/**
 * Game state representation.
 */
data class GameState(
    val board: Board = Board(),
    val currentPiece: Tetromino = Tetromino.random(),
    val nextPiece: Tetromino = Tetromino.random(),
    val score: Int = 0,
    val linesCleared: Int = 0,
    val level: Int = 1,
    val isGameOver: Boolean = false,
    val isPaused: Boolean = false
) {
    val dropInterval: Long
        get() = maxOf(100L, 1000L - (level - 1) * 80L)
}
