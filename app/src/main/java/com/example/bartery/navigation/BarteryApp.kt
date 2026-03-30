package com.example.bartery.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bartery.AppGraph
import com.example.bartery.ui.auth.AuthScreen
import com.example.bartery.ui.auth.AuthViewModel
import com.example.bartery.ui.auth.AuthViewModelFactory
import com.example.bartery.ui.main.MainScreen
import com.example.bartery.ui.splash.SplashScreen

@Composable
fun BarteryApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = RootRoute.Splash.route,
        modifier = modifier,
    ) {
        composable(RootRoute.Splash.route) {
            SplashScreen(
                onGoAuth = {
                    navController.navigate(RootRoute.Auth.route) {
                        popUpTo(RootRoute.Splash.route) { inclusive = true }
                    }
                },
                onGoMain = {
                    navController.navigate(RootRoute.Main.route) {
                        popUpTo(RootRoute.Splash.route) { inclusive = true }
                    }
                },
            )
        }

        composable(RootRoute.Auth.route) {
            val vm: AuthViewModel = viewModel(factory = AuthViewModelFactory(AppGraph.authRepository))
            LaunchedEffect(Unit) {
                vm.events.collect { event ->
                    when (event) {
                        AuthViewModel.Event.Authed -> {
                            navController.navigate(RootRoute.Main.route) {
                                popUpTo(RootRoute.Auth.route) { inclusive = true }
                            }
                        }
                    }
                }
            }
            AuthScreen(viewModel = vm)
        }

        composable(RootRoute.Main.route) {
            MainScreen()
        }
    }
}

