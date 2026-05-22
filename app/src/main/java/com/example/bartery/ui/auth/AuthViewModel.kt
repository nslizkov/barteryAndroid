package com.example.bartery.ui.auth

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bartery.core.network.NetworkResult
import com.example.bartery.data.auth.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

private const val TAG = "Bartery-AuthVM"

class AuthViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {
    enum class Mode { Login, Register }

    data class UiState(
        val mode: Mode = Mode.Login,
        val username: String = "",
        val fullName: String = "",
        val email: String = "",
        val password: String = "",
        val bio: String = "",
        val loading: Boolean = false,
        val error: String? = null,
    )

    sealed interface Event {
        data object Authed : Event
    }

    private val _events = Channel<Event>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    var state by mutableStateOf(UiState())
        private set

    fun setMode(mode: Mode) {
        state = state.copy(mode = mode, error = null)
    }

    fun onUsernameChange(v: String) { state = state.copy(username = v, error = null) }
    fun onFullNameChange(v: String) { state = state.copy(fullName = v, error = null) }
    fun onEmailChange(v: String) { state = state.copy(email = v, error = null) }
    fun onPasswordChange(v: String) { state = state.copy(password = v, error = null) }
    fun onBioChange(v: String) { state = state.copy(bio = v, error = null) }

    fun submit() {
        if (state.loading) return

        viewModelScope.launch {
            state = state.copy(loading = true, error = null)

            val result = when (state.mode) {
                Mode.Login -> authRepository.login(
                    email = state.email.trim(),
                    password = state.password,
                )
                Mode.Register -> authRepository.register(
                    username = state.username.trim(),
                    email = state.email.trim(),
                    password = state.password,
                    fullName = state.fullName.trim().takeIf { it.isNotBlank() },
                    bio = state.bio.trim().takeIf { it.isNotBlank() },
                )
            }

            when (result) {
                is NetworkResult.Success -> {
                    state = state.copy(loading = false, error = null)
                    _events.send(Event.Authed)
                }
                is NetworkResult.Error -> {
                    Log.e(TAG, "Auth error: ${result.message} (code: ${result.httpCode})")
                    state = state.copy(loading = false, error = result.message ?: "Ошибка авторизации")
                }
            }
        }
    }
}

class AuthViewModelFactory(
    private val authRepository: AuthRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(authRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

