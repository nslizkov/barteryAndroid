package com.example.bartery.ui.calls

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bartery.core.network.NetworkResult
import com.example.bartery.data.profile.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "Bartery-VideoCallViewModel"

data class VideoCallState(
    val callId: Long? = null,
    val roomName: String? = null,
    val calleeId: Long? = null,
    val calleeName: String? = null,
    val callerId: Long? = null,
    val callerName: String? = null,
    val isCalling: Boolean = false,
    val isIncomingCall: Boolean = false,
    val isCallAccepted: Boolean = false,
    val isCallDeclined: Boolean = false,
    val isCallCancelled: Boolean = false,
    val isCallEnded: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val shouldNavigateToJitsi: Boolean = false,
    val shouldClose: Boolean = false,
)

class VideoCallViewModel(
    private val repository: ProfileRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(VideoCallState())
    val state: StateFlow<VideoCallState> = _state.asStateFlow()

    /**
     * Start an outgoing call to another user
     */
    fun startCall(calleeId: Long, calleeName: String) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    calleeId = calleeId,
                    calleeName = calleeName,
                    isCalling = true,
                    isLoading = true,
                    error = null,
                )
            }

            when (val result = repository.startCall(calleeId)) {
                is NetworkResult.Success -> {
                    Log.d(TAG, "Call started successfully: callId=${result.value.call.id}, roomName=${result.value.call.roomName}")
                    _state.update {
                        it.copy(
                            callId = result.value.call.id,
                            roomName = result.value.call.roomName,
                            isLoading = false,
                        )
                    }
                    // Stay in calling state, waiting for the other user to accept
                }
                is NetworkResult.Error -> {
                    Log.e(TAG, "Failed to start call: ${result.message}")
                    _state.update {
                        it.copy(
                            isCalling = false,
                            isLoading = false,
                            error = result.message ?: "Не удалось начать звонок",
                        )
                    }
                }
            }
        }
    }

    /**
     * Cancel an outgoing call before it was accepted
     */
    fun cancelCall() {
        viewModelScope.launch {
            val currentCallId = _state.value.callId
            if (currentCallId != null) {
                _state.update { it.copy(isCallCancelled = true, isLoading = true) }
                repository.cancelCall(currentCallId)
            }
            _state.update {
                it.copy(
                    isCalling = false,
                    isCallCancelled = true,
                    isLoading = false,
                    shouldClose = true,
                )
            }
        }
    }

    /**
     * Accept an incoming call
     * @param callId The ID of the incoming call
     */
    fun acceptCall(callId: Long) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    callId = callId,
                    isCallAccepted = true,
                    isLoading = true,
                    error = null,
                )
            }

            when (val result = repository.joinCall(callId)) {
                is NetworkResult.Success -> {
                    Log.d(TAG, "Call accepted: roomName=${result.value.call.roomName}")
                    _state.update {
                        it.copy(
                            roomName = result.value.call.roomName,
                            isLoading = false,
                            shouldNavigateToJitsi = true,
                        )
                    }
                }
                is NetworkResult.Error -> {
                    Log.e(TAG, "Failed to accept call: ${result.message}")
                    _state.update {
                        it.copy(
                            isCallAccepted = false,
                            isLoading = false,
                            error = result.message ?: "Не удалось принять звонок",
                        )
                    }
                }
            }
        }
    }

    /**
     * Decline an incoming call
     */
    fun declineCall(callId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isCallDeclined = true, isLoading = true) }
            repository.declineCall(callId)
            _state.update {
                it.copy(
                    isCallDeclined = true,
                    isLoading = false,
                    shouldClose = true,
                )
            }
        }
    }

    /**
     * End an active call
     */
    fun endCall() {
        viewModelScope.launch {
            val currentCallId = _state.value.callId
            if (currentCallId != null) {
                repository.endCall(currentCallId)
            }
            _state.update {
                it.copy(
                    isCallEnded = true,
                    shouldClose = true,
                )
            }
        }
    }

    /**
     * Handle call ended notification from push
     */
    fun handleCallEnded() {
        _state.update {
            it.copy(
                isCallEnded = true,
                isCalling = false,
                shouldClose = true,
            )
        }
    }

    /**
     * Handle call declined notification from push (callee rejected the call)
     */
    fun handleCallDeclined() {
        Log.d(TAG, "Call declined by callee")
        _state.update {
            it.copy(
                isCallDeclined = true,
                isCalling = false,
                isLoading = false,
                shouldClose = true,
            )
        }
    }

    /**
     * Set up incoming call state
     */
    fun setupIncomingCall(callId: Long, roomName: String, callerId: Long, callerName: String) {
        _state.update {
            it.copy(
                callId = callId,
                roomName = roomName,
                callerId = callerId,
                callerName = callerName,
                isIncomingCall = true,
                isCalling = false,
                error = null,
            )
        }
    }

    /**
     * Reset the shouldNavigateToJitsi flag after navigation
     */
    fun resetNavigateToJitsi() {
        _state.update { it.copy(shouldNavigateToJitsi = false) }
    }

    /**
     * Reset the shouldClose flag after closing
     */
    fun resetShouldClose() {
        _state.update { it.copy(shouldClose = false) }
    }

    /**
     * Clear error state
     */
    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
