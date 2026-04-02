package com.example.bartery.ui.tabs

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bartery.core.network.NetworkResult
import com.example.bartery.data.profile.ProfileRepository
import com.example.bartery.data.profile.model.UserProfileResponse
import kotlinx.coroutines.launch

private const val TAG = "Bartery-UserProfileVM"

class UserProfileViewModel(
    private val repository: ProfileRepository,
    private val userId: Long,
) : ViewModel() {

    data class UiState(
        val loading: Boolean = true,
        val profile: UserProfileResponse? = null,
        val averageRating: Double? = null,
        val reviewTotal: Int? = null,
        val exchangeCount: Int? = null,
        val error: String? = null,
    )

    var state by mutableStateOf(UiState())
        private set

    init {
        loadUserProfile()
    }

    fun refresh() {
        loadUserProfile()
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            state = state.copy(loading = true, error = null)

            when (val result = repository.getUserProfile(userId)) {
                is NetworkResult.Success -> {
                    val profile = result.value

                    // Load reviews to get average rating
                    val reviewsResult = repository.getReviews(userId)

                    // Get video calls count for exchange count
                    val videoCallsResult = repository.getVideoCalls()

                    val avgRating = when (reviewsResult) {
                        is NetworkResult.Success -> reviewsResult.value.averageRating
                        is NetworkResult.Error -> null
                    }
                    val reviewTotal = when (reviewsResult) {
                        is NetworkResult.Success -> reviewsResult.value.total
                        is NetworkResult.Error -> null
                    }

                    // Count exchanges where this user is involved
                    val exchangeCount = when (videoCallsResult) {
                        is NetworkResult.Success -> videoCallsResult.value.calls.count { call ->
                            call.callerId == userId || call.calleeId == userId
                        }
                        is NetworkResult.Error -> null
                    }

                    state = state.copy(
                        loading = false,
                        profile = profile,
                        averageRating = avgRating,
                        reviewTotal = reviewTotal,
                        exchangeCount = exchangeCount,
                        error = when (reviewsResult) {
                            is NetworkResult.Error -> "Ошибка загрузки отзывов: ${reviewsResult.message}"
                            else -> null
                        },
                    )
                }
                is NetworkResult.Error -> {
                    state = state.copy(
                        loading = false,
                        error = "Ошибка загрузки профиля: ${result.message}",
                    )
                }
            }
        }
    }
}

class UserProfileViewModelFactory(
    private val repository: ProfileRepository,
    private val userId: Long,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserProfileViewModel::class.java)) {
            return UserProfileViewModel(repository, userId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
