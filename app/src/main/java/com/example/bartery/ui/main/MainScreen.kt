package com.example.bartery.ui.main

import android.util.Log
import com.example.bartery.data.auth.AuthRepository
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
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
import com.example.bartery.ui.tabs.ChatScreen
import com.example.bartery.ui.tabs.ChatsScreen
import com.example.bartery.ui.tabs.ChatViewModel
import com.example.bartery.ui.tabs.ChatViewModelFactory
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
    val profileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModelFactory(AppGraph.profileRepository, AppGraph.authRepository, null))

    data class TabItem(val route: MainRoute, val label: String, val iconRes: Int)
    
    val items = listOf(
        TabItem(MainRoute.Home, "Главная", com.example.bartery.R.drawable.ic_home),
        TabItem(MainRoute.SkillsCatalog, "Каталог", com.example.bartery.R.drawable.ic_skills),
        TabItem(MainRoute.Chats, "Чаты", com.example.bartery.R.drawable.ic_chat),
        TabItem(MainRoute.Profile, "Профиль", com.example.bartery.R.drawable.ic_profile),
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BarteryBg)
                    .navigationBarsPadding()
                    .padding(vertical = 12.dp),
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
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEachIndexed { index, item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route.route } == true
                        
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .width(120.dp)
                                    .height(44.dp)
                                    .background(Color(0x1A009145), androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                                    .clickable {
                                        navController.navigate(item.route.route) {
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
                                        painter = painterResource(id = item.iconRes),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = BarteryGreen,
                                    )
                                    Text(
                                        item.label,
                                        style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                                        color = BarteryGreen,
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .width(56.dp)
                                    .height(44.dp)
                                    .background(Color(0x0D4C5666), androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                                    .clickable {
                                        navController.navigate(item.route.route) {
                                            launchSingleTop = true
                                            restoreState = true
                                            popUpTo(MainRoute.Profile.route) { saveState = true }
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(id = item.iconRes),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = BarteryTextMuted,
                                )
                            }
                        }
                        
                        if (index < items.lastIndex) {
                            Spacer(Modifier.width(24.dp))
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
            composable(MainRoute.Chats.route) {
                ChatsScreen(navController = navController)
            }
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
                ProfileScreen(
                    navController = navController,
                    profileViewModel = viewModel(
                        factory = ProfileViewModelFactory(AppGraph.profileRepository, AppGraph.authRepository, userId)
                    )
                )
            }
            composable(MainRoute.Chat.route) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId")?.toLongOrNull() ?: 0L
                Log.d("Bartery-MainScreen", "Navigating to chat with userId=$userId, navController=$navController, backStackEntry=$backStackEntry")
                Log.d("Bartery-MainScreen", "Creating ChatScreen Composable with userId=$userId")
                ChatScreen(
                    userId = userId,
                    navController = navController,
                    viewModel = viewModel(
                        factory = ChatViewModelFactory(AppGraph.profileRepository)
                    )
                )
                Log.d("Bartery-MainScreen", "ChatScreen created successfully for userId=$userId")
            }
        }
    }
}

