package com.example.blink

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.blink.viewmodel.SubjectViewModel
import com.example.blink.screens.*
import com.example.blink.ui.theme.CBTAppTheme
import com.example.blink.ui.theme.Zinc950
import com.example.blink.viewmodel.DashboardViewModel
import com.example.blink.viewmodel.ExamViewModel
import com.example.blink.viewmodel.FlashcardViewModel
import com.example.blink.viewmodel.StudyProgressViewModel
import com.example.blink.viewmodel.StudyViewModel
import androidx.compose.runtime.collectAsState
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    @SuppressLint("ContextCastToActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        SoundManager.init()
        NotificationHelper.createNotificationChannel(this)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            CBTAppTheme {
                val navController = rememberNavController()
                val systemUiController = rememberSystemUiController()
                val isDarkTheme = true

                val activity = LocalContext.current as ComponentActivity
                val dashboardViewModel: DashboardViewModel = viewModel(activity)
                val studyProgressViewModel: StudyProgressViewModel = viewModel(activity)

                // Initialize ViewModels
                val examViewModel: ExamViewModel = viewModel()
                val flashcardViewModel: FlashcardViewModel = viewModel()
                val studyViewModel: StudyViewModel = viewModel()

                // Initialize SubjectViewModel
                val subjectViewModel: SubjectViewModel = viewModel()

                // Collect subjects list
                val subjectsList = subjectViewModel.subjects.collectAsState().value

                SideEffect {
                    systemUiController.setSystemBarsColor(
                        color = androidx.compose.ui.graphics.Color.Transparent,
                        darkIcons = !isDarkTheme
                    )
                }

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val bottomBarRoutes = listOf("dashboard", "quiz", "Stats", "profile")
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
                            SplashScreen()
                            LaunchedEffect(Unit) {
                                delay(3000)
                                val currentUser = FirebaseAuth.getInstance().currentUser
                                if (currentUser != null) {
                                    navController.navigate("dashboard") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                } else {
                                    navController.navigate("onboarding") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            }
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

                        composable("mock_subject_selection") {
                            SubjectSelectionScreen(
                                title = "Mock Exam",
                                subtitle = "Choose subjects for your exam",
                                displayMode = SubjectDisplayMode.EXAMS,
                                subjects = subjectsList,
                                isMultiSelectEnabled = true,
                                minSelection = 2,
                                maxSelection = 4,
                                onSubjectsSelected = { selectedList ->
                                    val subjectsArg = selectedList.joinToString(",")
                                    val encodedArg = Uri.encode(subjectsArg)
                                    navController.navigate("quiz_session/$encodedArg")
                                },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable("study_subject_selection") {
                            SubjectSelectionScreen(
                                title = "Study",
                                subtitle = "Choose a subject to study",
                                displayMode = SubjectDisplayMode.TOPICS,
                                subjects = subjectsList,
                                onSubjectSelected = { subjectName ->
                                    val encoded = Uri.encode(subjectName)
                                    navController.navigate("lesson_list/$encoded")
                                },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable("flashcard_subject_selection") {
                            SubjectSelectionScreen(
                                title = "Flashcards",
                                subtitle = "Choose a subject to review",
                                displayMode = SubjectDisplayMode.FLASHCARDS, // UPDATED TO SHOW COUNT
                                subjects = subjectsList,
                                onSubjectSelected = {
                                    val encoded = Uri.encode(it)
                                    navController.navigate("flashcards/$encoded")
                                },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        // --- Destination Screens ---

                        composable(
                            route = "flashcards/{subjectName}",
                            arguments = listOf(navArgument("subjectName") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val encodedName = backStackEntry.arguments?.getString("subjectName") ?: ""
                            val subjectName = Uri.decode(encodedName)
                            FlashcardScreen(
                                subjectName = subjectName,
                                viewModel = flashcardViewModel,
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = "quiz_session/{subjectNames}",
                            arguments = listOf(navArgument("subjectNames") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val encodedArg = backStackEntry.arguments?.getString("subjectNames") ?: ""
                            val subjectsArg = Uri.decode(encodedArg)

                            val exams = examViewModel.exams.collectAsState().value

                            MockExamScreen(
                                subjectNames = subjectsArg,
                                allExams = exams,
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        // --- Study Flow ---
                        composable(
                            route = "lesson_list/{subjectName}",
                            arguments = listOf(navArgument("subjectName") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val encodedName = backStackEntry.arguments?.getString("subjectName") ?: ""
                            val subjectName = Uri.decode(encodedName)

                            LessonListScreen(
                                subjectName = subjectName,
                                viewModel = studyViewModel,
                                onBackClick = { navController.popBackStack() },
                                onLessonClick = { lesson ->
                                    navController.navigate("lesson_detail/${lesson.id}")
                                }
                            )
                        }

                        composable(
                            route = "lesson_detail/{lessonId}",
                            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: ""
                            LessonStudyScreen(
                                lessonId = lessonId,
                                onBackClick = { navController.popBackStack() },
                                onStartQuiz = {
                                    navController.navigate("lesson_quiz/$lessonId")
                                }
                            )
                        }

                        composable(
                            route = "lesson_quiz/{lessonId}",
                            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: ""
                            LessonQuizScreen(
                                lessonId = lessonId,
                                onBackClick = { navController.popBackStack() },
                                onQuizPassed = {
                                    navController.popBackStack("lesson_list/{subjectName}", inclusive = false)
                                },
                                onQuizFailed = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // --- STATS & ACHIEVEMENT FLOW ---
                        composable("Stats") {
                            StatsScreen(
                                viewModel = dashboardViewModel,
                                onNavigateToAchievements = {
                                    navController.navigate("achievement_list")
                                }
                            )
                        }

                        composable("achievement_list") {
                            AchievementScreen(
                                viewModel = dashboardViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("profile") {
                            ProfileScreen(
                                navController = navController,
                                dashboardViewModel = dashboardViewModel
                            )
                        }

                        // --- Settings Screens ---
                        composable("edit_profile") {
                            EditProfileScreen(
                                navController = navController,
                                dashboardViewModel = dashboardViewModel
                            )
                        }
                        composable("change_password") { ChangePasswordScreen(navController) }
                        composable("notifications") { NotificationsScreen(navController) }
                        composable("privacy") { PrivacyPolicyScreen(navController) }
                        composable("help") { HelpSupportScreen(navController) }

                        // --- Dashboard Detail Screens ---
                        composable("goal_setting") {
                            GoalSettingScreen(
                                navController = navController,
                                viewModel = dashboardViewModel
                            )
                        }

                        composable("history") { HistoryScreen(navController) }
                    }
                }
            }
        }
    }
}