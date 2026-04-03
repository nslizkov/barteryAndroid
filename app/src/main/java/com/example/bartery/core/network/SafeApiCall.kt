package com.example.bartery.core.network

import android.util.Log
import com.squareup.moshi.Moshi
import retrofit2.HttpException
import java.io.IOException

private const val TAG = "Bartery-Network"

suspend fun <T> safeApiCall(
    moshi: Moshi,
    block: suspend () -> T,
): NetworkResult<T> {
    return try {
        val result = block()
        Log.d(TAG, "API call successful: ${result?.let { it::class.simpleName } ?: "unknown"}")
        NetworkResult.Success(result)
    } catch (e: HttpException) {
        Log.w(TAG, "HTTP ${e.code()} ${e.message()}", e)
        val message = runCatching {
            val raw = e.response()?.errorBody()?.string()
            if (raw.isNullOrBlank()) return@runCatching null
            Log.d(TAG, "Error body raw: $raw")
            // Try to parse as JSON object first
            runCatching {
                moshi.adapter(ApiErrorResponse::class.java).fromJson(raw)?.error
            }.getOrNull() ?: // If JSON parsing fails, try to parse as plain string
            runCatching {
                moshi.adapter(String::class.java).fromJson(raw)
            }.getOrNull() ?: // If all parsing fails, use raw string
            raw.take(200) // Limit length
        }.getOrNull()

        NetworkResult.Error(
            message = message ?: (e.message ?: "HTTP error ${e.code()}"),
            httpCode = e.code(),
        )
    } catch (e: IOException) {
        Log.e(TAG, "IO/network error: ${e::class.java.simpleName}: ${e.message}", e)
        NetworkResult.Error(message = "Network error: ${e.message ?: "Check connection."}")
    } catch (e: Exception) {
        Log.e(TAG, "Unexpected error during API call: ${e::class.java.simpleName}: ${e.message}", e)
        Log.e(TAG, "Stack trace:", e)
        NetworkResult.Error(message = e.message ?: "Unknown error")
    }
}

