package com.example.blink.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.DashboardViewModel
import java.util.Calendar

// Enhanced Colors
private val TealGlow = Color(0xFF14B8A6)
private val TealLight = Color(0xFF5EEAD4)
private val DeepBackground = Color(0xFF09090B)
private val CardBackground = Color(0xFF18181B).copy(alpha = 0.7f)

// Warm Palette
private val SunYellow = Color(0xFFFACC15)
private val SunsetOrange = Color(0xFFF97316)
private val SunsetRed = Color(0xFFEF4444)

// Requested Colors
private val Green400 = Color(0xFF4ADE80)
private val Orange400 = Color(0xFFFB923C)

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = viewModel(),
    onNavigateToGoalSetting: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val username = viewModel.username

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBackground)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        // --- 1. Premium Header with Sun/Moon & Warm Border ---
        PremiumHeaderAdvanced(username = username)

        // --- 2. Hero Stat Card ---
        HeroStatCard(
            streak = viewModel.currentStreak,
            studyTimeFormatted = viewModel.getFormattedTime(viewModel.studyTimeMinutes)
        )

        // --- 3. Daily Goal with PULSATING GLOW ---
        // FIXED: Mapped to Daily Goal variables from ViewModel
        PulsatingGoalCard(
            progress = viewModel.getGoalProgressPercent(),
            currentMinutes = viewModel.studyTimeMinutes,
            goalMinutes = viewModel.dailyGoalMinutes,
            onClick = onNavigateToGoalSetting
        )

        // --- 4. Accuracy Ring (Teal Theme) ---
        AccuracyRingCard(
            accuracy = viewModel.getAccuracyPercent(),
            correct = viewModel.correctAnswers,
            total = viewModel.totalAnswers
        )

        // --- 5. Recent Activity ---
        RecentActivitySection(
            testName = viewModel.recentTestName,
            score = viewModel.recentTestScore,
            onSeeAllClick = onNavigateToHistory
        )

        Spacer(modifier = Modifier.height(60.dp))
    }
}

// --- Header Logic ---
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

@Composable
private fun PremiumHeaderAdvanced(username: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val isDay = Calendar.getInstance().get(Calendar.HOUR_OF_DAY) < 18
            val iconBgGradient = if (isDay) listOf(SunYellow, SunsetOrange) else listOf(Color(0xFF3B82F6), Color(0xFF1E293B))
            val iconTint = if (isDay) Color.White else Color(0xFF94A3B8)

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(iconBgGradient)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getGreetingIcon(),
                    contentDescription = "Greeting Icon",
                    tint = iconTint,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = getGreeting(),
                    fontFamily = Poppins,
                    color = Zinc500,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = username,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = Color.White
                )
            }
        }

        // User Avatar with YELLOW-RED Gradient Border
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .background(SunsetOrange.copy(alpha = 0.25f), CircleShape)
                    .blur(14.dp)
            )

            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(colors = listOf(SunYellow, SunsetOrange, SunsetRed)))
                    .padding(2.5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Zinc900),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = "Profile",
                        tint = SunYellow,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

// --- Hero Stat Card ---
@Composable
private fun HeroStatCard(streak: Int, studyTimeFormatted: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(colors = listOf(Zinc900, Zinc900.copy(alpha = 0.95f))))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SunsetOrange.copy(alpha = 0.1f), Color.Transparent),
                    radius = 200f
                ),
                radius = 200f,
                center = Offset(size.width * 0.8f, size.height * 0.2f)
            )
        }

        Row(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(
                icon = Icons.Filled.LocalFireDepartment,
                iconTint = Orange400,
                value = streak.toString(),
                label = "Day Streak",
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier.width(1.dp).height(60.dp)
                    .align(Alignment.CenterVertically).background(Zinc800)
            )

            StatItem(
                icon = Icons.Filled.Timer,
                iconTint = TealLight,
                value = studyTimeFormatted,
                label = "Time Today",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RowScope.StatItem(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(48.dp).background(iconTint.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = value, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Color.White)
        Text(text = label, fontFamily = Poppins, fontSize = 12.sp, color = Zinc500)
    }
}

// --- Goal Card with PULSATING GLOW ---
// --- Goal Card with PULSATING GLOW ---
@Composable
private fun PulsatingGoalCard(
    progress: Float,
    currentMinutes: Int,
    goalMinutes: Int,
    onClick: () -> Unit
) {
    // Animation for the pulsating glow
    val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GlowAlpha"
    )

    // Animation for the moving gradient
    val shimmerTransition = rememberInfiniteTransition(label = "Shimmer")
    val shimmerTranslate by shimmerTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(animation = tween(2000, easing = LinearEasing)),
        label = "ShimmerAnim"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CardBackground)
            .clickable { onClick() }
            .padding(24.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Daily Goal",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    // This text automatically updates because goalMinutes and currentMinutes change
                    Text(
                        text = "$currentMinutes / $goalMinutes min",
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        color = Zinc400
                    )
                }

                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { progress }, // Updates based on new goal calculation
                        modifier = Modifier.size(52.dp),
                        color = SunsetOrange,
                        strokeWidth = 4.dp,
                        trackColor = Zinc800,
                        strokeCap = StrokeCap.Round
                    )
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = "Edit Goal",
                        tint = Zinc400,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Progress Bar Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp) // Slightly taller for the glow effect
                    .clip(RoundedCornerShape(7.dp))
                    .background(Zinc800)
            ) {
                // The Glow Layer (Behind the bar)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress) // Width based on progress
                        .fillMaxHeight()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(SunYellow, SunsetOrange, SunsetRed),
                                start = Offset(shimmerTranslate - 500f, 0f),
                                end = Offset(shimmerTranslate, 0f)
                            )
                        )
                        .blur(8.dp) // Create the glow
                        .alpha(glowAlpha) // Apply pulsation
                )

                // The Actual Progress Bar (Foreground)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress) // Width based on progress
                        .height(10.dp)
                        .align(Alignment.CenterStart)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(SunYellow, SunsetOrange, SunsetRed),
                                start = Offset(shimmerTranslate - 500f, 0f),
                                end = Offset(shimmerTranslate, 0f)
                            )
                        )
                )
            }
        }
    }
}
// --- Accuracy Card (Teal) ---
@Composable
private fun AccuracyRingCard(accuracy: Int, correct: Int, total: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CardBackground)
            .padding(24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Accuracy Rate",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$correct",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = Green400
                    )
                    Text(
                        text = " correct answers",
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        color = Zinc500
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Green400.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = "Excellent",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Green400
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Box(modifier = Modifier.size(110.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = Zinc800,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(TealGlow, TealLight),
                            center = center
                        ),
                        startAngle = -90f,
                        sweepAngle = (accuracy / 100f) * 360f,
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$accuracy%",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = Color.White
                    )
                    Text(
                        text = "Score",
                        fontFamily = Poppins,
                        fontSize = 11.sp,
                        color = Zinc500
                    )
                }
            }
        }
    }
}

// --- Recent Activity ---
@Composable
private fun RecentActivitySection(
    testName: String,
    score: Float,
    onSeeAllClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Tests",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                color = Color.White
            )
            Text(
                text = "See All",
                fontFamily = Poppins,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TealLight,
                modifier = Modifier.clickable { onSeeAllClick() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(CardBackground)
                .padding(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Zinc900.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(TealGlow.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Assignment,
                        contentDescription = null,
                        tint = TealLight,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = testName,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Mathematics",
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        color = Zinc500
                    )
                }
                Text(
                    text = "${(score * 100).toInt()}%",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Green400
                )
            }
        }
    }
}