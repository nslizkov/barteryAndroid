package com.example.bartery.ui.calls

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import coil.compose.SubcomposeAsyncImage
import com.example.bartery.AppGraph
import com.example.bartery.core.fcm.ACTION_CALL_ENDED
import com.example.bartery.core.fcm.ACTION_CALL_CANCELLED
import com.example.bartery.core.fcm.ACTION_CALL_DECLINED
import com.example.bartery.ui.components.NetworkError
import com.example.bartery.ui.components.NetworkErrorCompact
import com.example.bartery.ui.theme.*

private const val TAG = "Bartery-VideoCallScreen"

@Composable
fun VideoCallScreen(
    calleeId: Long,
    calleeName: String,
    calleeAvatarUrl: String? = null,
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    viewModel: VideoCallViewModel = viewModel(
        factory = VideoCallViewModelFactory(AppGraph.profileRepository)
    ),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    val resolvedAvatar = AppGraph.resolveImageUrl(calleeAvatarUrl)

    val initials = calleeName.split(" ").let { parts ->
        when {
            parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
            calleeName.isNotBlank() -> calleeName.take(2).uppercase()
            else -> "??"
        }
    }

    LaunchedEffect(calleeId) {
        Log.d(TAG, "VideoCallScreen launched for calleeId=$calleeId")
        viewModel.startCall(calleeId, calleeName)
    }

    // Register broadcast receiver for call declined notification
    DisposableEffect(Unit) {
        val callDeclinedReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == ACTION_CALL_DECLINED) {
                    Log.d(TAG, "Call declined notification received, updating UI")
                    viewModel.handleCallDeclined()
                }
            }
        }

        val filterDeclined = IntentFilter(ACTION_CALL_DECLINED)
        LocalBroadcastManager.getInstance(context).registerReceiver(callDeclinedReceiver, filterDeclined)

        onDispose {
            LocalBroadcastManager.getInstance(context).unregisterReceiver(callDeclinedReceiver)
        }
    }

    // Register broadcast receiver for call ended notification (when other user hangs up)
    DisposableEffect(Unit) {
        val callEndedReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == ACTION_CALL_ENDED) {
                    Log.d(TAG, "Call ended notification received, updating UI")
                    viewModel.handleCallEnded()
                }
            }
        }

        val filterEnded = IntentFilter(ACTION_CALL_ENDED)
        LocalBroadcastManager.getInstance(context).registerReceiver(callEndedReceiver, filterEnded)

        onDispose {
            LocalBroadcastManager.getInstance(context).unregisterReceiver(callEndedReceiver)
        }
    }

    // Handle call declined/cancelled/ended state - navigate back
    LaunchedEffect(state.shouldClose) {
        if (state.shouldClose) {
            Log.d(TAG, "shouldClose triggered, navigating back")
            navController?.popBackStack()
            viewModel.resetShouldClose()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BarteryBg),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        ) {

            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(BarteryGreen.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center,
            ) {
                if (!resolvedAvatar.isNullOrBlank()) {
                    SubcomposeAsyncImage(
                        model = resolvedAvatar,
                        imageLoader = AppGraph.imageLoader,
                        contentDescription = "Avatar",
                        modifier = Modifier.fillMaxSize(),
                        loading = { Text(initials) },
                        error = { Text(initials) }
                    )
                } else {
                    Text(
                        text = initials,
                        color = BarteryGreen,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = calleeName,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = BarteryTextPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (state.error != null) {
                NetworkErrorCompact(
                    message = state.error,
                    onRetry = { viewModel.startCall(calleeId, calleeName) },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Text(
                    text = when {
                        state.isLoading -> "Подключение..."
                        state.isCalling -> "Вызываем..."
                        state.isCallDeclined -> "Звонок отклонён"
                        state.isCallCancelled -> "Звонок отменён"
                        state.isCallAccepted -> "Звонок принят!"
                        state.isCallEnded -> "Звонок завершён"
                        else -> "Вызываем..."
                    },
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                    color = BarteryTextMuted,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Show cancel button only when calling and not declined/cancelled/ended
            if (state.isCalling && !state.isLoading && !state.isCallDeclined && !state.isCallCancelled && !state.isCallEnded) {
                IconButton(
                    onClick = {
                        viewModel.cancelCall()
                    },
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.Red.copy(alpha = 0.8f)),
                ) {
                    Icon(
                        imageVector = Icons.Default.CallEnd,
                        contentDescription = "Отменить звонок",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text("Отменить звонок", color = BarteryTextMuted)
            }

            if (state.isLoading) {
                Spacer(modifier = Modifier.height(24.dp))
                CircularProgressIndicator(color = BarteryGreen)
            }
        }
    }
}
