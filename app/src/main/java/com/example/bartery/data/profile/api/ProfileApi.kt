package com.example.bartery.data.profile.api

import com.example.bartery.data.profile.model.ReviewsResponse
import com.example.bartery.data.profile.model.UpdateProfileRequest
import com.example.bartery.data.profile.model.UserProfileResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface ProfileApi {
    @GET("/api/users/me")
    suspend fun getMyProfile(): UserProfileResponse

    @GET("/api/users/{id}")
    suspend fun getUserProfile(@Path("id") id: Long): UserProfileResponse

    @PUT("/api/users/me")
    suspend fun updateMyProfile(@Body request: UpdateProfileRequest): UserProfileResponse

    @GET("/api/reviews/{userId}")
    suspend fun getReviews(@Path("userId") userId: Long): ReviewsResponse
}

