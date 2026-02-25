package com.example.blink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import com.example.blink.screens.LoginScreen
import com.example.blink.screens.SplashScreen
//import com.example.blink.screens.OnboardingScreen
//import com.example.blink.screens.SignUpScreen
import screens.ForgotPasswordScreen
import screens.DashboardScreen
import screens.EmptyPage
import screens.OnboardingScreen
import screens.SignUpScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppNavGraph()
        }
    }
}

// ----------------------
// Centralized Navigation Graph
// ----------------------
@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        // Splash → Onboarding
        composable(Routes.SPLASH) {
            SplashScreen()
            LaunchedEffect(Unit) {
                delay(2000)
                navController.navigate(Routes.ONBOARDING) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
        }

        // Onboarding → Login
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onNextClicked = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        // Login → Dashboard / SignUp / ForgotPassword
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginClicked = { navController.navigate(Routes.DASHBOARD) },
                onSignUpClicked = { navController.navigate(Routes.SIGNUP) },
                onForgotPasswordClicked = { navController.navigate(Routes.FORGOT_PASSWORD) }
            )
        }

        // Forgot Password screen
        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onResetClicked = {
                    // After reset, navigate back to Login and remove ForgotPassword from back stack
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.FORGOT_PASSWORD) { inclusive = true }
                    }
                },
                onBackToLoginClicked = {
                    // Simply go back to the previous screen (Login)
                    if (!navController.popBackStack()) {
                        navController.navigate(Routes.LOGIN)
                    }
                }
            )
        }

        // SignUp → Dashboard
        composable(Routes.SIGNUP) {
            SignUpScreen(
                onSignUpClicked = { navController.navigate(Routes.DASHBOARD) }
            )
        }

        // Dashboard with bottom navigation
        composable(Routes.DASHBOARD) {
            DashboardScreen(navController = navController)
        }

        // Quiz placeholder
        composable(Routes.QUIZ) {
            EmptyPage(title = "Quiz", navController = navController)
        }

        // Settings placeholder
        composable(Routes.SETTINGS) {
            EmptyPage(title = "Settings", navController = navController)
        }
    }
}

// ----------------------
// Centralized Routes
// ----------------------
object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val DASHBOARD = "dashboard"
    const val QUIZ = "quiz"
    const val SETTINGS = "settings"
    const val FORGOT_PASSWORD = "forgot_password"
}
