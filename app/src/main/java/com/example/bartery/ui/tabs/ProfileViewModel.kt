package com.example.bartery.ui.tabs

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bartery.core.network.NetworkResult
import com.example.bartery.data.profile.ProfileRepository
import com.example.bartery.data.profile.model.ReviewDto
import com.example.bartery.data.profile.model.UserProfileDto
import com.example.bartery.data.profile.model.UserSkillDto
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: ProfileRepository,
) : ViewModel() {
    enum class ProfileTab { Skills, Exchanges, Reviews }

    data class UiState(
        val loading: Boolean = true,
        val saving: Boolean = false,
        val isOwnProfile: Boolean = true,
        val activeProfileId: Long? = null,
        val targetProfileInput: String = "",
        val profile: UserProfileDto? = null,
        val reviews: List<ReviewDto> = emptyList(),
        val averageRating: Double? = null,
        val reviewTotal: Int? = null,
        val selectedTab: ProfileTab = ProfileTab.Skills,
        val showEditDialog: Boolean = false,
        val editFullName: String = "",
        val editBio: String = "",
        val editAvatarUrl: String = "",
        val error: String? = null,
    )

    var state by mutableStateOf(UiState())
        private set

    init {
        loadMyProfile()
    }

    fun onTargetProfileInputChanged(value: String) {
        state = state.copy(targetProfileInput = value)
    }

    fun onTabSelected(tab: ProfileTab) {
        state = state.copy(selectedTab = tab)
    }

    fun openMyProfile() = loadMyProfile()

    fun openTargetProfile() {
        val id = state.targetProfileInput.toLongOrNull() ?: run {
            state = state.copy(error = "Введите корректный ID пользователя")
            return
        }
        loadUserProfile(id)
    }

    fun showEditDialog() {
        val p = state.profile ?: return
        state = state.copy(
            showEditDialog = true,
            editFullName = p.fullName.orEmpty(),
            editBio = p.bio.orEmpty(),
            editAvatarUrl = p.avatarUrl.orEmpty(),
        )
    }

    fun hideEditDialog() {
        state = state.copy(showEditDialog = false)
    }

    fun onEditFullNameChange(value: String) { state = state.copy(editFullName = value) }
    fun onEditBioChange(value: String) { state = state.copy(editBio = value) }
    fun onEditAvatarUrlChange(value: String) { state = state.copy(editAvatarUrl = value) }

    fun saveProfile() {
        if (!state.isOwnProfile || state.saving) return
        viewModelScope.launch {
            state = state.copy(saving = true, error = null)
            when (val result = repository.updateMyProfile(state.editFullName, state.editBio, state.editAvatarUrl)) {
                is NetworkResult.Success -> {
                    val updated = result.value.user
                    state = state.copy(
                        saving = false,
                        showEditDialog = false,
                        profile = updated,
                        error = null,
                    )
                }
                is NetworkResult.Error -> {
                    state = state.copy(saving = false, error = result.message)
                }
            }
        }
    }

    private fun loadMyProfile() {
        viewModelScope.launch {
            state = state.copy(loading = true, error = null, isOwnProfile = true, activeProfileId = null)
            val profileDeferred = async { repository.getMyProfile() }
            when (val profileResult = profileDeferred.await()) {
                is NetworkResult.Success -> {
                    val user = profileResult.value.user
                    loadReviews(user.id, onLoaded = { reviews, avg, total ->
                        state = state.copy(
                            loading = false,
                            profile = user,
                            reviews = reviews,
                            averageRating = avg,
                            reviewTotal = total,
                            error = null,
                        )
                    })
                }
                is NetworkResult.Error -> {
                    state = state.copy(loading = false, error = profileResult.message)
                }
            }
        }
    }

    private fun loadUserProfile(userId: Long) {
        viewModelScope.launch {
            state = state.copy(loading = true, error = null, isOwnProfile = false, activeProfileId = userId)
            when (val profileResult = repository.getUserProfile(userId)) {
                is NetworkResult.Success -> {
                    val user = profileResult.value.user
                    loadReviews(user.id, onLoaded = { reviews, avg, total ->
                        state = state.copy(
                            loading = false,
                            profile = user,
                            reviews = reviews,
                            averageRating = avg,
                            reviewTotal = total,
                            error = null,
                        )
                    })
                }
                is NetworkResult.Error -> {
                    state = state.copy(loading = false, error = profileResult.message)
                }
            }
        }
    }

    private suspend fun loadReviews(
        userId: Long,
        onLoaded: (reviews: List<ReviewDto>, avg: Double?, total: Int?) -> Unit,
    ) {
        when (val reviewsResult = repository.getReviews(userId)) {
            is NetworkResult.Success -> {
                onLoaded(
                    reviewsResult.value.reviews,
                    reviewsResult.value.averageRating,
                    reviewsResult.value.total,
                )
            }
            is NetworkResult.Error -> {
                // Reviews are non-critical for profile render.
                onLoaded(emptyList(), null, null)
            }
        }
    }
}

class ProfileViewModelFactory(
    private val repository: ProfileRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

internal fun initials(fullName: String?, username: String): String {
    val source = fullName?.trim().takeUnless { it.isNullOrBlank() } ?: username
    val parts = source.split(" ").filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
        source.isNotEmpty() -> source.take(2).uppercase()
        else -> "U"
    }
}

internal fun exchangesCount(user: UserProfileDto): Int? {
    val teach = user.teachCount
    val learn = user.learnCount
    return if (teach == null && learn == null) null else (teach ?: 0) + (learn ?: 0)
}

internal fun mySkills(user: UserProfileDto): List<UserSkillDto> =
    user.skills.filter { it.type.equals("teach", true) || it.type.equals("learn", true) }

