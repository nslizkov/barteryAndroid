package com.example.bartery.data.profile

import com.example.bartery.core.network.NetworkResult
import com.example.bartery.core.network.safeApiCall
import com.example.bartery.data.profile.api.ProfileApi
import com.example.bartery.data.profile.model.ReviewsResponse
import com.example.bartery.data.profile.model.UpdateProfileRequest
import com.example.bartery.data.profile.model.UserProfileResponse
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

    suspend fun getReviews(userId: Long): NetworkResult<ReviewsResponse> =
        safeApiCall(moshi) { api.getReviews(userId) }
}

