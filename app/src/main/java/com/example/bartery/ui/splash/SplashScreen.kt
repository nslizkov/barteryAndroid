package com.example.bartery.ui.splash

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bartery.AppGraph
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SplashScreen(
    onGoAuth: () -> Unit,
    onGoMain: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = viewModel(factory = SplashViewModelFactory(AppGraph.tokenStore)),
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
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

