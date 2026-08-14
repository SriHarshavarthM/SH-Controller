package com.example.sh_controller.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.sh_controller.controller.ComponentLayout
import com.example.sh_controller.controller.ControllerState
import com.example.sh_controller.controller.InputManager
import com.example.sh_controller.controller.ProfileManager

@Composable
fun ControllerScreen() {
    val context = LocalContext.current
    val currentProfile by ProfileManager.currentProfile.collectAsState()
    val isEditMode by InputManager.isEditMode.collectAsState()
    val isDiagnosticsVisible by InputManager.isDiagnosticsVisible.collectAsState()
    val packetRate by InputManager.packetRate.collectAsState()
    val controllerState by InputManager.controllerState.collectAsState()
    val availableProfiles by ProfileManager.availableProfiles.collectAsState()

    var showProfileSwitcher by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        InputManager.enableMotion(true)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val screenWidth = maxWidth.value
        val screenHeight = maxHeight.value

        // --- Draggable UI Components ---

        // Top Left: L1, L2
        val topLeftPos = currentProfile.components.find { it.id == "TOP_LEFT" } 
            ?: ComponentLayout("TOP_LEFT", 16f, 16f)
        DraggableComponent("TOP_LEFT", topLeftPos.x, topLeftPos.y, isEditMode) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ControllerButton(
                    text = "L1",
                    modifier = Modifier.size(90.dp, 45.dp),
                    onPress = { InputManager.updateState { s -> s.setButton(ControllerState.BUTTON_L1, it) } }
                )
                AnalogTrigger(
                    label = "L2",
                    modifier = Modifier.size(90.dp, 80.dp),
                    onValueChange = { val2 -> InputManager.updateState { s -> s.l2 = val2 } }
                )
            }
        }

        // Top Right: R1, R2
        val topRightPos = currentProfile.components.find { it.id == "TOP_RIGHT" } 
            ?: ComponentLayout("TOP_RIGHT", screenWidth - 106f, 16f)
        DraggableComponent("TOP_RIGHT", topRightPos.x, topRightPos.y, isEditMode) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.End) {
                ControllerButton(
                    text = "R1",
                    modifier = Modifier.size(90.dp, 45.dp),
                    onPress = { InputManager.updateState { s -> s.setButton(ControllerState.BUTTON_R1, it) } }
                )
                AnalogTrigger(
                    label = "R2",
                    modifier = Modifier.size(90.dp, 80.dp),
                    onValueChange = { val2 -> InputManager.updateState { s -> s.r2 = val2 } }
                )
            }
        }

        // Center: Select, PS, Start
        val centerPos = currentProfile.components.find { it.id == "CENTER" } 
            ?: ComponentLayout("CENTER", screenWidth / 2 - 95f, 40f)
        DraggableComponent("CENTER", centerPos.x, centerPos.y, isEditMode) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ControllerButton(
                    text = "SEL",
                    modifier = Modifier.size(60.dp, 35.dp),
                    onPress = { InputManager.updateState { s -> s.setButton(ControllerState.BUTTON_CREATE, it) } }
                )
                ControllerButton(
                    text = "PS",
                    modifier = Modifier.size(50.dp, 50.dp),
                    onPress = { InputManager.updateState { s -> s.setButton(ControllerState.BUTTON_PS, it) } }
                )
                ControllerButton(
                    text = "STA",
                    modifier = Modifier.size(60.dp, 35.dp),
                    onPress = { InputManager.updateState { s -> s.setButton(ControllerState.BUTTON_OPTIONS, it) } }
                )
            }
        }

        // Bottom Left: D-Pad, Left Stick, L3
        val bottomLeftPos = currentProfile.components.find { it.id == "BOTTOM_LEFT" } 
            ?: ComponentLayout("BOTTOM_LEFT", 48f, screenHeight - 250f)
        DraggableComponent("BOTTOM_LEFT", bottomLeftPos.x, bottomLeftPos.y, isEditMode) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                DPad(onValueChange = { dpad -> InputManager.updateState { s -> s.dpad = dpad } })
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    VirtualJoystick(
                        mode = JoystickMode.DYNAMIC,
                        deadZone = currentProfile.joystickSettings.leftDeadzone,
                        sensitivity = currentProfile.joystickSettings.leftSensitivity,
                        onMove = { x, y -> InputManager.updateState { s -> s.leftStickX = x; s.leftStickY = y } }
                    )
                    ControllerButton(
                        text = "L3",
                        modifier = Modifier.size(40.dp),
                        onPress = { InputManager.updateState { s -> s.setButton(ControllerState.BUTTON_L3, it) } }
                    )
                }
            }
        }

        // Bottom Right: Action Buttons, Right Stick, R3
        val bottomRightPos = currentProfile.components.find { it.id == "BOTTOM_RIGHT" } 
            ?: ComponentLayout("BOTTOM_RIGHT", screenWidth - 258f, screenHeight - 250f)
        DraggableComponent("BOTTOM_RIGHT", bottomRightPos.x, bottomRightPos.y, isEditMode) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ActionButtons()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ControllerButton(
                        text = "R3",
                        modifier = Modifier.size(40.dp),
                        onPress = { InputManager.updateState { s -> s.setButton(ControllerState.BUTTON_R3, it) } }
                    )
                    VirtualJoystick(
                        mode = JoystickMode.DYNAMIC,
                        deadZone = currentProfile.joystickSettings.rightDeadzone,
                        sensitivity = currentProfile.joystickSettings.rightSensitivity,
                        onMove = { x, y -> InputManager.updateState { s -> s.rightStickX = x; s.rightStickY = y } }
                    )
                }
            }
        }

        // --- Overlay Controls ---
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 100.dp) // Below the center buttons
                .background(Color.Black.copy(alpha = 0.5f), MaterialTheme.shapes.medium)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextButton(onClick = { showProfileSwitcher = true }) {
                Text("Profile: ${currentProfile.name}", color = Color.White)
            }
            TextButton(onClick = { InputManager.setEditMode(!isEditMode) }) {
                Text(if (isEditMode) "Save Layout" else "Edit Layout", color = if (isEditMode) Color.Yellow else Color.White)
            }
            TextButton(onClick = { InputManager.toggleDiagnostics() }) {
                Text("Diag", color = if (isDiagnosticsVisible) Color.Green else Color.White)
            }
        }

        // --- Overlays ---
        if (isDiagnosticsVisible) {
            DiagnosticsView(
                packetRate = packetRate,
                state = controllerState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
            )
        }

        if (showProfileSwitcher) {
            ProfileSwitcher(
                availableProfiles = availableProfiles,
                currentProfileName = currentProfile.name,
                onProfileSelected = { ProfileManager.loadProfile(context, it) },
                onDismiss = { showProfileSwitcher = false }
            )
        }
    }
}

@Composable
fun ActionButtons() {
    Box(modifier = Modifier.size(160.dp)) {
        ControllerButton(
            text = "△",
            modifier = Modifier.align(Alignment.TopCenter).size(50.dp),
            onPress = { InputManager.updateState { s -> s.setButton(ControllerState.BUTTON_TRIANGLE, it) } }
        )
        ControllerButton(
            text = "□",
            modifier = Modifier.align(Alignment.CenterStart).size(50.dp),
            onPress = { InputManager.updateState { s -> s.setButton(ControllerState.BUTTON_SQUARE, it) } }
        )
        ControllerButton(
            text = "○",
            modifier = Modifier.align(Alignment.CenterEnd).size(50.dp),
            onPress = { InputManager.updateState { s -> s.setButton(ControllerState.BUTTON_CIRCLE, it) } }
        )
        ControllerButton(
            text = "✕",
            modifier = Modifier.align(Alignment.BottomCenter).size(50.dp),
            onPress = { InputManager.updateState { s -> s.setButton(ControllerState.BUTTON_CROSS, it) } }
        )
    }
}
