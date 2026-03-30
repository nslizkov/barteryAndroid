package com.example.bartery.navigation

sealed class RootRoute(val route: String) {
    data object Splash : RootRoute("splash")
    data object Auth : RootRoute("auth")
    data object Main : RootRoute("main")
}

sealed class MainRoute(val route: String) {
    data object Profile : MainRoute("profile")
    data object SkillsCatalog : MainRoute("skills_catalog")
    data object Chats : MainRoute("chats")
}

