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
    @Json(name = "skills") val skills: List<UserSkillDto> = emptyList(),
)

data class UserSkillDto(
    @Json(name = "skill_id") val skillId: Long,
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

