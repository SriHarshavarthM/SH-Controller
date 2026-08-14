package com.example.sh_controller.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sh_controller.controller.ControllerState

@Composable
fun DiagnosticsView(
    packetRate: Int,
    state: ControllerState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0x88000000))
            .padding(8.dp)
    ) {
        Text("Packet Rate: $packetRate Hz", color = Color.Green, fontSize = 12.sp)
        Text("Sequence: ${state.sequence.toInt() and 0xFF}", color = Color.Green, fontSize = 12.sp)
        Text("L Stick: ${state.leftStickX}, ${state.leftStickY}", color = Color.Green, fontSize = 10.sp)
        Text("R Stick: ${state.rightStickX}, ${state.rightStickY}", color = Color.Green, fontSize = 10.sp)
        Text("Gyro: ${state.gyroX}, ${state.gyroY}, ${state.gyroZ}", color = Color.Green, fontSize = 10.sp)
        Text("Accel: ${state.accelX}, ${state.accelY}, ${state.accelZ}", color = Color.Green, fontSize = 10.sp)
    }
}
