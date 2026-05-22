package com.example.bartery.data.profile

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.bartery.core.network.NetworkResult
import com.example.bartery.core.network.safeApiCall
import com.example.bartery.data.profile.api.CallApi
import com.example.bartery.data.profile.api.ProfileApi
import com.example.bartery.data.profile.model.AddSkillRequest
import com.example.bartery.data.profile.model.AddSkillResponse
import com.example.bartery.data.profile.model.AvatarUploadResponse
import com.example.bartery.data.profile.model.BadgeDto
import com.example.bartery.data.profile.model.BadgesResponse
import com.example.bartery.data.profile.model.CallActionResponse
import com.example.bartery.data.profile.model.CompletedCallsCountResponse
import com.example.bartery.data.profile.model.ConversationsResponse
import com.example.bartery.data.profile.model.CreateCallRequest
import com.example.bartery.data.profile.model.CreateReviewRequest
import com.example.bartery.data.profile.model.CreateReviewResponse
import com.example.bartery.data.profile.model.DeleteSkillResponse
import com.example.bartery.data.profile.model.MessageDto
import com.example.bartery.data.profile.model.MessagesResponse
import com.example.bartery.data.profile.model.ReviewDto
import com.example.bartery.data.profile.model.ReviewsResponse
import com.example.bartery.data.profile.model.SendMessageRequest
import com.example.bartery.data.profile.model.SendMessageResponse
import com.example.bartery.data.profile.model.SkillDto
import com.example.bartery.data.profile.model.SkillsResponse
import com.example.bartery.data.profile.model.UpdateCallRequest
import com.example.bartery.data.profile.model.UpdateProfileRequest
import com.example.bartery.data.profile.model.StartCallRequest
import com.example.bartery.data.profile.model.StartCallResponse
import com.example.bartery.data.profile.model.CallDto
import com.example.bartery.data.profile.model.UserProfileResponse
import com.example.bartery.data.profile.model.UserBadgesResponse
import com.example.bartery.data.profile.model.UserSkillCatalogDto
import com.example.bartery.data.profile.model.VideoCallDto
import com.example.bartery.data.profile.model.VideoCallResponse
import com.squareup.moshi.Moshi
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okio.BufferedSource
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

