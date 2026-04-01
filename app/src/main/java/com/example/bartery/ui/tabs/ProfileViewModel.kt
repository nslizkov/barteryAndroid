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
import com.example.bartery.data.profile.model.DeleteSkillResponse
import com.example.bartery.data.profile.model.ReviewDto
import com.example.bartery.data.profile.model.UserProfileDto
import com.example.bartery.data.profile.model.UserSkillDto
import com.example.bartery.data.profile.model.VideoCallDto
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: ProfileRepository,
) : ViewModel() {
    enum class ProfileTab { Skills, Exchanges, Reviews }

    data class UiState(
        val loading: Boolean = true,
        val saving: Boolean = false,
        val addingSkill: Boolean = false,
        val deletingSkill: Boolean = false,
        val isOwnProfile: Boolean = true,
        val profile: UserProfileDto? = null,
        val reviews: List<ReviewDto> = emptyList(),
        val averageRating: Double? = null,
        val reviewTotal: Int? = null,
        val videoCalls: List<VideoCallDto> = emptyList(),
        val selectedTab: ProfileTab = ProfileTab.Skills,
        val showEditDialog: Boolean = false,
        val showAddSkillDialog: Boolean = false,
        val showDeleteDialog: Boolean = false,
        val skillToDelete: UserSkillDto? = null,
        val editFullName: String = "",
        val editBio: String = "",
        val editAvatarUrl: String = "",
        val error: String? = null,
        val skillError: String? = null,
    )

    var state by mutableStateOf(UiState())
        private set

    init {
        loadMyProfile()
    }

    fun onTabSelected(tab: ProfileTab) {
        state = state.copy(selectedTab = tab)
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

    fun showAddSkillDialog() {
        state = state.copy(showAddSkillDialog = true)
    }

    fun hideAddSkillDialog() {
        state = state.copy(showAddSkillDialog = false)
    }

    fun setSkillError(error: String?) {
        state = state.copy(skillError = error)
    }

    fun showDeleteDialog(skill: UserSkillDto) {
        Log.d("Bartery-ProfileViewModel", "showDeleteDialog called for skill: ${skill.skillName} (id: ${skill.skillId})")
        state = state.copy(showDeleteDialog = true, skillToDelete = skill)
    }

    fun hideDeleteDialog() {
        Log.d("Bartery-ProfileViewModel", "hideDeleteDialog called")
        state = state.copy(showDeleteDialog = false, skillToDelete = null)
    }

    fun addSkill(
        skillId: Long,
        type: String,
        proficiencyLevel: Int? = null,
        description: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        Log.d("Bartery-ProfileViewModel", "addSkill called: skillId=$skillId, type=$type, proficiency=$proficiencyLevel")
        if (state.addingSkill) {
            Log.d("Bartery-ProfileViewModel", "Already adding skill, returning early")
            return
        }
        viewModelScope.launch {
            Log.d("Bartery-ProfileViewModel", "Starting addSkill coroutine")
            state = state.copy(addingSkill = true, skillError = null)
            Log.d("Bartery-ProfileViewModel", "State updated: addingSkill=true")
            when (val result = repository.addSkill(skillId, type, proficiencyLevel, description)) {
                is NetworkResult.Success -> {
                    Log.d("Bartery-ProfileViewModel", "addSkill API succeeded: ${result.value}")
                    loadMyProfile()
                    onSuccess()
                    state = state.copy(addingSkill = false)
                    Log.d("Bartery-ProfileViewModel", "Profile reloaded and success callback invoked")
                }
                is NetworkResult.Error -> {
                    Log.e("Bartery-ProfileViewModel", "addSkill API failed: ${result.message} (code: ${result.httpCode})")
                    state = state.copy(addingSkill = false, skillError = result.message)
                }
            }
        }
    }

    fun deleteSkill(skillId: Long) {
        Log.d("Bartery-ProfileViewModel", "deleteSkill called for skillId: $skillId, deletingSkill: ${state.deletingSkill}")
        if (state.deletingSkill) {
            Log.d("Bartery-ProfileViewModel", "Already deleting, returning early")
            return
        }
        viewModelScope.launch {
            Log.d("Bartery-ProfileViewModel", "Starting deleteSkill coroutine for skillId: $skillId")
            state = state.copy(deletingSkill = true, skillError = null)
            Log.d("Bartery-ProfileViewModel", "State updated: deletingSkill=true")
            when (val result = repository.deleteSkill(skillId)) {
                is NetworkResult.Success -> {
                    Log.d("Bartery-ProfileViewModel", "deleteSkill API succeeded: ${result.value.message}")
                    loadMyProfile()
                    hideDeleteDialog()
                    Log.d("Bartery-ProfileViewModel", "Profile reloaded and dialog hidden")
                }
                is NetworkResult.Error -> {
                    Log.e("Bartery-ProfileViewModel", "deleteSkill API failed: ${result.message} (code: ${result.httpCode})")
                    state = state.copy(deletingSkill = false, skillError = result.message)
                }
            }
        }
    }

    fun updateVideoCallStatus(callId: Long, status: String) {
        viewModelScope.launch {
            when (val result = repository.updateVideoCall(callId, status)) {
                is NetworkResult.Success -> {
                    // Reload video calls to reflect changes
                    val videoCallsResult = repository.getVideoCalls()
                    val updatedCalls = when (videoCallsResult) {
                        is NetworkResult.Success -> videoCallsResult.value.calls
                        is NetworkResult.Error -> state.videoCalls
                    }
                    state = state.copy(videoCalls = updatedCalls)
                }
                is NetworkResult.Error -> {
                    // Handle error (could add error state for video calls)
                }
            }
        }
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
        Log.d("Bartery-ProfileViewModel", "loadMyProfile() called")
        viewModelScope.launch {
            Log.d("Bartery-ProfileViewModel", "Setting state: loading=true")
            state = state.copy(loading = true, error = null, isOwnProfile = true)
            val profileDeferred = async { repository.getMyProfile() }
            when (val profileResult = profileDeferred.await()) {
                is NetworkResult.Success -> {
                    Log.d("Bartery-ProfileViewModel", "Profile loaded successfully")
                    val user = profileResult.value.user
                    val reviewsResult = async { repository.getReviews(user.id) }
                    val videoCallsResult = async { repository.getVideoCalls() }
                    
                    val reviewsData = reviewsResult.await()
                    val videoCallsData = videoCallsResult.await()
                    
                    val (reviews, avg, total) = when (reviewsData) {
                        is NetworkResult.Success -> {
                            Log.d("Bartery-ProfileViewModel", "Reviews loaded: ${reviewsData.value.reviews.size} items")
                            Triple(
                                reviewsData.value.reviews,
                                reviewsData.value.averageRating,
                                reviewsData.value.total
                            )
                        }
                        is NetworkResult.Error -> {
                            Log.e("Bartery-ProfileViewModel", "Reviews load failed: ${reviewsData.message}")
                            Triple(emptyList(), null, null)
                        }
                    }
                    
                    val videoCalls = when (videoCallsData) {
                        is NetworkResult.Success -> {
                            Log.d("Bartery-ProfileViewModel", "Video calls loaded: ${videoCallsData.value.calls.size} items")
                            videoCallsData.value.calls
                        }
                        is NetworkResult.Error -> {
                            Log.e("Bartery-ProfileViewModel", "Video calls load failed: ${videoCallsData.message}")
                            emptyList()
                        }
                    }
                    
                    Log.d("Bartery-ProfileViewModel", "Updating state with profile data")
                    state = state.copy(
                        loading = false,
                        profile = user,
                        reviews = reviews,
                        averageRating = avg,
                        reviewTotal = total,
                        videoCalls = videoCalls,
                        error = null,
                    )
                }
                is NetworkResult.Error -> {
                    Log.e("Bartery-ProfileViewModel", "Profile load failed: ${profileResult.message}")
                    state = state.copy(loading = false, error = profileResult.message)
                }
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

