package com.example.bartery.core.network

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.bartery.core.auth.TokenStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

private const val TAG = "Bartery-AuthInterceptor"

class AuthInterceptor(
    private val tokenStore: TokenStore,
    private val onAuthRequired: (() -> Unit)? = null,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenStore.tokenFlow.first() }
        val originalRequest = chain.request()
        val request = originalRequest.newBuilder()
            .apply {
                if (!token.isNullOrBlank()) {
                    header("Authorization", "Bearer $token")
                } else {
                    Log.w(TAG, "No token available for ${originalRequest.url}")
                }
            }
            .build()
        
        Log.d(TAG, "Request: ${request.method} ${request.url} ${if (request.header("Authorization") != null) "[AUTH]" else "[NO AUTH]"}")
        
        val response = chain.proceed(request)
        
        Log.d(TAG, "Response code: ${response.code} for ${request.url}")
        
        // Ensure response body is not null to avoid OkHttp crash
        val safeResponse = if (response.body == null) {
            response.newBuilder()
                .body("".toResponseBody("text/plain".toMediaTypeOrNull()))
                .build()
        } else {
            response
        }
        
        if (response.code == 401) {
            runBlocking { tokenStore.clearToken() }
            // Ensure callback runs on main thread
            Handler(Looper.getMainLooper()).post {
                onAuthRequired?.invoke()
            }
        }
        
        return safeResponse
    }
}

