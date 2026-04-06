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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import coil.compose.SubcomposeAsyncImage
import com.example.bartery.AppGraph
import com.example.bartery.data.profile.model.UserSkillCatalogDto
import com.example.bartery.ui.theme.BarteryBg
import com.example.bartery.ui.theme.BarteryBorder
import com.example.bartery.ui.theme.BarteryChipBg
import com.example.bartery.ui.theme.BarteryChipText
import com.example.bartery.ui.theme.BarteryGreen
import com.example.bartery.ui.theme.BarteryOnGreen
import com.example.bartery.ui.theme.BarteryTabBg
import com.example.bartery.ui.theme.BarteryTextMuted
import com.example.bartery.ui.theme.BarteryTextPrimary

private const val TAG = "Bartery-SkillsCatalogScreen"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsCatalogScreen(
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    viewModel: SkillsCatalogViewModel = viewModel(factory = SkillsCatalogViewModelFactory(AppGraph.profileRepository)),
) {
    val state = viewModel.state

    Log.d(TAG, "Rendering: loading=${state.loading}, userSkills=${state.userSkills.size}, error=${state.error}")

    // Extract unique categories from user skills
    val categories = remember(state.userSkills) {
        val cats = state.userSkills
            .mapNotNull { it.categoryName }
            .distinct()
            .sorted()
        Log.d(TAG, "Categories extracted: ${cats.size} categories: $cats")
        cats
    }

    // Filter skills based on search query and selected category
    val filteredSkills = remember(state.userSkills, state.searchQuery, state.selectedCategory) {
        val filtered = state.userSkills.filter { skill ->
            val matchesSearch = state.searchQuery.isBlank() ||
                    skill.skillName?.contains(state.searchQuery, ignoreCase = true) == true ||
                    skill.skillName?.contains(state.searchQuery, ignoreCase = true) == true
            val matchesCategory = state.selectedCategory == null ||
                    skill.categoryName == state.selectedCategory
            matchesSearch && matchesCategory
        }
        Log.d(TAG, "Filtered skills: ${filtered.size} (searchQuery='${state.searchQuery}', category=${state.selectedCategory})")
        filtered
    }

    // Skills list - display all skills individually (not grouped by user)
    val skillsList = remember(filteredSkills) {
        Log.d(TAG, "Total skills to display: ${filteredSkills.size}")
        filteredSkills
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BarteryBg)
            .padding(horizontal = 14.dp)
            .padding(top = 6.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        // Header
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Каталог навыков",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    letterSpacing = (-0.75).sp,
                    color = BarteryTextPrimary,
                ),
            )
            Text(
                text = "Найдите навык для обмена среди ${state.userSkills.size} предложений",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = BarteryTextMuted,
                ),
            )
        }

        // Search bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
                .border(1.dp, BarteryBorder, RoundedCornerShape(10.dp)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = BarteryTextMuted,
                )
                Spacer(modifier = Modifier.width(6.dp))
                androidx.compose.material3.TextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Поиск навыков...",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                color = BarteryTextMuted,
                            ),
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                    ),
                    colors = androidx.compose.material3.TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                    ),
                    singleLine = true,
                )
            }
        }

        // Category filters with toggle
        if (categories.isNotEmpty()) {
            var filtersExpanded by remember { mutableStateOf(false) }
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Фильтры",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = BarteryTextPrimary,
                        ),
                    )
                    IconButton(
                        onClick = { filtersExpanded = !filtersExpanded },
                        modifier = Modifier.size(24.dp),
                    ) {
                        Icon(
                            imageVector = if (filtersExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (filtersExpanded) "Скрыть фильтры" else "Показать фильтры",
                            tint = BarteryTextMuted,
                        )
                    }
                }
                if (filtersExpanded) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // "All" button
                        CategoryChip(
                            label = "Все",
                            selected = state.selectedCategory == null,
                            onClick = { viewModel.onCategorySelected(null) },
                        )
                        categories.forEach { category ->
                            CategoryChip(
                                label = category,
                                selected = state.selectedCategory == category,
                                onClick = { viewModel.onCategorySelected(category) },
                            )
                        }
                    }
                }
            }
        }

        // Skills list
        if (state.loading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = BarteryGreen)
            }
        } else if (state.error != null) {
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
        } else if (skillsList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Навыки не найдены",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = BarteryTextMuted,
                    ),
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                skillsList.forEach { skill ->
                    item(key = skill.skillId ?: skill.userId) {
                        val rating = viewModel.state.userRatings[skill.userId]
                        SkillCard(
                            skill = skill,
                            rating = rating,
                            onClick = {
                                navController?.navigate("skill_detail/${skill.skillId}")
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) BarteryGreen else BarteryChipBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = if (selected) BarteryOnGreen else BarteryChipText,
            ),
        )
    }
}

