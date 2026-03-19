package com.example.blink.screens

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.DashboardViewModel
import java.util.Calendar
import androidx.activity.ComponentActivity
import androidx.compose.ui.draw.alpha
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await

// --- Enhanced Color Palette (Feature Specific) ---
private val TealGlow = Color(0xFF14B8A6)
private val TealLight = Color(0xFF5EEAD4)
private val DeepBackground = Color(0xFF09090B)
private val CardBackground = Color(0xFF18181B).copy(alpha = 0.7f)
private val SunYellow = Color(0xFFFACC15)
private val SunsetOrange = Color(0xFFF97316)
private val SunsetRed = Color(0xFFEF4444)
private val Green400 = Color(0xFF4ADE80)
private val Orange400 = Color(0xFFFB923C)

@Composable
fun DashboardScreen(
    @SuppressLint("ContextCastToActivity") viewModel: DashboardViewModel = viewModel(LocalContext.current as ComponentActivity),
    onNavigateToGoalSetting: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val username = viewModel.username
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    val context = LocalContext.current
    var photoUrl by remember { mutableStateOf<String?>(null) }

    // Animation State for Staggered Entrance
    var isVisible by remember { mutableStateOf(false) }

    // Animated Offsets for Entrance
    val headerOffset by animateDpAsState(
        if (isVisible) 0.dp else 50.dp,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "header"
    )
    val headerAlpha by animateFloatAsState(
        if (isVisible) 1f else 0f,
        animationSpec = tween(600),
        label = "headerAlpha"
    )

    val heroOffset by animateDpAsState(
        if (isVisible) 0.dp else 60.dp,
        animationSpec = tween(600, 100),
        label = "hero"
    )
    val heroAlpha by animateFloatAsState(
        if (isVisible) 1f else 0f,
        animationSpec = tween(600, 100),
        label = "heroAlpha"
    )

    val goalOffset by animateDpAsState(
        if (isVisible) 0.dp else 70.dp,
        animationSpec = tween(600, 200),
        label = "goal"
    )
    val goalAlpha by animateFloatAsState(
        if (isVisible) 1f else 0f,
        animationSpec = tween(600, 200),
        label = "goalAlpha"
    )

    val accOffset by animateDpAsState(
        if (isVisible) 0.dp else 80.dp,
        animationSpec = tween(600, 300),
        label = "acc"
    )
    val accAlpha by animateFloatAsState(
        if (isVisible) 1f else 0f,
        animationSpec = tween(600, 300),
        label = "accAlpha"
    )

    // --- Data Fetching ---
    LaunchedEffect(uid) {
        if (uid != null) {
            try {
                val document = FirebaseFirestore.getInstance().collection("users").document(uid).get().await()
                if (document.exists()) {
                    photoUrl = document.getString("photoUrl")
                }
                val prefs = context.getSharedPreferences("blink_user_stats", Context.MODE_PRIVATE)
                val currentTime = System.currentTimeMillis()
                prefs.edit().putLong("last_active_time", currentTime).apply()
                FirebaseFirestore.getInstance().collection("users").document(uid)
                    .update("lastLogin", currentTime)
            } catch (e: Exception) {
                Log.e("Dashboard", "Failed to load data", e)
            }
        }

        // Trigger Entrance Animation
        delay(100)
        isVisible = true
    }

    // --- Background with Ambient Glow ---
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBackground)
            .drawBehind {
                // Top Right Ambient Glow (Teal)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(TealGlow.copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(size.width * 1.2f, -size.height * 0.3f),
                        radius = size.width * 0.8f
                    ),
                    radius = size.width * 0.8f,
                    center = Offset(size.width * 1.2f, -size.height * 0.3f)
                )
                // Top Left Ambient Glow (Orange)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SunsetOrange.copy(alpha = 0.1f), Color.Transparent),
                        center = Offset(-size.width * 0.3f, size.height * 0.1f),
                        radius = size.width * 0.9f
                    ),
                    radius = size.width * 0.9f,
                    center = Offset(-size.width * 0.3f, size.height * 0.1f)
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            // 1. Header
            Box(
                modifier = Modifier
                    .offset(y = headerOffset)
                    .alpha(headerAlpha)
            ) {
                PremiumHeaderAdvanced(username = username, photoUrl = photoUrl)
            }

            // 2. Hero Stats
            Box(
                modifier = Modifier
                    .offset(y = heroOffset)
                    .alpha(heroAlpha)
            ) {
                HeroStatCard(
                    streak = viewModel.currentStreak,
                    studyTimeMinutes = viewModel.studyTimeMinutes
                )
            }

            // 3. Goal Card
            Box(
                modifier = Modifier
                    .offset(y = goalOffset)
                    .alpha(goalAlpha)
            ) {
                PulsatingGoalCard(
                    progress = viewModel.getGoalProgressPercent(),
                    currentMinutes = viewModel.studyTimeMinutes,
                    goalMinutes = viewModel.dailyGoalMinutes,
                    onClick = onNavigateToGoalSetting
                )
            }

            // 4. Accuracy
            Box(
                modifier = Modifier
                    .offset(y = accOffset)
                    .alpha(accAlpha)
            ) {
                AccuracyRingCard(
                    accuracy = viewModel.getAccuracyPercent(),
                    correct = viewModel.correctAnswers,
                    total = viewModel.totalAnswers
                )
            }

            // 5. Recent Activity
            Box(
                modifier = Modifier
                    .offset(y = accOffset)
                    .alpha(accAlpha)
            ) {
                RecentActivitySection(
                    testName = viewModel.recentTestName,
                    score = viewModel.recentTestScore,
                    onSeeAllClick = onNavigateToHistory
                )
            }

            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

