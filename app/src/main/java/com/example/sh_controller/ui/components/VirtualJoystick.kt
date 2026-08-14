package com.example.sh_controller.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.*

enum class JoystickMode {
    FIXED, FLOATING, DYNAMIC
}

@Composable
fun VirtualJoystick(
    modifier: Modifier = Modifier,
    radius: Dp = 80.dp,
    thumbRadius: Dp = 30.dp,
    mode: JoystickMode = JoystickMode.FIXED,
    deadZone: Float = 0.15f,
    sensitivity: Float = 1.0f,
    onMove: (x: Short, y: Short) -> Unit
) {
    val density = LocalDensity.current
    val radiusPx = with(density) { radius.toPx() }
    val thumbRadiusPx = with(density) { thumbRadius.toPx() }

    var baseCenter by remember { mutableStateOf(Offset.Zero) }
    var thumbOffset by remember { mutableStateOf(Offset.Zero) }
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .pointerInput(mode) {
                awaitPointerEventScope {
                    while (true) {
                        val down = awaitFirstDown()
                        isPressed = true
                        
                        if (mode == JoystickMode.FIXED) {
                            // In fixed mode, baseCenter is the center of the component
                            // We'll calculate it later in onGloballyPositioned or assume it's set
                        } else {
                            baseCenter = down.position
                        }

                        drag(down.id) { change ->
                            val dragOffset = change.position - baseCenter
                            val distance = dragOffset.getDistance()
                            
                            val constrainedOffset = if (distance > radiusPx) {
                                dragOffset * (radiusPx / distance)
                            } else {
                                dragOffset
                            }
                            
                            if (mode == JoystickMode.DYNAMIC && distance > radiusPx) {
                                baseCenter += dragOffset - constrainedOffset
                            }
                            
                            thumbOffset = constrainedOffset
                            
                            // Normalize and apply deadzone
                            val rawX = constrainedOffset.x / radiusPx
                            val rawY = constrainedOffset.y / radiusPx
                            
                            val magnitude = sqrt(rawX * rawX + rawY * rawY)
                            if (magnitude < deadZone) {
                                onMove(0, 0)
                            } else {
                                // Remap magnitude from [deadZone, 1] to [0, 1]
                                val normalizedMagnitude = (magnitude - deadZone) / (1f - deadZone)
                                val scale = (normalizedMagnitude * sensitivity) / magnitude
                                
                                val finalX = (rawX * scale * 32767).toInt().coerceIn(-32768, 32767).toShort()
                                val finalY = (rawY * scale * 32767).toInt().coerceIn(-32768, 32767).toShort()
                                onMove(finalX, finalY)
                            }
                            
                            change.consume()
                        }
                        
                        // Released
                        isPressed = false
                        thumbOffset = Offset.Zero
                        onMove(0, 0)
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.size(radius * 2)) {
            if (mode == JoystickMode.FIXED) {
                baseCenter = Offset(size.width / 2, size.height / 2)
            }
            
            // Draw background
            drawCircle(
                color = Color.Gray.copy(alpha = 0.3f),
                radius = radiusPx,
                center = if (mode == JoystickMode.FIXED) center else baseCenter
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.5f),
                radius = radiusPx,
                center = if (mode == JoystickMode.FIXED) center else baseCenter,
                style = Stroke(width = 2.dp.toPx())
            )
            
            // Draw thumb
            drawCircle(
                color = if (isPressed) Color.LightGray else Color.DarkGray,
                radius = thumbRadiusPx,
                center = (if (mode == JoystickMode.FIXED) center else baseCenter) + thumbOffset
            )
        }
    }
}

// Helper extension for awaitFirstDown and drag since they are common in pointerInput
private suspend fun androidx.compose.ui.input.pointer.PointerInputScope.awaitFirstDown() = 
    awaitPointerEventScope { awaitFirstDown() }

private suspend fun androidx.compose.ui.input.pointer.AwaitPointerEventScope.awaitFirstDown(): PointerInputChange {
    var event = awaitPointerEvent()
    while (true) {
        val down = event.changes.find { it.pressed }
        if (down != null) return down
        event = awaitPointerEvent()
    }
}

private suspend fun androidx.compose.ui.input.pointer.AwaitPointerEventScope.drag(
    pointerId: androidx.compose.ui.input.pointer.PointerId,
    onDrag: (PointerInputChange) -> Unit
) {
    while (true) {
        val event = awaitPointerEvent()
        val change = event.changes.find { it.id == pointerId }
        if (change == null || !change.pressed) break
        onDrag(change)
    }
}
