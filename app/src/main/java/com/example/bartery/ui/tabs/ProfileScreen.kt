package com.example.bartery.ui.tabs

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ErrorResult
import com.example.bartery.AppGraph
import com.example.bartery.R
import com.example.bartery.data.profile.model.BadgeDto
import com.example.bartery.data.profile.model.ReviewDto
import com.example.bartery.data.profile.model.UserProfileDto
import com.example.bartery.data.profile.model.UserSkillDto
import com.example.bartery.data.profile.model.VideoCallDto
import com.example.bartery.navigation.LocalRootNavController
import com.example.bartery.navigation.MainRoute
import com.example.bartery.navigation.RootRoute
import com.example.bartery.ui.theme.BarteryBg
import com.example.bartery.ui.theme.BarteryBorder
import com.example.bartery.ui.theme.BarteryChipBg
import com.example.bartery.ui.theme.BarteryChipText
import com.example.bartery.ui.theme.BarteryGreen
import com.example.bartery.ui.theme.BarteryTabBg
import com.example.bartery.ui.theme.BarteryTextMuted
import com.example.bartery.ui.theme.BarteryTextPrimary
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period
import java.time.Duration
import java.time.ZoneId
import androidx.compose.ui.input.pointer.pointerInput


private const val TAG = "Bartery-ProfileScreen"

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    profileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModelFactory(AppGraph.profileRepository, AppGraph.authRepository)),
) {
    val state = profileViewModel.state
    val context = LocalContext.current

    // Gallery picker launcher for avatar
    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            Log.d(TAG, "Avatar selected from gallery: $uri")
            profileViewModel.onAvatarSelected(uri)
        }
    }

    LaunchedEffect(Unit) {
        profileViewModel.refresh()
    }

    if (state.showEditDialog) {
        EditProfileSheet(
            fullName = state.editFullName,
            bio = state.editBio,
            avatarUrl = state.editAvatarUrl,
            saving = state.saving,
            uploadingAvatar = state.uploadingAvatar,
            onFullName = profileViewModel::onEditFullNameChange,
            onBio = profileViewModel::onEditBioChange,
            onAvatarPickClick = { avatarPickerLauncher.launch("image/*") },
            onSave = profileViewModel::saveProfile,
            onDismiss = profileViewModel::hideEditDialog,
        )
    }

    if (state.showDeleteDialog && state.skillToDelete != null) {
        Log.d(TAG, "Showing DeleteSkillDialog for skill: ${state.skillToDelete?.skillName}")
        DeleteSkillDialog(
            skillName = state.skillToDelete?.skillName,
            onConfirm = {
                val skill = state.skillToDelete!!
                val skillId = skill.skillId
                if (skillId != null) {
                    Log.d(TAG, "Delete confirmation clicked for skillId: $skillId")
                    profileViewModel.deleteSkill(skillId)
                } else {
                    Log.e(TAG, "Cannot delete skill: skillId is null")
                }
            },
            onDismiss = {
                Log.d(TAG, "Delete dialog dismissed")
                profileViewModel.hideDeleteDialog()
            },
            deleting = state.deletingSkill
        )
    }

    if (state.showAddReviewDialog) {
        AddReviewDialog(
            comment = state.reviewComment,
            rating = state.reviewRating,
            submitting = state.submittingReview,
            onCommentChange = profileViewModel::onReviewCommentChange,
            onRatingChange = profileViewModel::onReviewRatingChange,
            onConfirm = profileViewModel::submitReview,
            onDismiss = profileViewModel::hideAddReviewDialog,
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BarteryBg),
    ) {
        if (state.loading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            return@Box
        }

        val profile = state.profile
        if (profile == null) {
            Text(
                text = state.error ?: "Не удалось загрузить профиль",
                modifier = Modifier.align(Alignment.Center),
                color = MaterialTheme.colorScheme.error,
            )
            return@Box
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = if (state.isOwnProfile) 20.dp else 32.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // Back button for other users' profiles
            if (!state.isOwnProfile) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            Log.d(TAG, "Back button clicked, navController=$navController")
                            navController?.popBackStack()
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        modifier = Modifier.size(16.dp),
                        tint = BarteryTextMuted,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Назад",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = BarteryTextMuted,
                        ),
                    )
                }
            }

            val rootNavController = LocalRootNavController.current

            // Gallery picker launcher for avatar (when clicking on avatar in profile)
            val avatarPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri: Uri? ->
                if (uri != null) {
                    Log.d(TAG, "Avatar selected from gallery (header click): $uri")
                    profileViewModel.onAvatarSelected(uri)
                }
            }

            ProfileHeader(
                profile = profile,
                avgRating = state.averageRating,
                reviewsTotal = state.reviewTotal,
                isOwn = state.isOwnProfile,
                onEditClick = profileViewModel::showEditDialog,
                onAvatarClick = if (state.isOwnProfile) {
                    { avatarPickerLauncher.launch("image/*") }
                } else null,
                uploadingAvatar = state.uploadingAvatar,
                onMessageClick = {
                    Log.d(TAG, "Message clicked for user ${profile.id}, navController=$navController")
                    navController?.navigate(MainRoute.Chat.createRoute(profile.id))
                },
                onLogoutClick = {
                    Log.d(TAG, "Logout clicked")
                    profileViewModel.logout()
                    // Navigate to auth screen using root controller
                    rootNavController.navigate(RootRoute.Auth.route) {
                        popUpTo(RootRoute.Main.route) { inclusive = true }
                    }
                },
            )

            BadgesSection(
                badges = state.badges,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            ProfileStatsGrid(
                profile = profile,
                avgRating = state.averageRating,
                exchangeCount = state.exchangeCount,
                isOwnProfile = state.isOwnProfile,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            if (state.isOwnProfile) {
                ProfileTabs(
                    selected = state.selectedTab,
                    onSelect = profileViewModel::onTabSelected,
                )

                when (state.selectedTab) {
                    ProfileViewModel.ProfileTab.Skills -> SkillsTabContent(
                        skills = mySkills(profile),
                        onAddSkillClick = { navController?.navigate(MainRoute.AddSkill.route) },
                        onSkillLongClick = profileViewModel::showDeleteDialog,
                        isDeleting = state.deletingSkill
                    )
                    ProfileViewModel.ProfileTab.Exchanges -> ExchangesTabContent(
                        videoCalls = state.videoCalls,
                        onCallStatusUpdate = profileViewModel::updateVideoCallStatus
                    )
                    ProfileViewModel.ProfileTab.Reviews -> ReviewsTabContent(state.reviews)
                }
            } else {
                // For other users, show only Skills and Reviews tabs
                var selectedTab by rememberSaveable { mutableStateOf(0) }
                OtherUserProfileTabs(
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it },
                )
                when (selectedTab) {
                    0 -> OtherUserSkillsTabContent(
                        skills = mySkills(profile),
                        navController = navController,
                    )
                    1 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Add review button for other users
                        Button(
                            onClick = profileViewModel::showAddReviewDialog,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = BarteryGreen, contentColor = Color.White)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Добавить отзыв")
                        }
                        ReviewsTabContent(state.reviews)
                    }
                }
            }

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun ProfileHeader(
    profile: UserProfileDto,
    avgRating: Double?,
    reviewsTotal: Int?,
    isOwn: Boolean,
    onEditClick: () -> Unit,
    onAvatarClick: (() -> Unit)? = null,
    uploadingAvatar: Boolean = false,
    onMessageClick: () -> Unit,
    onLogoutClick: () -> Unit = {},
) {
    val skills = mySkills(profile).mapNotNull { it.skillName }.take(5)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(BarteryChipBg)
                    .then(
                        if (onAvatarClick != null) Modifier.clickable(onClick = onAvatarClick)
                        else Modifier
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (uploadingAvatar) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(40.dp),
                        strokeWidth = 3.dp,
                        color = BarteryGreen,
                    )
                } else if (!profile.avatarUrl.isNullOrBlank()) {
                    val resolvedUrl = AppGraph.resolveImageUrl(profile.avatarUrl)
                    Log.d(TAG, "ProfileScreen: Loading avatar - raw=${profile.avatarUrl}, resolved=$resolvedUrl, username=${profile.username}")
                    if (resolvedUrl != null) {
                        val initials = profile.fullName?.split(" ")?.let { parts ->
                            when {
                                parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                                profile.fullName.isNotEmpty() -> profile.fullName.take(2).uppercase()
                                else -> profile.username.take(2).uppercase()
                            }
                        } ?: profile.username.take(2).uppercase()
                        SubcomposeAsyncImage(
                            model = resolvedUrl,
                            contentDescription = "Avatar of ${profile.username}",
                            modifier = Modifier.fillMaxSize(),
                            imageLoader = AppGraph.imageLoader,
                            loading = { Log.d(TAG, "Avatar loading started for $resolvedUrl")
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = BarteryGreen,
                                        ),
                                    )
                                }
                            },
                            error = { errorResult -> Log.e(TAG, "Avatar loading failed for URL: $resolvedUrl, error: $errorResult")
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = BarteryGreen,
                                        ),
                                    )
                                }
                            },
                        )
                    } else {
                        Log.e(TAG, "ProfileScreen: resolvedUrl is null for avatarUrl=${profile.avatarUrl}, showing initials")
                        // Show initials as fallback
                        val initials = profile.fullName?.split(" ")?.let { parts ->
                            when {
                                parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                                profile.fullName.isNotEmpty() -> profile.fullName.take(2).uppercase()
                                else -> profile.username.take(2).uppercase()
                            }
                        } ?: profile.username.take(2).uppercase()
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = BarteryGreen,
                            ),
                        )
                    }
                } else {
                    val initials = profile.fullName?.split(" ")?.let { parts ->
                        when {
                            parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                            profile.fullName.isNotEmpty() -> profile.fullName.take(2).uppercase()
                            else -> profile.username.take(2).uppercase()
                        }
                    } ?: profile.username.take(2).uppercase()
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = BarteryGreen,
                        ),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = profile.fullName?.takeIf { it.isNotBlank() } ?: profile.username,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = BarteryTextPrimary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = BarteryGreen,
                        )
                        Text(
                            text = avgRating?.let { String.format("%.1f", it) } ?: "—",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                            color = BarteryTextPrimary,
                        )
                    }
                    Text(
                        text = "(${reviewsTotal ?: 0})",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = BarteryTextMuted,
                    )
                }
                Text(
                    text = "@${profile.username}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, color = BarteryTextMuted),
                )
            }

            // Logout button for own profile
            if (isOwn) {
                IconButton(
                    onClick = onLogoutClick,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(BarteryBg),
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Выйти",
                        tint = BarteryTextMuted,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }

        if (isOwn) {
            Button(
                onClick = onEditClick,
                colors = ButtonDefaults.buttonColors(containerColor = BarteryBg, contentColor = BarteryTextPrimary),
                border = androidx.compose.foundation.BorderStroke(1.dp, BarteryBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("Редактировать")
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BarteryGreen)
                    .clickable(onClick = onMessageClick),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Message,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.White,
                    )
                    Text(
                        text = "Написать сообщение",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                        ),
                    )
                }
            }
        }

        HorizontalDivider(color = BarteryBorder.copy(alpha = 0.08f))

        Text(
            text = profile.bio ?: "Пользователь пока не заполнил описание.",
            color = BarteryTextMuted,
            style = MaterialTheme.typography.bodyLarge,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Навыки:", color = BarteryTextPrimary, style = MaterialTheme.typography.labelLarge)
            SkillsChips(skills)
        }
    }
}

