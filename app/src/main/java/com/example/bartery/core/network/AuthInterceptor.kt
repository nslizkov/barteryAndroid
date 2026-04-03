package com.example.bartery.core.network

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.bartery.core.auth.TokenStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.Response
import okhttp3.ResponseBody

private const val TAG = "Bartery-AuthInterceptor"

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
        
        Log.d(TAG, "Request: ${request.method} ${request.url}")
        
        val response = chain.proceed(request)
        
        Log.d(TAG, "Response code: ${response.code} for ${request.url}")
        
        // Log response body for debugging (careful with large responses)
        val bodyString = response.body?.string()
        bodyString?.let {
            if (it.length > 500) {
                Log.d(TAG, "Response body (truncated): ${it.take(500)}...")
            } else {
                Log.d(TAG, "Response body: $it")
            }
        }
        
        // Recreate the response body since we consumed it
        val newBody: ResponseBody? = bodyString?.let { body ->
            response.body?.contentType()?.let { contentType ->
                ResponseBody.create(contentType, body)
            }
        }
        
        val newResponse = response.newBuilder()
            .body(newBody)
            .build()
        
        if (response.code == 401) {
            runBlocking { tokenStore.clearToken() }
            // Ensure callback runs on main thread
            Handler(Looper.getMainLooper()).post {
                onAuthRequired?.invoke()
            }
        }
        
        return newResponse
    }
}

