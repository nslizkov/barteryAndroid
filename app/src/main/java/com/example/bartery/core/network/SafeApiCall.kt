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
        NetworkResult.Success(block())
    } catch (e: HttpException) {
        Log.w(TAG, "HTTP ${e.code()} ${e.message()}", e)
        val message = runCatching {
            val raw = e.response()?.errorBody()?.string()
            if (raw.isNullOrBlank()) return@runCatching null
            moshi.adapter(ApiErrorResponse::class.java).fromJson(raw)?.error
        }.getOrNull()

        NetworkResult.Error(
            message = message ?: (e.message ?: "HTTP error"),
            httpCode = e.code(),
        )
    } catch (e: IOException) {
        Log.e(TAG, "IO/network error: ${e::class.java.simpleName}: ${e.message}", e)
        NetworkResult.Error(message = "Network error: ${e.message ?: "Check connection."}")
    } catch (e: Exception) {
        Log.e(TAG, "Unexpected error: ${e::class.java.simpleName}: ${e.message}", e)
        NetworkResult.Error(message = e.message ?: "Unknown error")
    }
}

