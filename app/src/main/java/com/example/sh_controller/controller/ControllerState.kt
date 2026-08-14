package com.example.sh_controller.controller

/**
 * Single source of truth for the controller state.
 * Optimized for frequent updates and binary serialization.
 */
data class ControllerState(
    // Buttons bitmask
    var buttons: Int = 0,
    
    // D-Pad: 0=N, 1=NE, 2=E, 3=SE, 4=S, 5=SW, 6=W, 7=NW, 8=None
    var dpad: Byte = 8,
    
    // Analog Triggers (0-255)
    var l2: Int = 0,
    var r2: Int = 0,
    
    // Analog Sticks (-32768 to 32767)
    var leftStickX: Short = 0,
    var leftStickY: Short = 0,
    var rightStickX: Short = 0,
    var rightStickY: Short = 0,
    
    // Touchpad (0-65535 normalized)
    var touchX: Int = 0,
    var touchY: Int = 0,
    
    // Motion Data (16-bit signed)
    var gyroX: Short = 0,
    var gyroY: Short = 0,
    var gyroZ: Short = 0,
    var accelX: Short = 0,
    var accelY: Short = 0,
    var accelZ: Short = 0,

    // Internal tracking
    var sequence: Byte = 0
) {
    companion object {
        const val BUTTON_CROSS = 1 shl 0
        const val BUTTON_CIRCLE = 1 shl 1
        const val BUTTON_SQUARE = 1 shl 2
        const val BUTTON_TRIANGLE = 1 shl 3
        const val BUTTON_L1 = 1 shl 4
        const val BUTTON_R1 = 1 shl 5
        const val BUTTON_L3 = 1 shl 6
        const val BUTTON_R3 = 1 shl 7
        const val BUTTON_CREATE = 1 shl 8
        const val BUTTON_OPTIONS = 1 shl 9
        const val BUTTON_PS = 1 shl 10
        const val BUTTON_MUTE = 1 shl 11
        const val BUTTON_TOUCHPAD_CLICK = 1 shl 12
    }

    fun setButton(mask: Int, pressed: Boolean) {
        buttons = if (pressed) {
            buttons or mask
        } else {
            buttons and mask.inv()
        }
    }
}
