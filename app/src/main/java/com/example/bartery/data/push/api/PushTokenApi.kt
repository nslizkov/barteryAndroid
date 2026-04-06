package com.example.bartery.data.push.api

import com.example.bartery.data.push.model.PushTokenRequest
import com.example.bartery.data.push.model.PushTokenResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface PushTokenApi {
    @GET("/api/push-tokens")
    suspend fun getPushTokens(): Response<Map<String, List<PushTokenResponse>>>

    @POST("/api/push-tokens")
    suspend fun registerPushToken(@Body request: PushTokenRequest): Response<PushTokenResponse>

    @DELETE("/api/push-tokens/{id}")
    suspend fun removePushToken(@Path("id") id: Int): Response<Map<String, String>>
}
