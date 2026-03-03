package com.tetris.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tetris.game.ui.GameScreen
import com.tetris.game.ui.theme.TetrisTheme
import com.tetris.game.viewmodel.TetrisViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TetrisTheme {
                val viewModel: TetrisViewModel = viewModel()
                GameScreen(viewModel = viewModel)
            }
        }
    }
}
