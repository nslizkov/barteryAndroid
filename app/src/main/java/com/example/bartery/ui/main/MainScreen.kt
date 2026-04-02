package com.example.bartery.ui.main

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bartery.AppGraph
import com.example.bartery.navigation.MainRoute
import com.example.bartery.ui.tabs.AddSkillScreen
import com.example.bartery.ui.tabs.ChatsScreen
import com.example.bartery.ui.tabs.HomeScreen
import com.example.bartery.ui.tabs.ProfileScreen
import com.example.bartery.ui.tabs.ProfileViewModel
import com.example.bartery.ui.tabs.ProfileViewModelFactory
import com.example.bartery.ui.tabs.SkillDetailScreen
import com.example.bartery.ui.tabs.SkillDetailViewModel
import com.example.bartery.ui.tabs.SkillDetailViewModelFactory
import com.example.bartery.ui.tabs.SkillsCatalogScreen
import com.example.bartery.ui.tabs.SkillsCatalogViewModel
import com.example.bartery.ui.tabs.SkillsCatalogViewModelFactory
import com.example.bartery.ui.tabs.UserProfileScreen
import com.example.bartery.ui.tabs.UserProfileViewModel
import com.example.bartery.ui.tabs.UserProfileViewModelFactory
import com.example.bartery.ui.theme.BarteryBg
import com.example.bartery.ui.theme.BarteryGreen
import com.example.bartery.ui.theme.BarteryTextMuted
import com.example.bartery.ui.theme.BarteryTextPrimary

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    
    // Shared ProfileViewModel for all tabs
    val profileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModelFactory(AppGraph.profileRepository))

    val items = listOf(
        Triple(MainRoute.Home, "Главная", Icons.Default.Home),
        Triple(MainRoute.SkillsCatalog, "Навыки", Icons.AutoMirrored.Filled.List),
        Triple(MainRoute.Chats, "Чаты", Icons.AutoMirrored.Filled.Chat),
        Triple(MainRoute.Profile, "Профиль", Icons.Default.Person),
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BarteryBg)
                    .border(1.dp, BarteryTextMuted, androidx.compose.foundation.shape.RoundedCornerShape(0.dp))
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                // Top divider line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0x4C5666))
                        .padding(horizontal = 16.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEachIndexed { index, (route, label, icon) ->
                        val selected = currentDestination?.hierarchy?.any { it.route == route.route } == true
                        
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .width(111.dp)
                                    .height(36.dp)
                                    .background(Color(0x1A009145), androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                                    .border(1.dp, BarteryGreen, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                                    .clickable {
                                        navController.navigate(route.route) {
                                            launchSingleTop = true
                                            restoreState = true
                                            popUpTo(MainRoute.Profile.route) { saveState = true }
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = BarteryGreen,
                                    )
                                    Text(
                                        label,
                                        style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                                        color = BarteryGreen,
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(32.dp)
                                    .background(Color(0x0D4C5666), androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                                    .border(2.dp, BarteryTextMuted, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                                    .clickable {
                                        navController.navigate(route.route) {
                                            launchSingleTop = true
                                            restoreState = true
                                            popUpTo(MainRoute.Profile.route) { saveState = true }
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = BarteryTextMuted,
                                )
                            }
                        }
                        
                        if (index < items.lastIndex) {
                            Spacer(Modifier.width(16.dp))
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MainRoute.Profile.route,
            modifier = Modifier
                .padding(innerPadding),
        ) {
            composable(MainRoute.Home.route) { HomeScreen() }
            composable(MainRoute.SkillsCatalog.route) {
                val currentUserId = profileViewModel.state.profile?.id
                val skillsCatalogViewModel: SkillsCatalogViewModel = viewModel(
                    factory = SkillsCatalogViewModelFactory(AppGraph.profileRepository, currentUserId)
                )
                SkillsCatalogScreen(
                    navController = navController,
                    viewModel = skillsCatalogViewModel,
                )
            }
            composable(MainRoute.Chats.route) { ChatsScreen() }
            composable(MainRoute.Profile.route) {
                ProfileScreen(navController = navController, profileViewModel = profileViewModel)
            }
            composable(MainRoute.AddSkill.route) {
                AddSkillScreen(onSkillAdded = { navController.popBackStack() }, viewModel = profileViewModel)
            }
            composable("skill_detail/{skillId}") { backStackEntry ->
                val skillId = backStackEntry.arguments?.getString("skillId")?.toLongOrNull() ?: 0L
                val currentUserId = profileViewModel.state.profile?.id
                Log.d("Bartery-MainScreen", "Navigating to skill_detail with skillId=$skillId, currentUserId=$currentUserId, navController=$navController")
                SkillDetailScreen(
                    skillId = skillId,
                    navController = navController,
                    viewModel = viewModel(
                        factory = SkillDetailViewModelFactory(AppGraph.profileRepository, skillId, currentUserId)
                    )
                )
            }
            composable("user_profile/{userId}") { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId")?.toLongOrNull() ?: 0L
                Log.d("Bartery-MainScreen", "Navigating to user_profile with userId=$userId, navController=$navController")
                UserProfileScreen(
                    userId = userId,
                    navController = navController,
                    viewModel = viewModel(
                        factory = UserProfileViewModelFactory(AppGraph.profileRepository, userId)
                    )
                )
            }
        }
    }
}

