package com.example.sh_controller.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.sh_controller.controller.ProfileManager
import kotlin.math.roundToInt

@Composable
fun DraggableComponent(
    id: String,
    initialX: Float,
    initialY: Float,
    isEditMode: Boolean,
    content: @Composable () -> Unit
) {
    var offsetX by remember(initialX) { mutableFloatStateOf(initialX) }
    var offsetY by remember(initialY) { mutableFloatStateOf(initialY) }
    val context = LocalContext.current
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.dp.toPx(density).roundToInt(), offsetY.dp.toPx(density).roundToInt()) }
            .then(
                if (isEditMode) {
                    Modifier
                        .border(1.dp, Color.Yellow.copy(alpha = 0.5f))
                        .pointerInput(id) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                offsetX += dragAmount.x / density.density
                                offsetY += dragAmount.y / density.density
                                ProfileManager.updateComponentPosition(context, id, offsetX, offsetY)
                            }
                        }
                } else Modifier
            )
    ) {
        content()
    }
}

private fun androidx.compose.ui.unit.Dp.toPx(density: androidx.compose.ui.unit.Density): Float =
    value * density.density
