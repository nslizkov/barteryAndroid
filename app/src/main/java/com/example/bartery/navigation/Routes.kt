package com.example.bartery.navigation

sealed class RootRoute(val route: String) {
    data object Splash : RootRoute("splash")
    data object Auth : RootRoute("auth")
    data object Main : RootRoute("main")
}

sealed class MainRoute(val route: String) {
    data object Home : MainRoute("home")
    data object SkillsCatalog : MainRoute("skills_catalog")
    data object Chats : MainRoute("chats")
    data object Profile : MainRoute("profile")
    data object AddSkill : MainRoute("add_skill")
    data object Chat : MainRoute("chat/{userId}") {
        fun createRoute(userId: Long) = "chat/$userId"
    }
}

