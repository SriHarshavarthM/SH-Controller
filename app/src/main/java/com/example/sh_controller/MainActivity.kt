package com.example.sh_controller

import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbAccessory
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.sh_controller.controller.ControllerState
import com.example.sh_controller.controller.InputManager
import com.example.sh_controller.controller.ProfileManager
import com.example.sh_controller.ui.theme.SH_ControllerTheme
import com.example.sh_controller.usb.UsbControllerService

import android.content.pm.ActivityInfo
import androidx.compose.runtime.*
import com.example.sh_controller.ui.components.ControllerScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize managers
        InputManager.init(this)
        ProfileManager.init(this)
        
        // Force landscape for controller ergonomics
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        
        handleIntent(intent)
        
        enableEdgeToEdge()
        setContent {
            SH_ControllerTheme {
                ControllerScreen()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val accessory = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent?.getParcelableExtra(UsbManager.EXTRA_ACCESSORY, UsbAccessory::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent?.getParcelableExtra(UsbManager.EXTRA_ACCESSORY)
        }

        if (accessory != null) {
            startUsbService(accessory)
        } else {
            // Check if an accessory is already connected
            val usbManager = getSystemService(Context.USB_SERVICE) as UsbManager
            usbManager.accessoryList?.firstOrNull()?.let { existingAccessory ->
                if (usbManager.hasPermission(existingAccessory)) {
                    startUsbService(existingAccessory)
                } else {
                    // Request permission (simplified for now)
                    Log.d("MainActivity", "Requesting permission for existing accessory")
                }
            }
        }
    }

    private fun startUsbService(accessory: UsbAccessory) {
        val serviceIntent = Intent(this, UsbControllerService::class.java).apply {
            putExtra(UsbManager.EXTRA_ACCESSORY, accessory)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }
}

@Preview(showBackground = true, device = "spec:width=1280dp,height=800dp,orientation=landscape")
@Composable
fun ControllerPreview() {
    SH_ControllerTheme {
        ControllerScreen()
    }
}
