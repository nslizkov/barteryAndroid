package com.example.bartery.ui.main

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHost
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bartery.AppGraph
import com.example.bartery.core.fcm.ACTION_INCOMING_CALL
import com.example.bartery.core.fcm.ACTION_CALL_ACCEPTED
import com.example.bartery.core.fcm.EXTRA_CALLER_ID
import com.example.bartery.core.fcm.EXTRA_CALLER_NAME
import com.example.bartery.core.fcm.EXTRA_CALL_ID
import com.example.bartery.core.fcm.EXTRA_ROOM_NAME
import com.example.bartery.data.auth.AuthRepository
import com.example.bartery.navigation.MainRoute
import com.example.bartery.ui.calls.IncomingCallScreen
import com.example.bartery.ui.calls.JitsiMeetingScreen
import com.example.bartery.ui.calls.VideoCallScreen
import com.example.bartery.ui.tabs.AddSkillScreen
import com.example.bartery.ui.tabs.BadgesScreen
import com.example.bartery.ui.tabs.ChatScreen
import com.example.bartery.ui.tabs.ChatsScreen
import com.example.bartery.ui.tabs.ChatViewModel
import com.example.bartery.ui.tabs.ChatViewModelFactory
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
    val context = LocalContext.current
    
    // Shared ProfileViewModel for all tabs
    val profileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModelFactory(AppGraph.profileRepository, AppGraph.authRepository, null))

    // Listen for incoming call broadcasts
    val incomingCallReceiver = remember {
        object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == ACTION_INCOMING_CALL) {
                    val callId = intent.getStringExtra(EXTRA_CALL_ID)?.toLongOrNull()
                    val roomName = intent.getStringExtra(EXTRA_ROOM_NAME)
                    val callerId = intent.getStringExtra(EXTRA_CALLER_ID)?.toLongOrNull()
                    val callerName = intent.getStringExtra(EXTRA_CALLER_NAME)
                    
                    Log.d("Bartery-MainScreen", "Incoming call received: callId=$callId, roomName=$roomName, callerId=$callerId, callerName=$callerName")
                    
                    if (callId != null && roomName != null && callerId != null && callerName != null) {
                        navController.navigate("incoming_call/$callId/$roomName/$callerId/$callerName") {
                            launchSingleTop = true
                        }
                    }
                }
            }
        }
    }

    // Listen for call accepted broadcasts
    val callAcceptedReceiver = remember {
        object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == ACTION_CALL_ACCEPTED) {
                    val roomName = intent.getStringExtra(EXTRA_ROOM_NAME)
                    val callId = intent.getStringExtra(EXTRA_CALL_ID)?.toLongOrNull()
                    val displayName = profileViewModel.state.profile?.fullName ?: ""
                    
                    Log.d("Bartery-MainScreen", "Call accepted received: roomName=$roomName, callId=$callId, displayName=$displayName")
                    
                    if (roomName != null && callId != null) {
                        navController.navigate("jitsi_meeting/$roomName/$callId/$displayName") {
                            launchSingleTop = true
                        }
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        // Register incoming call receiver
        val incomingCallFilter = IntentFilter(ACTION_INCOMING_CALL)
        LocalBroadcastManager.getInstance(context).registerReceiver(incomingCallReceiver, incomingCallFilter)
        Log.d("Bartery-MainScreen", "Registered incoming call receiver")
        
        // Register call accepted receiver
        val callAcceptedFilter = IntentFilter(ACTION_CALL_ACCEPTED)
        LocalBroadcastManager.getInstance(context).registerReceiver(callAcceptedReceiver, callAcceptedFilter)
        Log.d("Bartery-MainScreen", "Registered call accepted receiver")
        
        onDispose {
            LocalBroadcastManager.getInstance(context).unregisterReceiver(incomingCallReceiver)
            LocalBroadcastManager.getInstance(context).unregisterReceiver(callAcceptedReceiver)
            Log.d("Bartery-MainScreen", "Unregistered incoming call and call accepted receivers")
        }
    }

    data class TabItem(val route: MainRoute, val label: String, val iconRes: Int)
    
    val items = listOf(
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

            composable(MainRoute.Badges.route) {
                BadgesScreen(navController = navController)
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
            composable(
                route = "video_call/{calleeId}/{calleeName}",
                arguments = listOf(
                    navArgument("calleeId") { type = NavType.LongType },
                    navArgument("calleeName") { type = NavType.StringType },
                ),
            ) { backStackEntry ->
                val calleeId = backStackEntry.arguments?.getLong("calleeId") ?: 0L
                val calleeName = backStackEntry.arguments?.getString("calleeName") ?: ""
                Log.d("Bartery-MainScreen", "Navigating to video_call with calleeId=$calleeId, calleeName=$calleeName")
                VideoCallScreen(
                    calleeId = calleeId,
                    calleeName = calleeName,
                    navController = navController,
                )
            }
            composable(
                route = "incoming_call/{callId}/{roomName}/{callerId}/{callerName}",
                arguments = listOf(
                    navArgument("callId") { type = NavType.LongType },
                    navArgument("roomName") { type = NavType.StringType },
                    navArgument("callerId") { type = NavType.LongType },
                    navArgument("callerName") { type = NavType.StringType },
                ),
            ) { backStackEntry ->
                val callId = backStackEntry.arguments?.getLong("callId") ?: 0L
                val roomName = backStackEntry.arguments?.getString("roomName") ?: ""
                val callerId = backStackEntry.arguments?.getLong("callerId") ?: 0L
                val callerName = backStackEntry.arguments?.getString("callerName") ?: ""
                Log.d("Bartery-MainScreen", "Navigating to incoming_call with callId=$callId, callerId=$callerId")
                IncomingCallScreen(
                    callId = callId,
                    roomName = roomName,
                    callerId = callerId,
                    callerName = callerName,
                    navController = navController,
                )
            }
            composable(
                route = "jitsi_meeting/{roomName}/{callId}/{displayName}",
                arguments = listOf(
                    navArgument("roomName") { type = NavType.StringType },
                    navArgument("callId") { type = NavType.LongType },
                    navArgument("displayName") { type = NavType.StringType },
                ),
            ) { backStackEntry ->
                val roomName = backStackEntry.arguments?.getString("roomName") ?: ""
                val callId = backStackEntry.arguments?.getLong("callId") ?: 0L
                val displayName = backStackEntry.arguments?.getString("displayName") ?: ""
                Log.d("Bartery-MainScreen", "Navigating to jitsi_meeting with roomName=$roomName, callId=$callId, displayName=$displayName")
                JitsiMeetingScreen(
                    roomName = roomName,
                    callId = callId,
                    displayName = displayName,
                    navController = navController,
                )
            }
        }
    }
}
