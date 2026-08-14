package com.example.sh_controller.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2

@Composable
fun DPad(
    modifier: Modifier = Modifier,
    size: Dp = 140.dp,
    onValueChange: (Byte) -> Unit
) {
    var dpadState by remember { mutableStateOf<Byte>(8) } // 8 = None

    Canvas(
        modifier = modifier
            .size(size)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull()
                        
                        val newState: Byte = if (change != null && change.pressed) {
                            val centerX = size.toPx() / 2
                            val centerY = size.toPx() / 2
                            val offset = change.position - Offset(centerX, centerY)
                            
                            if (offset.getDistance() < 20.dp.toPx()) {
                                8 // Dead zone in center
                            } else {
                                // Calculate angle: 0 is North, clockwise
                                var angle = atan2(offset.y, offset.x) * 180 / PI + 90
                                if (angle < 0) angle += 360
                                
                                // Map to 0-7: N, NE, E, SE, S, SW, W, NW
                                when {
                                    angle >= 337.5 || angle < 22.5 -> 0.toByte()
                                    angle in 22.5..67.5 -> 1.toByte()
                                    angle in 67.5..112.5 -> 2.toByte()
                                    angle in 112.5..157.5 -> 3.toByte()
                                    angle in 157.5..202.5 -> 4.toByte()
                                    angle in 202.5..247.5 -> 5.toByte()
                                    angle in 247.5..292.5 -> 6.toByte()
                                    else -> 7.toByte()
                                }
                            }
                        } else {
                            8
                        }
                        
                        if (newState != dpadState) {
                            dpadState = newState
                            onValueChange(dpadState)
                        }
                    }
                }
            }
    ) {
        val centerX = size.toPx() / 2
        val centerY = size.toPx() / 2
        val width = size.toPx()
        val thickness = width / 2.5f
        
        // Draw cross background
        drawRect(
            color = Color.Gray.copy(alpha = 0.2f),
            topLeft = Offset(centerX - thickness / 2, 0f),
            size = Size(thickness, width)
        )
        drawRect(
            color = Color.Gray.copy(alpha = 0.2f),
            topLeft = Offset(0f, centerY - thickness / 2),
            size = Size(width, thickness)
        )

        // Draw active direction (simplified)
        if (dpadState != 8.toByte()) {
            val highlightColor = Color.White.copy(alpha = 0.4f)
            when (dpadState.toInt()) {
                0 -> drawRect(highlightColor, Offset(centerX - thickness / 2, 0f), Size(thickness, centerY))
                4 -> drawRect(highlightColor, Offset(centerX - thickness / 2, centerY), Size(thickness, centerY))
                2 -> drawRect(highlightColor, Offset(centerX, centerY - thickness / 2), Size(centerX, thickness))
                6 -> drawRect(highlightColor, Offset(0f, centerY - thickness / 2), Size(centerX, thickness))
                // Diagonals could be drawn too, but let's keep it simple for now
            }
        }
    }
}
