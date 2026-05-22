package com.example.bartery.ui.tabs

import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bartery.core.network.NetworkResult
import com.example.bartery.data.auth.AuthRepository
import com.example.bartery.data.profile.ProfileRepository
import com.example.bartery.data.profile.model.BadgeDto
import com.example.bartery.data.profile.model.DeleteSkillResponse
import com.example.bartery.data.profile.model.ReviewDto
import com.example.bartery.data.profile.model.UserBadgesResponse
import com.example.bartery.data.profile.model.UserProfileDto
import com.example.bartery.data.profile.model.UserProfileResponse
import com.example.bartery.data.profile.model.UserSkillDto
import com.example.bartery.data.profile.model.VideoCallDto
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

private const val TAG = "Bartery-ProfileVM"

class ProfileViewModel(
    private val repository: ProfileRepository,
    private val authRepository: AuthRepository,
    private val targetUserId: Long? = null,
) : ViewModel() {
    enum class ProfileTab { Skills, Exchanges, Reviews }

    data class UiState(
        val loading: Boolean = true,
        val saving: Boolean = false,
        val uploadingAvatar: Boolean = false,
        val addingSkill: Boolean = false,
        val deletingSkill: Boolean = false,
        val submittingReview: Boolean = false,
        val isOwnProfile: Boolean = true,
        val profile: UserProfileDto? = null,
        val reviews: List<ReviewDto> = emptyList(),
        val averageRating: Double? = null,
        val reviewTotal: Int? = null,
        val exchangeCount: Int? = null,
        val videoCalls: List<VideoCallDto> = emptyList(),
        val badges: List<BadgeDto> = emptyList(),
        val selectedTab: ProfileTab = ProfileTab.Skills,
        val showEditDialog: Boolean = false,
        val showAddSkillDialog: Boolean = false,
        val showAddReviewDialog: Boolean = false,
        val showDeleteDialog: Boolean = false,
        val skillToDelete: UserSkillDto? = null,
        val editFullName: String = "",
        val editBio: String = "",
        val editAvatarUrl: String = "",
        val selectedAvatarUri: Uri? = null,
        val reviewComment: String = "",
        val reviewRating: Int = 5,
        val error: String? = null,
        val skillError: String? = null,
    )

    var state by mutableStateOf(UiState())
        private set

    init {
        if (targetUserId != null) {
            loadUserProfile(targetUserId)
        } else {
            loadMyProfile()
        }
    }

    fun refresh() {
        if (targetUserId != null) {
            loadUserProfile(targetUserId)
        } else {
            loadMyProfile()
        }
    }

    private fun loadMyProfile() {
        Log.d(TAG, "loadMyProfile() called")
        viewModelScope.launch {
            Log.d(TAG, "Setting state: loading=true")
            state = state.copy(loading = true, error = null, isOwnProfile = true)
            val profileDeferred = async { repository.getMyProfile() }
            when (val profileResult = profileDeferred.await()) {
                is NetworkResult.Success -> {
                    Log.d(TAG, "Profile loaded successfully")
                    val user = profileResult.value.user
                    Log.d(TAG, "User data: id=${user.id}, username=${user.username}, avatarUrl=${user.avatarUrl}")
                    val reviewsResult = async { repository.getReviews(user.id) }
                    val completedCallsCountResult = async { repository.getCompletedCallsCount(user.id) }
                    val videoCallsResult = async { repository.getVideoCalls() }
                    val badgesResult = async { repository.getUserBadges(user.id) }
                    
                    val reviewsData = reviewsResult.await()
                    val completedCallsCountData = completedCallsCountResult.await()
                    val videoCallsData = videoCallsResult.await()
                    val badgesData = badgesResult.await()
                    
                    val (reviews, avg, total) = when (reviewsData) {
                        is NetworkResult.Success -> {
                            Log.d(TAG, "Reviews loaded: ${reviewsData.value.reviews.size} items")
                            Triple(
                                reviewsData.value.reviews,
                                reviewsData.value.averageRating,
                                reviewsData.value.total
                            )
                        }
                        is NetworkResult.Error -> {
                            Log.e(TAG, "Reviews load failed: ${reviewsData.message}")
                            Triple(emptyList(), null, null)
                        }
                    }
                    
                    val completedCallsCount = when (completedCallsCountData) {
                        is NetworkResult.Success -> {
                            Log.d(TAG, "Completed calls count: ${completedCallsCountData.value}")
                            completedCallsCountData.value
                        }
                        is NetworkResult.Error -> {
                            Log.e(TAG, "Completed calls count load failed: ${completedCallsCountData.message}")
                            null
                        }
                    }
                    
                    val videoCalls = when (videoCallsData) {
                        is NetworkResult.Success -> {
                            Log.d(TAG, "Video calls loaded: ${videoCallsData.value.calls.size} items")
                            videoCallsData.value.calls
                        }
                        is NetworkResult.Error -> {
                            Log.e(TAG, "Video calls load failed: ${videoCallsData.message}")
                            emptyList()
                        }
                    }
                    
                    val badges = when (badgesData) {
                        is NetworkResult.Success -> {
                            Log.d(TAG, "Badges loaded: ${badgesData.value.badges.size} items")
                            badgesData.value.badges
                        }
                        is NetworkResult.Error -> {
                            Log.e(TAG, "Badges load failed: ${badgesData.message}")
                            emptyList()
                        }
                    }
                    
                    Log.d(TAG, "Updating state with profile data")
                    state = state.copy(
                        loading = false,
                        profile = user,
                        reviews = reviews,
                        averageRating = avg,
                        reviewTotal = total,
                        exchangeCount = completedCallsCount,
                        videoCalls = videoCalls,
                        badges = badges,
                        error = null,
                    )
                }
                is NetworkResult.Error -> {
                    Log.e(TAG, "Profile load failed: ${profileResult.message}")
                    state = state.copy(loading = false, error = profileResult.message)
                }
            }
        }
    }

    private fun loadUserProfile(userId: Long) {
        Log.d(TAG, "loadUserProfile() called for userId: $userId")
        viewModelScope.launch {
            state = state.copy(loading = true, error = null, isOwnProfile = false)
            
            when (val result = repository.getUserProfile(userId)) {
                is NetworkResult.Success -> {
                    val profileResponse = result.value
                    val user = profileResponse.user
                    Log.d(TAG, "User profile loaded: id=${user.id}, username='${user.username}', fullName='${user.fullName}', avatarUrl='${user.avatarUrl}'")
                    
                    val reviewsResult = async { repository.getReviews(userId) }
                    val completedCallsCountResult = async { repository.getCompletedCallsCount(userId) }
                    val videoCallsResult = async { repository.getVideoCalls() }
                    val badgesResult = async { repository.getUserBadges(userId) }
                    
                    val reviewsData = reviewsResult.await()
                    val completedCallsCountData = completedCallsCountResult.await()
                    val videoCallsData = videoCallsResult.await()
                    val badgesData = badgesResult.await()
                    
                    Log.d(TAG, "Video calls API response type: ${videoCallsData::class.simpleName}")
                    when (videoCallsData) {
                        is NetworkResult.Success -> Log.d(TAG, "Video calls success: ${videoCallsData.value.calls.size} calls")
                        is NetworkResult.Error -> Log.e(TAG, "Video calls error: ${videoCallsData.message}, httpCode=${videoCallsData.httpCode}")
                    }
                    
                    val (reviews, avg, total) = when (reviewsData) {
                        is NetworkResult.Success -> {
                            Triple(reviewsData.value.reviews, reviewsData.value.averageRating, reviewsData.value.total)
                        }
                        is NetworkResult.Error -> {
                            Triple(emptyList(), null, null)
                        }
                    }
                    
                    val completedCallsCount = when (completedCallsCountData) {
                        is NetworkResult.Success -> {
                            Log.d(TAG, "Completed calls count: ${completedCallsCountData.value}")
                            completedCallsCountData.value
                        }
                        is NetworkResult.Error -> {
                            Log.e(TAG, "Completed calls count load failed: ${completedCallsCountData.message}")
                            null
                        }
                    }
                    
                    val videoCalls = when (videoCallsData) {
                        is NetworkResult.Success -> {
                            Log.d(TAG, "Video calls loaded: ${videoCallsData.value.calls.size} total calls")
                            videoCallsData.value.calls
                        }
                        is NetworkResult.Error -> {
                            Log.e(TAG, "Video calls load failed: ${videoCallsData.message}")
                            emptyList()
                        }
                    }
                    
                    val badges = when (badgesData) {
                        is NetworkResult.Success -> {
                            Log.d(TAG, "Badges loaded: ${badgesData.value.badges.size} items")
                            badgesData.value.badges
                        }
                        is NetworkResult.Error -> {
                            Log.e(TAG, "Badges load failed: ${badgesData.message}")
                            emptyList()
                        }
                    }
                    
                    state = state.copy(
                        loading = false,
                        profile = user,
                        reviews = reviews,
                        averageRating = avg,
                        reviewTotal = total,
                        exchangeCount = completedCallsCount,
                        videoCalls = videoCalls,
                        badges = badges,
                        error = when (reviewsData) {
                            is NetworkResult.Error -> "Ошибка загрузки отзывов: ${reviewsData.message}"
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
        Log.d(TAG, "showDeleteDialog called for skill: ${skill.skillName} (id: ${skill.skillId})")
        state = state.copy(showDeleteDialog = true, skillToDelete = skill)
    }

    fun hideDeleteDialog() {
        Log.d(TAG, "hideDeleteDialog called")
        state = state.copy(showDeleteDialog = false, skillToDelete = null)
    }

    fun showAddReviewDialog() {
        Log.d(TAG, "showAddReviewDialog called")
        state = state.copy(
            showAddReviewDialog = true,
            reviewComment = "",
            reviewRating = 5
        )
    }

    fun hideAddReviewDialog() {
        state = state.copy(showAddReviewDialog = false)
    }

    fun onReviewCommentChange(value: String) {
        state = state.copy(reviewComment = value)
    }

    fun onReviewRatingChange(value: Int) {
        state = state.copy(reviewRating = value.coerceIn(1, 5))
    }

    fun submitReview() {
        Log.d(TAG, "submitReview called: profileId=${state.profile?.id}, rating=${state.reviewRating}, comment='${state.reviewComment}'")
        val targetUserId = state.profile?.id
        val comment = state.reviewComment.trim()
        val rating = state.reviewRating
        
        if (targetUserId == null) {
            Log.e(TAG, "submitReview: targetUserId is null")
            state = state.copy(error = "Не удалось определить пользователя")
            return
        }
        
        // Rating is required (1-5), comment is optional
        if (rating !in 1..5) {
            Log.e(TAG, "submitReview: invalid rating: $rating")
            state = state.copy(error = "Оценка должна быть от 1 до 5")
            return
        }
        
        viewModelScope.launch {
            Log.d(TAG, "submitReview: setting submittingReview=true")
            state = state.copy(submittingReview = true, error = null)
            Log.d(TAG, "submitReview: calling repository.createReview")
            when (val result = repository.createReview(targetUserId, rating, comment.ifBlank { null })) {
                is NetworkResult.Success -> {
                    Log.d(TAG, "submitReview: API success, review created")
                    // Refresh reviews after successful submission
                    loadUserProfile(targetUserId)
                    hideAddReviewDialog()
                    state = state.copy(submittingReview = false)
                }
                is NetworkResult.Error -> {
                    Log.e(TAG, "submitReview: API error: ${result.message} (code: ${result.httpCode})")
                    state = state.copy(submittingReview = false, error = result.message)
                }
            }
        }
    }

    fun addSkill(
        skillId: Long,
        type: String,
        proficiencyLevel: Int? = null,
        description: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        Log.d(TAG, "addSkill called: skillId=$skillId, type=$type, proficiency=$proficiencyLevel")
        if (state.addingSkill) {
            Log.d(TAG, "Already adding skill, returning early")
            return
        }
        viewModelScope.launch {
            Log.d(TAG, "Starting addSkill coroutine")
            state = state.copy(addingSkill = true, skillError = null)
            Log.d(TAG, "State updated: addingSkill=true")
            when (val result = repository.addSkill(skillId, type, proficiencyLevel, description)) {
                is NetworkResult.Success -> {
                    Log.d(TAG, "addSkill API succeeded: ${result.value}")
                    loadMyProfile()
                    onSuccess()
                    state = state.copy(addingSkill = false)
                    Log.d(TAG, "Profile reloaded and success callback invoked")
                }
                is NetworkResult.Error -> {
                    Log.e(TAG, "addSkill API failed: ${result.message} (code: ${result.httpCode})")
                    state = state.copy(addingSkill = false, skillError = result.message)
                }
            }
        }
    }

    fun deleteSkill(skillId: Long) {
        Log.d(TAG, "deleteSkill called for skillId: $skillId, deletingSkill: ${state.deletingSkill}")
        if (state.deletingSkill) {
            Log.d(TAG, "Already deleting, returning early")
            return
        }
        viewModelScope.launch {
            Log.d(TAG, "Starting deleteSkill coroutine for skillId: $skillId")
            state = state.copy(deletingSkill = true, skillError = null)
            Log.d(TAG, "State updated: deletingSkill=true")
            when (val result = repository.deleteSkill(skillId)) {
                is NetworkResult.Success -> {
                    Log.d(TAG, "deleteSkill API succeeded: ${result.value.message}")
                    loadMyProfile()
                    hideDeleteDialog()
                    Log.d(TAG, "Profile reloaded and dialog hidden")
                }
                is NetworkResult.Error -> {
                    Log.e(TAG, "deleteSkill API failed: ${result.message} (code: ${result.httpCode})")
                    state = state.copy(deletingSkill = false, skillError = result.message)
                }
            }
        }
    }

    fun updateVideoCallStatus(callId: Long, status: String) {
        viewModelScope.launch {
            when (val result = repository.updateVideoCall(callId, status)) {
                is NetworkResult.Success -> {
                    val videoCallsResult = repository.getVideoCalls()
                    val updatedCalls = when (videoCallsResult) {
                        is NetworkResult.Success -> videoCallsResult.value.calls
                        is NetworkResult.Error -> state.videoCalls
                    }
                    state = state.copy(videoCalls = updatedCalls)
                }
                is NetworkResult.Error -> {}
            }
        }
    }

    fun onEditFullNameChange(value: String) { state = state.copy(editFullName = value) }
    fun onEditBioChange(value: String) { state = state.copy(editBio = value) }
    fun onEditAvatarUrlChange(value: String) { state = state.copy(editAvatarUrl = value) }

    fun onAvatarSelected(uri: Uri) {
        Log.d(TAG, "onAvatarSelected: $uri")
        state = state.copy(selectedAvatarUri = uri, uploadingAvatar = true, error = null)
        viewModelScope.launch {
            when (val result = repository.uploadAvatar(uri)) {
                is NetworkResult.Success -> {
                    Log.d(TAG, "Avatar uploaded successfully: ${result.value.avatarUrl}")
                    Log.d(TAG, "Response user object: ${result.value.user}")
                    Log.d(TAG, "Current profile before update: ${state.profile?.avatarUrl}")
                    
                    // Always create a new profile object with the updated avatarUrl
                    val currentProfile = state.profile
                    val updatedProfile = if (currentProfile != null) {
                        currentProfile.copy(avatarUrl = result.value.avatarUrl)
                    } else {
                        result.value.user
                    }
                    Log.d(TAG, "Updated profile avatarUrl: ${updatedProfile?.avatarUrl}")
                    
                    if (updatedProfile != null) {
                        state = state.copy(
                            profile = updatedProfile,
                            editAvatarUrl = result.value.avatarUrl,
                            uploadingAvatar = false,
                            selectedAvatarUri = null,
                        )
                        Log.d(TAG, "State updated, profile avatarUrl: ${state.profile?.avatarUrl}")
                    } else {
                        Log.w(TAG, "Could not create updated profile, reloading from server")
                        // Fallback: reload profile from server
                        loadMyProfile()
                        state = state.copy(uploadingAvatar = false, selectedAvatarUri = null)
                    }
                }
                is NetworkResult.Error -> {
                    Log.e(TAG, "Avatar upload failed: ${result.message}")
                    state = state.copy(
                        uploadingAvatar = false,
                        selectedAvatarUri = null,
                        error = result.message,
                    )
                }
            }
        }
    }

    fun onAvatarClick() {
        Log.d(TAG, "onAvatarClick: triggering avatar picker")
        // This will be handled by the ActivityResultLauncher in the Screen
    }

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

    fun logout() {
        Log.d(TAG, "logout() called")
        viewModelScope.launch {
            when (val result = authRepository.logout()) {
                is NetworkResult.Success -> {
                    Log.d(TAG, "Logout successful")
                }
                is NetworkResult.Error -> {
                    Log.e(TAG, "Logout failed: ${result.message} (code: ${result.httpCode})")
                }
            }
        }
    }
}

class ProfileViewModelFactory(
    private val repository: ProfileRepository,
    private val authRepository: AuthRepository,
    private val targetUserId: Long? = null,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(repository, authRepository, targetUserId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

internal fun exchangesCount(user: UserProfileDto): Int? {
    val teach = user.teachCount
    val learn = user.learnCount
    return if (teach == null && learn == null) null else (teach ?: 0) + (learn ?: 0)
}

internal fun mySkills(user: UserProfileDto): List<UserSkillDto> {
    val filtered = user.skills.filter { it.type.equals("teach", true) || it.type.equals("learn", true) }
    // Group by skill name and take the one with maximum proficiency level
    return filtered
        .sortedByDescending { it.proficiencyLevel ?: 0 }
        .distinctBy { it.skillName?.lowercase() ?: it.skillId }
}
