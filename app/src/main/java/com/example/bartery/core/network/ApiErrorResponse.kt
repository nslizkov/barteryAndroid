package com.example.bartery.core.network

import com.squareup.moshi.Json

data class ApiErrorResponse(
    @Json(name = "error") val error: String? = null,
)