class ProfileRepository(
    private val api: ProfileApi,
    private val callApi: CallApi,
    private val moshi: Moshi,
    private val context: Context,
) {
    suspend fun getMyProfile(): NetworkResult<UserProfileResponse> = safeApiCall(moshi) {
        val response = api.getMyProfile()
        Log.d("Bartery-ProfileRepository", "getMyProfile: userId=${response.user.id}, username=${response.user.username}, avatarUrl=${response.user.avatarUrl}")
        response
    }

    suspend fun getUserProfile(id: Long): NetworkResult<UserProfileResponse> = safeApiCall(moshi) {
        val response = api.getUserProfile(id)
        Log.d("Bartery-ProfileRepository", "getUserProfile: userId=${response.user.id}, username=${response.user.username}, avatarUrl=${response.user.avatarUrl}")
        response
    }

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

    suspend fun uploadAvatar(imageUri: Uri): NetworkResult<AvatarUploadResponse> {
        Log.d("Bartery-ProfileRepository", "uploadAvatar called with uri: $imageUri")
        return try {
            val file = uriToFile(imageUri)
            Log.d("Bartery-ProfileRepository", "Created temp file: ${file.absolutePath}, size: ${file.length()} bytes")
            // Use image/jpeg content type as per API spec
            val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("avatar", file.name, requestFile)
            Log.d("Bartery-ProfileRepository", "Making API call to upload avatar with field name 'avatar'")
            val response = api.uploadAvatar(body)
            Log.d("Bartery-ProfileRepository", "Avatar upload succeeded, avatarUrl: ${response.avatarUrl}")
            NetworkResult.Success(response)
        } catch (e: retrofit2.HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            Log.e("Bartery-ProfileRepository", "Avatar upload HTTP error: ${e.code()}, body: $errorBody", e)
            NetworkResult.Error(message = "Ошибка загрузки аватара: $errorBody", httpCode = e.code())
        } catch (e: Exception) {
            Log.e("Bartery-ProfileRepository", "Avatar upload failed", e)
            NetworkResult.Error(message = "Ошибка загрузки аватара: ${e.message}", httpCode = null)
        }
    }

    private fun uriToFile(uri: Uri): File {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Cannot open input stream for URI: $uri")
        val tempFile = File.createTempFile("avatar_", ".jpg", context.cacheDir)
        FileOutputStream(tempFile).use { output ->
            inputStream.copyTo(output)
        }
        inputStream.close()
        return tempFile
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

    suspend fun getUserBadges(userId: Long): NetworkResult<UserBadgesResponse> =
        safeApiCall(moshi) { api.getUserBadges(userId) }

    suspend fun getAllBadges(): NetworkResult<BadgesResponse> =
        safeApiCall(moshi) { api.getAllBadges() }

    // Messages operations
    suspend fun getConversations(): NetworkResult<ConversationsResponse> {
        Log.d("Bartery-ProfileRepository", "Fetching conversations")
        return try {
            val response = api.getConversations()
            if (response.isSuccessful) {
                val body = response.body()
                Log.d("Bartery-ProfileRepository", "Conversations response: $body")
                NetworkResult.Success(body!!)
            } else {
                val errorBody = response.errorBody()?.source()?.readUtf8() ?: "(no body)"
                Log.e("Bartery-ProfileRepository", "getConversations HTTP ${response.code()}: $errorBody")
                NetworkResult.Error("HTTP ${response.code()}: $errorBody", response.code())
            }
        } catch (e: Exception) {
            Log.e("Bartery-ProfileRepository", "getConversations exception", e)
            NetworkResult.Error(e.message ?: "Unknown error", null)
        }
    }

    suspend fun getMessages(userId: Long): NetworkResult<MessagesResponse> {
        return try {
            val response = api.getMessages(userId)
            if (response.isSuccessful) {
                val body = response.body()
                Log.d("Bartery-ProfileRepository", "getMessages response: $body")
                NetworkResult.Success(body!!)
            } else {
                val errorBody = response.errorBody()?.source()?.readUtf8() ?: "(no body)"
                Log.e("Bartery-ProfileRepository", "getMessages HTTP ${response.code()}: $errorBody")
                NetworkResult.Error("HTTP ${response.code()}: $errorBody", response.code())
            }
        } catch (e: Exception) {
            Log.e("Bartery-ProfileRepository", "getMessages exception", e)
            NetworkResult.Error(e.message ?: "Unknown error", null)
        }
    }

    suspend fun sendMessage(receiverId: Long, content: String): NetworkResult<SendMessageResponse> {
        val body = SendMessageRequest(receiverId = receiverId, content = content.trim())
        return try {
            Log.d("Bartery-ProfileRepository", "sendMessage request: $body")
            val response = api.sendMessage(body)
            if (response.isSuccessful) {
                val responseBody = response.body()
                Log.d("Bartery-ProfileRepository", "sendMessage success: $responseBody")
                NetworkResult.Success(responseBody!!)
            } else {
                val errorBody = response.errorBody()?.source()?.readUtf8() ?: "(no body)"
                Log.e("Bartery-ProfileRepository", "sendMessage HTTP ${response.code()}: $errorBody")
                NetworkResult.Error("HTTP ${response.code()}: $errorBody", response.code())
            }
        } catch (e: Exception) {
            Log.e("Bartery-ProfileRepository", "sendMessage exception", e)
            NetworkResult.Error(e.message ?: "Unknown error", null)
        }
    }

    suspend fun createReview(reviewedId: Long, rating: Int, comment: String?): NetworkResult<ReviewDto> {
        val body = CreateReviewRequest(reviewedId = reviewedId, rating = rating, comment = comment?.trim()?.ifBlank { null })
        return when (val result = safeApiCall(moshi) { api.createReview(body) }) {
            is NetworkResult.Success -> NetworkResult.Success(result.value.review)
            is NetworkResult.Error -> result
        }
    }

    // Video call operations
    suspend fun startCall(calleeId: Long): NetworkResult<StartCallResponse> {
        val body = StartCallRequest(calleeId = calleeId)
        return safeApiCall(moshi) { callApi.startCall(body) }
    }

    suspend fun joinCall(callId: Long): NetworkResult<CallActionResponse> {
        return safeApiCall(moshi) { callApi.joinCall(callId) }
    }

    suspend fun declineCall(callId: Long): NetworkResult<CallActionResponse> {
        return safeApiCall(moshi) { callApi.cancelCall(callId) }
    }

    suspend fun cancelCall(callId: Long): NetworkResult<CallActionResponse> {
        return safeApiCall(moshi) { callApi.cancelCall(callId) }
    }

    suspend fun endCall(callId: Long): NetworkResult<CallActionResponse> {
        return safeApiCall(moshi) { callApi.endCall(callId) }
    }
}

