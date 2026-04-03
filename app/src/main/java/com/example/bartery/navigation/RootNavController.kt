package com.example.bartery.navigation

import androidx.navigation.NavController
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * CompositionLocal providing access to the root NavController from anywhere in the app.
 * This allows navigation to top-level destinations (like Auth) from nested graphs (like tabs).
 */
val LocalRootNavController = staticCompositionLocalOf<NavController> {
    error("RootNavController not provided. Ensure CompositionLocalProvider is set in BarteryApp.")
}
