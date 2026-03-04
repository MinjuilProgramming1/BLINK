package com.example.blink.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.blink.ui.theme.Poppins
import com.example.blink.ui.theme.Zinc500
import com.example.blink.ui.theme.Zinc700
import com.example.blink.ui.theme.Zinc800
import com.example.blink.ui.theme.Zinc900
import com.example.blink.viewmodel.DashboardViewModel

// --- UI Color Palette ---
private val TealGlow = Color(0xFF14B8A6)
private val TealLight = Color(0xFF5EEAD4)
private val SunYellow = Color(0xFFFACC15)
private val SunsetOrange = Color(0xFFF97316)
private val SunsetRed = Color(0xFFEF4444)
private val DeepBackground = Color(0xFF09090B)
private val Green400 = Color(0xFF4ADE80)
private val Purple400 = Color(0xFFA78BFA)
private val Blue400 = Color(0xFF60A5FA)

data class Achievement(
    val id: String,
    val name: String,
    val description: String,
    val icon: ImageVector,
    val color: Color,
    val targetProgress: Int, // The goal (e.g., 7 days, 100 quizzes)
    val currentProgress: Int  // Current status
) {
    val isUnlocked: Boolean get() = currentProgress >= targetProgress
    val progressPercent: Float get() = if (targetProgress == 0) 0f else currentProgress.toFloat() / targetProgress
}

@Composable
fun AchievementScreen(
    viewModel: DashboardViewModel = viewModel()
) {
    // Calculate dynamic values from ViewModel
    val currentStreak = viewModel.currentStreak
    val accuracyPercent = viewModel.getAccuracyPercent()
    val totalQuizzes = viewModel.totalAnswers // Assuming 1 answer ~ 1 quiz question for now, or hook to a counter
    val studyMinutes = viewModel.studyTimeMinutes

    // Define Achievements based on real data
    val achievements = remember(currentStreak, totalQuizzes, studyMinutes) {
        listOf(
            Achievement("first_step", "First Step", "Complete your first quiz", Icons.Filled.DirectionsRun, TealGlow, 1, if(totalQuizzes > 0) 1 else 0),
            Achievement("week_warrior", "Week Warrior", "7 Day Streak", Icons.Filled.Shield, SunsetOrange, 7, currentStreak),
            Achievement("quiz_master", "Quiz Master", "Complete 50 Quizzes", Icons.Filled.School, Blue400, 50, totalQuizzes),
            Achievement("scholar", "Scholar", "Study for 10 Hours", Icons.Filled.MenuBook, Purple400, 600, studyMinutes), // 10 hours = 600 mins
            Achievement("perfect_score", "Perfect Score", "Get 100% on a quiz", Icons.Filled.CheckCircle, Green400, 1, 0), // Placeholder logic
            Achievement("century", "Century", "100 Quizzes Completed", Icons.Filled.RadioButtonChecked, SunsetRed, 100, totalQuizzes),
            Achievement("consistent", "Consistent", "3 Day Streak", Icons.Filled.Bolt, SunYellow, 3, currentStreak),
            Achievement("reviewer", "Reviewer", "Use Flashcards 10 times", Icons.Filled.Flip, TealLight, 10, 0) // Placeholder logic
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Header
        Text(
            text = "Achievements",
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = Color.White
        )

        // --- Top Stats Cards ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AchievementStatCard(
                modifier = Modifier.weight(1f),
                title = currentStreak.toString(),
                subtitle = "Day Streak",
                icon = Icons.Filled.LocalFireDepartment,
                accentColor = SunsetOrange
            )
            AchievementStatCard(
                modifier = Modifier.weight(1f),
                title = "$accuracyPercent%",
                subtitle = "Accuracy",
                icon = Icons.Filled.GpsFixed,
                accentColor = TealLight
            )
        }

        // --- Badges Section ---
        Text(
            text = "Badges Collected",
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            color = Color.White
        )

        // Badge Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(4), // 4 columns for more badges
            modifier = Modifier
                .height(280.dp) // Fixed height for nested scroll
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(achievements) { achievement ->
                BadgeItem(achievement = achievement)
            }
        }

        // --- Milestones (Progress Trackers) ---
        Text(
            text = "Milestones",
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            color = Color.White
        )

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Show milestones for items that are NOT unlocked yet, or key items
            achievements.filter { !it.isUnlocked }.take(3).forEach { achievement ->
                MilestoneCard(
                    title = achievement.name,
                    description = achievement.description,
                    progress = achievement.progressPercent,
                    current = achievement.currentProgress,
                    total = achievement.targetProgress,
                    accentColor = achievement.color
                )
            }

            // If everything is unlocked, show a congratulations message or just hide
            if (achievements.all { it.isUnlocked }) {
                Text(
                    "All milestones achieved! You are a master!",
                    fontFamily = Poppins,
                    color = Zinc500,
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun AchievementStatCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color
) {
    Box(
        modifier = modifier
            .height(140.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Zinc900.copy(alpha = 0.8f))
            .border(1.dp, Zinc800.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
    ) {
        // Decorative Glow
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 20.dp, y = (-20).dp)
                .size(80.dp)
                .background(accentColor.copy(alpha = 0.2f), CircleShape)
                .blur(20.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
            }

            Column {
                Text(
                    text = title,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = Zinc500
                )
            }
        }
    }
}

@Composable
fun BadgeItem(achievement: Achievement) {
    val contentColor = if (achievement.isUnlocked) achievement.color else Zinc700
    val bgColor = if (achievement.isUnlocked) achievement.color.copy(alpha = 0.1f) else Zinc900.copy(alpha = 0.5f)

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(
                width = 1.dp,
                brush = if (achievement.isUnlocked) Brush.linearGradient(listOf(achievement.color.copy(alpha = 0.5f), Zinc800))
                else Brush.linearGradient(listOf(Zinc800, Zinc800)),
                shape = RoundedCornerShape(16.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(6.dp)
        ) {
            Icon(
                imageVector = achievement.icon,
                contentDescription = achievement.name,
                tint = contentColor,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = achievement.name,
                fontFamily = Poppins,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = if (achievement.isUnlocked) Color.White else Zinc500,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }

        // Lock Icon Overlay
        if (!achievement.isUnlocked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Zinc900.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Locked",
                    tint = Zinc700,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun MilestoneCard(
    title: String,
    description: String,
    progress: Float,
    current: Int,
    total: Int,
    accentColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Zinc900.copy(alpha = 0.8f))
            .border(1.dp, Zinc800.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = title,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                    Text(
                        text = description,
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                        color = Zinc500
                    )
                }
                Text(
                    text = "$current / $total",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = accentColor // Use the badge color for consistency
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Zinc800)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(accentColor, accentColor.copy(alpha = 0.7f))
                            )
                        )
                )
            }
        }
    }
}