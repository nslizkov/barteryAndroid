package com.example.bartery.ui.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bartery.navigation.MainRoute
import com.example.bartery.ui.tabs.ChatsScreen
import com.example.bartery.ui.tabs.ProfileScreen
import com.example.bartery.ui.tabs.SkillsCatalogScreen

private data class BottomItem(
    val route: MainRoute,
    val label: String,
    val icon: @Composable () -> Unit,
)

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val items = listOf(
        BottomItem(MainRoute.Profile, "Профиль", { androidx.compose.material3.Icon(Icons.Default.Person, contentDescription = null) }),
        BottomItem(MainRoute.SkillsCatalog, "Навыки", { androidx.compose.material3.Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) }),
        BottomItem(MainRoute.Chats, "Чаты", { androidx.compose.material3.Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null) }),
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                items.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.route.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route.route) {
                                launchSingleTop = true
                                restoreState = true
                                popUpTo(MainRoute.Profile.route) { saveState = true }
                            }
                        },
                        icon = item.icon,
                        label = { Text(item.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MainRoute.Profile.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(MainRoute.Profile.route) { ProfileScreen() }
            composable(MainRoute.SkillsCatalog.route) { SkillsCatalogScreen() }
            composable(MainRoute.Chats.route) { ChatsScreen() }
        }
    }
}

