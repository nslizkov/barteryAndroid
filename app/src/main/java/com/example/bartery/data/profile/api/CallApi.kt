package com.example.bartery.data.profile.api

import com.example.bartery.data.profile.model.CallActionResponse
import com.example.bartery.data.profile.model.StartCallRequest
import com.example.bartery.data.profile.model.StartCallResponse
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface CallApi {
    @POST("/api/call/start")
    suspend fun startCall(@Body request: StartCallRequest): StartCallResponse

    @POST("/api/call/join/{id}")
    suspend fun joinCall(@Path("id") callId: Long): CallActionResponse

    @POST("/api/call/cancel/{id}")
    suspend fun cancelCall(@Path("id") callId: Long): CallActionResponse

    @POST("/api/call/end/{id}")
    suspend fun endCall(@Path("id") callId: Long): CallActionResponse
}
