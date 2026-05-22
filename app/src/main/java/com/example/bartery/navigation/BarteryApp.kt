    package com.example.bartery.navigation

    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.LaunchedEffect
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.mutableStateOf
    import androidx.compose.runtime.remember
    import androidx.compose.runtime.setValue
    import androidx.compose.ui.Modifier
    import androidx.lifecycle.viewmodel.compose.viewModel
    import androidx.navigation.NavController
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
        var isAuthorized by remember { mutableStateOf(false) }

        // Set up the auth required callback
        LaunchedEffect(Unit) {
            AppGraph.onAuthRequired = {
                isAuthorized = false
                navController.navigate(RootRoute.Auth.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }

        // Provide the root NavController to the entire composition
        androidx.compose.runtime.CompositionLocalProvider(
            LocalRootNavController provides navController
        ) {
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
                            isAuthorized = true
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
                                    isAuthorized = true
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
                    if (isAuthorized) {
                        MainScreen()
                    }
                }
            }
        }
    }
