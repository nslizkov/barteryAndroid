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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.example.bartery.AppGraph
import com.example.bartery.core.fcm.ACTION_NEW_MESSAGE
import com.example.bartery.data.profile.model.ConversationDto
import com.example.bartery.data.profile.model.MessageDto
import com.example.bartery.navigation.MainRoute
import com.example.bartery.ui.components.NetworkError
import com.example.bartery.ui.theme.BarteryBg
import com.example.bartery.ui.theme.BarteryBorder
import com.example.bartery.ui.theme.BarteryGreen
import com.example.bartery.ui.theme.BarteryOnGreen
import com.example.bartery.ui.theme.BarteryTextMuted
import com.example.bartery.ui.theme.BarteryTextPrimary
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val TAG = "Bartery-ChatScreen"

// Additional tag for lifecycle tracking
private const val LIFE_CYCLE_TAG = "Bartery-ChatScreen-Lifecycle"

@Composable
fun ChatScreen(
    userId: Long,
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    viewModel: ChatViewModel = viewModel(
        factory = ChatViewModelFactory(AppGraph.profileRepository)
    ),
) {
    Log.d(LIFE_CYCLE_TAG, "ChatScreen Composable called with userId=$userId, navController=$navController")
    Log.d(TAG, "ChatScreen Composable called: userId=$userId, viewModel=${viewModel.hashCode()}")
    
    val state by viewModel.state.collectAsState()
    Log.d(LIFE_CYCLE_TAG, "State collected: messages=${state.messages.size}, otherUser=${state.otherUser?.id}, loading=${state.loading}, error=${state.error}")
    
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(userId) {
        Log.d(LIFE_CYCLE_TAG, "LaunchedEffect(userId) triggered with userId=$userId")
        Log.d(TAG, "Starting load operations for userId: $userId")
        try {
            viewModel.loadUserProfile(userId)
            Log.d(TAG, "loadUserProfile called for userId: $userId")
            viewModel.loadMessages(userId)
            Log.d(TAG, "loadMessages called for userId: $userId")
        } catch (e: Exception) {
            Log.e(TAG, "Exception in LaunchedEffect(userId)", e)
        }
        // Scroll to bottom after messages load
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size - 1)
            Log.d(TAG, "Scrolled to bottom: ${state.messages.size} messages")
        }
    }
    
    // Log when ChatScreen enters composition
    // Listen for new message broadcasts to refresh messages
    val context = LocalContext.current
    val currentViewModel by rememberUpdatedState(viewModel)
    val messageReceiver = remember {
        object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == ACTION_NEW_MESSAGE) {
                    Log.d(TAG, "Received new message broadcast in ChatScreen, refreshing messages")
                    currentViewModel.refreshMessagesOnNewMessage()
                }
            }
        }
    }

    DisposableEffect(Unit) {
        Log.d(LIFE_CYCLE_TAG, "ChatScreen entered composition: userId=$userId")
        val localBroadcastManager = LocalBroadcastManager.getInstance(context)
        localBroadcastManager.registerReceiver(messageReceiver, IntentFilter(ACTION_NEW_MESSAGE))
        Log.d(TAG, "Registered broadcast receiver for new messages in ChatScreen")
        onDispose {
            localBroadcastManager.unregisterReceiver(messageReceiver)
            Log.d(TAG, "Unregistered broadcast receiver in ChatScreen")
            Log.d(LIFE_CYCLE_TAG, "ChatScreen left composition: userId=$userId")
        }
    }

    LaunchedEffect(state.messages.size) {
        Log.d(LIFE_CYCLE_TAG, "LaunchedEffect(messages.size) triggered: size=${state.messages.size}")
        // Auto-scroll when new message arrives
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size - 1)
            Log.d(TAG, "Auto-scrolled to bottom: ${state.messages.size} messages")
        }
    }

    // Periodically refresh messages to get updated read status
    LaunchedEffect(userId) {
        while (true) {
            kotlinx.coroutines.delay(10_000) // Refresh every 10 seconds
            Log.d(TAG, "Periodic refresh: checking for read status updates")
            viewModel.refreshMessagesOnNewMessage()
        }
    }
    
    // Track state changes
    LaunchedEffect(state.loading, state.error, state.otherUser) {
        Log.d(LIFE_CYCLE_TAG, "State changed: loading=${state.loading}, error=${state.error}, otherUser=${state.otherUser?.id}")
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BarteryBg),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Header
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = BarteryBg,
                shadowElevation = 0.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Back button (icon only, larger)
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            modifier = Modifier
                                .size(28.dp)
                                .clickable {
                                    Log.d(TAG, "Back button clicked")
                                    navController?.popBackStack()
                                },
                            tint = BarteryTextMuted,
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        // User info in header (clickable to profile)
                        state.otherUser?.let { user ->
                            Log.d(LIFE_CYCLE_TAG, "Rendering header for otherUser: id=${user.id}, username=${user.username}")
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        navController?.navigate("user_profile/${user.id}")
                                    },
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val initials = user.fullName?.split(" ")?.let { parts ->
                                    when {
                                        parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                                        user.fullName.isNotEmpty() -> user.fullName.take(2).uppercase()
                                        else -> user.username.take(2).uppercase()
                                    }
                                } ?: user.username.take(2).uppercase()

                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (user.avatarUrl.isNullOrBlank()) BarteryGreen else Color.Transparent),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (!user.avatarUrl.isNullOrBlank()) {
                                        val resolvedUrl = AppGraph.resolveImageUrl(user.avatarUrl)
                                        Log.d(TAG, "ChatScreen: Loading chat header avatar - raw=${user.avatarUrl}, resolved=$resolvedUrl, username=${user.username}")
                                        if (resolvedUrl != null) {
                                            val initials = user.fullName?.split(" ")?.let { parts ->
                                                when {
                                                    parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                                                    user.fullName.isNotEmpty() -> user.fullName.take(2).uppercase()
                                                    else -> user.username.take(2).uppercase()
                                                }
                                            } ?: user.username.take(2).uppercase()
                                            SubcomposeAsyncImage(
                                                model = resolvedUrl,
                                                contentDescription = "Avatar of ${user.username}",
                                                modifier = Modifier.fillMaxSize(),
                                                imageLoader = AppGraph.imageLoader,
                                                loading = {
                                                    Box(
                                                        modifier = Modifier.fillMaxSize(),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Text(
                                                            text = initials,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontSize = 10.sp,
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
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color.White,
                                                            ),
                                                        )
                                                    }
                                                },
                                            )
                                        } else {
                                            Log.e(TAG, "ChatScreen: resolvedUrl is null for avatarUrl=${user.avatarUrl}, showing initials")
                                            // Show initials as fallback
                                            val initials = user.fullName?.split(" ")?.let { parts ->
                                                when {
                                                    parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                                                    user.fullName.isNotEmpty() -> user.fullName.take(2).uppercase()
                                                    else -> user.username.take(2).uppercase()
                                                }
                                            } ?: user.username.take(2).uppercase()
                                            Text(
                                                text = initials,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                ),
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = initials,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                            ),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = user.fullName?.takeIf { it.isNotBlank() } ?: user.username,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 14.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.Medium,
                                        ),
                                        color = BarteryTextPrimary,
                                        maxLines = 1,
                                    )
                                    // Show username as @handle only if displayName is different from username
                                    if (user.fullName?.takeIf { it.isNotBlank() } != null) {
                                        Text(
                                            text = "@${user.username}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = 10.sp,
                                                lineHeight = 15.sp,
                                            ),
                                            color = BarteryTextMuted,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }

                        // Video call button
                        IconButton(
                            onClick = {
                                val calleeId = state.otherUser?.id
                                val calleeName = state.otherUser?.fullName?.takeIf { it.isNotBlank() }
                                    ?: state.otherUser?.username
                                if (calleeId != null && calleeName != null) {
                                    Log.d(TAG, "Video call button clicked for userId=$calleeId, name=$calleeName")
                                    navController?.navigate("video_call/$calleeId/$calleeName")
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Videocam,
                                contentDescription = "Видеозвонок",
                                modifier = Modifier.size(28.dp),
                                tint = BarteryGreen,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = BarteryBorder.copy(alpha = 0.3f))

            // Messages area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp, bottom = 28.dp),
            ) {
                when {
                    state.loading && state.messages.isEmpty() -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = BarteryGreen,
                        )
                    }

                    state.error != null -> {
                        NetworkError(
                            message = state.error,
                            onRetry = { viewModel.loadMessages(userId) },
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }

                    state.messages.isEmpty() -> {
                        Text(
                            text = "Нет сообщений. Начните диалог!",
                            color = BarteryTextMuted,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }

                    else -> {
                        Log.d(LIFE_CYCLE_TAG, "Rendering messages: ${state.messages.size} messages, otherUser=${state.otherUser?.id}")
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            state = listState,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(state.messages) { message ->
                                Log.d(TAG, "Rendering message item: id=${message.id}")
                                MessageItem(
                                    message = message,
                                    isCurrentUser = message.senderId != state.otherUser?.id,
                                )
                            }
                        }
                    }
                }
            }

            // Input area
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = BarteryBg,
                shadowElevation = 0.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    HorizontalDivider(modifier = Modifier.fillMaxWidth())

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Message input
                        OutlinedTextField(
                            value = state.messageText,
                            onValueChange = viewModel::onMessageTextChange,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .focusRequester(focusRequester),
                            placeholder = {
                                Text(
                                    text = "Напишите сообщение...",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 14.sp,
                                        lineHeight = 17.sp,
                                    ),
                                    color = BarteryTextMuted,
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                imeAction = if (state.messageText.isNotBlank()) ImeAction.Send else ImeAction.None
                            ),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (state.messageText.isNotBlank()) {
                                        viewModel.sendMessage()
                                        coroutineScope.launch {
                                            focusRequester.freeFocus()
                                        }
                                    }
                                }
                            ),
                            shape = RoundedCornerShape(10.dp),
                            colors = androidx.compose.material3.TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                disabledContainerColor = Color.White,
                                focusedIndicatorColor = BarteryBorder,
                                unfocusedIndicatorColor = BarteryBorder,
                            ),
                        )

                        // Send button
                        Surface(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(
                                    enabled = state.messageText.isNotBlank() && !state.sending,
                                    onClick = viewModel::sendMessage,
                                ),
                            color = if (state.messageText.isNotBlank() && !state.sending) BarteryGreen else BarteryBorder,
                            contentColor = if (state.messageText.isNotBlank() && !state.sending) BarteryOnGreen else BarteryTextMuted,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (state.sending) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White,
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Send,
                                        contentDescription = "Отправить",
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageItem(
    message: MessageDto,
    isCurrentUser: Boolean,
) {
    Log.d(TAG, "Rendering MessageItem: id=${message.id}, senderId=${message.senderId}, isCurrentUser=$isCurrentUser, isRead=${message.isRead}")
    val timeString = try {
        val formatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
        // Handle ISO 8601 with 'Z' timezone indicator by removing it
        val cleanString = message.createdAt.replace("Z", "")
        val dateTime = LocalDateTime.parse(cleanString)
        dateTime.format(formatter)
    } catch (e: Exception) {
        Log.e(TAG, "Error parsing message time: ${message.createdAt}", e)
        ""
    }
    Log.d(TAG, "MessageItem rendered successfully: id=${message.id}")

    // Determine if message is read (isRead == 1 means read)
    val isRead = message.isRead == 1

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isCurrentUser) Arrangement.End else Arrangement.Start,
    ) {
        // For current user's messages, adjust saturation based on read status
        // Read messages: dark (full saturation), Unread messages: light (faded)
        val backgroundColor = when {
            isCurrentUser && isRead -> BarteryGreen
            isCurrentUser && !isRead -> BarteryGreen.copy(alpha = 0.6f)
            else -> Color(0xFFE4F3EA)
        }

        val textColor = when {
            isCurrentUser && isRead -> Color.White
            isCurrentUser && !isRead -> Color.White.copy(alpha = 0.85f)
            else -> Color(0xFF002A17)
        }

        val timeColor = when {
            isCurrentUser && isRead -> Color.White.copy(alpha = 0.7f)
            isCurrentUser && !isRead -> Color.White.copy(alpha = 0.5f)
            else -> BarteryTextMuted
        }

        Surface(
            modifier = Modifier
                .widthIn(max = 268.5.dp)
                .heightIn(min = 40.dp),
            shape = RoundedCornerShape(16.dp),
            color = backgroundColor,
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 23.sp,
                    ),
                    color = textColor,
                    maxLines = Int.MAX_VALUE,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 10.sp,
                            lineHeight = 15.sp,
                        ),
                        color = timeColor,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
}
