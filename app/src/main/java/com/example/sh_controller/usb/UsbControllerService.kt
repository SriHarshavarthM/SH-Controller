package com.example.sh_controller.usb

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbAccessory
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.util.Log
import com.example.sh_controller.controller.InputManager
import android.content.BroadcastReceiver
import android.content.IntentFilter
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicBoolean

class UsbControllerService : Service() {

    companion object {
        private const val TAG = "UsbControllerService"
        private const val CHANNEL_ID = "usb_controller_service"
        private const val NOTIFICATION_ID = 1
        private const val TARGET_FPS = 500
        private const val TARGET_INTERVAL_MS = 1000L / TARGET_FPS
    }

    private var usbManager: UsbManager? = null
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var outputStream: FileOutputStream? = null
    private var transmissionThread: Thread? = null
    private val isRunning = AtomicBoolean(false)

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (UsbManager.ACTION_USB_ACCESSORY_DETACHED == intent.action) {
                Log.d(TAG, "USB Accessory detached, stopping service")
                stopSelf()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        usbManager = getSystemService(Context.USB_SERVICE) as UsbManager
        createNotificationChannel()
        
        registerReceiver(usbReceiver, IntentFilter(UsbManager.ACTION_USB_ACCESSORY_DETACHED))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val accessory = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent?.getParcelableExtra(UsbManager.EXTRA_ACCESSORY, UsbAccessory::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent?.getParcelableExtra(UsbManager.EXTRA_ACCESSORY)
        }

        if (accessory != null) {
            startForeground(NOTIFICATION_ID, createNotification())
            openAccessory(accessory)
        } else {
            stopSelf()
        }

        return START_STICKY
    }

    private fun openAccessory(accessory: UsbAccessory) {
        try {
            fileDescriptor = usbManager?.openAccessory(accessory)
            if (fileDescriptor != null) {
                outputStream = FileOutputStream(fileDescriptor?.fileDescriptor)
                startTransmission()
                Log.d(TAG, "Accessory opened successfully")
            } else {
                Log.e(TAG, "Failed to open accessory")
                stopSelf()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error opening accessory", e)
            stopSelf()
        }
    }

    private fun startTransmission() {
        isRunning.set(true)
        transmissionThread = Thread({
            Log.d(TAG, "Transmission thread started")
            try {
                while (isRunning.get()) {
                    val state = InputManager.getLatestState()
                    val packet = PacketEncoder.encode(state)
                    outputStream?.write(packet)
                    outputStream?.flush()
                    
                    Thread.sleep(TARGET_INTERVAL_MS)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Transmission error", e)
            } finally {
                Log.d(TAG, "Transmission thread stopping")
            }
        }, "UsbTransmissionThread")
        transmissionThread?.priority = Thread.MAX_PRIORITY
        transmissionThread?.start()
    }

    private fun stopTransmission() {
        isRunning.set(false)
        transmissionThread?.join(500)
        
        try {
            outputStream?.close()
            fileDescriptor?.close()
        } catch (e: Exception) {
            Log.e(TAG, "Error closing accessory", e)
        }
        
        outputStream = null
        fileDescriptor = null
    }

    override fun onDestroy() {
        unregisterReceiver(usbReceiver)
        stopTransmission()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "USB Controller Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        return builder
            .setContentTitle("WiredTouch Controller")
            .setContentText("USB Controller is active")
            .setSmallIcon(android.R.drawable.ic_menu_compass) // Placeholder icon
            .build()
    }
}
