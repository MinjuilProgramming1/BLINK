package com.example.blink.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.blink.components.AnimatedCircularProgress
import com.example.blink.components.GlassCard // Correct Import
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.DashboardViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ProfileScreen(navController: NavController) {
    // Use DashboardViewModel to share state with Dashboard and Achievements
    val viewModel: DashboardViewModel = viewModel()
    val user = FirebaseAuth.getInstance().currentUser

    // Calculate Badge Count based on logic from AchievementScreen
    val badgesCount = remember(viewModel.currentStreak, viewModel.totalAnswers, viewModel.studyTimeMinutes) {
        var count = 0
        if (viewModel.totalAnswers > 0) count++ // First Step
        if (viewModel.currentStreak >= 3) count++ // Consistent
        if (viewModel.currentStreak >= 7) count++ // Week Warrior
        if (viewModel.totalAnswers >= 50) count++ // Quiz Master
        if (viewModel.studyTimeMinutes >= 600) count++ // Scholar (10 hours)
        if (viewModel.totalAnswers >= 100) count++ // Century
        count
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Profile Avatar with Animated Progress (100%)
        Box(
            modifier = Modifier.size(130.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedCircularProgress(
                modifier = Modifier.size(130.dp),
                progress = 1.0f, // 100% Progress
                progressColor = Orange500,
                strokeWidth = 6.dp,
                title = "Level 12" // Changed from 'subtitle' to 'title' to match component
            )

            // Avatar Icon
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Red500, Orange500)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Person,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(50.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = viewModel.username, // Data from ViewModel
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Text(
            text = user?.email ?: "No Email", // Data from Firebase Auth
            fontFamily = Poppins,
            fontSize = 14.sp,
            color = Zinc500,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Stats Row - Updated with Real Data
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileStatCard(
                modifier = Modifier.weight(1f),
                value = viewModel.totalAnswers.toString(), // Real Total Answers
                label = "Quizzes",
                icon = Icons.Filled.Assignment,
                color = Red500
            )
            ProfileStatCard(
                modifier = Modifier.weight(1f),
                value = "${viewModel.getAccuracyPercent()}%", // Real Accuracy
                label = "Accuracy",
                icon = Icons.Filled.GpsFixed,
                color = Red500
            )
            ProfileStatCard(
                modifier = Modifier.weight(1f),
                value = badgesCount.toString(), // Calculated Badges
                label = "Badges",
                icon = Icons.Filled.Star,
                color = Yellow500
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Settings Section
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Settings",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White
            )

            SettingsItem("Edit Profile", Icons.Filled.Edit) {
                navController.navigate("edit_profile")
            }
            SettingsItem("Notifications", Icons.Filled.Notifications) {
                navController.navigate("notifications")
            }
            SettingsItem("Privacy", Icons.Filled.Lock) {
                navController.navigate("privacy")
            }
            SettingsItem("Help & Support", Icons.Filled.Help) {
                navController.navigate("help")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Logout Button
        OutlinedButton(
            onClick = {
                FirebaseAuth.getInstance().signOut()
                navController.navigate("login") {
                    popUpTo(0) { inclusive = true }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Red500
            )
        ) {
            Icon(Icons.Filled.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Log Out",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ProfileStatCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    icon: ImageVector,
    color: Color
) {
    GlassCard(modifier = modifier.height(140.dp)) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = value,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )

                Text(
                    text = label,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = Zinc500
                )
            }
        }
    }
}

@Composable
private fun SettingsItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Zinc800),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = Zinc400,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = title,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }

            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = Zinc600,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}