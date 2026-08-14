package com.example.sh_controller.controller

import kotlinx.serialization.Serializable

@Serializable
data class ControllerProfile(
    val name: String,
    val components: List<ComponentLayout> = emptyList(),
    val joystickSettings: JoystickSettings = JoystickSettings()
)

@Serializable
data class ComponentLayout(
    val id: String,
    val x: Float, // DP
    val y: Float, // DP
    val width: Float = -1f,  // -1 means default
    val height: Float = -1f
)

@Serializable
data class JoystickSettings(
    val leftDeadzone: Float = 0.1f,
    val leftSensitivity: Float = 1.0f,
    val rightDeadzone: Float = 0.1f,
    val rightSensitivity: Float = 1.0f
)
