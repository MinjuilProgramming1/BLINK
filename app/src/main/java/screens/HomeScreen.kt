package com.example.blink.screens

import GlassCard
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.blink.components.AnimatedCircularProgress
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.DashboardViewModel
import java.util.Calendar

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = viewModel() // Connect ViewModel
) {
    // Collect the username from the ViewModel
    val username by remember { derivedStateOf { viewModel.username } }

    // Mock Data
    val currentStreak = 12
    val studyTimeToday = 2.5f
    val weeklyGoal = 0.72f
    val accuracy = 0.95f
    val recentTestName = "Quadratic Equation"
    val recentTestScore = 0.85f
    val recentActivities = listOf(
        Triple("Algebra Basics", 0.90f, Red500),
        Triple("Geometry Quiz", 0.75f, Orange500),
        Triple("Calculus Intro", 0.60f, Yellow500)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Pass the dynamic username to the Header
        HeaderSectionSimple(username = username)

        // Horizontal Scrolling Stats with Indicator
        HorizontalStatsSection(
            currentStreak = currentStreak,
            studyTimeToday = studyTimeToday,
            weeklyGoal = weeklyGoal,
            accuracy = accuracy
        )

        // Recent Test Card
        RecentTestCard(
            testName = recentTestName,
            score = recentTestScore
        )

        // Recent Activity
        ActivitySection(activities = recentActivities)

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun HeaderSectionSimple(username: String) { // Accept username parameter
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = getGreetingIcon(),
                contentDescription = null,
                tint = Orange500,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = getGreeting(),
                    fontFamily = Poppins,
                    color = Zinc400,
                    fontSize = 14.sp
                )
                Text(
                    text = username, // USE DYNAMIC USERNAME HERE
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = Color.White
                )
            }
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(colors = listOf(Red500, Orange500))),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(Zinc900),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
        }
    }
}

// ... (Rest of the code remains the same: HorizontalStatsSection, StatCard, etc.)

@Composable
private fun HorizontalStatsSection(
    currentStreak: Int,
    studyTimeToday: Float,
    weeklyGoal: Float,
    accuracy: Float
) {
    val statsPages = listOf(
        listOf(
            Triple("Streak", Orange500) { StatCardData("$currentStreak", "Day Streak", currentStreak / 30f, Icons.Filled.LocalFireDepartment) },
            Triple("Hours", Red500) { StatCardData("$studyTimeToday", "Hours", studyTimeToday / 5f, Icons.Filled.Timer) }
        ),
        listOf(
            Triple("Goal", Yellow500) { StatCardData("${(weeklyGoal * 100).toInt()}%", "Goal", weeklyGoal, Icons.Filled.Flag) },
            Triple("Accuracy", Green500) { StatCardData("${(accuracy * 100).toInt()}%", "Accuracy", accuracy, Icons.Filled.GpsFixed) }
        )
    )

    val pagerState = rememberPagerState(pageCount = { statsPages.size })

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            pageSpacing = 16.dp
        ) { page ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                statsPages[page].forEach { (title, color, dataProvider) ->
                    val data = dataProvider()
                    StatCard(
                        modifier = Modifier.weight(1f),
                        progress = data.progress,
                        progressColor = color,
                        title = data.title,
                        subtitle = data.subtitle,
                        icon = data.icon
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(statsPages.size) { iteration ->
                val color = if (pagerState.currentPage == iteration) Orange500 else Zinc700
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (pagerState.currentPage == iteration) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

private data class StatCardData(
    val title: String,
    val subtitle: String,
    val progress: Float,
    val icon: ImageVector
)

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    progress: Float,
    progressColor: Color,
    title: String,
    subtitle: String,
    icon: ImageVector
) {
    GlassCard(modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 16.dp)
        ) {
            AnimatedCircularProgress(
                modifier = Modifier.size(95.dp),
                progress = progress,
                progressColor = progressColor,
                strokeWidth = 6.dp,
                title = title,
                titleSize = 22.sp,
                subtitle = ""
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(icon, contentDescription = null, tint = progressColor, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = subtitle, fontFamily = Poppins, fontSize = 12.sp, color = Zinc400)
            }
        }
    }
}

@Composable
private fun RecentTestCard(testName: String, score: Float) {
    Column {
        Text(text = "Recent Test", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
        Spacer(modifier = Modifier.height(12.dp))
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Red500.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Assignment, contentDescription = null, tint = Red500, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = testName, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                            Text(text = "Mathematics", fontFamily = Poppins, fontSize = 13.sp, color = Zinc500)
                        }
                    }
                }
                AnimatedCircularProgress(
                    modifier = Modifier.size(70.dp),
                    progress = score,
                    progressColor = Red500,
                    strokeWidth = 5.dp,
                    title = "${(score * 100).toInt()}%",
                    titleSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun ActivitySection(activities: List<Triple<String, Float, Color>>) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Activity", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
            Text(text = "See All", fontFamily = Poppins, fontSize = 14.sp, color = Orange500, fontWeight = FontWeight.Medium)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            activities.forEach { (name, score, color) ->
                ActivityItem(name = name, score = score, accentColor = color)
            }
        }
    }
}

@Composable
private fun ActivityItem(name: String, score: Float, accentColor: Color) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(accentColor.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(text = name, fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = Color.White)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "${(score * 100).toInt()}%", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (score > 0.8f) Green500 else accentColor)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Zinc600, modifier = Modifier.size(20.dp))
            }
        }
    }
}

fun getGreetingIcon(): ImageVector {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return if (hour < 18) Icons.Filled.WbSunny else Icons.Filled.NightsStay
}

fun getGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 0..11 -> "Good Morning"
        in 12..17 -> "Good Afternoon"
        else -> "Good Evening"
    }
}