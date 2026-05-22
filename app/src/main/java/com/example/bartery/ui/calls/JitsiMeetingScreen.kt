package com.example.bartery.ui.calls

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.NavController
import com.example.bartery.AppGraph
import com.example.bartery.core.fcm.ACTION_CALL_ENDED
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.jitsi.meet.sdk.*
import java.net.URL

private const val TAG = "Bartery-JitsiMeetingScreen"
private const val ACTION_CONFERENCE_TERMINATED = "org.jitsi.meet.sdk.ConferenceTerminated"

@Composable
fun JitsiMeetingScreen(
    roomName: String,
    callId: Long,
    displayName: String,
    avatarUrl: String? = null,
    navController: NavController,
) {
    val context = LocalContext.current
    val serverURL = "https://meet.ffmuc.net" //""https://calls.disroot.org"

    DisposableEffect(Unit) {
        try {
            JitsiMeet.setDefaultConferenceOptions(
                JitsiMeetConferenceOptions.Builder()
                    .setServerURL(URL(serverURL))
                    .setFeatureFlag("welcomepage.enabled", false)
                    .setFeatureFlag("prejoinpage.enabled", false)
                    .build()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error setting default options", e)
        }
        onDispose {}
    }

    DisposableEffect(roomName) {

        val userInfo = JitsiMeetUserInfo().apply {
            setDisplayName(displayName)

            val resolvedAvatar = AppGraph.resolveImageUrl(avatarUrl)
            if (!resolvedAvatar.isNullOrBlank()) {
                try {
                    setAvatar(URL(resolvedAvatar))
                } catch (e: Exception) {
                    Log.e(TAG, "Invalid avatar URL", e)
                }
            }
        }

        val cleanRoom = roomName.trim().replace(" ", "_")

        val options = JitsiMeetConferenceOptions.Builder()
            .setServerURL(URL(serverURL))
            .setRoom(cleanRoom)
            .setUserInfo(userInfo)
            .setAudioMuted(false)
            .setVideoMuted(false)
            .setAudioOnly(false)
            .setFeatureFlag("prejoinpage.enabled", false)
            .setFeatureFlag("lobby.enabled", false)
            .setFeatureFlag("requireDisplayName", false)
            .setFeatureFlag("welcomepage.enabled", false)
            .setFeatureFlag("invite.enabled", false)
            .setFeatureFlag("help.enabled", false)
            .build()

        Log.d(TAG, "Launching Jitsi room: $cleanRoom")

        JitsiMeetActivity.launch(context, options)

        onDispose {}
    }

    // Listen for Jitsi conference terminated event (when user hangs up from Jitsi)
    DisposableEffect(callId) {
        val conferenceTerminatedReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                Log.d(TAG, "Jitsi conference terminated event received")
                // Notify server that call ended
                GlobalScope.launch(Dispatchers.IO) {
                    try {
                        AppGraph.profileRepository.endCall(callId)
                        Log.d(TAG, "Call ended API called for callId=$callId")
                    } catch (e: Exception) {
                        Log.e(TAG, "Error ending call API", e)
                    }
                }
                // Navigate back
                navController.popBackStack()
            }
        }

        val filter = IntentFilter(ACTION_CONFERENCE_TERMINATED)
        LocalBroadcastManager.getInstance(context).registerReceiver(conferenceTerminatedReceiver, filter)
        Log.d(TAG, "Registered ConferenceTerminated receiver")

        onDispose {
            LocalBroadcastManager.getInstance(context).unregisterReceiver(conferenceTerminatedReceiver)
            Log.d(TAG, "Unregistered ConferenceTerminated receiver")
        }
    }

    // Listen for call ended broadcast (from FCM - when other user hangs up)
    DisposableEffect(callId) {
        val callEndedReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                Log.d(TAG, "Call ended broadcast received from FCM")
                // Navigate back to previous screen
                navController.popBackStack()
            }
        }

        val filter = IntentFilter(ACTION_CALL_ENDED)
        LocalBroadcastManager.getInstance(context).registerReceiver(callEndedReceiver, filter)
        Log.d(TAG, "Registered ACTION_CALL_ENDED receiver")

        onDispose {
            LocalBroadcastManager.getInstance(context).unregisterReceiver(callEndedReceiver)
            Log.d(TAG, "Unregistered ACTION_CALL_ENDED receiver")
        }
    }
}
