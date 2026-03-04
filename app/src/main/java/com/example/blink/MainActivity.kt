package com.example.blink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.blink.screens.ForgotPasswordScreen
import com.example.blink.screens.*
import com.example.blink.ui.theme.CBTAppTheme
import com.example.blink.ui.theme.Zinc950
import com.example.blink.viewmodel.DashboardViewModel
import com.example.blink.viewmodel.StudyViewModel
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

                val bottomBarRoutes = listOf("dashboard", "quiz", "achievement", "profile")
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
                                onSignUpClicked = { navController.navigate("signup") },
                                onForgotPasswordClicked = { navController.navigate("forgot_password") }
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

                        composable("forgot_password") {
                            ForgotPasswordScreen(
                                onBackClicked = { navController.popBackStack() },
                                onEmailSent = { navController.popBackStack() }
                            )
                        }

                        // --- Main App Flow ---
                        composable("dashboard") {
                            DashboardScreen(
                                onNavigateToGoalSetting = { navController.navigate("goal_setting") },
                                onNavigateToHistory = { navController.navigate("history") }
                            )
                        }

                        composable("quiz") {
                            QuizScreen(
                                onMockExamSelected = { navController.navigate("mock_subject_selection") },
                                onFlashcardSelected = { navController.navigate("flashcard_subject_selection") },
                                onStudySelected = { navController.navigate("study_subject_selection") }
                            )
                        }

                        // --- Selection Screens ---

                        // 1. Mock Exam Selection (Multi-Select)
                        composable("mock_subject_selection") {
                            SubjectSelectionScreen(
                                title = "Mock Exam",
                                subtitle = "Choose subjects for your exam",
                                cardSubtitle = "0 Questions", // Fallback if Firestore is empty
                                isMultiSelectEnabled = true,
                                minSelection = 2,
                                maxSelection = 4,
                                onSubjectsSelected = { selectedList ->
                                    val subjectsArg = selectedList.joinToString(",")
                                    navController.navigate("quiz_session/$subjectsArg")
                                },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        // 2. Study Selection (Single Select)
                        composable("study_subject_selection") {
                            SubjectSelectionScreen(
                                title = "Study",
                                subtitle = "Choose a subject to study",
                                cardSubtitle = "20 Topics",
                                onSubjectSelected = { navController.navigate("study_topics/$it") },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        // 3. Flashcard Selection (Single Select)
                        composable("flashcard_subject_selection") {
                            SubjectSelectionScreen(
                                title = "Flashcards",
                                subtitle = "Choose a subject to review",
                                cardSubtitle = "20 Cards",
                                onSubjectSelected = { navController.navigate("flashcards/$it") },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        // --- Destination Screens ---

                        // Flashcard Route
                        composable(
                            route = "flashcards/{subjectName}",
                            arguments = listOf(navArgument("subjectName") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val subjectName = backStackEntry.arguments?.getString("subjectName") ?: "Unknown"
                            FlashcardScreen(subjectName = subjectName) {
                                navController.popBackStack()
                            }
                        }

                        // Mock Exam Route
                        composable(
                            route = "quiz_session/{subjectNames}",
                            arguments = listOf(navArgument("subjectNames") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val subjectsArg = backStackEntry.arguments?.getString("subjectNames") ?: "Unknown"
                            MockExamScreen(
                                subjectNames = subjectsArg,
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        // --- Study Flow Screens ---

                        composable(
                            route = "study_topics/{subjectName}",
                            arguments = listOf(navArgument("subjectName") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val subjectName = backStackEntry.arguments?.getString("subjectName") ?: "Unknown"
                            TopicListScreen(
                                subjectName = subjectName,
                                onTopicClick = { topicId ->
                                    navController.navigate("study_lesson/$subjectName/$topicId")
                                },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = "study_lesson/{subjectName}/{topicId}",
                            arguments = listOf(
                                navArgument("subjectName") { type = NavType.StringType },
                                navArgument("topicId") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            val subjectName = backStackEntry.arguments?.getString("subjectName") ?: "Unknown"
                            val topicId = backStackEntry.arguments?.getInt("topicId") ?: 1
                            LessonDetailScreen(
                                subjectName = subjectName,
                                topicId = topicId,
                                onStartQuiz = { navController.navigate("study_quiz/$subjectName/$topicId") },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = "study_quiz/{subjectName}/{topicId}",
                            arguments = listOf(
                                navArgument("subjectName") { type = NavType.StringType },
                                navArgument("topicId") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            val subjectName = backStackEntry.arguments?.getString("subjectName") ?: "Unknown"
                            val topicId = backStackEntry.arguments?.getInt("topicId") ?: 1
                            val viewModel: StudyViewModel = viewModel()

                            TopicQuizScreen(
                                subjectName = subjectName,
                                topicId = topicId,
                                viewModel = viewModel,
                                onSubmit = {
                                    val passed = viewModel.submitQuiz()
                                    navController.navigate("study_result/$subjectName/$topicId?passed=$passed") {
                                        popUpTo("study_lesson/$subjectName/$topicId") { inclusive = false }
                                    }
                                },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = "study_result/{subjectName}/{topicId}?passed={passed}",
                            arguments = listOf(
                                navArgument("subjectName") { type = NavType.StringType },
                                navArgument("topicId") { type = NavType.IntType },
                                navArgument("passed") { type = NavType.BoolType }
                            )
                        ) { backStackEntry ->
                            val subjectName = backStackEntry.arguments?.getString("subjectName") ?: "Unknown"
                            val topicId = backStackEntry.arguments?.getInt("topicId") ?: 1
                            val passed = backStackEntry.arguments?.getBoolean("passed") ?: false
                            val viewModel: StudyViewModel = viewModel()

                            QuizResultScreen(
                                passed = passed,
                                topicId = topicId,
                                viewModel = viewModel,
                                onNextTopic = { nextId ->
                                    navController.navigate("study_lesson/$subjectName/$nextId") {
                                        popUpTo("study_topics/$subjectName") { inclusive = false }
                                    }
                                },
                                onRetry = {
                                    navController.popBackStack("study_lesson/$subjectName/$topicId", false)
                                },
                                onBackToSubjects = {
                                    navController.popBackStack("study_subject_selection", false)
                                }
                            )
                        }

                        composable("achievement") {
                            val dashboardViewModel: DashboardViewModel = viewModel()
                            AchievementScreen(viewModel = dashboardViewModel)
                        }

                        composable("profile") {
                            ProfileScreen(navController = navController)
                        }

                        // --- Settings Screens ---
                        composable("edit_profile") { EditProfileScreen(navController) }
                        composable("notifications") { NotificationsScreen(navController) }
                        composable("privacy") { PrivacyPolicyScreen(navController) }
                        composable("help") { HelpSupportScreen(navController) }

                        // --- Dashboard Detail Screens ---
                        composable("goal_setting") { GoalSettingScreen(navController) }
                        composable("history") { HistoryScreen(navController) }
                    }
                }
            }
        }
    }
}