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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tetris.game.model.GameAction

@Composable
fun GameControls(
    onAction: (GameAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top row: Rotate button
        ControlButton(
            text = "\u21BB",
            onClick = { onAction(GameAction.Rotate) },
            size = 64
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Middle row: Left, Down, Right
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ControlButton(
                text = "\u25C0",
                onClick = { onAction(GameAction.MoveLeft) },
                size = 56
            )

            Spacer(modifier = Modifier.width(16.dp))

            ControlButton(
                text = "\u25BC",
                onClick = { onAction(GameAction.MoveDown) },
                size = 56
            )

            Spacer(modifier = Modifier.width(16.dp))

            ControlButton(
                text = "\u25B6",
                onClick = { onAction(GameAction.MoveRight) },
                size = 56
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bottom row: Drop button
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0F3460))
                .border(1.dp, Color(0xFF00F0F0).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onAction(GameAction.Drop) }
                .padding(horizontal = 32.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "DROP",
                color = Color(0xFF00F0F0),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ControlButton(
    text: String,
    onClick: () -> Unit,
    size: Int = 56
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Color(0xFF0F3460))
            .border(1.dp, Color(0xFF00F0F0).copy(alpha = 0.4f), CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color(0xFFE0E0E0),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}
