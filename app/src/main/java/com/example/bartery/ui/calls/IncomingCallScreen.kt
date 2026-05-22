package com.example.bartery.ui.calls

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.example.bartery.AppGraph
import com.example.bartery.core.fcm.ACTION_CALL_ENDED
import com.example.bartery.core.fcm.ACTION_CALL_CANCELLED
import com.example.bartery.ui.components.NetworkError
import com.example.bartery.ui.components.NetworkErrorCompact
import com.example.bartery.ui.theme.BarteryBg
import com.example.bartery.ui.theme.BarteryGreen
import com.example.bartery.ui.theme.BarteryTextMuted
import com.example.bartery.ui.theme.BarteryTextPrimary

private const val TAG = "Bartery-IncomingCallScreen"

@Composable
fun IncomingCallScreen(
    callId: Long,
    roomName: String,
    callerId: Long,
    callerName: String,
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    viewModel: VideoCallViewModel = viewModel(
        factory = VideoCallViewModelFactory(AppGraph.profileRepository)
    ),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(callId) {
        Log.d(TAG, "IncomingCallScreen launched for callId=$callId")
        viewModel.setupIncomingCall(callId, roomName, callerId, callerName)
    }

    // Handle navigation to Jitsi meeting
    LaunchedEffect(state.shouldNavigateToJitsi) {
        if (state.shouldNavigateToJitsi && !state.roomName.isNullOrEmpty()) {
            viewModel.resetNavigateToJitsi()
            navController?.navigate("jitsi_meeting/${state.roomName}/$callId/$callerName") {
                popUpTo("incoming_call/$callId/$roomName/$callerId/$callerName") { inclusive = true }
            }
        }
    }

    // Handle closing the screen
    LaunchedEffect(state.shouldClose) {
        if (state.shouldClose) {
            viewModel.resetShouldClose()
            navController?.popBackStack()
        }
    }

    // Listen for call ended broadcasts (remote end)
    val callEndedReceiver = remember {
        object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == ACTION_CALL_ENDED) {
                    Log.d(TAG, "Call ended notification received, closing incoming call screen")
                    navController?.popBackStack()
                }
            }
        }
    }

    // Listen for call cancelled broadcasts (remote cancel)
    val callCancelledReceiver = remember {
        object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == ACTION_CALL_CANCELLED) {
                    Log.d(TAG, "Call cancelled notification received, closing incoming call screen")
                    navController?.popBackStack()
                }
            }
        }
    }

    DisposableEffect(Unit) {
        val callEndedFilter = IntentFilter(ACTION_CALL_ENDED)
        LocalBroadcastManager.getInstance(context).registerReceiver(callEndedReceiver, callEndedFilter)
        val callCancelledFilter = IntentFilter(ACTION_CALL_CANCELLED)
        LocalBroadcastManager.getInstance(context).registerReceiver(callCancelledReceiver, callCancelledFilter)
        Log.d(TAG, "Registered call ended and cancelled receivers")
        
        onDispose {
            LocalBroadcastManager.getInstance(context).unregisterReceiver(callEndedReceiver)
            LocalBroadcastManager.getInstance(context).unregisterReceiver(callCancelledReceiver)
            Log.d(TAG, "Unregistered call ended and cancelled receivers")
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
            // Animated incoming call indicator
            IncomingCallAnimation()

            Spacer(modifier = Modifier.height(32.dp))

            // Caller name
            Text(
                text = callerName,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = BarteryTextPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Incoming call status text
            if (state.error != null) {
                NetworkErrorCompact(
                    message = state.error,
                    onRetry = { viewModel.setupIncomingCall(callId, roomName, callerId, callerName) },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Text(
                    text = when {
                        state.isLoading -> "Обработка..."
                        state.isIncomingCall && !state.isCallDeclined -> "Входящий видеозвонок"
                        state.isCallDeclined -> "Звонок отклонён"
                        state.isCallAccepted -> "Звонок принят!"
                        else -> "Входящий видеозвонок"
                    },
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 16.sp,
                    ),
                    color = BarteryTextMuted,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(64.dp))

            // Accept and Decline buttons
            if (state.isIncomingCall && !state.isCallDeclined && !state.isCallAccepted) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Decline button
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        IconButton(
                            onClick = {
                                Log.d(TAG, "Decline call button clicked")
                                viewModel.declineCall(callId)
                            },
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color.Red.copy(alpha = 0.8f)),
                        ) {
                            Icon(
                                imageVector = Icons.Default.CallEnd,
                                contentDescription = "Отклонить",
                                modifier = Modifier.size(32.dp),
                                tint = Color.White,
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Отклонить",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BarteryTextMuted,
                        )
                    }

                    // Accept button
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        IconButton(
                            onClick = {
                                Log.d(TAG, "Accept call button clicked")
                                viewModel.acceptCall(callId)
                            },
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(BarteryGreen.copy(alpha = 0.8f)),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Принять",
                                modifier = Modifier.size(32.dp),
                                tint = Color.White,
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Принять",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BarteryTextMuted,
                        )
                    }
                }
            }

            // Loading indicator
            if (state.isLoading) {
                Spacer(modifier = Modifier.height(24.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = BarteryGreen,
                )
            }
        }
    }
}

@Composable
fun IncomingCallAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "incoming")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scale",
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "alpha",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(120.dp),
    ) {
        // Outer pulsing circle
        Box(
            modifier = Modifier
                .size(100.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(BarteryGreen.copy(alpha = alpha)),
        )

        // Inner circle with icon
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(BarteryGreen),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Videocam,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = Color.White,
            )
        }
    }
}
