package com.example.sh_controller.controller

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Manages the current input state and provides updates to the USB service.
 */
object InputManager : SensorEventListener {
    private val _controllerState = MutableStateFlow(ControllerState())
    val controllerState: StateFlow<ControllerState> = _controllerState.asStateFlow()

    private val _isEditMode = MutableStateFlow(false)
    val isEditMode = _isEditMode.asStateFlow()

    private val _isDiagnosticsVisible = MutableStateFlow(false)
    val isDiagnosticsVisible = _isDiagnosticsVisible.asStateFlow()

    private val _packetRate = MutableStateFlow(0)
    val packetRate = _packetRate.asStateFlow()

    private var packetCount = 0
    private var sequence: Byte = 0
    
    private var sensorManager: SensorManager? = null

    fun init(context: Context) {
        if (sensorManager == null) {
            sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            startRateCalculation()
        }
    }

    fun setEditMode(enabled: Boolean) {
        _isEditMode.value = enabled
    }

    fun toggleDiagnostics() {
        _isDiagnosticsVisible.value = !_isDiagnosticsVisible.value
    }

    fun updateState(action: (ControllerState) -> Unit) {
        _controllerState.update { currentState ->
            val newState = currentState.copy()
            action(newState)
            
            // Increment sequence on every update to track drops
            sequence = ((sequence + 1) % 256).toByte()
            newState.sequence = sequence
            
            packetCount++
            newState
        }
    }

    private fun startRateCalculation() {
        CoroutineScope(Dispatchers.Default).launch {
            while (true) {
                delay(1000)
                _packetRate.value = packetCount
                packetCount = 0
            }
        }
    }

    fun enableMotion(enabled: Boolean) {
        if (enabled) {
            sensorManager?.let { sm ->
                sm.registerListener(this, sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE), SensorManager.SENSOR_DELAY_GAME)
                sm.registerListener(this, sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER), SensorManager.SENSOR_DELAY_GAME)
            }
        } else {
            sensorManager?.unregisterListener(this)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        updateState { s ->
            when (event.sensor.type) {
                Sensor.TYPE_GYROSCOPE -> {
                    s.gyroX = (event.values[0] * 1000).toInt().toShort()
                    s.gyroY = (event.values[1] * 1000).toInt().toShort()
                    s.gyroZ = (event.values[2] * 1000).toInt().toShort()
                }
                Sensor.TYPE_ACCELEROMETER -> {
                    s.accelX = (event.values[0] * 1000).toInt().toShort()
                    s.accelY = (event.values[1] * 1000).toInt().toShort()
                    s.accelZ = (event.values[2] * 1000).toInt().toShort()
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    
    fun getLatestState(): ControllerState = _controllerState.value
}
