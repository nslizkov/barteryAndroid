package com.example.bartery.data.auth.model

import com.squareup.moshi.Json

data class AuthLoginRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
)

data class AuthRegisterRequest(
    @Json(name = "username") val username: String,
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
    @Json(name = "full_name") val fullName: String? = null,
    @Json(name = "bio") val bio: String? = null,
)

data class AuthResponse(
    @Json(name = "user") val user: UserDto,
    @Json(name = "token") val token: String,
)

data class UserDto(
    @Json(name = "id") val id: Long,
    @Json(name = "username") val username: String,
    @Json(name = "email") val email: String? = null,
    @Json(name = "full_name") val fullName: String? = null,
    @Json(name = "bio") val bio: String? = null,
    @Json(name = "avatar_url") val avatarUrl: String? = null,
    @Json(name = "role") val role: String? = null,
    @Json(name = "points") val points: Int? = null,
)

