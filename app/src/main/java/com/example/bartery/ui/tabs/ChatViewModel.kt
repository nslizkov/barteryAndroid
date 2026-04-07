package com.example.bartery.ui.tabs

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bartery.core.network.NetworkResult
import com.example.bartery.data.profile.ProfileRepository
import com.example.bartery.data.profile.model.ConversationDto
import com.example.bartery.data.profile.model.MessageDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "Bartery-ChatViewModel"
private const val STATE_TAG = "Bartery-ChatViewModel-State"

data class ChatState(
    val loading: Boolean = false,
    val conversations: List<ConversationDto> = emptyList(),
    val messages: List<MessageDto> = emptyList(),
    val otherUser: ConversationDto? = null,
    val messageText: String = "",
    val sending: Boolean = false,
    val error: String? = null,
    val hasAuthError: Boolean = false,
)

class ChatViewModel(
    private val profileRepository: ProfileRepository,
) : ViewModel() {

    init {
        Log.d(STATE_TAG, "ChatViewModel created: ${hashCode()}")
    }
    
    private val _state = MutableStateFlow(ChatState())
    val state: StateFlow<ChatState> = _state.asStateFlow()
    
    override fun onCleared() {
        super.onCleared()
        Log.d(STATE_TAG, "ChatViewModel cleared: ${hashCode()}")
    }

    fun loadConversations() {
        Log.d(STATE_TAG, "loadConversations() called")
        viewModelScope.launch {
            Log.d(STATE_TAG, "Before loadConversations: loading=${_state.value.loading}, conversations=${_state.value.conversations.size}")
            _state.value = _state.value.copy(loading = true, error = null, hasAuthError = false)
            Log.d(STATE_TAG, "State updated: loading=true")
            
            when (val result = profileRepository.getConversations()) {
                is NetworkResult.Success -> {
                    Log.d(TAG, "loadConversations success: ${result.value.conversations.size} conversations")
                    Log.d(STATE_TAG, "Repository returned ${result.value.conversations.size} conversations")
                    result.value.conversations.forEach { conv ->
                        Log.d(TAG, "Conversation: id=${conv.id}, username=${conv.username}, avatarUrl=${conv.avatarUrl}")
                    }
                    // Sort conversations by lastAt timestamp (most recent first)
                    val sortedConversations = result.value.conversations.sortedByDescending {
                        it.lastAt ?: ""
                    }
                    Log.d(STATE_TAG, "Sorted ${sortedConversations.size} conversations by lastAt (descending)")
                    _state.value = _state.value.copy(
                        conversations = sortedConversations,
                        loading = false,
                    )
                    Log.d(STATE_TAG, "State updated: loading=false, conversations=${sortedConversations.size}")
                }
                is NetworkResult.Error -> {
                    Log.e(TAG, "loadConversations error: ${result.message} (code: ${result.httpCode})")
                    Log.e(STATE_TAG, "Repository error: ${result.message} (code: ${result.httpCode})")
                    val errorMsg = when (result.httpCode) {
                        401 -> "Требуется авторизация. Пожалуйста, войдите в аккаунт."
                        else -> result.message ?: "Ошибка загрузки диалогов"
                    }
                    _state.value = _state.value.copy(
                        loading = false,
                        error = errorMsg,
                        hasAuthError = result.httpCode == 401,
                    )
                    Log.d(STATE_TAG, "State updated: loading=false, error=$errorMsg, hasAuthError=${result.httpCode == 401}")
                }
            }
        }
    }

    fun loadMessages(userId: Long) {
        Log.d(STATE_TAG, "loadMessages(userId=$userId) called")
        viewModelScope.launch {
            Log.d(STATE_TAG, "Before loadMessages: loading=${_state.value.loading}, messages=${_state.value.messages.size}")
            _state.value = _state.value.copy(loading = true, error = null, hasAuthError = false)
            Log.d(STATE_TAG, "State updated: loading=true")
            
            when (val result = profileRepository.getMessages(userId)) {
                is NetworkResult.Success -> {
                    Log.d(TAG, "loadMessages success: ${result.value.messages.size} messages")
                    Log.d(STATE_TAG, "Repository returned ${result.value.messages.size} messages")
                    _state.value = _state.value.copy(
                        messages = result.value.messages,
                        loading = false,
                    )
                    Log.d(STATE_TAG, "State updated: loading=false, messages=${result.value.messages.size}")
                }
                is NetworkResult.Error -> {
                    Log.e(TAG, "loadMessages error: ${result.message} (code: ${result.httpCode})")
                    Log.e(STATE_TAG, "Repository error: ${result.message} (code: ${result.httpCode})")
                    val errorMsg = when (result.httpCode) {
                        401 -> "Требуется авторизация. Пожалуйста, войдите в аккаунт."
                        else -> result.message ?: "Ошибка загрузки сообщений"
                    }
                    _state.value = _state.value.copy(
                        loading = false,
                        error = errorMsg,
                        hasAuthError = result.httpCode == 401,
                    )
                    Log.d(STATE_TAG, "State updated: loading=false, error=$errorMsg, hasAuthError=${result.httpCode == 401}")
                }
            }
        }
    }

    fun setOtherUser(user: ConversationDto?) {
        _state.value = _state.value.copy(otherUser = user)
    }

    fun loadUserProfile(userId: Long) {
        Log.d(STATE_TAG, "loadUserProfile(userId=$userId) called")
        viewModelScope.launch {
            Log.d(STATE_TAG, "Before loadUserProfile: otherUser=${_state.value.otherUser?.id}")
            when (val result = profileRepository.getUserProfile(userId)) {
                is NetworkResult.Success -> {
                    Log.d(TAG, "loadUserProfile success: ${result.value.user.fullName}")
                    Log.d(STATE_TAG, "Repository returned user: id=${result.value.user.id}, username=${result.value.user.username}, avatarUrl=${result.value.user.avatarUrl}")
                    val conversation = ConversationDto(
                        id = result.value.user.id,
                        username = result.value.user.username,
                        fullName = result.value.user.fullName,
                        avatarUrl = result.value.user.avatarUrl,
                        lastMessage = null,
                        lastAt = null,
                        unread = null,
                    )
                    _state.value = _state.value.copy(otherUser = conversation)
                    Log.d(STATE_TAG, "State updated: otherUser=${conversation.id}")
                }
                is NetworkResult.Error -> {
                    Log.e(TAG, "loadUserProfile error: ${result.message}")
                    Log.e(STATE_TAG, "Repository error: ${result.message} (code: ${result.httpCode})")
                }
            }
        }
    }

    fun onMessageTextChange(text: String) {
        _state.value = _state.value.copy(messageText = text)
    }

    fun sendMessage() {
        val receiverId = _state.value.otherUser?.id
        val content = _state.value.messageText.trim()
        
        Log.d(STATE_TAG, "sendMessage() called: receiverId=$receiverId, contentLength=${content.length}, sending=${_state.value.sending}")
        
        if (receiverId == null) {
            Log.e(TAG, "Cannot send message: no receiver selected (otherUser is null)")
            Log.e(STATE_TAG, "otherUser is null - cannot send message")
            return
        }
        
        if (content.isBlank()) {
            Log.e(TAG, "Cannot send message: empty content")
            Log.e(STATE_TAG, "Message content is blank/empty")
            return
        }

        viewModelScope.launch {
            Log.d(STATE_TAG, "Before sendMessage: sending=true")
            _state.value = _state.value.copy(sending = true, error = null, hasAuthError = false)
            
            when (val result = profileRepository.sendMessage(receiverId, content)) {
                is NetworkResult.Success -> {
                    Log.d(TAG, "sendMessage success: ${result.value.message}")
                    Log.d(STATE_TAG, "Message sent successfully: id=${result.value.message.id}, content=${result.value.message.content}")
                    val currentMessages = _state.value.messages.toMutableList()
                    currentMessages.add(result.value.message)
                    _state.value = _state.value.copy(
                        messages = currentMessages,
                        messageText = "",
                        sending = false,
                    )
                    Log.d(STATE_TAG, "State updated: messages=${currentMessages.size}, messageText=\"\", sending=false")
                }
                is NetworkResult.Error -> {
                    Log.e(TAG, "sendMessage error: ${result.message} (code: ${result.httpCode})")
                    Log.e(STATE_TAG, "Send message failed: ${result.message} (code: ${result.httpCode})")
                    val errorMsg = when (result.httpCode) {
                        401 -> "Требуется авторизация. Пожалуйста, войдите в аккаунт."
                        else -> result.message ?: "Ошибка отправки сообщения"
                    }
                    _state.value = _state.value.copy(
                        sending = false,
                        error = errorMsg,
                        hasAuthError = result.httpCode == 401,
                    )
                    Log.d(STATE_TAG, "State updated: sending=false, error=$errorMsg, hasAuthError=${result.httpCode == 401}")
                }
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null, hasAuthError = false)
    }

    /**
     * Refresh conversations when a push notification about a new message is received.
     * This updates the conversations list to show the latest message.
     */
    fun refreshConversationsOnNewMessage() {
        Log.d(TAG, "refreshConversationsOnNewMessage() called - refreshing conversations due to new message notification")
        loadConversations()
    }

    /**
     * Refresh messages for the currently selected user when a push notification is received.
     * This reloads the messages to include the newly received message.
     */
    fun refreshMessagesOnNewMessage() {
        val currentOtherUser = _state.value.otherUser
        if (currentOtherUser != null) {
            Log.d(TAG, "refreshMessagesOnNewMessage() called - refreshing messages for user ${currentOtherUser.id}")
            loadMessages(currentOtherUser.id)
        } else {
            Log.d(TAG, "refreshMessagesOnNewMessage() called - no user selected, skipping messages refresh")
        }
    }
}