// --- Helper: Animated Counter Text ---
@Composable
fun AnimatedCounterText(
    targetValue: Int,
    modifier: Modifier = Modifier,
    suffix: String = "",
    color: Color = Color.White,
    fontSize: androidx.compose.ui.unit.TextUnit = 26.sp,
    fontWeight: FontWeight = FontWeight.Bold
) {
    val animatedValue by animateValueAsState(
        targetValue = targetValue,
        typeConverter = TwoWayConverter(
            convertToVector = { AnimationVector1D(it.toFloat()) },
            convertFromVector = { it.value.toInt() }
        ),
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "counter"
    )

    Text(
        text = "$animatedValue$suffix",
        fontFamily = Poppins,
        fontWeight = fontWeight,
        fontSize = fontSize,
        color = color,
        modifier = modifier
    )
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
private fun PremiumHeaderAdvanced(username: String, photoUrl: String?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val isDay = Calendar.getInstance().get(Calendar.HOUR_OF_DAY) < 18
            val iconBgGradient =
                if (isDay) listOf(SunYellow, SunsetOrange) else listOf(Color(0xFF3B82F6), Color(0xFF1E293B))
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

        // Profile Avatar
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
                    if (!photoUrl.isNullOrEmpty()) {
                        SubcomposeAsyncImage(
                            model = photoUrl,
                            contentDescription = "Profile",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        ) {
                            val state = painter.state
                            if (state is AsyncImagePainter.State.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = SunYellow,
                                    strokeWidth = 2.dp
                                )
                            } else if (state is AsyncImagePainter.State.Error) {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = "Profile",
                                    tint = SunYellow,
                                    modifier = Modifier.size(26.dp)
                                )
                            } else {
                                SubcomposeAsyncImageContent()
                            }
                        }
                    } else {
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
}

