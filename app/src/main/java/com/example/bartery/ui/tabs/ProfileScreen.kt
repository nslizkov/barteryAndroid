package com.example.bartery.ui.tabs

import android.util.Log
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.PaddingValues
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.bartery.AppGraph
import com.example.bartery.R
import com.example.bartery.data.profile.model.ReviewDto
import com.example.bartery.data.profile.model.UserProfileDto
import com.example.bartery.data.profile.model.UserSkillDto
import com.example.bartery.data.profile.model.VideoCallDto
import com.example.bartery.navigation.MainRoute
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

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    profileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModelFactory(AppGraph.profileRepository)),
) {
    val state = profileViewModel.state

    if (state.showEditDialog) {
        EditProfileSheet(
            fullName = state.editFullName,
            bio = state.editBio,
            avatarUrl = state.editAvatarUrl,
            saving = state.saving,
            onFullName = profileViewModel::onEditFullNameChange,
            onBio = profileViewModel::onEditBioChange,
            onAvatar = profileViewModel::onEditAvatarUrlChange,
            onSave = profileViewModel::saveProfile,
            onDismiss = profileViewModel::hideEditDialog,
        )
    }

    if (state.showDeleteDialog && state.skillToDelete != null) {
        Log.d("Bartery-ProfileScreen", "Showing DeleteSkillDialog for skill: ${state.skillToDelete?.skillName}")
        DeleteSkillDialog(
            skillName = state.skillToDelete?.skillName,
            onConfirm = {
                val skill = state.skillToDelete!!
                val skillId = skill.skillId
                if (skillId != null) {
                    Log.d("Bartery-ProfileScreen", "Delete confirmation clicked for skillId: $skillId")
                    profileViewModel.deleteSkill(skillId)
                } else {
                    Log.e("Bartery-ProfileScreen", "Cannot delete skill: skillId is null")
                }
            },
            onDismiss = {
                Log.d("Bartery-ProfileScreen", "Delete dialog dismissed")
                profileViewModel.hideDeleteDialog()
            },
            deleting = state.deletingSkill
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
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            ProfileHeader(
                profile = profile,
                avgRating = state.averageRating,
                reviewsTotal = state.reviewTotal,
                isOwn = state.isOwnProfile,
                onEditClick = profileViewModel::showEditDialog,
            )

            ProfileStatsGrid(
                profile = profile,
                avgRating = state.averageRating,
                videoCallsCount = state.videoCalls.size,
            )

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
) {
    val fullName = profile.fullName ?: profile.username
    val skills = mySkills(profile).mapNotNull { it.skillName }.take(5)
    val exchanges = exchangesCount(profile)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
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
                    .background(BarteryChipBg),
                contentAlignment = Alignment.Center,
            ) {
                if (!profile.avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = profile.avatarUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            painter = painterResource(R.drawable.ic_avatar_placeholder),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = fullName,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = BarteryTextPrimary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("★ ${avgRating?.let { String.format("%.1f", it) } ?: "—"}", color = BarteryGreen)
                    Text("${reviewsTotal ?: 0} отзывов", color = BarteryTextMuted, style = MaterialTheme.typography.bodyMedium)
                    //Text("${exchanges ?: 0} Обменов", color = BarteryTextMuted, style = MaterialTheme.typography.bodyMedium)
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
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("Редактировать")
            }
        }

        HorizontalDivider(color = BarteryBorder.copy(alpha = 0.15f))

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
    videoCallsCount: Int?,
) {
    val timeOnPlatform = timeOnPlatform(profile.createdAt)
    val skillsCount = mySkills(profile).size
    val exchangesCount = videoCallsCount ?: 0
    
    val cards = listOf(
        Triple(pluralizeExchanges(exchangesCount), exchangesCount.toString(), R.drawable.ic_stat_exchanges),
        Triple(pluralizeSkills(skillsCount), skillsCount.toString(), R.drawable.ic_stat_skills),
        Triple("Рейтинг", avgRating?.let { String.format("%.1f", it) } ?: "—", R.drawable.ic_stat_rating),
        Triple("На платформе", timeOnPlatform ?: "—", R.drawable.ic_stat_time),
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
        Spacer(modifier = Modifier.height(8.dp))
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
            // Stars in bottom-right corner
            Row(
                modifier = Modifier.align(Alignment.BottomEnd),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val proficiency = skill.proficiencyLevel ?: 0
                repeat(5) { index ->
                    Text(
                        text = "★",
                        color = if (index < proficiency) {
                            androidx.compose.ui.graphics.Color(0xFFFFC107)
                        } else {
                            androidx.compose.ui.graphics.Color(0xFFE0E0E0)
                        },
                        fontSize = if (index < proficiency) {
                            androidx.compose.ui.unit.TextUnit(18f, androidx.compose.ui.unit.TextUnitType.Sp)
                        } else {
                            androidx.compose.ui.unit.TextUnit(14f, androidx.compose.ui.unit.TextUnitType.Sp)
                        }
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
                    text = call.otherName ?: call.otherUsername ?: "Пользователь",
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
                        text = review.reviewerName ?: review.reviewerUsername ?: "Пользователь",
                        color = BarteryTextPrimary,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = "Оценка: ${review.rating ?: "—"}",
                        color = BarteryGreen,
                        style = MaterialTheme.typography.bodySmall,
                    )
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
private fun EditProfileSheet(
    fullName: String,
    bio: String,
    avatarUrl: String,
    saving: Boolean,
    onFullName: (String) -> Unit,
    onBio: (String) -> Unit,
    onAvatar: (String) -> Unit,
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
                OutlinedTextField(value = avatarUrl, onValueChange = onAvatar, label = { Text("Avatar URL") }, singleLine = true)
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

internal fun timeOnPlatform(createdAt: String?): String? {
    if (createdAt == null) return null
    return try {
        val instant = Instant.parse(createdAt)
        val now = Instant.now()
        val duration = Duration.between(instant, now)
        
        when {
            duration.toDays() >= 365 -> {
                val years = duration.toDays() / 365
                val months = (duration.toDays() % 365) / 30
                if (months > 0) "$years лет $months мес" else "$years лет"
            }
            duration.toDays() >= 30 -> {
                val months = duration.toDays() / 30
                val days = duration.toDays() % 30
                if (days > 0) "$months мес $days дн" else "$months мес"
            }
            duration.toDays() >= 1 -> {
                val days = duration.toDays()
                val hours = duration.toHours() % 24
                if (hours > 0) "$days дн $hours ч" else "$days дн"
            }
            duration.toHours() >= 1 -> {
                val hours = duration.toHours()
                val minutes = duration.toMinutes() % 60
                if (minutes > 0) "$hours ч $minutes мин" else "$hours ч"
            }
            else -> {
                val minutes = duration.toMinutes()
                if (minutes > 0) "$minutes мин" else "Меньше минуты"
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
