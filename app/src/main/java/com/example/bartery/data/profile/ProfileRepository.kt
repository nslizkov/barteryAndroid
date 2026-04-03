package com.example.bartery.data.profile

import android.util.Log
import com.example.bartery.core.network.NetworkResult
import com.example.bartery.core.network.safeApiCall
import com.example.bartery.data.profile.api.ProfileApi
import com.example.bartery.data.profile.model.AddSkillRequest
import com.example.bartery.data.profile.model.AddSkillResponse
import com.example.bartery.data.profile.model.CompletedCallsCountResponse
import com.example.bartery.data.profile.model.ConversationsResponse
import com.example.bartery.data.profile.model.CreateCallRequest
import com.example.bartery.data.profile.model.DeleteSkillResponse
import com.example.bartery.data.profile.model.MessageDto
import com.example.bartery.data.profile.model.MessagesResponse
import com.example.bartery.data.profile.model.ReviewsResponse
import com.example.bartery.data.profile.model.SendMessageRequest
import com.example.bartery.data.profile.model.SendMessageResponse
import com.example.bartery.data.profile.model.SkillDto
import com.example.bartery.data.profile.model.SkillsResponse
import com.example.bartery.data.profile.model.UpdateCallRequest
import com.example.bartery.data.profile.model.UpdateProfileRequest
import com.example.bartery.data.profile.model.UserProfileResponse
import com.example.bartery.data.profile.model.UserSkillCatalogDto
import com.example.bartery.data.profile.model.VideoCallDto
import com.example.bartery.data.profile.model.VideoCallResponse
import com.squareup.moshi.Moshi

class ProfileRepository(
    private val api: ProfileApi,
    private val moshi: Moshi,
) {
    suspend fun getMyProfile(): NetworkResult<UserProfileResponse> =
        safeApiCall(moshi) { api.getMyProfile() }

    suspend fun getUserProfile(id: Long): NetworkResult<UserProfileResponse> =
        safeApiCall(moshi) { api.getUserProfile(id) }

    suspend fun updateMyProfile(
        fullName: String,
        bio: String,
        avatarUrl: String?,
    ): NetworkResult<UserProfileResponse> {
        val body = UpdateProfileRequest(
            fullName = fullName.trim().ifBlank { null },
            bio = bio.trim().ifBlank { null },
            avatarUrl = avatarUrl?.trim()?.ifBlank { null },
        )
        return safeApiCall(moshi) { api.updateMyProfile(body) }
    }

    suspend fun addSkill(skillId: Long, type: String, proficiencyLevel: Int? = null, description: String? = null): NetworkResult<AddSkillResponse> {
        Log.d("Bartery-ProfileRepository", "addSkill called with skillId: $skillId, type: $type, proficiency: $proficiencyLevel")
        val body = AddSkillRequest(skillId = skillId, type = type, proficiencyLevel = proficiencyLevel, description = description)
        Log.d("Bartery-ProfileRepository", "Request body: $body")
        return safeApiCall(moshi) {
            Log.d("Bartery-ProfileRepository", "Making API call to add skill $skillId")
            val response = api.addSkill(body)
            Log.d("Bartery-ProfileRepository", "API call succeeded for add skill $skillId, response: $response")
            response
        }
    }

    suspend fun deleteSkill(skillId: Long): NetworkResult<DeleteSkillResponse> {
        Log.d("Bartery-ProfileRepository", "deleteSkill called with skillId: $skillId")
        return safeApiCall(moshi) {
            Log.d("Bartery-ProfileRepository", "Making API call to delete skill $skillId")
            val response = api.deleteSkill(skillId)
            Log.d("Bartery-ProfileRepository", "API call succeeded for delete skill $skillId, response: $response")
            response
        }
    }

    suspend fun getAllSkills(): NetworkResult<List<SkillDto>> =
        when (val result = safeApiCall(moshi) { api.getAllSkills() }) {
            is NetworkResult.Success -> NetworkResult.Success(result.value.skills)
            is NetworkResult.Error -> result
        }

    suspend fun getAllUserSkills(): NetworkResult<List<UserSkillCatalogDto>> {
        Log.d("Bartery-ProfileRepository", "getAllUserSkills called")
        return when (val result = safeApiCall(moshi) { api.getAllUserSkills() }) {
            is NetworkResult.Success -> {
                Log.d("Bartery-ProfileRepository", "getAllUserSkills success, userSkills count=${result.value.userSkills.size}")
                NetworkResult.Success(result.value.userSkills)
            }
            is NetworkResult.Error -> {
                Log.e("Bartery-ProfileRepository", "getAllUserSkills error: ${result.message}")
                result
            }
        }
    }

    suspend fun getReviews(userId: Long): NetworkResult<ReviewsResponse> =
        safeApiCall(moshi) { api.getReviews(userId) }

    suspend fun getVideoCalls(): NetworkResult<VideoCallResponse> {
        Log.d("Bartery-ProfileRepository", "getVideoCalls called")
        return safeApiCall(moshi) {
            Log.d("Bartery-ProfileRepository", "Making API call to /api/video-calls")
            val response = api.getVideoCalls()
            Log.d("Bartery-ProfileRepository", "getVideoCalls response: ${response.calls.size} calls")
            response
        }
    }

    suspend fun createVideoCall(calleeId: Long): NetworkResult<VideoCallResponse> {
        val body = CreateCallRequest(calleeId = calleeId)
        return safeApiCall(moshi) { api.createVideoCall(body) }
    }

    suspend fun updateVideoCall(id: Long, status: String): NetworkResult<VideoCallResponse> {
        val body = UpdateCallRequest(status = status)
        return safeApiCall(moshi) { api.updateVideoCall(id, body) }
    }

    suspend fun getCompletedCallsCount(userId: Long): NetworkResult<Int> {
        Log.d("Bartery-ProfileRepository", "getCompletedCallsCount called for userId: $userId")
        val result = safeApiCall<CompletedCallsCountResponse>(moshi) { api.getCompletedCallsCount(userId) }
        return when (result) {
            is NetworkResult.Success -> {
                Log.d("Bartery-ProfileRepository", "Completed calls count: ${result.value.completedCallsCount}")
                NetworkResult.Success(result.value.completedCallsCount)
            }
            is NetworkResult.Error -> {
                Log.e("Bartery-ProfileRepository", "getCompletedCallsCount error: ${result.message}")
                result
            }
        }
    }

    // Messages operations
    suspend fun getConversations(): NetworkResult<ConversationsResponse> {
        Log.d("Bartery-ProfileRepository", "Fetching conversations")
        return safeApiCall(moshi) {
            val response = api.getConversations()
            Log.d("Bartery-ProfileRepository", "Conversations response: $response")
            response
        }
    }

    suspend fun getMessages(userId: Long): NetworkResult<MessagesResponse> =
        safeApiCall(moshi) { api.getMessages(userId) }

    suspend fun sendMessage(receiverId: Long, content: String): NetworkResult<SendMessageResponse> {
        val body = SendMessageRequest(receiverId = receiverId, content = content.trim())
        return safeApiCall(moshi) { api.sendMessage(body) }
    }
}

