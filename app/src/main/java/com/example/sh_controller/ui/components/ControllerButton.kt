package com.example.sh_controller.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun ControllerButton(
    modifier: Modifier = Modifier,
    text: String,
    onPress: (Boolean) -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .background(
                if (isPressed) Color.White.copy(alpha = 0.4f) 
                else Color.Gray.copy(alpha = 0.2f), 
                CircleShape
            )
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val currentlyPressed = event.changes.any { it.pressed }
                        if (currentlyPressed != isPressed) {
                            isPressed = currentlyPressed
                            onPress(isPressed)
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text, 
            color = Color.White, 
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
