package com.example.bartery.data.profile.model

import com.squareup.moshi.Json

data class UserProfileResponse(
    @Json(name = "user") val user: UserProfileDto,
)

data class UserProfileDto(
    @Json(name = "id") val id: Long,
    @Json(name = "username") val username: String,
    @Json(name = "email") val email: String? = null,
    @Json(name = "full_name") val fullName: String? = null,
    @Json(name = "bio") val bio: String? = null,
    @Json(name = "avatar_url") val avatarUrl: String? = null,
    @Json(name = "points") val points: Int? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "teach_count") val teachCount: Int? = null,
    @Json(name = "learn_count") val learnCount: Int? = null,
    @Json(name = "completed_calls_count") val completedCallsCount: Int? = null,
    @Json(name = "skills") val skills: List<UserSkillDto> = emptyList(),
)

data class UserSkillDto(
    @Json(name = "skill_id") val skillId: Long?,
    @Json(name = "type") val type: String,
    @Json(name = "proficiency_level") val proficiencyLevel: Int? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "skill_name") val skillName: String? = null,
    @Json(name = "category_name") val categoryName: String? = null,
)

data class UpdateProfileRequest(
    @Json(name = "full_name") val fullName: String? = null,
    @Json(name = "bio") val bio: String? = null,
    @Json(name = "avatar_url") val avatarUrl: String? = null,
)

data class AvatarUploadResponse(
    @Json(name = "user") val user: UserProfileDto,
    @Json(name = "avatar_url") val avatarUrl: String,
)

data class AddSkillRequest(
    @Json(name = "skill_id") val skillId: Long,
    @Json(name = "type") val type: String,
    @Json(name = "proficiency_level") val proficiencyLevel: Int? = null,
    @Json(name = "description") val description: String? = null,
)

data class SkillDto(
    @Json(name = "id") val skillId: Long?,
    @Json(name = "name") val skillName: String?,
    @Json(name = "category_name") val categoryName: String?,
)

data class SkillsResponse(
    @Json(name = "skills") val skills: List<SkillDto> = emptyList(),
)

data class VideoCallResponse(
    @Json(name = "calls") val calls: List<VideoCallDto> = emptyList(),
)

data class VideoCallDto(
    @Json(name = "id") val id: Long,
    @Json(name = "caller_id") val callerId: Long,
    @Json(name = "callee_id") val calleeId: Long,
    @Json(name = "started_at") val startedAt: String? = null,
    @Json(name = "ended_at") val endedAt: String? = null,
    @Json(name = "duration") val duration: Int? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "other_username") val otherUsername: String? = null,
    @Json(name = "other_name") val otherName: String? = null,
    @Json(name = "other_avatar") val otherAvatar: String? = null,
)

data class CreateCallRequest(
    @Json(name = "callee_id") val calleeId: Long,
)

data class UpdateCallRequest(
    @Json(name = "status") val status: String,
)

data class ReviewsResponse(
    @Json(name = "reviews") val reviews: List<ReviewDto> = emptyList(),
    @Json(name = "average_rating") val averageRating: Double? = null,
    @Json(name = "total") val total: Int? = null,
)

data class ReviewDto(
    @Json(name = "id") val id: Long,
    @Json(name = "reviewer_id") val reviewerId: Long? = null,
    @Json(name = "rating") val rating: Int? = null,
    @Json(name = "comment") val comment: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "reviewer_username") val reviewerUsername: String? = null,
    @Json(name = "reviewer_name") val reviewerName: String? = null,
    @Json(name = "reviewer_avatar") val reviewerAvatar: String? = null,
)

data class DeleteSkillResponse(
    @Json(name = "message") val message: String,
)

data class AddSkillResponse(
    @Json(name = "skill") val skill: SkillDto,
)

data class UserSkillCatalogDto(
    @Json(name = "user_id") val userId: Long,
    @Json(name = "skill_id") val skillId: Long?,
    @Json(name = "type") val type: String,
    @Json(name = "proficiency_level") val proficiencyLevel: Int? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "username") val username: String,
    @Json(name = "full_name") val fullName: String? = null,
    @Json(name = "avatar_url") val avatarUrl: String? = null,
    @Json(name = "skill_name") val skillName: String? = null,
    @Json(name = "category_name") val categoryName: String? = null,
)

data class UserSkillsCatalogResponse(
    @Json(name = "user_skills") val userSkills: List<UserSkillCatalogDto> = emptyList(),
)

// Messages DTOs
data class ConversationsResponse(
    @Json(name = "conversations") val conversations: List<ConversationDto> = emptyList(),
    @Json(name = "total") val total: Int? = null,
    @Json(name = "limit") val limit: Int? = null,
    @Json(name = "offset") val offset: Int? = null,
)

data class ConversationDto(
    @Json(name = "id") val id: Long,
    @Json(name = "username") val username: String,
    @Json(name = "full_name") val fullName: String? = null,
    @Json(name = "avatar_url") val avatarUrl: String? = null,
    @Json(name = "last_message") val lastMessage: String? = null,
    @Json(name = "last_at") val lastAt: String? = null,
    @Json(name = "unread") val unread: String? = null,
)

data class MessagesResponse(
    @Json(name = "messages") val messages: List<MessageDto> = emptyList(),
)

data class MessageDto(
    @Json(name = "id") val id: Long,
    @Json(name = "sender_id") val senderId: Long,
    @Json(name = "receiver_id") val receiverId: Long,
    @Json(name = "content") val content: String,
    @Json(name = "is_read") val isRead: Int,
    @Json(name = "created_at") val createdAt: String,
)

data class SendMessageRequest(
    @Json(name = "receiver_id") val receiverId: Long,
    @Json(name = "content") val content: String,
)

data class SendMessageResponse(
    @Json(name = "message") val message: MessageDto,
)

data class CompletedCallsCountResponse(
    @Json(name = "completed_calls_count") val completedCallsCount: Int,
)

data class CreateReviewRequest(
    @Json(name = "reviewed_id") val reviewedId: Long,
    @Json(name = "rating") val rating: Int,
    @Json(name = "comment") val comment: String? = null,
)

data class CreateReviewResponse(
    @Json(name = "review") val review: ReviewDto,
)

// Badge DTOs
data class BadgeDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "description") val description: String?,
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "criteria") val criteria: String? = null,
    @Json(name = "awarded_at") val awardedAt: String? = null,
    @Json(name = "level") val level: Int? = null,
)

// Badge with statistics for the all badges endpoint
data class BadgeWithStatsDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    //@Json(name = "description") val description: String?,
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "criteria") val criteria: String? = null,
    @Json(name = "level") val level: Int? = null,
    @Json(name = "user_count") val userCount: Int,
    @Json(name = "total_users") val totalUsers: Int,
    @Json(name = "percentage") val percentage: Float,
)

data class BadgesResponse(
    @Json(name = "badges") val badges: List<BadgeWithStatsDto> = emptyList(),
)

data class UserBadgesResponse(
    @Json(name = "badges") val badges: List<BadgeDto> = emptyList(),
)

