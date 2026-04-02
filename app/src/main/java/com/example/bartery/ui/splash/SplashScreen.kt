package com.example.bartery.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bartery.AppGraph
import com.example.bartery.ui.theme.BarteryGreen
import com.example.bartery.ui.theme.BarteryGreenLight
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SplashScreen(
    onGoAuth: () -> Unit,
    onGoMain: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = viewModel(factory = SplashViewModelFactory(AppGraph.tokenStore)),
) {
    // Rotation animations for different rings
    val rotationOuter = remember { Animatable(0f) }
    val rotationInner = remember { Animatable(0f) }
    
    // Pulse/scale animation
    val scale = remember { Animatable(1f) }
    val glowAlpha = remember { Animatable(0.3f) }
    
    LaunchedEffect(Unit) {
        // Outer ring - slow rotation
        rotationOuter.animateTo(
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(3000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
        )
    }
    
    LaunchedEffect(Unit) {
        // Inner ring - medium rotation (opposite direction)
        rotationInner.animateTo(
            targetValue = -360f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
        )
    }
    
    LaunchedEffect(Unit) {
        // Pulsing scale
        while (true) {
            scale.animateTo(1.08f, animationSpec = tween(1000, easing = LinearEasing))
            scale.animateTo(1f, animationSpec = tween(1000, easing = LinearEasing))
        }
    }
    
    LaunchedEffect(Unit) {
        // Glow pulsing
        while (true) {
            glowAlpha.animateTo(0.6f, animationSpec = tween(1000, easing = LinearEasing))
            glowAlpha.animateTo(0.2f, animationSpec = tween(1000, easing = LinearEasing))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        // Outer glow
        Box(
            modifier = Modifier
                .size(180.dp)
                .clip(CircleShape)
                .background(BarteryGreen.copy(alpha = glowAlpha.value * 0.3f))
        )
        
        // Outer rotating ring (dashed effect)
        Box(
            modifier = Modifier
                .size(160.dp)
                .rotate(rotationOuter.value)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(160.dp),
                strokeWidth = 2.dp,
                color = BarteryGreen.copy(alpha = 0.4f),
                trackColor = Color.Transparent
            )
        }
        
        // Middle rotating ring with gradient
        Box(
            modifier = Modifier
                .size(140.dp)
                .rotate(rotationInner.value)
        ) {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                BarteryGreen,
                                BarteryGreenLight,
                                BarteryGreen.copy(alpha = 0.3f),
                                BarteryGreen
                            )
                        ),
                        shape = CircleShape
                    )
            )
        }
        
        // Main logo container with pulse animation
        Box(
            modifier = Modifier
                .size(100.dp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .clip(CircleShape)
                .background(Color.White)
                .border(3.dp, BarteryGreen, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            // Logo
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(com.example.bartery.R.drawable.ic_bartery_logo),
                contentDescription = "Bartery Logo",
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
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

