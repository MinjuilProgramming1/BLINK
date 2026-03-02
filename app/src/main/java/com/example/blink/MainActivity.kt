package com.example.blink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.blink.screens.*
import com.example.blink.ui.theme.CBTAppTheme
import com.example.blink.ui.theme.Zinc950
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            CBTAppTheme {
                val navController = rememberNavController()
                val systemUiController = rememberSystemUiController()
                val isDarkTheme = true

                SideEffect {
                    systemUiController.setSystemBarsColor(
                        color = androidx.compose.ui.graphics.Color.Transparent,
                        darkIcons = !isDarkTheme
                    )
                }

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val bottomBarRoutes = listOf("dashboard", "study", "quiz", "profile")
                val showBottomBar = currentRoute in bottomBarRoutes

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Zinc950,
                    bottomBar = {
                        if (showBottomBar) {
                            SleekBottomNavBar(
                                navController = navController,
                                currentRoute = currentRoute
                            )
                        }
                    }
                ) { paddingValues ->
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.padding(paddingValues)
                    ) {
                        // --- Auth Flow ---
                        composable("splash") {
                            LaunchedEffect(Unit) {
                                delay(3000)
                                navController.navigate("onboarding") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            }
                            SplashScreen()
                        }

                        composable("onboarding") {
                            OnboardingScreen(
                                onNextClicked = {
                                    navController.navigate("login") {
                                        popUpTo("onboarding") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = {
                                    navController.navigate("dashboard") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                onSignUpClicked = { navController.navigate("signup") }
                            )
                        }

                        composable("signup") {
                            SignUpScreen(
                                onSignUpSuccess = {
                                    navController.navigate("dashboard") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                onNavigateToLogin = { navController.popBackStack() }
                            )
                        }

                        // --- Main App Flow ---
                        composable("dashboard") { DashboardScreen() }

                        composable("study") {
                            StudyScreen(onSubjectClick = { subjectId ->
                                navController.navigate("topics/$subjectId")
                            })
                        }

                        // --- FIX APPLIED HERE ---
                        // QuizScreen now receives the correct callbacks
                        composable("quiz") {
                            QuizScreen(
                                onSubjectSelected = { subjectName ->
                                    // Navigate to the topics screen for this subject
                                    navController.navigate("topics/$subjectName")
                                },
                                onMockExamSelected = {
                                    // TODO: Navigate to your Mock Exam Screen
                                    // For now, we can navigate to a placeholder or just log it
                                    // navController.navigate("mock_exam")
                                }
                            )
                        }

                        composable("profile") { ProfileScreen() }

                        // --- Detail Screens ---
                        composable(
                            route = "topics/{subjectId}",
                            arguments = listOf(navArgument("subjectId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
                            TopicListScreen(
                                subjectId = subjectId,
                                onTopicClick = { videoId, title ->
                                    navController.navigate("video/$videoId/$title")
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = "video/{videoId}/{videoTitle}",
                            arguments = listOf(
                                navArgument("videoId") { type = NavType.StringType },
                                navArgument("videoTitle") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val videoId = backStackEntry.arguments?.getString("videoId") ?: ""
                            val videoTitle = backStackEntry.arguments?.getString("videoTitle") ?: "Video"
                            VideoPlayerScreen(videoId = videoId, videoTitle = videoTitle)
                        }
                    }
                }
            }
        }
    }
}