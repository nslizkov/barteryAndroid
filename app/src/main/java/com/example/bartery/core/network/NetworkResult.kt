package com.example.bartery.core.network

sealed interface NetworkResult<out T> {
    data class Success<T>(val value: T) : NetworkResult<T>
    data class Error(
        val message: String,
        val httpCode: Int? = null,
    ) : NetworkResult<Nothing>
}

