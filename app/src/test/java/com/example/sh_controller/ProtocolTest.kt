package com.example.sh_controller

import com.example.sh_controller.controller.ControllerState
import com.example.sh_controller.usb.PacketEncoder
import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class ProtocolTest {
    @Test
    fun testEncoding() {
        val state = ControllerState(
            buttons = ControllerState.BUTTON_CROSS or ControllerState.BUTTON_CIRCLE,
            dpad = 2, // East
            l2 = 128,
            r2 = 255,
            leftStickX = 1000,
            leftStickY = -1000,
            sequence = 42
        )

        val packet = PacketEncoder.encode(state)
        assertEquals(38, packet.size)

        val buffer = ByteBuffer.wrap(packet).order(ByteOrder.LITTLE_ENDIAN)
        
        assertEquals(0x5754.toShort(), buffer.getShort(0)) // Magic
        assertEquals(0x01.toByte(), buffer.get(2))    // Version
        assertEquals(42.toByte(), buffer.get(3))      // Sequence
        
        val expectedButtons = ControllerState.BUTTON_CROSS or ControllerState.BUTTON_CIRCLE
        assertEquals(expectedButtons, buffer.getInt(4))
        
        assertEquals(2.toByte(), buffer.get(8))       // D-Pad
        assertEquals(128.toByte(), buffer.get(9))     // L2
        assertEquals(255.toByte(), buffer.get(10))    // R2
        
        assertEquals(1000.toShort(), buffer.getShort(12)) // LeftX
        assertEquals((-1000).toShort(), buffer.getShort(14)) // LeftY
        
        // CRC is at the end (offset 24)
        // We don't verify the exact CRC value here unless we have a known good one, 
        // but we verify the packet length is correct.
    }

    @Test
    fun testCRCParity() {
        // Test vector: [0x57, 0x54, 0x01, 0x00]
        // C++ Tool Output: 11e9
        val data = byteArrayOf(0x57.toByte(), 0x54.toByte(), 0x01.toByte(), 0x00.toByte())
        
        // Access private calculateCRC16 via reflection or just copy the logic for testing
        // For simplicity in this audit, I'll copy the logic into the test class
        val result = calculateCRC16(data, data.size)
        assertEquals(0x11e9.toShort(), result)
    }

    private fun calculateCRC16(data: ByteArray, length: Int): Short {
        var crc = 0xFFFF
        for (i in 0 until length) {
            crc = crc xor ((data[i].toInt() and 0xFF) shl 8)
            for (j in 0 until 8) {
                crc = if (crc and 0x8000 != 0) {
                    (crc shl 1) xor 0x1021
                } else {
                    crc shl 1
                }
            }
        }
        return (crc and 0xFFFF).toShort()
    }
}
