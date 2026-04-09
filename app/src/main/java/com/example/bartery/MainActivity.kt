package com.example.bartery

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.bartery.core.fcm.FcmTokenManager
import com.example.bartery.navigation.BarteryApp
import com.example.bartery.ui.theme.BarteryTheme

private const val TAG = "Bartery-MainActivity"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "MainActivity onCreate - starting app")
        enableEdgeToEdge()
        
        // Register FCM token on app start
        Log.d(TAG, "Starting FCM token registration")
        FcmTokenManager.registerAndSendToken(this)
        
        setContent {
            BarteryTheme {
                BarteryApp()
            }
        }
        Log.d(TAG, "MainActivity setContent completed")
    }
}