package com.example.sh_controller.usb

import com.example.sh_controller.controller.ControllerState
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Encodes ControllerState into a 26-byte binary packet.
 */
object PacketEncoder {
    private const val PACKET_SIZE = 38
    private const val MAGIC: Short = 0x5754 // "WT"
    private const val VERSION: Byte = 0x01

    private val buffer = ByteBuffer.allocate(PACKET_SIZE).apply {
        order(ByteOrder.LITTLE_ENDIAN)
    }

    /**
     * Encodes the state into a byte array.
     * Note: This uses a thread-local/reused buffer for performance.
     * Callers should copy the resulting array if they need to persist it.
     */
    @Synchronized
    fun encode(state: ControllerState): ByteArray {
        buffer.clear()
        
        // 0: Magic
        buffer.putShort(MAGIC)
        
        // 2: Version
        buffer.put(VERSION)
        
        // 3: Sequence
        buffer.put(state.sequence)
        
        // 4: Buttons (UInt32)
        buffer.putInt(state.buttons)
        
        // 8: D-Pad
        buffer.put(state.dpad)
        
        // 9: L2
        buffer.put(state.l2.toByte())
        
        // 10: R2
        buffer.put(state.r2.toByte())
        
        // 11: Reserved
        buffer.put(0x00.toByte())
        
        // 12: Sticks
        buffer.putShort(state.leftStickX)
        buffer.putShort(state.leftStickY)
        buffer.putShort(state.rightStickX)
        buffer.putShort(state.rightStickY)
        
        // 20: Touchpad
        buffer.putShort(state.touchX.toShort())
        buffer.putShort(state.touchY.toShort())

        // 24: Gyro
        buffer.putShort(state.gyroX)
        buffer.putShort(state.gyroY)
        buffer.putShort(state.gyroZ)

        // 30: Accel
        buffer.putShort(state.accelX)
        buffer.putShort(state.accelY)
        buffer.putShort(state.accelZ)
        
        // 36: CRC16 (calculated on bytes 0-35)
        val crc = calculateCRC16(buffer.array(), 36)
        buffer.putShort(crc)
        
        return buffer.array()
    }

    /**
     * CRC-16-CCITT (FALSE) implementation.
     * Polynomial: 0x1021, Initial: 0xFFFF
     */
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
