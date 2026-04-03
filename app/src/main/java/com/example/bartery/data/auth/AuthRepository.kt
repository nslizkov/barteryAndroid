package com.example.bartery.data.auth

import com.example.bartery.core.auth.TokenStore
import com.example.bartery.core.network.NetworkResult
import com.example.bartery.core.network.safeApiCall
import com.example.bartery.data.auth.api.AuthApi
import com.example.bartery.data.auth.model.AuthLoginRequest
import com.example.bartery.data.auth.model.AuthRegisterRequest
import com.example.bartery.data.auth.model.AuthResponse
import com.squareup.moshi.Moshi

class AuthRepository(
    private val api: AuthApi,
    private val moshi: Moshi,
    private val tokenStore: TokenStore,
) {
    suspend fun login(email: String, password: String): NetworkResult<AuthResponse> {
        val result = safeApiCall(moshi) {
            api.login(AuthLoginRequest(email = email, password = password))
        }
        if (result is NetworkResult.Success) {
            tokenStore.setToken(result.value.token)
        }
        return result
    }

    suspend fun register(
        username: String,
        email: String,
        password: String,
        fullName: String?,
        bio: String?,
    ): NetworkResult<AuthResponse> {
        val result = safeApiCall(moshi) {
            api.register(
                AuthRegisterRequest(
                    username = username,
                    email = email,
                    password = password,
                    fullName = fullName?.takeIf { it.isNotBlank() },
                    bio = bio?.takeIf { it.isNotBlank() },
                )
            )
        }
        if (result is NetworkResult.Success) {
            tokenStore.setToken(result.value.token)
        }
        return result
    }

    suspend fun logout(): NetworkResult<Unit> {
        val result = safeApiCall(moshi) { api.logout() }
        if (result is NetworkResult.Success) {
            tokenStore.setToken(null)
        }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(Unit)
            is NetworkResult.Error -> result
        }
    }
}

