package com.example.smartsaku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.smartsaku.data.repository.AuthRepository
import com.example.smartsaku.data.repository.OnboardingRepository
import com.example.smartsaku.ui.screens.AuthViewModel
import com.example.smartsaku.ui.screens.HomeScreen
import com.example.smartsaku.ui.screens.LoginScreen
import com.example.smartsaku.ui.screens.RegisterScreen
import com.example.smartsaku.ui.screens.WelcomeScreen

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
}

@Composable
fun NavigationGraph(
    navController: NavHostController = rememberNavController(),
    authRepository: AuthRepository = AuthRepository()
) {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel()
    val onboardingRepository = remember { OnboardingRepository(context) }

    var startDestination by remember { mutableStateOf<String?>(null) }

    // Determine start destination
    LaunchedEffect(Unit) {
        startDestination = when {
            onboardingRepository.isFirstLaunch() -> Screen.Welcome.route
            authRepository.isUserLoggedIn() -> Screen.Home.route
            else -> Screen.Login.route
        }
    }

    // Show loading until we determine the start destination
    if (startDestination == null) {
        return
    }

    NavHost(
        navController = navController,
        startDestination = startDestination!!
    ) {
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onGetStarted = {
                    onboardingRepository.setOnboardingCompleted()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onSkip = {
                    onboardingRepository.setOnboardingCompleted()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                viewModel = authViewModel
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                viewModel = authViewModel
            )
        }

        composable(Screen.Home.route) {
            HomeScreen()
        }
    }
}
