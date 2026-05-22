package com.example.bartery.ui.tabs

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.SubcomposeAsyncImage
import com.example.bartery.AppGraph
import com.example.bartery.data.profile.model.BadgeWithStatsDto
import com.example.bartery.ui.components.NetworkError
import com.example.bartery.ui.theme.*

private const val TAG = "BadgesScreen"

@Composable
fun BadgesScreen(
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    viewModel: BadgesViewModel = viewModel(
        factory = BadgesViewModelFactory(AppGraph.profileRepository)
    )
) {
    val state by viewModel.uiState.collectAsState()

    Log.d(TAG, "Rendering: loading=${state.loading}, badges=${state.badges.size}, error=${state.error}")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BarteryBg)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController?.popBackStack() },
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
                color = BarteryTextMuted,
                fontSize = 14.sp
            )
        }

        if (state.loading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return
        }

        state.error?.let {
            NetworkError(
                message = it,
                onRetry = { viewModel.refresh() },
                modifier = Modifier.fillMaxSize(),
            )
            return
        }

        if (state.badges.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Достижений пока нет",
                    color = BarteryTextMuted
                )
            }
            return
        }

        Text(
            text = "Достижения:",
            color = BarteryTextPrimary,
            style = MaterialTheme.typography.labelLarge
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(state.badges) { badge ->
                BadgeItemWithStats(badge = badge)
            }
        }
    }
}

@Composable
private fun BadgeItemWithStats(
    badge: BadgeWithStatsDto,
    modifier: Modifier = Modifier,
) {
    Log.d(TAG, "Badge UI: name=${badge.name}, criteria=${badge.criteria}")

    val level = badge.level ?: 1

    val bgColor = when (level) {
        1 -> Color(0xFFF2F2F2)
        2 -> Color(0xFFE4F3EA)
        3 -> Color(0xFFE7EDFF)
        4 -> Color(0xFFE5E3FF)
        5 -> Color(0xFFFFF5E7)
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
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            val resolvedUrl = badge.imageUrl?.let { AppGraph.resolveImageUrl(it) }

            SubcomposeAsyncImage(
                model = resolvedUrl,
                contentDescription = badge.name,
                modifier = Modifier.size(40.dp),
                imageLoader = AppGraph.imageLoader,
                loading = {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                },
                error = {
                    Text("★", color = borderColor)
                }
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {

                Text(
                    text = badge.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF020713)
                )

                Text(
                    text = badge.criteria ?: "⚠️ criteria=NULL",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Получили: ${badge.percentage ?: 0}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}