package com.example.bartery.ui.tabs

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.example.bartery.AppGraph
import com.example.bartery.core.fcm.ACTION_NEW_MESSAGE
import com.example.bartery.data.profile.ProfileRepository
import com.example.bartery.data.profile.model.ConversationDto
import com.example.bartery.navigation.MainRoute
import com.example.bartery.ui.components.*
import com.example.bartery.ui.theme.BarteryBg
import com.example.bartery.ui.theme.BarteryBorder
import com.example.bartery.ui.theme.BarteryGreen
import com.example.bartery.ui.theme.BarteryTextMuted
import com.example.bartery.ui.theme.BarteryTextPrimary
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val TAG = "Bartery-ChatsScreen"
private const val NAV_TAG = "Bartery-ChatsScreen-Nav"

@Composable
fun ChatsScreen(
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    viewModel: ChatViewModel = viewModel(
        factory = ChatViewModelFactory(AppGraph.profileRepository)
    ),
) {
    Log.d(NAV_TAG, "ChatsScreen Composable called: viewModel=${viewModel.hashCode()}")
    val state by viewModel.state.collectAsState()
    Log.d(NAV_TAG, "State collected: conversations=${state.conversations.size}, otherUser=${state.otherUser?.id}")

    LaunchedEffect(Unit) {
        Log.d(NAV_TAG, "ChatsScreen LaunchedEffect(Unit) - loading conversations")
        viewModel.loadConversations()
    }

    // Listen for new message broadcasts to refresh conversations
    val context = LocalContext.current
    val currentViewModel by rememberUpdatedState(viewModel)
    val messageReceiver = remember {
        object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == ACTION_NEW_MESSAGE) {
                    Log.d(TAG, "Received new message broadcast, refreshing conversations")
                    currentViewModel.refreshConversationsOnNewMessage()
                }
            }
        }
    }

    DisposableEffect(Unit) {
        Log.d(NAV_TAG, "ChatsScreen entered composition")
        val localBroadcastManager = LocalBroadcastManager.getInstance(context)
        localBroadcastManager.registerReceiver(messageReceiver, IntentFilter(ACTION_NEW_MESSAGE))
        Log.d(TAG, "Registered broadcast receiver for new messages")
        onDispose {
            localBroadcastManager.unregisterReceiver(messageReceiver)
            Log.d(TAG, "Unregistered broadcast receiver")
            Log.d(NAV_TAG, "ChatsScreen left composition")
        }
    }

    // Handle navigation to chat screen
    LaunchedEffect(state.otherUser) {
        Log.d(NAV_TAG, "LaunchedEffect(state.otherUser) triggered: otherUser=${state.otherUser?.id}, navController=$navController")
        state.otherUser?.let { user ->
            Log.d(NAV_TAG, "Navigating to chat with userId=${user.id}")
            try {
                navController?.navigate("chat/${user.id}")
                Log.d(NAV_TAG, "Navigation command executed for userId=${user.id}")
            } catch (e: Exception) {
                Log.e(NAV_TAG, "Navigation failed for userId=${user.id}", e)
            }
            viewModel.setOtherUser(null) // Reset after navigation
            Log.d(NAV_TAG, "Reset otherUser to null after navigation")
        } ?: run {
            Log.d(NAV_TAG, "No otherUser to navigate to")
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BarteryBg),
    ) {
        when {
            state.loading && state.conversations.isEmpty() -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            state.error != null && state.conversations.isEmpty() -> {
                ErrorState(
                    error = state.error ?: "Unknown error",
                    isAuthError = state.hasAuthError,
                    onRetry = {
                        viewModel.clearError()
                        viewModel.loadConversations()
                    },
                    onLogin = {
                        // Navigate to login screen
                        navController?.navigate("login") {
                            popUpTo(MainRoute.Chats) { inclusive = true }
                        }
                    },
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 6.dp),
                ) {
                    // Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .padding(16.dp),
                    ) {
                        Text(
                            text = "Сообщения",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 18.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = BarteryTextPrimary,
                        )
                        /*
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${state.conversations.size} диалогов",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                            ),
                            color = BarteryTextMuted,
                        )
                        */
                    }

                    HorizontalDivider(color = BarteryBorder.copy(alpha = 0.3f))

                    // Conversations list or empty state
                    if (state.conversations.isEmpty() && !state.loading) {
                        EmptyState(modifier = Modifier.fillMaxSize())
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(0.dp),
                        ) {
                            items(state.conversations) { conversation ->
                                ConversationItem(
                                    conversation = conversation,
                                    onClick = {
                                        Log.d(NAV_TAG, "Conversation clicked: userId=${conversation.id}, username=${conversation.username}")
                                        Log.d(TAG, "Setting otherUser in ViewModel: id=${conversation.id}")
                                        viewModel.setOtherUser(conversation)
                                        Log.d(NAV_TAG, "otherUser set, triggering navigation LaunchedEffect")
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorState(
    error: String,
    isAuthError: Boolean,
    onRetry: () -> Unit,
    onLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isAuthError) {
        Column(
            modifier = modifier
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Требуется авторизация",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = BarteryTextPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = BarteryTextMuted,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onLogin,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BarteryGreen,
                ),
            ) {
                Text("Войти в аккаунт")
            }
        }
    } else {
        NetworkError(
            message = error,
            onRetry = onRetry,
            modifier = modifier,
        )
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Здесь пока пусто, не стесняйтесь и напишите кому-то",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = BarteryTextPrimary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "(✧ᗜ✧)",
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = 48.sp,
            ),
            color = BarteryTextMuted,
        )
    }
}

@Composable
private fun ConversationItem(
    conversation: ConversationDto,
    onClick: () -> Unit,
) {
    val initials = conversation.fullName?.split(" ")?.let { parts ->
        when {
            parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
            conversation.fullName.isNotEmpty() -> conversation.fullName.take(2).uppercase()
            else -> conversation.username.take(2).uppercase()
        }
    } ?: conversation.username.take(2).uppercase()

    val timeString = conversation.lastAt?.let { formatTime(it) } ?: ""

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .clickable(onClick = onClick),
        color = Color.White,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (conversation.avatarUrl.isNullOrBlank()) BarteryGreen else Color.Transparent),
                contentAlignment = Alignment.Center,
            ) {
                if (!conversation.avatarUrl.isNullOrBlank()) {
                    val resolvedUrl = AppGraph.resolveImageUrl(conversation.avatarUrl)
                    Log.d(TAG, "ChatsScreen: Loading conversation avatar - raw=${conversation.avatarUrl}, resolved=$resolvedUrl, username=${conversation.username}")
                    if (resolvedUrl != null) {
                        val initials = conversation.fullName?.split(" ")?.let { parts ->
                            when {
                                parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                                conversation.fullName.isNotEmpty() -> conversation.fullName.take(2).uppercase()
                                else -> conversation.username.take(2).uppercase()
                            }
                        } ?: conversation.username.take(2).uppercase()
                        SubcomposeAsyncImage(
                            model = resolvedUrl,
                            contentDescription = "Avatar of ${conversation.username}",
                            modifier = Modifier.fillMaxSize(),
                            imageLoader = AppGraph.imageLoader,
                            loading = {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                        ),
                                    )
                                }
                            },
                            error = {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                        ),
                                    )
                                }
                            },
                        )
                    } else {
                        Log.e(TAG, "ChatsScreen: resolvedUrl is null for avatarUrl=${conversation.avatarUrl}, showing initials")
                        // Show initials as fallback
                        val initials = conversation.fullName?.split(" ")?.let { parts ->
                            when {
                                parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                                conversation.fullName.isNotEmpty() -> conversation.fullName.take(2).uppercase()
                                else -> conversation.username.take(2).uppercase()
                            }
                        } ?: conversation.username.take(2).uppercase()
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            ),
                        )
                    }
                } else {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        ),
                    )
                }
            }

            // Name and last message
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = conversation.fullName?.takeIf { it.isNotBlank() } ?: conversation.username,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = BarteryTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = conversation.lastMessage ?: "Нет сообщений",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    ),
                    color = BarteryTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Time and unread badge
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = timeString,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 10.sp,
                        lineHeight = 15.sp,
                    ),
                    color = BarteryTextMuted,
                )
                conversation.unread?.let { unread ->
                    if (unread.isNotBlank() && unread != "0") {
                        Surface(
                            modifier = Modifier
                                .size(20.dp),
                            shape = CircleShape,
                            color = BarteryGreen,
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                Text(
                                    text = unread,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        lineHeight = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTime(isoString: String): String {
    return try {
        val formatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
        // Handle ISO 8601 with 'Z' timezone indicator by removing it
        val cleanString = isoString.replace("Z", "")
        val dateTime = LocalDateTime.parse(cleanString)
        dateTime.format(formatter)
    } catch (e: Exception) {
        Log.e(TAG, "Error parsing time: $isoString", e)
        ""
    }
}

class ChatViewModelFactory(
    private val profileRepository: ProfileRepository,
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChatViewModel(profileRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
