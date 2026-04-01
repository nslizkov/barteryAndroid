package com.example.bartery.core.network

import com.example.bartery.core.auth.TokenStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenStore: TokenStore,
    private val onAuthRequired: (() -> Unit)? = null,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenStore.tokenFlow.first() }
        val request = chain.request().newBuilder()
            .apply {
                if (!token.isNullOrBlank()) {
                    header("Authorization", "Bearer $token")
                }
            }
            .build()
        val response = chain.proceed(request)
        
        if (response.code == 401) {
            runBlocking { tokenStore.clearToken() }
            onAuthRequired?.invoke()
        }
        
        return response
    }
}

