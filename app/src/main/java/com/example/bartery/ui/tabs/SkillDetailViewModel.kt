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
import com.example.bartery.data.profile.model.UserSkillCatalogDto
import kotlinx.coroutines.launch

private const val TAG = "Bartery-SkillDetailVM"

class SkillDetailViewModel(
    private val repository: ProfileRepository,
    private val skillId: Long,
    private val currentUserId: Long? = null,
) : ViewModel() {

    data class UiState(
        val loading: Boolean = true,
        val skill: UserSkillCatalogDto? = null,
        val ownerProfile: UserProfileResponse? = null,
        val ownerAverageRating: Double? = null,
        val similarSkills: List<UserSkillCatalogDto> = emptyList(),
        val error: String? = null,
    )

    var state by mutableStateOf(UiState())
        private set

    init {
        loadSkillDetails()
    }

    fun refresh() {
        loadSkillDetails()
    }

    private fun loadSkillDetails() {
        viewModelScope.launch {
            state = state.copy(loading = true, error = null)

            // Get all user skills to find the specific skill and similar ones
            when (val result = repository.getAllUserSkills()) {
                is NetworkResult.Success -> {
                    val allSkills = result.value

                    // Find the target skill
                    val targetSkill = allSkills.find { it.skillId == skillId }
                    if (targetSkill == null) {
                        state = state.copy(
                            loading = false,
                            error = "Навык не найден",
                        )
                        return@launch
                    }

                    // Get owner profile
                    val ownerResult = repository.getUserProfile(targetSkill.userId)

                    // Get owner's reviews to calculate average rating
                    val reviewsResult = repository.getReviews(targetSkill.userId)

                    // Find similar skills (same category, excluding current skill, owner's other skills, and current user's skills)
                    val similarSkills = allSkills
                        .filter { it.skillId != skillId }
                        .filter { it.userId != targetSkill.userId }
                        .filter { it.userId != currentUserId }
                        .filter { it.categoryName == targetSkill.categoryName }
                        .distinctBy { it.skillId }
                        .take(10)

                    Log.d(TAG, "Found ${similarSkills.size} similar skills for category ${targetSkill.categoryName}")

                    val ownerAverageRating = when (reviewsResult) {
                        is NetworkResult.Success -> reviewsResult.value.averageRating
                        is NetworkResult.Error -> null
                    }

                    state = state.copy(
                        loading = false,
                        skill = targetSkill,
                        ownerProfile = when (ownerResult) {
                            is NetworkResult.Success -> ownerResult.value
                            is NetworkResult.Error -> null
                        },
                        ownerAverageRating = ownerAverageRating,
                        similarSkills = similarSkills,
                        error = when (ownerResult) {
                            is NetworkResult.Error -> "Ошибка загрузки профиля: ${ownerResult.message}"
                            else -> null
                        },
                    )
                }
                is NetworkResult.Error -> {
                    state = state.copy(
                        loading = false,
                        error = "Ошибка загрузки: ${result.message}",
                    )
                }
            }
        }
    }
}

class SkillDetailViewModelFactory(
    private val repository: ProfileRepository,
    private val skillId: Long,
    private val currentUserId: Long? = null,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SkillDetailViewModel::class.java)) {
            return SkillDetailViewModel(repository, skillId, currentUserId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