@Composable
private fun SkillCard(
    skill: UserSkillCatalogDto,
    rating: Double?,
    onClick: () -> Unit,
) {
    val levelText = when (skill.proficiencyLevel) {
        1 -> "Начинающий"
        2 -> "Начальный"
        3 -> "Средний"
        4 -> "Продвинутый"
        5 -> "Эксперт"
        else -> "Начинающий"
    }

    val typeText = if (skill.type.equals("teach", ignoreCase = true)) "Учит" else "Учится"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, BarteryBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Top row: category, type, and level badges
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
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
        skill.skillName?.let { name ->
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = BarteryTextPrimary,
                ),
            )
        }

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

        /*
        // Tags row
        val tags = listOfNotNull(
            skill.skillName,
            skill.categoryName,
        )
        if (tags.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                tags.forEach { tag ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(BarteryTabBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = BarteryTextMuted,
                            ),
                        )
                    }
                }
            }
        }
        */

        // User info row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // User avatar and name
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Avatar with image loading
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (skill.avatarUrl.isNullOrBlank()) BarteryGreen.copy(alpha = 0.1f) else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!skill.avatarUrl.isNullOrBlank()) {
                        val resolvedUrl = AppGraph.resolveImageUrl(skill.avatarUrl)
                        Log.d(TAG, "SkillsCatalog: Loading user avatar - raw=${skill.avatarUrl}, resolved=$resolvedUrl, username=${skill.username}")
                        if (resolvedUrl != null) {
                            val initials = skill.fullName?.split(" ")?.let { parts ->
                                when {
                                    parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                                    skill.fullName.isNotEmpty() -> skill.fullName.take(2).uppercase()
                                    else -> skill.username.take(2).uppercase()
                                }
                            } ?: skill.username.take(2).uppercase()
                            SubcomposeAsyncImage(
                                model = resolvedUrl,
                                contentDescription = "Avatar of ${skill.username}",
                                modifier = Modifier.fillMaxSize(),
                                imageLoader = AppGraph.imageLoader,
                                loading = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = initials,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                lineHeight = 15.sp,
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
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                lineHeight = 15.sp,
                                                color = BarteryGreen,
                                            ),
                                        )
                                    }
                                },
                            )
                        } else {
                            Log.e(TAG, "SkillsCatalog: resolvedUrl is null for avatarUrl=${skill.avatarUrl}, showing initials")
                            // Show initials as fallback
                            val initials = skill.fullName?.split(" ")?.let { parts ->
                                when {
                                    parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                                    skill.fullName.isNotEmpty() -> skill.fullName.take(2).uppercase()
                                    else -> skill.username.take(2).uppercase()
                                }
                            } ?: skill.username.take(2).uppercase()
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    lineHeight = 15.sp,
                                    color = BarteryGreen,
                                ),
                            )
                        }
                    } else {
                        val initials = skill.fullName?.split(" ")?.let { parts ->
                            when {
                                parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                                skill.fullName.isNotEmpty() -> skill.fullName.take(2).uppercase()
                                else -> skill.username.take(2).uppercase()
                            }
                        } ?: skill.username.take(2).uppercase()
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                lineHeight = 15.sp,
                                color = BarteryGreen,
                            ),
                        )
                    }
                }
                Text(
                    text = skill.fullName?.takeIf { it.isNotBlank() } ?: skill.username,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = BarteryTextMuted,
                    ),
                )
            }

            // Rating display
            if (rating != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = BarteryGreen,
                    )
                    Text(
                        text = String.format("%.1f", rating),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = BarteryTextPrimary,
                        ),
                    )
                }
            }
        }
    }
}
