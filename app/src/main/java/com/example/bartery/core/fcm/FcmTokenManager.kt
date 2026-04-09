package com.example.bartery.core.fcm

import android.content.Context
import android.util.Log
import com.example.bartery.AppGraph
import com.example.bartery.data.push.model.PushTokenRequest
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import okio.BufferedSource

private const val TAG = "Bartery-FCM"

object FcmTokenManager {

    /**
     * Get the current FCM token and send it to the server if it's new or on first run.
     * Should be called on app start and when token is refreshed.
     */
    fun registerAndSendToken(context: Context) {
        Log.d(TAG, "=== Registering FCM token ===")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "Requesting FCM token from Firebase...")
                val token = FirebaseMessaging.getInstance().token.await()
                Log.d(TAG, "FCM token received: $token")
                Log.d(TAG, "Sending token to server...")
                sendTokenToServer(context, token)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to get FCM token", e)
                Log.e(TAG, "Exception type: ${e.javaClass.simpleName}")
                Log.e(TAG, "Exception message: ${e.message}")
            }
        }
    }

    /**
     * Send the FCM token to the server API.
     */
    fun sendTokenToServer(context: Context, token: String) {
        Log.d(TAG, "=== Sending FCM token to server ===")
        Log.d(TAG, "Token: $token")
        Log.d(TAG, "Platform: android")
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val pushTokenApi = AppGraph.pushTokenApi
                Log.d(TAG, "Creating PushTokenRequest...")
                val request = PushTokenRequest(pushToken = token, platform = "android")
                Log.d(TAG, "Calling API: POST /api/push-tokens")
                
                val response = pushTokenApi.registerPushToken(request)
                
                Log.d(TAG, "API response received")
                Log.d(TAG, "Response code: ${response.code()}")
                Log.d(TAG, "Response message: ${response.message()}")
                
                if (response.isSuccessful) {
                    val body = response.body()
                    Log.d(TAG, "Token registered successfully on server")
                    Log.d(TAG, "Response body: $body")
                    // Save the token to avoid resending identical token
                    val prefs = context.getSharedPreferences("fcm_prefs", Context.MODE_PRIVATE)
                    prefs.edit().putString("last_sent_token", token).apply()
                    Log.d(TAG, "Token saved to shared preferences")
                } else {
                    // Server returned an error - log it but don't save token
                    // The server may return 400/409 if token is invalid or duplicate
                    Log.w(TAG, "Server returned error response (token may already exist or be invalid)")
                    val errorBody = response.errorBody()
                    val errorString = try {
                        errorBody?.source()?.readUtf8() ?: "(no error body)"
                    } catch (e: Exception) {
                        "(failed to read error body: ${e.message})"
                    }
                    Log.w(TAG, "Error code: ${response.code()}")
                    Log.w(TAG, "Error message: ${response.message()}")
                    Log.w(TAG, "Error body: $errorString")
                    
                    // If error indicates token already exists (e.g., 409 Conflict),
                    // we can still save it to avoid repeated attempts
                    if (response.code() == 409) {
                        val prefs = context.getSharedPreferences("fcm_prefs", Context.MODE_PRIVATE)
                        prefs.edit().putString("last_sent_token", token).apply()
                        Log.d(TAG, "Token conflict (409) - assuming server has it, saved to prefs")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send token to server (network/serialization exception)", e)
                Log.e(TAG, "Exception type: ${e.javaClass.simpleName}")
                Log.e(TAG, "Exception message: ${e.message}")
            }
        }
    }
}
