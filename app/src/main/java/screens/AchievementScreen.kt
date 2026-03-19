package com.example.blink.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.DashboardViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.delay

// --- UI Color Palette (Specific to Stats/Achievements visual flair) ---
private val TealGlow = Color(0xFF14B8A6)
private val TealLight = Color(0xFF5EEAD4)
private val SunYellow = Color(0xFFFACC15)
private val SunsetOrange = Color(0xFFF97316)
private val SunsetRed = Color(0xFFEF4444)
private val Green400 = Color(0xFF4ADE80)
private val Purple400 = Color(0xFFA78BFA)
private val Blue400 = Color(0xFF60A5FA)
private val Pink400 = Color(0xFFF472B6)

// Use these from your theme if available, otherwise defined here for safety
private val DeepBackground = Color(0xFF09090B)

// --- Data Model ---
data class Achievement(
    val id: String,
    val name: String,
    val description: String,
    val icon: ImageVector,
    val color: Color,
    val targetProgress: Int,
    val currentProgress: Int,
    val unlockedTimestamp: Long? = null
) {
    val isUnlocked: Boolean get() = currentProgress >= targetProgress
    val progressPercent: Float get() = if (targetProgress == 0) 0f else (currentProgress.toFloat() / targetProgress).coerceIn(0f, 1f)
}

data class DayStat(val dayName: String, val minutes: Int, val isToday: Boolean = false)

// --- Animation Helper ---
@Composable
private fun StaggeredSection(
    visible: Boolean,
    delay: Int,
    content: @Composable () -> Unit
) {
    var visibleState by remember { mutableStateOf(false) }
    LaunchedEffect(visible) {
        if (visible) {
            delay(delay.toLong())
            visibleState = true
        }
    }

    AnimatedVisibility(
        visible = visibleState,
        enter = slideInVertically(
            initialOffsetY = { it / 3 },
            animationSpec = tween(800, easing = FastOutSlowInEasing)
        ) + fadeIn(
            animationSpec = tween(800, easing = LinearEasing)
        ) + scaleIn(
            initialScale = 0.95f,
            animationSpec = tween(800, easing = FastOutSlowInEasing)
        )
    ) {
        content()
    }
}

// --- Helper function for formatting time ---
fun formatStudyTime(totalMinutes: Int): String {
    if (totalMinutes == 0) return "0m"
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
        hours > 0 -> "${hours}h"
        else -> "${minutes}m"
    }
}

// --- Helper function to generate fixed Mon-Sun week ---
fun generateWeeklyData(currentStudyMinutes: Int): List<DayStat> {
    val list = mutableListOf<DayStat>()
    val cal = Calendar.getInstance()
    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)

    // Map Calendar days to Mon-Sun index (0-6)
    val todayIndex = when (dayOfWeek) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        Calendar.SUNDAY -> 6
        else -> 0
    }

    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    for (i in days.indices) {
        val minutes = when {
            i == todayIndex -> currentStudyMinutes
            i < todayIndex -> (15..90).random() // Past mock data
            else -> 0 // Future
        }
        list.add(DayStat(days[i], minutes, i == todayIndex))
    }
    return list
}

