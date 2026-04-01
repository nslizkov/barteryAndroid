package com.example.bartery.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bartery.AppGraph
import com.example.bartery.ui.theme.BarteryGreen
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.core.LinearEasing

@Composable
fun SplashScreen(
    onGoAuth: () -> Unit,
    onGoMain: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = viewModel(factory = SplashViewModelFactory(AppGraph.tokenStore)),
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        // Animated rotating border
        val rotation by animateFloatAsState(
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = androidx.compose.animation.core.LinearEasing)
            ),
            label = "rotation"
        )
        
        // Pulsing effect
        val scale by animateFloatAsState(
            targetValue = 1.1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = LinearEasing)
            ),
            label = "scale"
        )

        Box(
            modifier = Modifier
                .size(120.dp)
                .graphicsLayer {
                    rotationZ = rotation
                }
                .clip(CircleShape)
                .border(3.dp, BarteryGreen, CircleShape)
                .size(100.dp * scale),
            contentAlignment = Alignment.Center,
        ) {
            // Logo
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(com.example.bartery.R.drawable.ic_bartery_logo),
                contentDescription = "Bartery Logo",
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                SplashViewModel.Event.GoAuth -> onGoAuth()
                SplashViewModel.Event.GoMain -> onGoMain()
            }
        }
    }
}

