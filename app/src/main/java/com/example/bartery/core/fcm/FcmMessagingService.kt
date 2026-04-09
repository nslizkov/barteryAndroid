package com.example.bartery.core.fcm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.example.bartery.MainActivity
import com.example.bartery.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

private const val TAG = "Bartery-FCM"
private const val CHANNEL_ID = "bartery_default_channel"
private const val CHANNEL_NAME = "Bartery Notifications"
private const val CHANNEL_DESCRIPTION = "Default notification channel for Bartery app"

// Broadcast action constants
const val ACTION_NEW_MESSAGE = "com.example.bartery.NEW_MESSAGE"
const val ACTION_NEW_CALL = "com.example.bartery.NEW_CALL"
const val ACTION_INCOMING_CALL = "com.example.bartery.INCOMING_CALL"
const val ACTION_CALL_ACCEPTED = "com.example.bartery.CALL_ACCEPTED"
const val ACTION_CALL_ENDED = "com.example.bartery.CALL_ENDED"
const val ACTION_CALL_CANCELLED = "com.example.bartery.CALL_CANCELLED"
const val ACTION_CALL_DECLINED = "com.example.bartery.CALL_DECLINED"
const val ACTION_NEW_REVIEW = "com.example.bartery.NEW_REVIEW"
const val EXTRA_SENDER_NAME = "sender_name"
const val EXTRA_CALLER_NAME = "caller_name"
const val EXTRA_CALL_ID = "call_id"
const val EXTRA_ROOM_NAME = "room_name"
const val EXTRA_CALLER_ID = "caller_id"
const val EXTRA_REVIEWER_NAME = "reviewer_name"
const val EXTRA_RATING = "rating"

class FcmMessagingService : FirebaseMessagingService() {

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "FcmMessagingService created")
        createNotificationChannel()
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "=== New FCM token generated ===")
        Log.d(TAG, "Token: $token")
        FcmTokenManager.sendTokenToServer(this, token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d(TAG, "=== Push message received ===")
        Log.d(TAG, "From: ${message.from}")
        Log.d(TAG, "Message ID: ${message.messageId}")
        Log.d(TAG, "Sent time: ${message.sentTime}")
        Log.d(TAG, "TTL: ${message.ttl}")

        // Check if message contains a data payload
        if (message.data.isNotEmpty()) {
            Log.d(TAG, "Data payload (${message.data.size} fields): ${message.data}")
            handleDataPayload(message.data)
        } else {
            Log.d(TAG, "No data payload in message")
        }

        // Check if message contains a notification payload
        message.notification?.let { notification ->
            val title = notification.title ?: getString(R.string.app_name)
            val body = notification.body ?: ""
            Log.d(TAG, "Notification payload: title='$title', body='$body'")
            showNotification(title, body)
        } ?: run {
            Log.d(TAG, "No notification payload in message")
        }
    }

    private fun handleDataPayload(data: Map<String, String>) {
        val type = data["type"]
        Log.d(TAG, "=== Handling data payload ===")
        Log.d(TAG, "Type: $type")
        Log.d(TAG, "All data: $data")

        when (type) {
            "message" -> {
                Log.d(TAG, "→ Message notification")
                Log.d(TAG, "  Sender: ${data["sender_name"]}")
                Log.d(TAG, "  Sender ID: ${data["sender_id"]}")
                sendBroadcast(ACTION_NEW_MESSAGE, data)
                // Refresh chats when app is in foreground
                sendLocalBroadcast(ACTION_NEW_MESSAGE, data)
            }
            "incoming_call" -> {
                Log.d(TAG, "→ Incoming call notification")
                Log.d(TAG, "  Caller: ${data["caller_name"]}")
                Log.d(TAG, "  Caller ID: ${data["caller_id"]}")
                Log.d(TAG, "  Room: ${data["room_name"]}")
                Log.d(TAG, "  Call ID: ${data["call_id"]}")
                sendBroadcast(ACTION_INCOMING_CALL, data)
                sendLocalBroadcast(ACTION_INCOMING_CALL, data)
            }
            "call_accepted" -> {
                Log.d(TAG, "→ Call accepted notification")
                Log.d(TAG, "  Callee: ${data["callee_name"]}")
                Log.d(TAG, "  Room: ${data["room_name"]}")
                sendBroadcast(ACTION_CALL_ACCEPTED, data)
                sendLocalBroadcast(ACTION_CALL_ACCEPTED, data)
            }
            "call_ended" -> {
                Log.d(TAG, "→ Call ended notification")
                Log.d(TAG, "  Ended by: ${data["ended_by_name"]}")
                Log.d(TAG, "  Duration: ${data["duration"]} sec")
                sendBroadcast(ACTION_CALL_ENDED, data)
                sendLocalBroadcast(ACTION_CALL_ENDED, data)
            }
            "call_cancelled" -> {
                Log.d(TAG, "→ Call cancelled notification")
                Log.d(TAG, "  Cancelled by: ${data["caller_name"]}")
                Log.d(TAG, "  Call ID: ${data["call_id"]}")
                sendBroadcast(ACTION_CALL_CANCELLED, data)
                sendLocalBroadcast(ACTION_CALL_CANCELLED, data)
            }
            "call_declined" -> {
                Log.d(TAG, "→ Call declined notification")
                Log.d(TAG, "  Declined by: ${data["callee_name"]}")
                Log.d(TAG, "  Call ID: ${data["call_id"]}")
                sendBroadcast(ACTION_CALL_DECLINED, data)
                sendLocalBroadcast(ACTION_CALL_DECLINED, data)
            }
            "call" -> {
                Log.d(TAG, "→ Generic call notification")
                Log.d(TAG, "  Caller: ${data["caller_name"]}")
                sendBroadcast(ACTION_NEW_CALL, data)
                sendLocalBroadcast(ACTION_NEW_CALL, data)
            }
            "review" -> {
                Log.d(TAG, "→ New review notification")
                Log.d(TAG, "  Reviewer: ${data["reviewer_name"]}")
                Log.d(TAG, "  Rating: ${data["rating"]}")
                sendBroadcast(ACTION_NEW_REVIEW, data)
                sendLocalBroadcast(ACTION_NEW_REVIEW, data)
            }
            else -> {
                Log.w(TAG, "Unknown notification type: $type")
                Log.w(TAG, "Full data: $data")
            }
        }
    }

    private fun sendBroadcast(action: String, data: Map<String, String>) {
        val intent = Intent(action).apply {
            setPackage(packageName)
            data.forEach { (key, value) ->
                putExtra(key, value)
            }
        }
        sendBroadcast(intent)
    }

    private fun sendLocalBroadcast(action: String, data: Map<String, String>) {
        val intent = Intent(action).apply {
            data.forEach { (key, value) ->
                putExtra(key, value)
            }
        }
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    private fun showNotification(title: String, message: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_skills)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(0, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESCRIPTION
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
            Log.d(TAG, "Notification channel created")
        }
    }
}
