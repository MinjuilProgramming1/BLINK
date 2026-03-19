package com.example.blink.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.blink.ui.theme.Poppins
import com.example.blink.ui.theme.Zinc500
import com.example.blink.ui.theme.Zinc800
import com.example.blink.ui.theme.Zinc900
import com.example.blink.viewmodel.DashboardViewModel

// --- Local Color Definitions ---
private val GoalScreenBackground = Color(0xFF09090B)
private val GoalCardBg = Color(0xB318181B)
private val GoalSunYellow = Color(0xFFFACC15)
private val GoalSunsetOrange = Color(0xFFF97316)
private val GoalOrange400 = Color(0xFFFB923C)

@Composable
fun GoalSettingScreen(
    navController: NavController,
    viewModel: DashboardViewModel
) {
    var selectedGoal by remember { mutableStateOf(viewModel.dailyGoalMinutes) }

    LaunchedEffect(viewModel.dailyGoalMinutes) {
        selectedGoal = viewModel.dailyGoalMinutes
    }

    val goalOptions = listOf(
        GoalLevel("Casual", 30, "Light learning", Icons.Filled.Coffee),
        GoalLevel("Regular", 60, "Recommended", Icons.Filled.AutoGraph),
        GoalLevel("Serious", 120, "Deep focus", Icons.Filled.Psychology),
        GoalLevel("Intense", 180, "Pro level", Icons.Filled.Bolt)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GoalScreenBackground)
            .navigationBarsPadding() // Handles system gesture bar
            .verticalScroll(rememberScrollState()) // ADDED: Enables scrolling
    ) {
        // Inner Padding for the content
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            // --- Premium Header ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Zinc800),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "Daily Goal",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- Hero Display ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(GoalCardBg)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatGoalTimeLarge(selectedGoal),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 56.sp,
                        color = Color.White,
                        letterSpacing = (-1.5).sp
                    )
                    Text(
                        text = "minutes per day",
                        fontFamily = Poppins,
                        color = Zinc500,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "SELECT INTENSITY",
                fontFamily = Poppins,
                color = Zinc500,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 4.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // --- Goal Options ---
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                goalOptions.forEach { level ->
                    GoalOptionCard(
                        level = level,
                        selected = selectedGoal == level.minutes,
                        onClick = { selectedGoal = level.minutes }
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // --- Save Button ---
            val gradientBrush = Brush.linearGradient(colors = listOf(GoalSunsetOrange, GoalSunYellow))

            Button(
                onClick = {
                    viewModel.setDailyGoal(selectedGoal)
                    navController.popBackStack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(gradientBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Save Goal",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        color = GoalScreenBackground,
                        fontSize = 16.sp
                    )
                }
            }

            // Extra space at the bottom for comfortable scrolling
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// --- Data Class for Options ---
data class GoalLevel(
    val title: String,
    val minutes: Int,
    val subtitle: String,
    val icon: ImageVector
)

// --- Formatting Helper ---
fun formatGoalTimeLarge(minutes: Int): String {
    return if (minutes >= 60) {
        val hours = minutes / 60
        val mins = minutes % 60
        if (mins == 0) "${hours}h" else "${hours}h ${mins}m"
    } else {
        "${minutes}m"
    }
}

// --- Premium Card Component ---
@Composable
fun GoalOptionCard(
    level: GoalLevel,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        if (selected) GoalOrange400 else Zinc800,
        label = "BorderColor"
    )
    val iconColor by animateColorAsState(
        if (selected) GoalOrange400 else Zinc500,
        label = "IconColor"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        shape = RoundedCornerShape(16.dp),
        color = Zinc900,
        border = BorderStroke(1.5.dp, borderColor),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (selected) GoalOrange400.copy(alpha = 0.15f) else Zinc800
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = level.icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = level.title,
                    fontFamily = Poppins,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                Text(
                    text = "${formatGoalTimeLarge(level.minutes)} • ${level.subtitle}",
                    fontFamily = Poppins,
                    color = Zinc500,
                    fontSize = 13.sp
                )
            }

            if (selected) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = GoalOrange400,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}