package com.example.bartery.data.auth.api

import com.example.bartery.data.auth.model.AuthLoginRequest
import com.example.bartery.data.auth.model.AuthRegisterRequest
import com.example.bartery.data.auth.model.AuthResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("/api/auth/login")
    suspend fun login(@Body body: AuthLoginRequest): AuthResponse

    @POST("/api/auth/register")
    suspend fun register(@Body body: AuthRegisterRequest): AuthResponse

    @POST("/api/auth/logout")
    suspend fun logout(): Map<String, String>
}