@Composable
private fun ProfileStatsGrid(
    profile: UserProfileDto,
    avgRating: Double?,
    exchangeCount: Int?,
    isOwnProfile: Boolean,
    modifier: Modifier = Modifier,
) {
    val timeOnPlatform = timeOnPlatform(profile.createdAt)
    val skillsCount = mySkills(profile).size
    val exchanges = exchangeCount ?: 0
    
    Log.d("Bartery-ProfileScreen", "ProfileStatsGrid: exchangeCount=$exchangeCount, exchanges=$exchanges, isOwnProfile=$isOwnProfile")
    Log.d("Bartery-ProfileScreen", "ProfileStatsGrid: teachCount=${profile.teachCount}, learnCount=${profile.learnCount}")
    
    val cards = listOf(
        Triple(pluralizeExchanges(exchanges), exchanges.toString(), R.drawable.ic_stat_exchanges),
        Triple(pluralizeSkills(skillsCount), skillsCount.toString(), R.drawable.ic_stat_skills),
        Triple("Рейтинг", avgRating?.let { String.format("%.1f", it) } ?: "—", R.drawable.ic_stat_rating),
        Triple("На платформе", timeOnPlatform ?: "—", R.drawable.ic_stat_time),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            cards.take(2).forEach { (label, value, iconRes) ->
                StatCard(modifier = Modifier.weight(1f), label = label, value = value, iconRes = iconRes)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            cards.drop(2).forEach { (label, value, iconRes) ->
                StatCard(modifier = Modifier.weight(1f), label = label, value = value, iconRes = iconRes)
            }
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    iconRes: Int,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, BarteryBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(20.dp),
            )
            Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = BarteryTextPrimary)
            Text(label, style = MaterialTheme.typography.bodySmall, color = BarteryTextMuted)
        }
    }
}

