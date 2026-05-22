package com.example.bartery.data.profile.api

import com.example.bartery.data.profile.model.AddSkillRequest
import com.example.bartery.data.profile.model.AddSkillResponse
import com.example.bartery.data.profile.model.AvatarUploadResponse
import com.example.bartery.data.profile.model.BadgeDto
import com.example.bartery.data.profile.model.BadgesResponse
import com.example.bartery.data.profile.model.CompletedCallsCountResponse
import com.example.bartery.data.profile.model.ConversationsResponse
import com.example.bartery.data.profile.model.CreateCallRequest
import com.example.bartery.data.profile.model.CreateReviewRequest
import com.example.bartery.data.profile.model.CreateReviewResponse
import com.example.bartery.data.profile.model.DeleteSkillResponse
import com.example.bartery.data.profile.model.MessagesResponse
import com.example.bartery.data.profile.model.ReviewDto
import com.example.bartery.data.profile.model.ReviewsResponse
import com.example.bartery.data.profile.model.SendMessageRequest
import com.example.bartery.data.profile.model.SendMessageResponse
import com.example.bartery.data.profile.model.SkillDto
import com.example.bartery.data.profile.model.SkillsResponse
import com.example.bartery.data.profile.model.UpdateCallRequest
import com.example.bartery.data.profile.model.UpdateProfileRequest
import com.example.bartery.data.profile.model.UserProfileResponse
import com.example.bartery.data.profile.model.UserBadgesResponse
import com.example.bartery.data.profile.model.UserSkillsCatalogResponse
import com.example.bartery.data.profile.model.VideoCallDto
import com.example.bartery.data.profile.model.VideoCallResponse
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ProfileApi {
    @GET("/api/users/me")
    suspend fun getMyProfile(): UserProfileResponse

    @GET("/api/users/{id}")
    suspend fun getUserProfile(@Path("id") id: Long): UserProfileResponse

    @GET("/api/users/{id}/completed-calls-count")
    suspend fun getCompletedCallsCount(@Path("id") id: Long): CompletedCallsCountResponse

    @PUT("/api/users/me")
    suspend fun updateMyProfile(@Body request: UpdateProfileRequest): UserProfileResponse

    @Multipart
    @POST("/api/users/me/avatar")
    suspend fun uploadAvatar(@Part file: MultipartBody.Part): AvatarUploadResponse

    @POST("/api/users/me/skills")
    suspend fun addSkill(@Body request: AddSkillRequest): AddSkillResponse

    @DELETE("/api/users/me/skills/{skillId}")
    suspend fun deleteSkill(@Path("skillId") skillId: Long): DeleteSkillResponse

    @GET("/api/skills")
    suspend fun getAllSkills(): SkillsResponse

    @GET("/api/user-skills")
    suspend fun getAllUserSkills(): UserSkillsCatalogResponse

    @GET("/api/reviews/{userId}")
    suspend fun getReviews(@Path("userId") userId: Long): ReviewsResponse

    @GET("/api/video-calls")
    suspend fun getVideoCalls(): VideoCallResponse

    @POST("/api/video-calls")
    suspend fun createVideoCall(@Body request: CreateCallRequest): VideoCallResponse

    @PATCH("/api/video-calls/{id}")
    suspend fun updateVideoCall(@Path("id") id: Long, @Body request: UpdateCallRequest): VideoCallResponse

    // Messages endpoints
    @GET("/api/messages")
    suspend fun getConversations(): retrofit2.Response<ConversationsResponse>

    @GET("/api/messages/{userId}")
    suspend fun getMessages(@Path("userId") userId: Long): retrofit2.Response<MessagesResponse>

    @POST("/api/messages")
    suspend fun sendMessage(@Body request: SendMessageRequest): retrofit2.Response<SendMessageResponse>

    @POST("/api/reviews")
    suspend fun createReview(@Body request: CreateReviewRequest): CreateReviewResponse

    // Badges endpoints
    @GET("/api/badges")
    suspend fun getAllBadges(): BadgesResponse
    
    @GET("/api/badges/user/{userId}")
    suspend fun getUserBadges(@Path("userId") userId: Long): UserBadgesResponse
}