// --- 1. The NEW "Stats" Dashboard ---
@Composable
fun StatsScreen(
    viewModel: DashboardViewModel = viewModel(),
    onNavigateToAchievements: () -> Unit
) {
    val currentStreak = viewModel.currentStreak
    val accuracyPercent = viewModel.getAccuracyPercent()
    val totalAnswers = viewModel.totalAnswers
    val studyMinutes = viewModel.studyTimeMinutes

    var startAnimation by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(100)
        startAnimation = true
    }

    val achievements = remember(currentStreak, totalAnswers, studyMinutes, accuracyPercent) {
        generateAchievements(currentStreak, totalAnswers, studyMinutes, accuracyPercent)
    }
    val unlockedCount = achievements.count { it.isUnlocked }
    val totalBadges = achievements.size

    val weeklyData = remember(studyMinutes) {
        generateWeeklyData(studyMinutes)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBackground)
            .padding(24.dp)
    ) {
        // Header
        StaggeredSection(visible = startAnimation, delay = 100) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Stats",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = Color.White
                    )
                    Text(
                        text = "Your learning progress",
                        fontFamily = Poppins,
                        fontSize = 14.sp,
                        color = Zinc500
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Zinc900)
                        .border(1.dp, Zinc800, CircleShape)
                        .padding(10.dp)
                ) {
                    Icon(Icons.Filled.Insights, "Stats", tint = TealGlow, modifier = Modifier.fillMaxSize())
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Top Row
        StaggeredSection(visible = startAnimation, delay = 250) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatSummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Badges Won",
                    mainText = "$unlockedCount",
                    subText = "of $totalBadges",
                    icon = Icons.Filled.EmojiEvents,
                    bgColor = Purple400
                )
                StatSummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Total Time",
                    mainText = "${studyMinutes / 60}h",
                    subText = "${studyMinutes % 60}m",
                    icon = Icons.Filled.Timer,
                    bgColor = Blue400
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Achievement Button
        StaggeredSection(visible = startAnimation, delay = 400) {
            AchievementCard(onClick = onNavigateToAchievements)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Graph
        StaggeredSection(visible = startAnimation, delay = 550) {
            Column {
                Text(
                    text = "Weekly Activity",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Minutes studied per day",
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = Zinc500
                )
                Spacer(modifier = Modifier.height(16.dp))
                WeeklyBarChart(weeklyData = weeklyData)
            }
        }
    }
}

// --- Dashboard Helper Composables ---

@Composable
fun StatSummaryCard(
    modifier: Modifier = Modifier,
    title: String,
    mainText: String,
    subText: String,
    icon: ImageVector,
    bgColor: Color
) {
    Box(
        modifier = modifier
            .height(140.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Zinc900)
            .border(1.dp, Zinc800, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = bgColor.copy(alpha = 0.1f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(80.dp)
                .offset(16.dp, 16.dp)
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, fontFamily = Poppins, fontSize = 13.sp, color = Zinc500)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(text = mainText, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 32.sp, color = Color.White)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = subText, fontFamily = Poppins, fontSize = 16.sp, color = Zinc500, modifier = Modifier.padding(bottom = 4.dp))
            }
        }
    }
}