@Composable
private fun ProfileTabs(
    selected: ProfileViewModel.ProfileTab,
    onSelect: (ProfileViewModel.ProfileTab) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BarteryTabBg, RoundedCornerShape(12.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TabChip("Мои навыки", selected == ProfileViewModel.ProfileTab.Skills) { onSelect(ProfileViewModel.ProfileTab.Skills) }
        TabChip("Обмены", selected == ProfileViewModel.ProfileTab.Exchanges) { onSelect(ProfileViewModel.ProfileTab.Exchanges) }
        TabChip("Отзывы", selected == ProfileViewModel.ProfileTab.Reviews) { onSelect(ProfileViewModel.ProfileTab.Reviews) }
    }
}

@Composable
private fun RowScope.TabChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(29.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) BarteryBg else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = BarteryTextPrimary, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun OtherUserProfileTabs(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BarteryTabBg, RoundedCornerShape(12.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        OtherUserTabChip("Навыки", selectedTab == 0) { onSelectTab(0) }
        OtherUserTabChip("Отзывы", selectedTab == 1) { onSelectTab(1) }
    }
}

@Composable
private fun RowScope.OtherUserTabChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(29.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) BarteryBg else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = BarteryTextPrimary,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun OtherUserSkillsTabContent(
    skills: List<UserSkillDto>,
    navController: NavController?,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (skills.isEmpty()) {
            Text(
                text = "Пользователь пока не добавил навыки",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    color = BarteryTextMuted,
                ),
            )
        } else {
            skills.forEach { skill ->
                SkillItemCard(
                    skill = skill,
                    onClick = {
                        skill.skillId?.let { id ->
                            Log.d(TAG, "Skill clicked: skillId=$id")
                            navController?.navigate("skill_detail/$id")
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun SkillItemCard(
    skill: UserSkillDto,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, BarteryBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shadowElevation = 2.dp,
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        skill.skillName ?: "Без названия",
                        color = BarteryTextPrimary,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                        ),
                    )
                    skill.categoryName?.let { categoryName ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BarteryChipBg,
                        ) {
                            Text(
                                text = categoryName,
                                color = BarteryChipText,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                skill.description?.let { desc ->
                    if (desc.isNotBlank()) {
                        Text(
                            text = desc,
                            color = BarteryTextMuted,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Text(
                    text = if (skill.type.equals("teach", true)) "Обучает" else "Изучает",
                    color = BarteryTextMuted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Row(
                modifier = Modifier.align(Alignment.BottomEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                val level = skill.proficiencyLevel ?: 0
                val filledTint = when (level) {
                    1 -> Color(0xFF8A8A8A)  // Обычное
                    2 -> Color(0xFF34C759)  // Редкое
                    3 -> Color(0xFF0088FF)  // Уникальное
                    4 -> Color(0xFF6155F5)  // Мифическое
                    5 -> Color(0xFFFF8D28)  // Легендарное
                    else -> Color(0xFF8A8A8A)
                }
                repeat(5) { index ->
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = if (index < level) filledTint else Color(0xFFE0E0E0),
                    )
                }
            }
        }
    }
}

@Composable
private fun SkillsTabContent(
    skills: List<UserSkillDto>,
    onAddSkillClick: () -> Unit,
    onSkillLongClick: (UserSkillDto) -> Unit,
    isDeleting: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = onAddSkillClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = BarteryChipBg, contentColor = BarteryChipText)
        ) {
            Text("Добавить навык")
        }
        Spacer(modifier = Modifier.height(6.dp))
        if (skills.isEmpty()) {
            Text("Навыков пока нет.", color = BarteryTextMuted)
        } else {
            skills.forEach { skill ->
                SkillItem(
                    skill = skill,
                    onLongClick = { onSkillLongClick(skill) },
                    isDeleting = isDeleting
                )
            }
        }
    }
}

@Composable
private fun SkillItem(
    skill: UserSkillDto,
    onLongClick: () -> Unit,
    isDeleting: Boolean
) {
    val canDelete = skill.skillId != null
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (canDelete) Color.White else Color(0xFFF5F5F5),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (canDelete) BarteryBorder else Color(0xFFE0E0E0)),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (canDelete) {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures(
                            onLongPress = {
                                Log.d("Bartery-ProfileScreen", "Long press detected on skill: ${skill.skillName} (id: ${skill.skillId})")
                                onLongClick()
                            }
                        )
                    }
                } else {
                    Modifier
                }
            ),
        shadowElevation = if (canDelete) 2.dp else 0.dp,
    ) {
        Box(modifier = Modifier.padding(24.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        skill.skillName ?: "Без названия",
                        color = BarteryTextPrimary,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BarteryChipBg,
                    ) {
                        Text(
                            text = skill.categoryName ?: "Категория",
                            color = BarteryChipText,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = skill.description ?: "Описание не указано.",
                    color = BarteryTextMuted,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (skill.type.equals("teach", true)) "Обучает" else "Изучает",
                    color = BarteryTextMuted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            // Proficiency level indicator (stars)
            Row(
                modifier = Modifier.align(Alignment.BottomEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                val level = skill.proficiencyLevel ?: 0
                val filledTint = when (level) {
                    1 -> Color(0xFF8A8A8A)  // Обычное
                    2 -> Color(0xFF34C759)  // Редкое
                    3 -> Color(0xFF0088FF)  // Уникальное
                    4 -> Color(0xFF6155F5)  // Мифическое
                    5 -> Color(0xFFFF8D28)  // Легендарное
                    else -> Color(0xFF8A8A8A)
                }
                repeat(5) { index ->
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = if (index < level) filledTint else Color(0xFFE0E0E0),
                    )
                }
            }
        }
    }
}

@Composable
private fun ExchangesTabContent(
    videoCalls: List<VideoCallDto>,
    onCallStatusUpdate: (Long, String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, BarteryBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Видеозвонки", color = BarteryTextPrimary, style = MaterialTheme.typography.titleMedium)
            Text("Всего: ${videoCalls.size}", color = BarteryTextMuted)
            
            if (videoCalls.isEmpty()) {
                Text(
                    "Нет видеозвонков",
                    color = BarteryTextMuted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(300.dp)
                ) {
                    items(videoCalls, key = { it.id }) { call ->
                        VideoCallItem(call = call, onStatusUpdate = onCallStatusUpdate)
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoCallItem(
    call: VideoCallDto,
    onStatusUpdate: (Long, String) -> Unit,
) {
    val statusColor = when (call.status) {
        "pending" -> Color(0xFFFFA726)
        "active" -> Color(0xFF66BB6A)
        "completed" -> Color(0xFF42A5F5)
        "cancelled" -> Color(0xFFEF5350)
        else -> BarteryTextMuted
    }
    
    val durationText = call.duration?.let {
        val minutes = it / 60
        val seconds = it % 60
        "${minutes} мин ${seconds} сек"
    } ?: "—"
    
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = BarteryBg,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = call.otherName?.takeIf { it.isNotBlank() } ?: call.otherUsername ?: "Пользователь",
                    color = BarteryTextPrimary,
                    style = MaterialTheme.typography.titleSmall,
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.1f),
                ) {
                    Text(
                        text = call.status ?: "неизвестно",
                        color = statusColor,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
            Text(
                text = "Начало: ${call.startedAt ?: "—"}",
                color = BarteryTextMuted,
                style = MaterialTheme.typography.bodySmall,
            )
            if (call.endedAt != null) {
                Text(
                    text = "Длительность: $durationText",
                    color = BarteryTextMuted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            
            if (call.status == "pending") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { onStatusUpdate(call.id, "active") },
                        colors = ButtonDefaults.buttonColors(containerColor = BarteryGreen),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(4.dp)
                    ) {
                        Text("Начать", style = MaterialTheme.typography.labelSmall)
                    }
                    Button(
                        onClick = { onStatusUpdate(call.id, "cancelled") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(4.dp)
                    ) {
                        Text("Отменить", style = MaterialTheme.typography.labelSmall)
                    }
                }
            } else if (call.status == "active") {
                Button(
                    onClick = { onStatusUpdate(call.id, "completed") },
                    colors = ButtonDefaults.buttonColors(containerColor = BarteryGreen),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(4.dp)
                ) {
                    Text("Завершить", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun ReviewsTabContent(reviews: List<ReviewDto>) {
    if (reviews.isEmpty()) {
        Text("Отзывов пока нет.", color = BarteryTextMuted)
        return
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.height(360.dp)) {
        items(reviews, key = { it.id }) { review ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, BarteryBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = review.reviewerName?.takeIf { it.isNotBlank() } ?: review.reviewerUsername ?: "Пользователь",
                        color = BarteryTextPrimary,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val rating = review.rating ?: 0
                        repeat(5) { index ->
                            Text(
                                text = "★",
                                color = if (index < rating) {
                                    Color(0xFFFFC107)
                                } else {
                                    Color(0xFFE0E0E0)
                                },
                                fontSize = 16.sp,
                            )
                        }
                    }
                    Text(
                        text = review.comment ?: "Без комментария",
                        color = BarteryTextMuted,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SkillsChips(skills: List<String>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (skills.isEmpty()) {
            Text("Пока нет навыков", color = BarteryTextMuted, style = MaterialTheme.typography.bodySmall)
        } else {
            skills.forEach { skill ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BarteryChipBg,
                ) {
                    Text(
                        text = skill,
                        color = BarteryChipText,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun BadgeItem(
    badge: BadgeDto,
    level: Int,
    modifier: Modifier = Modifier,
) {
    val bgColor = when (level) {
        1 -> Color(0xFFF2F2F2)  // Обычное
        2 -> Color(0xFFE4F3EA)  // Редкое
        3 -> Color(0xFFE7EDFF)  // Уникальное
        4 -> Color(0xFFE5E3FF)  // Мифическое
        5 -> Color(0xFFFFF5E7)  // Легендарное
        else -> Color(0xFFF2F2F2)
    }
    
    val borderColor = when (level) {
        1 -> Color(0xFF8A8A8A)
        2 -> Color(0xFF34C759)
        3 -> Color(0xFF0088FF)
        4 -> Color(0xFF6155F5)
        5 -> Color(0xFFFF8D28)
        else -> Color(0xFF8A8A8A)
    }
    
    Surface(
        modifier = modifier
            .width(111.33.dp)
            .height(96.dp),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Badge image
            if (!badge.imageUrl.isNullOrBlank()) {
                val resolvedUrl = AppGraph.resolveImageUrl(badge.imageUrl)
                if (resolvedUrl != null) {
                    SubcomposeAsyncImage(
                        model = resolvedUrl,
                        contentDescription = badge.name,
                        modifier = Modifier.size(20.dp),
                        imageLoader = AppGraph.imageLoader,
                        loading = {
                            Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = borderColor,
                                )
                            }
                        },
                        error = {
                            Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "?",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = borderColor,
                                )
                            }
                        },
                    )
                } else {
                    // Fallback icon when URL is invalid
                    Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "★",
                            style = MaterialTheme.typography.labelSmall,
                            color = borderColor,
                        )
                    }
                }
            } else {
                // Default icon when no image
                Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "★",
                        style = MaterialTheme.typography.labelSmall,
                        color = borderColor,
                    )
                }
            }
            
            // Badge name
            Text(
                text = badge.name,
                color = Color(0xFF020713),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Medium,
                ),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BadgesSection(
    badges: List<BadgeDto>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Достижения:",
            color = BarteryTextPrimary,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.fillMaxWidth(),
        )
        
        if (badges.isEmpty()) {
            Text(
                text = "Пока нет достижений",
                color = BarteryTextMuted,
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            // Display badges in rows of 3 (each takes 1/3 of width)
            badges.chunked(3).forEach { rowBadges ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowBadges.forEach { badge ->
                        BadgeItem(
                            badge = badge,
                            level = badge.level ?: 1,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Fill empty spaces if less than 3 badges in row
                    repeat(3 - rowBadges.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun EditProfileSheet(
    fullName: String,
    bio: String,
    avatarUrl: String,
    saving: Boolean,
    uploadingAvatar: Boolean,
    onFullName: (String) -> Unit,
    onBio: (String) -> Unit,
    onAvatarPickClick: () -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Редактирование профиля") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.widthIn(max = 420.dp)) {
                OutlinedTextField(value = fullName, onValueChange = onFullName, label = { Text("Имя") }, singleLine = true)
                OutlinedTextField(value = bio, onValueChange = onBio, label = { Text("О себе") }, minLines = 3)
                Button(
                    onClick = onAvatarPickClick,
                    enabled = !uploadingAvatar,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (uploadingAvatar) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Загрузка аватарки...")
                    } else {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Выбрать аватарку из галереи")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onSave, enabled = !saving) {
                if (saving) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text("Сохранить")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) { Text("Отмена") }
        },
    )
}

@Composable
private fun DeleteSkillDialog(
    skillName: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    deleting: Boolean
) {
    Log.d("Bartery-ProfileScreen", "DeleteSkillDialog composable called, deleting: $deleting")
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Удаление навыка") },
        text = { Text("Вы уверены, что хотите удалить навык \"${skillName ?: "Без названия"}\"?") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !deleting,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                if (deleting) {
                    Log.d("Bartery-ProfileScreen", "Delete button showing progress indicator")
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text("Удалить", color = Color.White)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !deleting) { Text("Отмена") }
        },
    )
}

@Composable
private fun AddReviewDialog(
    comment: String,
    rating: Int,
    submitting: Boolean,
    onCommentChange: (String) -> Unit,
    onRatingChange: (Int) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Оставить отзыв") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .widthIn(min = 400.dp, max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Rating display
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Оценка: $rating",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = BarteryGreen,
                        ),
                    )
                }
                
                // Rating slider
                Slider(
                    value = rating.toFloat(),
                    onValueChange = { newValue ->
                        onRatingChange(newValue.toInt())
                    },
                    valueRange = 1f..5f,
                    steps = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                
                // Rating indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("1", style = MaterialTheme.typography.bodySmall, color = BarteryTextMuted)
                    Text("2", style = MaterialTheme.typography.bodySmall, color = BarteryTextMuted)
                    Text("3", style = MaterialTheme.typography.bodySmall, color = BarteryTextMuted)
                    Text("4", style = MaterialTheme.typography.bodySmall, color = BarteryTextMuted)
                    Text("5", style = MaterialTheme.typography.bodySmall, color = BarteryTextMuted)
                }
                
                // Comment field
                OutlinedTextField(
                    value = comment,
                    onValueChange = onCommentChange,
                    label = { Text("Комментарий (необязательно)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    singleLine = false,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !submitting,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (submitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color.White,
                    )
                } else {
                    Text("Подтвердить")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !submitting
            ) {
                Text("Отмена")
            }
        },
    )
}

internal fun timeOnPlatform(createdAt: String?): String? {
    if (createdAt == null) return null
    return try {
        val instant = Instant.parse(createdAt)
        val now = Instant.now()
        val duration = Duration.between(instant, now)
        
        when {
            duration.toDays() >= 365 -> {
                val years = duration.toDays() / 365
                "$years лет"
            }
            duration.toDays() >= 30 -> {
                val months = duration.toDays() / 30
                "$months мес"
            }
            duration.toDays() >= 1 -> {
                val days = duration.toDays()
                "$days дн"
            }
            duration.toHours() >= 1 -> {
                val hours = duration.toHours()
                "$hours ч"
            }
            duration.toMinutes() >= 1 -> {
                val minutes = duration.toMinutes()
                "$minutes мин"
            }
            else -> {
                "< мин"
            }
        }
    } catch (e: Exception) {
        null
    }
}

internal fun pluralizeSkills(count: Int): String {
    val lastDigit = count % 10
    val lastTwoDigits = count % 100
    
    return when {
        lastDigit == 1 && lastTwoDigits != 11 -> "Навык"
        lastDigit in 2..4 && lastTwoDigits !in 12..14 -> "Навыка"
        else -> "Навыков"
    }
}

internal fun pluralizeExchanges(count: Int): String {
    val lastDigit = count % 10
    val lastTwoDigits = count % 100
    
    return when {
        lastDigit == 1 && lastTwoDigits != 11 -> "Обмен"
        lastDigit in 2..4 && lastTwoDigits !in 12..14 -> "Обмена"
        else -> "Обменов"
    }
}
