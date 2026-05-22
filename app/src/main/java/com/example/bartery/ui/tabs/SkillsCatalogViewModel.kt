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
import com.example.bartery.data.profile.model.UserSkillCatalogDto
import kotlinx.coroutines.launch

private const val TAG = "Bartery-SkillsCatalogVM"

class SkillsCatalogViewModel(
    private val repository: ProfileRepository,
    private val currentUserId: Long? = null,
) : ViewModel() {

    data class UiState(
        val loading: Boolean = true,
        val userSkills: List<UserSkillCatalogDto> = emptyList(),
        val error: String? = null,
        val searchQuery: String = "",
        val selectedCategory: String? = null,
        val userRatings: Map<Long, Double> = emptyMap(),
    )

    var state by mutableStateOf(UiState())
        private set

    fun setCurrentUserId(userId: Long?) {
        if (currentUserId != userId) {
            // Reload with new user ID filter
            loadUserSkills()
        }
    }

    init {
        Log.d(TAG, "ViewModel init, currentUserId=$currentUserId")
        loadUserSkills()
    }

    fun onSearchQueryChange(query: String) {
        state = state.copy(searchQuery = query)
    }

    fun onCategorySelected(category: String?) {
        state = state.copy(selectedCategory = category)
    }

    fun refresh() {
        loadUserSkills()
    }

    private fun loadUserSkills() {
        Log.d(TAG, "loadUserSkills started, currentUserId=$currentUserId")
        viewModelScope.launch {
            state = state.copy(loading = true, error = null)
            when (val result = repository.getAllUserSkills()) {
                is NetworkResult.Success -> {
                    Log.d(TAG, "loadUserSkills success, total skills=${result.value.size}")
                    // Filter out current user's skills
                    val filteredSkills = currentUserId?.let { uid ->
                        val before = result.value.size
                        val after = result.value.filter { it.userId != uid }
                        Log.d(TAG, "Filtered out current user skills: before=$before, after=${after.size}, filtered=${before - after.size}")
                        after
                    } ?: result.value
                    
                    // Get unique user IDs to fetch ratings for
                    val uniqueUserIds = filteredSkills.map { it.userId }.distinct()
                    Log.d(TAG, "Unique users to fetch ratings for: ${uniqueUserIds.size}")
                    
                    // Fetch ratings for all unique users
                    val ratingsMap = mutableMapOf<Long, Double>()
                    uniqueUserIds.forEach { userId ->
                        when (val ratingResult = repository.getReviews(userId)) {
                            is NetworkResult.Success -> {
                                ratingResult.value.averageRating?.let { avg ->
                                    ratingsMap[userId] = avg
                                    Log.d(TAG, "Rating for user $userId: $avg")
                                }
                            }
                            is NetworkResult.Error -> {
                                Log.e(TAG, "Failed to fetch rating for user $userId: ${ratingResult.message}")
                            }
                        }
                    }
                    
                    Log.d(TAG, "Setting userSkills=${filteredSkills.size}, ratings=${ratingsMap.size}")
                    state = state.copy(
                        loading = false,
                        userSkills = filteredSkills,
                        userRatings = ratingsMap,
                        error = null,
                    )
                }
                is NetworkResult.Error -> {
                    Log.e(TAG, "loadUserSkills error: ${result.message} (code: ${result.httpCode})")
                    state = state.copy(
                        loading = false,
                        error = "Ошибка загрузки навыков",
                    )
                }
            }
        }
    }
}

class SkillsCatalogViewModelFactory(
    private val repository: ProfileRepository,
    private val currentUserId: Long? = null,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SkillsCatalogViewModel::class.java)) {
            return SkillsCatalogViewModel(repository, currentUserId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
