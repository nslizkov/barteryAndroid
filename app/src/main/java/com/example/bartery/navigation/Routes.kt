package com.example.bartery.navigation

sealed class RootRoute(val route: String) {
    data object Splash : RootRoute("splash")
    data object Auth : RootRoute("auth")
    data object Main : RootRoute("main")
}

sealed class MainRoute(val route: String) {
    data object SkillsCatalog : MainRoute("skills_catalog")
    data object Chats : MainRoute("chats")
    data object Profile : MainRoute("profile")
    data object AddSkill : MainRoute("add_skill")
    data object Badges : MainRoute("badges")
    data object Chat : MainRoute("chat/{userId}") {
        fun createRoute(userId: Long) = "chat/$userId"
    }
    data object VideoCall : MainRoute("video_call/{calleeId}/{calleeName}") {
        fun createRoute(calleeId: Long, calleeName: String) = "video_call/$calleeId/$calleeName"
    }
    data object IncomingCall : MainRoute("incoming_call/{callId}/{roomName}/{callerId}/{callerName}") {
        fun createRoute(callId: Long, roomName: String, callerId: Long, callerName: String) =
            "incoming_call/$callId/$roomName/$callerId/$callerName"
    }
    data object JitsiMeeting : MainRoute("jitsi_meeting/{roomName}/{callId}/{displayName}") {
        fun createRoute(roomName: String, callId: Long, displayName: String) = "jitsi_meeting/$roomName/$callId/$displayName"
    }
}