@Composable
fun WeeklyBarChart(weeklyData: List<DayStat>) {
    val maxMinutes = remember(weeklyData) {
        (weeklyData.maxOfOrNull { it.minutes } ?: 1).coerceAtLeast(1)
    }

    Card(
        modifier = Modifier.fillMaxWidth().height(220.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Zinc900),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            // SpaceBetween ensures the days stretch across the full width nicely
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            weeklyData.forEach { dayStat ->
                val fraction = dayStat.minutes.toFloat() / maxMinutes.toFloat()
                val isToday = dayStat.isToday

                // Each Day Column
                Column(
                    modifier = Modifier
                        .weight(1f) // Distribute width equally
                        .fillMaxHeight(), // Fill height to push labels to bottom
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom // Stack from bottom up
                ) {
                    // 1. Time Label (Top)
                    Text(
                        text = formatStudyTime(dayStat.minutes),
                        fontFamily = Poppins,
                        fontSize = 10.sp,
                        color = if (isToday) TealGlow else Zinc500,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // 2. The Bar
                    Box(
                        modifier = Modifier
                            .width(20.dp) // Fixed width for clean look
                            .fillMaxHeight(fraction) // Dynamic height based on value
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (isToday) Brush.verticalGradient(listOf(TealGlow, TealLight))
                                else Brush.verticalGradient(listOf(Zinc800, Zinc700))
                            )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // 3. Day Label (Bottom)
                    Text(
                        text = dayStat.dayName,
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                        color = if (isToday) Color.White else Zinc500,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// --- Achievement Logic & Screen ---

fun generateAchievements(streak: Int, answers: Int, minutes: Int, accuracy: Int): List<Achievement> {
    val calendar = Calendar.getInstance()
    return listOf(
        Achievement("spark", "First Spark", "Log in once.", Icons.Filled.LocalFireDepartment, SunYellow, 1, 1, calendar.timeInMillis),
        Achievement("kindle", "Kindle", "3-day streak.", Icons.Filled.Whatshot, SunsetOrange, 3, streak, if(streak >= 3) calendar.timeInMillis else null),
        Achievement("bonfire", "Bonfire", "7-day streak.", Icons.Filled.LocalFireDepartment, SunsetRed, 7, streak, if(streak >= 7) calendar.timeInMillis else null),
        Achievement("inferno", "Inferno", "30-day streak.", Icons.Filled.BatteryAlert, Color.Red, 30, streak, if(streak >= 30) calendar.timeInMillis else null),
        Achievement("minute", "Quick Start", "Study 10 mins.", Icons.Filled.Timer, TealLight, 10, minutes, if(minutes >= 10) calendar.timeInMillis else null),
        Achievement("hour", "Focus Hour", "Study 1 hour.", Icons.Filled.HourglassTop, Blue400, 60, minutes, if(minutes >= 60) calendar.timeInMillis else null),
        Achievement("session", "Deep Session", "Study 5 hours.", Icons.Filled.HourglassFull, Purple400, 300, minutes, if(minutes >= 300) calendar.timeInMillis else null),
        Achievement("marathon", "Marathon", "Study 24 hours.", Icons.Filled.AccessTime, Pink400, 1440, minutes, if(minutes >= 1440) calendar.timeInMillis else null),
        Achievement("first_try", "First Try", "Answer 1 question.", Icons.Filled.CheckCircle, Green400, 1, answers, if(answers >= 1) calendar.timeInMillis else null),
        Achievement("ten_correct", "Quizling", "Answer 10 questions.", Icons.Filled.Quiz, Green400, 10, answers, if(answers >= 10) calendar.timeInMillis else null),
        Achievement("fifty", "Half Century", "Answer 50 questions.", Icons.Filled.Psychology, TealGlow, 50, answers, if(answers >= 50) calendar.timeInMillis else null),
        Achievement("century", "Century", "Answer 100 questions.", Icons.Filled.School, SunYellow, 100, answers, if(answers >= 100) calendar.timeInMillis else null),
        Achievement("sharp", "Sharp Shooter", "Reach 75% accuracy.", Icons.Filled.GpsFixed, Purple400, 75, accuracy, if(accuracy >= 75) calendar.timeInMillis else null),
        Achievement("precision", "Precision", "Reach 90% accuracy.", Icons.Filled.TrackChanges, Pink400, 90, accuracy, if(accuracy >= 90) calendar.timeInMillis else null),
        Achievement("perfect", "Perfectionist", "100% accuracy (min 10 Qs).", Icons.Filled.Diamond, Color.White, 100, if (accuracy == 100 && answers >= 10) 100 else 0, if(accuracy == 100 && answers >= 10) calendar.timeInMillis else null),
        Achievement("master", "Grand Master", "Unlock all badges.", Icons.Filled.EmojiEvents, SunsetOrange, 15, 0, null)
    )
}

@Composable
fun AchievementCard(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.96f else 1f, tween(100), label = "scale")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .scale(scale)
            .clickable(interactionSource = interactionSource, indication = null) { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(colors = listOf(Color(0xFF7B1FA2), Color(0xFF9C27B0))))
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.Filled.EmojiEvents, null, tint = Color.White, modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Achievements", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
                Text("View badges & milestones", fontFamily = Poppins, fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f))
            }
            Icon(Icons.Filled.EmojiEvents, null, tint = Color.White.copy(alpha = 0.1f), modifier = Modifier.align(Alignment.BottomEnd).size(100.dp).offset(16.dp, 16.dp))
        }
    }
}

@Composable
fun AchievementScreen(
    viewModel: DashboardViewModel = viewModel(),
    onBack: () -> Unit
) {
    val currentStreak = viewModel.currentStreak
    val accuracyPercent = viewModel.getAccuracyPercent()
    val totalAnswers = viewModel.totalAnswers
    val studyMinutes = viewModel.studyTimeMinutes

    var selectedAchievement by remember { mutableStateOf<Achievement?>(null) }
    var startAnimation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(100)
        startAnimation = true
    }

    val blurRadius by animateDpAsState(
        targetValue = if (selectedAchievement != null) 18.dp else 0.dp,
        label = "BlurAnim"
    )

    val popupScale by animateFloatAsState(
        targetValue = if (selectedAchievement != null) 1f else 0.85f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "ScaleAnim"
    )

    val achievements = remember(currentStreak, totalAnswers, studyMinutes, accuracyPercent) {
        generateAchievements(currentStreak, totalAnswers, studyMinutes, accuracyPercent)
    }

    val unlockedBadges = achievements.filter { it.isUnlocked }
    val lockedMilestones = achievements.filter { !it.isUnlocked }.sortedByDescending { it.progressPercent }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .blur(blurRadius)
                .background(DeepBackground)
        ) {
            StaggeredSection(visible = startAnimation, delay = 100) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 24.dp, top = 16.dp, bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = "Achievements",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = Color.White
                    )
                }
            }

            StaggeredSection(visible = startAnimation, delay = 250) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f).fillMaxSize(),
                    contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item(span = { GridItemSpan(2) }) {
                        Column {
                            Text(
                                text = "Badges Collected",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${unlockedBadges.size} of ${achievements.size} Unlocked",
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                                color = Zinc500
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    items(achievements.sortedByDescending { it.isUnlocked }) { achievement ->
                        BadgeCard(achievement = achievement, onClick = { selectedAchievement = achievement })
                    }

                    if (lockedMilestones.isNotEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            Column {
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    text = "Milestones",
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tap to see objectives",
                                    fontFamily = Poppins,
                                    fontSize = 12.sp,
                                    color = Zinc500
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }

                        items(lockedMilestones) { achievement ->
                            MilestoneRowItem(
                                achievement = achievement,
                                onClick = { selectedAchievement = achievement }
                            )
                        }
                    }
                }
            }
        }

        if (selectedAchievement != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { selectedAchievement = null }
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp)
                    .zIndex(2f),
                contentAlignment = Alignment.Center
            ) {
                AchievementDetailPopup(
                    achievement = selectedAchievement!!,
                    onDismiss = { selectedAchievement = null },
                    scale = popupScale
                )
            }
        }
    }
}

