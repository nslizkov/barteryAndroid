package com.example.bartery.data.profile.model

import com.squareup.moshi.Json

// Request DTO for starting a call
data class StartCallRequest(
    @Json(name = "callee_id") val calleeId: Long,
)

// Call object in response
data class CallDto(
    @Json(name = "id") val id: Long,
    @Json(name = "caller_id") val callerId: Long,
    @Json(name = "callee_id") val calleeId: Long,
    @Json(name = "room_name") val roomName: String,
    @Json(name = "started_at") val startedAt: String? = null,
    @Json(name = "ended_at") val endedAt: String? = null,
    @Json(name = "duration") val duration: Int? = null,
    @Json(name = "status") val status: String,
)

// Response DTO for call operations
data class StartCallResponse(
    @Json(name = "call") val call: CallDto,
)

// Response DTO for call action (join/cancel/end)
data class CallActionResponse(
    @Json(name = "call") val call: CallDto,
)

// DTO for incoming call data from push notification
data class IncomingCallData(
    val callId: Long,
    val roomName: String,
    val callerId: Long,
    val callerName: String? = null,
)

// DTO for call ended notification
data class CallEndedData(
    val callId: Long,
)
