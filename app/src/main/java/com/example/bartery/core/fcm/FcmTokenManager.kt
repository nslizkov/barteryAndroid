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

private const val TAG = "Bartery-FcmTokenManager"

object FcmTokenManager {

    /**
     * Get the current FCM token and send it to the server if it's new or on first run.
     * Should be called on app start and when token is refreshed.
     */
    fun registerAndSendToken(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val token = FirebaseMessaging.getInstance().token.await()
                Log.d(TAG, "Retrieved FCM token: $token")
                sendTokenToServer(context, token)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to get FCM token", e)
            }
        }
    }

    /**
     * Send the FCM token to the server API.
     */
    fun sendTokenToServer(context: Context, token: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Check if token was already sent (simple deduplication)
                val prefs = context.getSharedPreferences("fcm_prefs", Context.MODE_PRIVATE)
                val lastSentToken = prefs.getString("last_sent_token", null)
                if (lastSentToken == token) {
                    Log.d(TAG, "Token already sent, skipping")
                    return@launch
                }

                Log.d(TAG, "Sending push token to server: $token")
                val pushTokenApi = AppGraph.pushTokenApi
                val response = pushTokenApi.registerPushToken(PushTokenRequest(pushToken = token, platform = "android"))
                
                Log.d(TAG, "Response code: ${response.code()}")
                Log.d(TAG, "Response message: ${response.message()}")
                
                if (response.isSuccessful) {
                    val body = response.body()
                    Log.d(TAG, "Token sent to server successfully: $body")
                    // Save the token to avoid resending
                    prefs.edit().putString("last_sent_token", token).apply()
                } else {
                    // Log the raw error body
                    val errorBody = response.errorBody()
                    val errorString = try {
                        errorBody?.source()?.readUtf8() ?: "(no error body)"
                    } catch (e: Exception) {
                        "(failed to read error body: ${e.message})"
                    }
                    Log.e(TAG, "Server returned error. Code: ${response.code()}, Message: ${response.message()}, Body: $errorString")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send token to server (network/serialization exception)", e)
            }
        }
    }
}
