package com.example.bartery.ui.tabs

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.example.bartery.AppGraph
import com.example.bartery.data.profile.model.UserProfileResponse
import com.example.bartery.data.profile.model.UserSkillCatalogDto
import com.example.bartery.navigation.MainRoute
import com.example.bartery.ui.components.NetworkError
import com.example.bartery.ui.theme.BarteryBg
import com.example.bartery.ui.theme.BarteryBorder
import com.example.bartery.ui.theme.BarteryChipBg
import com.example.bartery.ui.theme.BarteryChipText
import com.example.bartery.ui.theme.BarteryGreen
import com.example.bartery.ui.theme.BarteryOnGreen
import com.example.bartery.ui.theme.BarteryTextMuted
import com.example.bartery.ui.theme.BarteryTextPrimary
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.text.style.TextAlign

private const val TAG = "Bartery-SkillDetailScreen"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillDetailScreen(
    skillId: Long,
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    viewModel: SkillDetailViewModel = viewModel(
        factory = SkillDetailViewModelFactory(AppGraph.profileRepository, skillId)
    ),
) {
    val state = viewModel.state

    LaunchedEffect(skillId) {
        Log.d(TAG, "SkillDetailScreen launched with skillId: $skillId, navController=$navController")
        viewModel.refresh()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BarteryBg)
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 16.dp),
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
                contentDescription = "Назад к каталогу",
                modifier = Modifier.size(16.dp),
                tint = BarteryTextMuted,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Назад к каталогу",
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
                NetworkError(
                    message = state.error,
                    onRetry = { viewModel.refresh() },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            state.skill != null -> {
                val skill = state.skill
                val owner = state.ownerProfile

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    // Skill header section
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // Category, type, and level badges
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            // Category badge
                            skill.categoryName?.let { categoryName ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(BarteryChipBg)
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = categoryName,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            color = BarteryChipText,
                                        ),
                                    )
                                }
                            }

                            // Type badge (teach/learn)
                            val typeText = if (skill.type.equals("teach", ignoreCase = true)) "Учит" else "Учится"
                            val typeBadgeColor = if (skill.type.equals("teach", ignoreCase = true)) {
                                BarteryGreen.copy(alpha = 0.1f)
                            } else {
                                BarteryBorder.copy(alpha = 0.3f)
                            }
                            val typeBadgeTextColor = if (skill.type.equals("teach", ignoreCase = true)) {
                                BarteryGreen
                            } else {
                                BarteryTextPrimary
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(typeBadgeColor)
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = typeText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        color = typeBadgeTextColor,
                                    ),
                                )
                            }

                            // Level badge
                            val levelText = when (skill.proficiencyLevel) {
                                1 -> "Начинающий"
                                2 -> "Начальный"
                                3 -> "Средний"
                                4 -> "Продвинутый"
                                5 -> "Эксперт"
                                else -> "Начинающий"
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, BarteryBorder, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = levelText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        color = BarteryTextPrimary,
                                    ),
                                )
                            }
                        }

                        // Skill name
                        Text(
                            text = skill.skillName ?: "Без названия",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp,
                                lineHeight = 36.sp,
                                letterSpacing = (-0.75).sp,
                                color = BarteryTextPrimary,
                            ),
                        )
                    }

                    // Description section
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Описание",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 18.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BarteryTextPrimary,
                            ),
                        )
                        Text(
                            text = skill.description ?: "Описание отсутствует",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 16.sp,
                                lineHeight = 26.sp,
                                color = BarteryTextMuted,
                            ),
                        )
                    }

                    // Tags section
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Теги",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 18.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BarteryTextPrimary,
                            ),
                        )

                        val tags = listOfNotNull(
                            skill.skillName,
                            skill.categoryName,
                        ).distinct()

                        if (tags.isEmpty()) {
                            Text(
                                text = "Теги отсутствуют",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    color = BarteryTextMuted,
                                ),
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                tags.forEach { tag ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(BarteryChipBg)
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp,
                                                color = BarteryChipText,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Owner card
                    if (owner != null) {
                        OwnerCard(
                            profile = owner,
                            skill = skill,
                            averageRating = state.ownerAverageRating,
                            onProfileClick = {
                                Log.d(TAG, "Profile clicked: userId=${owner.user.id}, navController=$navController")
                                navController?.navigate("user_profile/${owner.user.id}")
                            },
                            onMessageClick = {
                                Log.d(TAG, "Message clicked for user ${owner.user.id}, navController=$navController")
                                navController?.navigate(MainRoute.Chat.createRoute(owner.user.id))
                            },
                            navController = navController,
                        )
                    }

                    // Similar skills section
                    if (state.similarSkills.isNotEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Text(
                                text = "Похожие навыки",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 18.sp,
                                    lineHeight = 28.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BarteryTextPrimary,
                                ),
                            )

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                state.similarSkills.take(5).forEach { similarSkill ->
                                    SimilarSkillCard(
                                        skill = similarSkill,
                                        onClick = {
                                            Log.d(TAG, "Similar skill clicked: skillId=${similarSkill.skillId}, navController=$navController")
                                            navController?.navigate("skill_detail/${similarSkill.skillId}")
                                        },
                                        navController = navController,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OwnerCard(
    profile: UserProfileResponse,
    skill: UserSkillCatalogDto,
    averageRating: Double?,
    onProfileClick: () -> Unit,
    onMessageClick: () -> Unit,
    navController: NavController? = null,
) {
    val user = profile.user

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // Header with avatar and name - clickable to view profile
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        Log.d(TAG, "Owner card header clicked, calling onProfileClick")
                        onProfileClick()
                    },
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(BarteryChipBg),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!user.avatarUrl.isNullOrBlank()) {
                        val resolvedUrl = AppGraph.resolveImageUrl(user.avatarUrl)
                        Log.d(TAG, "SkillDetailScreen: Loading owner avatar - raw=${user.avatarUrl}, resolved=$resolvedUrl, username=${user.username}")
                        if (resolvedUrl != null) {
                            val initials = user.fullName?.split(" ")?.let { parts ->
                                when {
                                    parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                                    user.fullName.isNotEmpty() -> user.fullName.take(2).uppercase()
                                    else -> user.username.take(2).uppercase()
                                }
                            } ?: user.username.take(2).uppercase()
                            SubcomposeAsyncImage(
                                model = resolvedUrl,
                                contentDescription = "Avatar of ${user.username}",
                                modifier = Modifier.fillMaxSize(),
                                imageLoader = AppGraph.imageLoader,
                                loading = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = initials,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                color = BarteryGreen,
                                            ),
                                        )
                                    }
                                },
                                error = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = initials,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                color = BarteryGreen,
                                            ),
                                        )
                                    }
                                },
                            )
                        } else {
                            Log.e(TAG, "SkillDetailScreen: resolvedUrl is null for avatarUrl=${user.avatarUrl}, showing initials")
                            // Show initials as fallback
                            val initials = user.fullName?.split(" ")?.let { parts ->
                                when {
                                    parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                                    user.fullName.isNotEmpty() -> user.fullName.take(2).uppercase()
                                    else -> user.username.take(2).uppercase()
                                }
                            } ?: user.username.take(2).uppercase()
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = BarteryGreen,
                                ),
                            )
                        }
                    } else {
                        val initials = user.fullName?.split(" ")?.let { parts ->
                            when {
                                parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                                user.fullName.isNotEmpty() -> user.fullName.take(2).uppercase()
                                else -> user.username.take(2).uppercase()
                            }
                        } ?: user.username.take(2).uppercase()

                        Text(
                            text = initials,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = BarteryGreen,
                            ),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    // Name with rating
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = user.fullName?.takeIf { it.isNotBlank() } ?: user.username,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                color = BarteryTextPrimary,
                            ),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = BarteryGreen,
                            )
                            Text(
                                text = averageRating?.let { String.format("%.1f", it) } ?: "—",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.sp,
                                    color = BarteryTextPrimary,
                                ),
                            )
                        }
                    }

                    // Bio
                    Text(
                        text = user.bio ?: "Full-stack разработчик с 5-летним опытом. Люблю делиться знаниями и изучать новые языки.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = BarteryTextMuted,
                        ),
                        maxLines = 3,
                    )
                }
            }

            HorizontalDivider(color = BarteryBorder.copy(alpha = 0.8f))

            // Skills for exchange section
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Навыки для обмена:",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = BarteryTextPrimary,
                    ),
                )

                val exchangeSkills = user.skills.filter { it.skillId != skill.skillId }
                if (exchangeSkills.isEmpty()) {
                    Text(
                        text = "Пользователь пока не добавил другие навыки",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            color = BarteryTextMuted,
                        ),
                    )
                } else {
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        exchangeSkills.take(5).forEach { userSkill ->
                            userSkill.skillName?.let { skillName ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White)
                                        .border(1.dp, BarteryBorder, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .clickable {
                                            userSkill.skillId?.let { id ->
                                                Log.d(TAG, "Exchange skill clicked: skillId=$id, navController=$navController")
                                                navController?.navigate("skill_detail/$id")
                                            }
                                        },
                                ) {
                                    Text(
                                        text = skillName,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = BarteryTextPrimary,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Message button
            Button(
                onClick = onMessageClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BarteryGreen,
                    contentColor = BarteryOnGreen,
                ),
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
    }
}

@Composable
private fun SimilarSkillCard(
    skill: UserSkillCatalogDto,
    onClick: () -> Unit,
    navController: NavController? = null,
) {
    val levelText = when (skill.proficiencyLevel) {
        1 -> "Начинающий"
        2 -> "Начальный"
        3 -> "Средний"
        4 -> "Продвинутый"
        5 -> "Эксперт"
        else -> "Начинающий"
    }

    val initials = skill.fullName?.split(" ")?.let { parts ->
        when {
            parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
            skill.fullName.isNotBlank() -> skill.fullName.take(2).uppercase()
            else -> skill.username.take(2).uppercase()
        }
    } ?: skill.username.take(2).uppercase()

    val resolvedUrl = AppGraph.resolveImageUrl(skill.avatarUrl)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {

            // Top row: category, type, level
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                skill.categoryName?.let { categoryName ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(BarteryChipBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = categoryName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = BarteryChipText,
                            ),
                        )
                    }
                }

                val typeText = if (skill.type.equals("teach", ignoreCase = true)) "Учит" else "Учится"

                val typeBadgeColor = if (skill.type.equals("teach", ignoreCase = true)) {
                    BarteryGreen.copy(alpha = 0.1f)
                } else {
                    BarteryBorder.copy(alpha = 0.3f)
                }

                val typeBadgeTextColor = if (skill.type.equals("teach", ignoreCase = true)) {
                    BarteryGreen
                } else {
                    BarteryTextPrimary
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(typeBadgeColor)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = typeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = typeBadgeTextColor,
                        ),
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, BarteryBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = levelText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = BarteryTextPrimary,
                        ),
                    )
                }
            }

            // Skill name
            Text(
                text = skill.skillName ?: "Без названия",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = BarteryTextPrimary,
                ),
            )

            // Description
            skill.description?.let { desc ->
                if (desc.isNotBlank()) {
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = BarteryTextMuted,
                        ),
                        maxLines = 2,
                    )
                }
            }

            // Owner row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {

                    // AVATAR FIXED HERE
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(BarteryGreen.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!resolvedUrl.isNullOrBlank()) {
                            SubcomposeAsyncImage(
                                model = resolvedUrl,
                                contentDescription = "Avatar of ${skill.username}",
                                imageLoader = AppGraph.imageLoader,
                                modifier = Modifier.fillMaxSize(),
                                loading = {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            color = BarteryGreen
                                        )
                                    )
                                },
                                error = {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            color = BarteryGreen
                                        )
                                    )
                                }
                            )
                        } else {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    color = BarteryGreen
                                )
                            )
                        }
                    }

                    Text(
                        text = skill.fullName?.takeIf { it.isNotBlank() } ?: skill.username,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = BarteryTextMuted,
                        ),
                    )
                }
            }
        }
    }
}