@Composable
fun MilestoneRowItem(achievement: Achievement, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Zinc900.copy(alpha = 0.6f))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(achievement.color, CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = achievement.name,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = Color.White,
                modifier = Modifier.weight(1f),
                maxLines = 1
            )
            Text(
                text = "${achievement.currentProgress}/${achievement.targetProgress}",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = achievement.color
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Row(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.width(22.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Zinc800)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(achievement.progressPercent)
                        .fillMaxHeight()
                        .background(achievement.color)
                )
            }
        }
    }
}

@Composable
fun BadgeCard(achievement: Achievement, onClick: () -> Unit) {
    val isUnlocked = achievement.isUnlocked
    val cardBg = if (isUnlocked) {
        Brush.linearGradient(colors = listOf(achievement.color, achievement.color.copy(alpha = 0.6f)))
    } else {
        Brush.linearGradient(listOf(Zinc900, Zinc900))
    }
    val contentColor = if (isUnlocked) Color.White else Zinc500
    val iconBgColor = if (isUnlocked) Color.White.copy(alpha = 0.25f) else Zinc800

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(cardBg)
            .then(
                if (!isUnlocked) Modifier.border(1.dp, Zinc800, RoundedCornerShape(20.dp))
                else Modifier.border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
            )
            .clickable(onClick = onClick)
    ) {
        if (isUnlocked) {
            val transition = rememberInfiniteTransition(label = "Shimmer")
            val translateAnim by transition.animateFloat(
                initialValue = -400f, targetValue = 400f,
                animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Restart)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.15f), Color.Transparent),
                            start = Offset(translateAnim, translateAnim),
                            end = Offset(translateAnim + 200f, translateAnim + 200f)
                        )
                    )
            )
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(56.dp).clip(CircleShape).background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = achievement.icon, contentDescription = achievement.name,
                    tint = if (isUnlocked) Color.White else Zinc600, modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = achievement.name, fontFamily = Poppins, fontWeight = FontWeight.Bold,
                fontSize = 14.sp, color = contentColor, textAlign = TextAlign.Center, maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (isUnlocked) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "UNLOCKED", fontFamily = Poppins, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            } else {
                Text(text = "${achievement.currentProgress} / ${achievement.targetProgress}", fontFamily = Poppins, fontSize = 11.sp, color = Zinc400)
                Spacer(modifier = Modifier.height(4.dp))
                Box(modifier = Modifier.fillMaxWidth(0.8f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Zinc800)) {
                    Box(modifier = Modifier.fillMaxWidth(achievement.progressPercent).fillMaxHeight().background(achievement.color))
                }
            }
        }
    }
}

