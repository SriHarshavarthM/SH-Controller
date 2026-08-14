package com.example.sh_controller.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AnalogTrigger(
    modifier: Modifier = Modifier,
    label: String,
    onValueChange: (Int) -> Unit
) {
    var value by remember { mutableStateOf(0) }
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.DarkGray.copy(alpha = 0.5f))
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull()
                        
                        if (change != null && change.pressed) {
                            isPressed = true
                            // Combine position and pressure
                            // Pressure is often 1.0 on many devices, so we use Y position as primary analog source
                            val height = size.height.toFloat()
                            val yPos = change.position.y.coerceIn(0f, height)
                            val normalizedPos = 1f - (yPos / height)
                            
                            val newVal = (normalizedPos * 255).toInt()
                            if (newVal != value) {
                                value = newVal
                                onValueChange(value)
                            }
                        } else {
                            if (isPressed) {
                                isPressed = false
                                value = 0
                                onValueChange(0)
                            }
                        }
                    }
                }
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        // Visual indicator of trigger level
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(value / 255f)
                .background(Color.White.copy(alpha = 0.3f))
        )
        
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 4.dp).align(Alignment.TopCenter)
        )
    }
}
