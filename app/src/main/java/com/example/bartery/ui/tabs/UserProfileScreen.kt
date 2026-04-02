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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.bartery.AppGraph
import com.example.bartery.data.profile.model.UserProfileResponse
import com.example.bartery.data.profile.model.UserSkillDto
import com.example.bartery.ui.theme.BarteryBg
import com.example.bartery.ui.theme.BarteryBorder
import com.example.bartery.ui.theme.BarteryChipBg
import com.example.bartery.ui.theme.BarteryChipText
import com.example.bartery.ui.theme.BarteryGreen
import com.example.bartery.ui.theme.BarteryTextMuted
import com.example.bartery.ui.theme.BarteryTextPrimary
import java.time.Instant
import java.time.Duration
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.text.style.TextAlign

private const val TAG = "Bartery-UserProfileScreen"

@Composable
fun UserProfileScreen(
    userId: Long,
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    viewModel: UserProfileViewModel = viewModel(
        factory = UserProfileViewModelFactory(AppGraph.profileRepository, userId)
    ),
) {
    val state = viewModel.state

    LaunchedEffect(userId) {
        Log.d(TAG, "UserProfileScreen launched with userId: $userId")
        viewModel.refresh()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BarteryBg)
            .padding(horizontal = 16.dp)
            .padding(top = 32.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        // Back button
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

        when {
            state.loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = BarteryGreen)
                }
            }

            state.error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Ошибка: ${state.error}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.Red,
                        ),
                    )
                }
            }

            state.profile != null -> {
                val profile = state.profile

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    // Profile header with avatar and basic info
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            // Avatar
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(BarteryChipBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (!profile.user.avatarUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = profile.user.avatarUrl,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    val initials = profile.user.fullName?.split(" ")?.let { parts ->
                                        when {
                                            parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                                            profile.user.fullName.isNotEmpty() -> profile.user.fullName.take(2).uppercase()
                                            else -> profile.user.username.take(2).uppercase()
                                        }
                                    } ?: profile.user.username.take(2).uppercase()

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
                                    text = profile.user.fullName ?: profile.user.username,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 24.sp,
                                        lineHeight = 32.sp,
                                        color = BarteryTextPrimary,
                                    ),
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = BarteryGreen,
                                        )
                                        Text(
                                            text = state.averageRating?.let { String.format("%.1f", it) } ?: "—",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = 14.sp,
                                                color = BarteryTextPrimary,
                                            ),
                                        )
                                    }
                                    Text(
                                        text = "(${state.reviewTotal ?: 0} отзывов)",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 14.sp,
                                            color = BarteryTextMuted,
                                        ),
                                    )
                                }

                                Text(
                                    text = "@${profile.user.username}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        color = BarteryTextMuted,
                                    ),
                                )
                            }
                        }

                        HorizontalDivider(color = BarteryBorder.copy(alpha = 0.15f))

                        // Bio
                        Text(
                            text = profile.user.bio ?: "Пользователь пока не заполнил описание.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                color = BarteryTextMuted,
                            ),
                        )
                    }

                    // Stats - 4 cards in 2 rows
                    val skillsCount = profile.user.skills.size
                    val timeOnPlatform = timeOnPlatformUserProfile(profile.user.createdAt)
                    val avgRating = state.averageRating
                    val reviewsTotal = state.reviewTotal

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // First row: Обмены, Навыки
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            StatCard(
                                modifier = Modifier.weight(1f),
                                label = pluralizeExchangesUserProfile(state.exchangeCount ?: 0),
                                value = (state.exchangeCount ?: 0).toString(),
                                icon = Icons.Default.Person,
                            )
                            StatCard(
                                modifier = Modifier.weight(1f),
                                label = pluralizeSkillsUserProfile(skillsCount),
                                value = skillsCount.toString(),
                                icon = Icons.Default.School,
                            )
                        }
                        // Second row: Рейтинг, На платформе
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            StatCard(
                                modifier = Modifier.weight(1f),
                                label = "Рейтинг",
                                value = avgRating?.let { String.format("%.1f", it) } ?: "—",
                                icon = Icons.Default.StarRate,
                            )
                            StatCard(
                                modifier = Modifier.weight(1f),
                                label = "На платформе",
                                value = timeOnPlatform ?: "—",
                                icon = Icons.Default.Schedule,
                            )
                        }
                    }

                    // Message button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BarteryGreen)
                            .clickable {
                                // TODO: Navigate to chat
                                Log.d(TAG, "Message clicked for user ${profile.user.id}")
                            },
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

                    HorizontalDivider(color = BarteryBorder.copy(alpha = 0.15f))

                    // Skills section - full skill cards with navigation
                    val skills = profile.user.skills

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Навыки пользователя",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 18.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BarteryTextPrimary,
                            ),
                        )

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
            }
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = Color.Unspecified,
            )
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = BarteryTextPrimary,
                ),
            )
            Text(
                label,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    color = BarteryTextMuted,
                ),
            )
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
                // Name and category row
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
                // Description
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
                // Type (teach/learn)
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
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val proficiency = skill.proficiencyLevel ?: 0
                repeat(5) { index ->
                    Text(
                        text = "★",
                        color = if (index < proficiency) {
                            Color(0xFFFFC107)
                        } else {
                            Color(0xFFE0E0E0)
                        },
                        fontSize = 16.sp,
                    )
                }
            }
        }
    }
}

private fun timeOnPlatformUserProfile(createdAt: String?): String? {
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
                if (minutes > 0) "$minutes мин" else "< мин"
            }
        }
    } catch (e: Exception) {
        null
    }
}

private fun pluralizeExchangesUserProfile(count: Int): String {
    return when (count) {
        1 -> "Обмен"
        in 2..4 -> "Обмена"
        else -> "Обменов"
    }
}

private fun pluralizeSkillsUserProfile(count: Int): String {
    val lastDigit = count % 10
    val lastTwoDigits = count % 100

    return when {
        lastDigit == 1 && lastTwoDigits != 11 -> "Навык"
        lastDigit in 2..4 && lastTwoDigits !in 12..14 -> "Навыка"
        else -> "Навыков"
    }
}
