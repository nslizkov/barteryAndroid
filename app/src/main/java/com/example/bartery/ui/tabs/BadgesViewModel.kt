package com.example.bartery.ui.tabs

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bartery.data.profile.model.BadgeWithStatsDto
import com.example.bartery.data.profile.ProfileRepository
import com.example.bartery.core.network.NetworkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "BadgesViewModel"

class BadgesViewModel(
    private val repository: ProfileRepository
) : ViewModel() {

    data class UiState(
        val loading: Boolean = true,
        val badges: List<BadgeWithStatsDto> = emptyList(),
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadBadges()
    }

    fun refresh() {
        loadBadges()
    }

    private fun loadBadges() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                loading = true,
                error = null
            )

            when (val result = repository.getAllBadges()) {
                is NetworkResult.Success -> {
                    Log.d(TAG, "Badges loaded: ${result.value.badges.size}")

                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        badges = result.value.badges,
                        error = null
                    )
                }

                is NetworkResult.Error -> {
                    Log.e(TAG, "Error loading badges: ${result.message}")
                    
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        error = "Ошибка загрузки достижений",
                    )
                }
            }
        }
    }
}

class BadgesViewModelFactory(
    private val repository: ProfileRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BadgesViewModel::class.java)) {
            return BadgesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}