package com.example.bartery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.bartery.core.fcm.FcmTokenManager
import com.example.bartery.navigation.BarteryApp
import com.example.bartery.ui.theme.BarteryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Register FCM token on app start
        FcmTokenManager.registerAndSendToken(this)
        
        setContent {
            BarteryTheme {
                BarteryApp()
            }
        }
    }
}