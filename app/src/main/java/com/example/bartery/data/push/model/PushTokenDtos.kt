package com.example.bartery.data.push.model

import com.squareup.moshi.Json

data class PushTokenRequest(
    @param:Json(name = "push_token")
    val pushToken: String,
    @param:Json(name = "platform")
    val platform: String = "android"
)

data class PushTokenResponse(
    @param:Json(name = "id")
    val id: Int,
    @param:Json(name = "user_id")
    val userId: Int,
    @param:Json(name = "push_token")
    val pushToken: String,
    @param:Json(name = "platform")
    val platform: String,
    @param:Json(name = "created_at")
    val createdAt: String? = null
)
