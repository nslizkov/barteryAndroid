package com.example.bartery.ui.calls

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.NavController
import com.example.bartery.AppGraph
import com.example.bartery.core.fcm.ACTION_CALL_ENDED
import com.example.bartery.core.network.NetworkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.jitsi.meet.sdk.BroadcastEvent
import org.jitsi.meet.sdk.JitsiMeet
import org.jitsi.meet.sdk.JitsiMeetActivity
import org.jitsi.meet.sdk.JitsiMeetConferenceOptions
import org.jitsi.meet.sdk.JitsiMeetUserInfo
import java.net.URL

private const val TAG = "Bartery-JitsiMeetingScreen"

@Composable
fun JitsiMeetingScreen(
    roomName: String,
    callId: Long,
    displayName: String,
    navController: NavController,
) {
    val context = LocalContext.current

    // ИСПОЛЬЗУЕМ АЛЬТЕРНАТИВНЫЙ СЕРВЕР
    //val serverURL = "https://framatalk.org"

    val serverURL = "https://calls.disroot.org"
    //val serverURL = "https://meet.greenhost.net"
    // 1. Инициализация Jitsi Meet с настройками сервера
    DisposableEffect(Unit) {
        try {
            val serverURL = URL(serverURL)
            val defaultOptions = JitsiMeetConferenceOptions.Builder()
                .setServerURL(serverURL)
                .setFeatureFlag("welcomepage.enabled", false)
                .setFeatureFlag("prejoinpage.enabled", false)
                .build()
            JitsiMeet.setDefaultConferenceOptions(defaultOptions)
        } catch (e: Exception) {
            Log.e(TAG, "Error setting default options", e)
        }
        onDispose { }
    }

    // 2. Основная логика конференции
    DisposableEffect(roomName) {
        val intentFilter = IntentFilter().apply {
            addAction(BroadcastEvent.Type.CONFERENCE_TERMINATED.action)
            addAction(BroadcastEvent.Type.READY_TO_CLOSE.action)
        }

        val broadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val event = BroadcastEvent(intent)
                if (event.type == BroadcastEvent.Type.CONFERENCE_TERMINATED ||
                    event.type == BroadcastEvent.Type.READY_TO_CLOSE) {
                    Log.d(TAG, "Jitsi conference ended")
                    navController.popBackStack()
                }
            }
        }

        LocalBroadcastManager.getInstance(context).registerReceiver(
            broadcastReceiver,
            intentFilter
        )

        // Подготовка данных пользователя (чтобы сразу зайти с именем)
        val userInfo = JitsiMeetUserInfo().apply {
            setDisplayName(displayName)
        }

        // Очищаем имя комнаты от пробелов и спецсимволов
        val cleanRoom = roomName.trim().replace(" ", "_")

        val options = JitsiMeetConferenceOptions.Builder()
            .setServerURL(URL(serverURL))
            .setRoom(cleanRoom)
            .setUserInfo(userInfo)
            .setAudioMuted(false)
            .setVideoMuted(false)
            .setAudioOnly(false)
            // Флаги для отключения лишних окон
            .setFeatureFlag("prejoinpage.enabled", false) // Отключает страницу настройки
            .setFeatureFlag("lobby.enabled", false)       // Отключает зал ожидания
            .setFeatureFlag("requireDisplayName", false) // Не спрашивать имя
            .setFeatureFlag("welcomepage.enabled", false)
            .setFeatureFlag("prejoinpage.hideDisplayName", true)
            // Убираем лишние кнопки интерфейса
            .setFeatureFlag("invite.enabled", false)
            .setFeatureFlag("help.enabled", false)
            .build()

        Log.d(TAG, "Launching Jitsi at $serverURL for room: $cleanRoom")
        JitsiMeetActivity.launch(context, options)

        onDispose {
            LocalBroadcastManager.getInstance(context).unregisterReceiver(broadcastReceiver)
        }
    }

    // 3. Слушатель завершения звонка через FCM/Broadcast
    val callEndedReceiver = remember {
        object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == ACTION_CALL_ENDED) {
                    Log.d(TAG, "Remote call end received")
                    navController.popBackStack()
                }
            }
        }
    }

    DisposableEffect(Unit) {
        LocalBroadcastManager.getInstance(context).registerReceiver(
            callEndedReceiver,
            IntentFilter(ACTION_CALL_ENDED)
        )
        onDispose {
            LocalBroadcastManager.getInstance(context).unregisterReceiver(callEndedReceiver)
        }
    }

    // 4. API-вызов завершения звонка при уходе с экрана
    DisposableEffect(callId) {
        onDispose {
            GlobalScope.launch(Dispatchers.IO) {
                try {
                    AppGraph.profileRepository.endCall(callId)
                } catch (e: Exception) {
                    Log.e(TAG, "Error ending call API", e)
                }
            }
        }
    }
}