// --- Hero Stat Card (With Animated Numbers) ---
@Composable
private fun HeroStatCard(streak: Int, studyTimeMinutes: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(colors = listOf(Zinc900, Zinc900.copy(alpha = 0.95f))))
            .border(1.dp, Zinc800.copy(0.5f), RoundedCornerShape(28.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SunsetOrange.copy(alpha = 0.15f), Color.Transparent),
                    radius = 250f
                ),
                radius = 250f,
                center = Offset(size.width * 0.9f, size.height * 0.1f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(
                icon = Icons.Filled.LocalFireDepartment,
                iconTint = Orange400,
                value = streak,
                label = "Day Streak",
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(60.dp)
                    .align(Alignment.CenterVertically)
                    .background(Zinc800)
            )

            StatItem(
                icon = Icons.Filled.Timer,
                iconTint = TealLight,
                value = studyTimeMinutes,
                label = "Time Today",
                isTime = true,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RowScope.StatItem(
    icon: ImageVector,
    iconTint: Color,
    value: Int,
    label: String,
    isTime: Boolean = false,
    modifier: Modifier
) {
    val formattedValue = if (isTime) {
        val hrs = value / 60
        val mins = value % 60
        if (hrs > 0) "${hrs}h ${mins}m" else "${mins}m"
    } else {
        value.toString()
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(iconTint.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (!isTime) {
            AnimatedCounterText(targetValue = value, fontSize = 26.sp)
        } else {
            Text(
                text = formattedValue,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = Color.White
            )
        }
        Text(
            text = label,
            fontFamily = Poppins,
            fontSize = 12.sp,
            color = Zinc500
        )
    }
}

// --- Goal Card (Enhanced) ---
@Composable
private fun PulsatingGoalCard(
    progress: Float,
    currentMinutes: Int,
    goalMinutes: Int,
    onClick: () -> Unit
) {
    val animatedProgress = progress.coerceIn(0f, 1f)
    val isComplete = animatedProgress >= 1f

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.98f else 1f, label = "scale")

    val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
    val shimmerTranslate by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(animation = tween(2000, easing = LinearEasing)),
        label = "ShimmerAnim"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GlowAlpha"
    )

    val primaryColor = if (isComplete) Green400 else SunsetOrange
    val secondaryColor = if (isComplete) Color(0xFF059669) else SunYellow

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(24.dp))
            .background(CardBackground)
            .clickable(interactionSource = interactionSource, indication = null) { onClick() }
            .border(1.dp, Zinc800.copy(0.5f), RoundedCornerShape(24.dp))
            .padding(24.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Daily Goal",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        if (isComplete) {
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = "Done",
                                tint = Green400,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$currentMinutes / $goalMinutes min",
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        color = Zinc400
                    )
                }

                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.size(52.dp),
                        color = primaryColor,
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

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Zinc800)
            ) {
                if (animatedProgress > 0) {
                    if (!isComplete) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .fillMaxHeight()
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(secondaryColor, primaryColor),
                                        start = Offset(shimmerTranslate - 500f, 0f),
                                        end = Offset(shimmerTranslate, 0f)
                                    )
                                )
                                .blur(8.dp)
                                .alpha(glowAlpha)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(12.dp)
                            .align(Alignment.CenterStart)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(secondaryColor, primaryColor),
                                    start = Offset(shimmerTranslate - 500f, 0f),
                                    end = Offset(shimmerTranslate, 0f)
                                )
                            )
                    )
                }
            }
        }
    }
}

// --- Accuracy Card (Teal) ---
@Composable
private fun AccuracyRingCard(accuracy: Int, correct: Int, total: Int) {
    val (badgeText, badgeColor) = when {
        accuracy >= 80 -> "Excellent" to Green400
        accuracy >= 50 -> "Good Job" to Orange400
        accuracy > 0 -> "Keep Going" to SunsetRed
        else -> "No Data" to Zinc500
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CardBackground)
            .border(1.dp, Zinc800.copy(0.5f), RoundedCornerShape(24.dp))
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
                    AnimatedCounterText(
                        targetValue = correct,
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
                    color = badgeColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = badgeColor
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Box(modifier = Modifier.size(110.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(TealGlow.copy(alpha = 0.2f), Color.Transparent),
                            center = center,
                            radius = size.width / 2
                        )
                    )

                    drawArc(
                        color = Zinc800,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                    )

                    if (accuracy > 0) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(TealLight, TealGlow),
                                center = center
                            ),
                            startAngle = -90f,
                            sweepAngle = (accuracy / 100f) * 360f,
                            useCenter = false,
                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedCounterText(
                        targetValue = accuracy,
                        suffix = "%",
                        fontSize = 28.sp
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
                .border(1.dp, Zinc800.copy(0.5f), RoundedCornerShape(20.dp))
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
                    if (testName != "No recent test") {
                        Text(
                            text = "Recently completed",
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                            color = Zinc500
                        )
                    }
                }
                if (testName != "No recent test") {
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
}