@Composable
fun AchievementDetailPopup(achievement: Achievement, onDismiss: () -> Unit, scale: Float) {
    val isUnlocked = achievement.isUnlocked
    val infiniteTransition = rememberInfiniteTransition(label = "Glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.15f, targetValue = 0.4f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "GlowAlpha"
    )
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    Box(
        modifier = Modifier
            .scale(scale)
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Zinc900)
            .border(2.dp, achievement.color.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
            .clickable(enabled = false) { }
    ) {
        if (isUnlocked) {
            Box(modifier = Modifier.fillMaxSize().background(achievement.color.copy(alpha = glowAlpha)).blur(60.dp))
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 40.dp, bottom = 28.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(88.dp).clip(CircleShape).background(if (isUnlocked) achievement.color.copy(alpha = 0.15f) else Zinc800),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = achievement.icon, contentDescription = null, tint = if (isUnlocked) achievement.color else Zinc600, modifier = Modifier.size(44.dp))
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(text = achievement.name, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color.White, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = achievement.description, fontFamily = Poppins, fontSize = 14.sp, color = Zinc400, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 8.dp))
            Spacer(modifier = Modifier.height(32.dp))

            if (isUnlocked) {
                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Zinc800.copy(alpha = 0.6f)).border(1.dp, Zinc700.copy(alpha = 0.5f), RoundedCornerShape(20.dp)).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "UNLOCKED ON", fontFamily = Poppins, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = achievement.color, letterSpacing = 1.5.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = if (achievement.unlockedTimestamp != null) dateFormat.format(Date(achievement.unlockedTimestamp)) else "Today", fontFamily = Poppins, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = if (achievement.unlockedTimestamp != null) timeFormat.format(Date(achievement.unlockedTimestamp)) else "Just now", fontFamily = Poppins, fontSize = 13.sp, color = Zinc400)
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Zinc800.copy(alpha = 0.6f)).border(1.dp, Zinc700.copy(alpha = 0.5f), RoundedCornerShape(20.dp)).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(imageVector = Icons.Filled.Lock, contentDescription = null, tint = Zinc400, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "OBJECTIVE IN PROGRESS", fontFamily = Poppins, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Zinc400, letterSpacing = 1.5.sp)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "${achievement.currentProgress} / ${achievement.targetProgress}", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = achievement.color)
                    Spacer(modifier = Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { achievement.progressPercent },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = achievement.color, trackColor = Zinc900
                    )
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
            Box(
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Zinc800).clickable { onDismiss() }.padding(horizontal = 32.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Close", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
        }
    }
}