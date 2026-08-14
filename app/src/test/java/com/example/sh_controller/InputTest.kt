package com.example.sh_controller

import com.example.sh_controller.controller.ControllerState
import org.junit.Assert.*
import org.junit.Test

class InputTest {
    @Test
    fun testButtonState() {
        val state = ControllerState()
        
        state.setButton(ControllerState.BUTTON_CROSS, true)
        assertTrue(state.buttons and ControllerState.BUTTON_CROSS != 0)
        
        state.setButton(ControllerState.BUTTON_CROSS, false)
        assertFalse(state.buttons and ControllerState.BUTTON_CROSS != 0)
    }

    @Test
    fun testMultiButton() {
        val state = ControllerState()
        state.setButton(ControllerState.BUTTON_L1, true)
        state.setButton(ControllerState.BUTTON_R1, true)
        
        assertTrue(state.buttons and ControllerState.BUTTON_L1 != 0)
        assertTrue(state.buttons and ControllerState.BUTTON_R1 != 0)
        
        state.setButton(ControllerState.BUTTON_L1, false)
        assertFalse(state.buttons and ControllerState.BUTTON_L1 != 0)
        assertTrue(state.buttons and ControllerState.BUTTON_R1 != 0)
    }
}
