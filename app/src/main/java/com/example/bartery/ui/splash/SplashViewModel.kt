package com.example.bartery.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bartery.core.auth.TokenStore
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

class SplashViewModel(
    private val tokenStore: TokenStore,
) : ViewModel() {
    sealed interface Event {
        data object GoAuth : Event
        data object GoMain : Event
    }

    private val _events = Channel<Event>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val hasToken = !tokenStore.tokenFlow.first().isNullOrBlank()
            _events.send(if (hasToken) Event.GoMain else Event.GoAuth)
        }
    }
}

class SplashViewModelFactory(
    private val tokenStore: TokenStore,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SplashViewModel::class.java)) {
            return SplashViewModel(tokenStore) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

