package com.tetris.game.viewmodel

import androidx.lifecycle.ViewModel
import com.tetris.game.model.Board
import com.tetris.game.model.GameAction
import com.tetris.game.model.GameState
import com.tetris.game.model.Position
import com.tetris.game.model.Tetromino
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TetrisViewModel : ViewModel() {

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    /**
     * Process a game action.
     */
    fun onAction(action: GameAction) {
        val state = _gameState.value
        if (state.isGameOver && action != GameAction.Restart) return
        if (state.isPaused && action != GameAction.TogglePause && action != GameAction.Restart) return

        when (action) {
            GameAction.MoveLeft -> moveHorizontal(-1)
            GameAction.MoveRight -> moveHorizontal(1)
            GameAction.MoveDown -> moveDown()
            GameAction.Rotate -> rotate()
            GameAction.Drop -> hardDrop()
            GameAction.TogglePause -> togglePause()
            GameAction.Restart -> restart()
        }
    }

    /**
     * Called by the game loop timer for automatic downward movement.
     */
    fun tick() {
        val state = _gameState.value
        if (state.isGameOver || state.isPaused) return
        moveDown()
    }

    private fun moveHorizontal(direction: Int) {
        val state = _gameState.value
        val newPiece = state.currentPiece.copy(
            position = Position(
                state.currentPiece.position.row,
                state.currentPiece.position.col + direction
            )
        )
        if (state.board.isValidPosition(newPiece)) {
            _gameState.value = state.copy(currentPiece = newPiece)
        }
    }

    private fun moveDown() {
        val state = _gameState.value
        val newPiece = state.currentPiece.copy(
            position = Position(
                state.currentPiece.position.row + 1,
                state.currentPiece.position.col
            )
        )
        if (state.board.isValidPosition(newPiece)) {
            _gameState.value = state.copy(currentPiece = newPiece)
        } else {
            lockPiece()
        }
    }

    private fun rotate() {
        val state = _gameState.value
        val newRotation = (state.currentPiece.rotation + 1) % 4
        val newPiece = state.currentPiece.copy(rotation = newRotation)

        if (state.board.isValidPosition(newPiece)) {
            _gameState.value = state.copy(currentPiece = newPiece)
            return
        }

        // Wall kick: try shifting left/right
        val kicks = listOf(-1, 1, -2, 2)
        for (kick in kicks) {
            val kickedPiece = newPiece.copy(
                position = Position(
                    newPiece.position.row,
                    newPiece.position.col + kick
                )
            )
            if (state.board.isValidPosition(kickedPiece)) {
                _gameState.value = state.copy(currentPiece = kickedPiece)
                return
            }
        }
    }

    private fun hardDrop() {
        val state = _gameState.value
        var piece = state.currentPiece
        while (true) {
            val next = piece.copy(
                position = Position(piece.position.row + 1, piece.position.col)
            )
            if (state.board.isValidPosition(next)) {
                piece = next
            } else {
                break
            }
        }
        _gameState.value = state.copy(currentPiece = piece)
        lockPiece()
    }

    /**
     * Get the ghost piece position (where the piece would land).
     */
    fun getGhostPosition(): Tetromino {
        val state = _gameState.value
        var piece = state.currentPiece
        while (true) {
            val next = piece.copy(
                position = Position(piece.position.row + 1, piece.position.col)
            )
            if (state.board.isValidPosition(next)) {
                piece = next
            } else {
                break
            }
        }
        return piece
    }

    private fun lockPiece() {
        val state = _gameState.value
        val newBoard = state.board.placeTetromino(state.currentPiece)
        val (clearedBoard, linesCleared) = newBoard.clearLines()

        val scoreIncrease = when (linesCleared) {
            1 -> 100 * state.level
            2 -> 300 * state.level
            3 -> 500 * state.level
            4 -> 800 * state.level
            else -> 0
        }

        val totalLines = state.linesCleared + linesCleared
        val newLevel = (totalLines / 10) + 1

        val nextPiece = state.nextPiece.copy(position = Position(0, 3))

        // Check game over
        if (!clearedBoard.isValidPosition(nextPiece)) {
            _gameState.value = state.copy(
                board = clearedBoard,
                isGameOver = true,
                score = state.score + scoreIncrease,
                linesCleared = totalLines,
                level = newLevel
            )
            return
        }

        _gameState.value = state.copy(
            board = clearedBoard,
            currentPiece = nextPiece,
            nextPiece = Tetromino.random(),
            score = state.score + scoreIncrease,
            linesCleared = totalLines,
            level = newLevel
        )
    }

    private fun togglePause() {
        val state = _gameState.value
        _gameState.value = state.copy(isPaused = !state.isPaused)
    }

    private fun restart() {
        _gameState.value = GameState()
    }
}
