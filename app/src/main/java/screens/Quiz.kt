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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blink.ui.theme.*
import kotlinx.coroutines.delay

// --- Enhanced Colors for Gradients ---
private val MockExamGradient = listOf(Color(0xFFFF4D4D), Color(0xFFFF8C42))
private val FlashcardGradient = listOf(Color(0xFF4F46E5), Color(0xFF0EA5E9))
private val StudyGradient = listOf(Color(0xFF10B981), Color(0xFF34D399))
private val CardBorderColor = Color(0xFFFFFFFF).copy(alpha = 0.1f)

@Composable
fun QuizScreen(
    onMockExamSelected: () -> Unit,
    onFlashcardSelected: () -> Unit,
    onStudySelected: () -> Unit
) {
    // Animation State
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(100)
        isVisible = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
            .drawBehind {
                // Ambient Glow for Mock Exam
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(MockExamGradient.first().copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(size.width * 0.9f, size.height * 0.2f),
                        radius = size.width * 0.6f
                    ),
                    radius = size.width * 0.6f,
                    center = Offset(size.width * 0.9f, size.height * 0.2f)
                )
                // Ambient Glow for Flashcards
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(FlashcardGradient.first().copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.1f, size.height * 0.5f),
                        radius = size.width * 0.6f
                    ),
                    radius = size.width * 0.6f,
                    center = Offset(size.width * 0.1f, size.height * 0.5f)
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Header Section
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(tween(800))
            ) {
                Column {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Practice Arena",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Select an option to begin",
                        fontFamily = Poppins,
                        fontSize = 15.sp,
                        color = Zinc500
                    )
                }
            }

            // Cards Container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MockExamCard(onClick = onMockExamSelected, isVisible = isVisible)
                FlashcardCard(onClick = onFlashcardSelected, isVisible = isVisible)
                StudyCard(onClick = onStudySelected, isVisible = isVisible)
            }
        }
    }
}

@Composable
fun MockExamCard(onClick: () -> Unit, isVisible: Boolean) {
    EnhancedPracticeCard(
        isVisible = isVisible,
        delay = 150,
        gradientColors = MockExamGradient,
        icon = Icons.Filled.Timer,
        backgroundIcon = Icons.Filled.Quiz,
        title = "Mock Exam",
        subtitle = "Test yourself with real past questions",
        onClick = onClick
    )
}

@Composable
fun FlashcardCard(onClick: () -> Unit, isVisible: Boolean) {
    EnhancedPracticeCard(
        isVisible = isVisible,
        delay = 300,
        gradientColors = FlashcardGradient,
        icon = Icons.Filled.Flip,
        backgroundIcon = Icons.Filled.Style,
        title = "Flashcards",
        subtitle = "Reinforce memory with active recall",
        onClick = onClick
    )
}

@Composable
fun StudyCard(onClick: () -> Unit, isVisible: Boolean) {
    EnhancedPracticeCard(
        isVisible = isVisible,
        delay = 450,
        gradientColors = StudyGradient,
        icon = Icons.Filled.MenuBook,
        backgroundIcon = Icons.Filled.AutoStories,
        title = "Study",
        subtitle = "Read lesson notes and theory",
        onClick = onClick
    )
}

// Unified Internal Card Implementation
@Composable
private fun EnhancedPracticeCard(
    isVisible: Boolean,
    delay: Int,
    gradientColors: List<Color>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundIcon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    var visibleState by remember { mutableStateOf(false) }
    LaunchedEffect(isVisible) {
        if (isVisible) {
            delay(delay.toLong())
            visibleState = true
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(150, easing = FastOutLinearInEasing),
        label = "scale"
    )

    val contentAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.7f else 1f,
        animationSpec = tween(100),
        label = "alpha"
    )

    AnimatedVisibility(
        visible = visibleState,
        enter = slideInVertically(
            initialOffsetY = { it / 2 },
            animationSpec = tween(800, easing = FastOutSlowInEasing)
        ) + fadeIn(
            animationSpec = tween(800, easing = LinearEasing)
        ) + scaleIn(
            initialScale = 0.9f,
            animationSpec = tween(800, easing = FastOutSlowInEasing)
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
                .scale(scale)
                .clickable(interactionSource = interactionSource, indication = null) { onClick() },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(gradientColors))
                    .border(1.dp, CardBorderColor, RoundedCornerShape(24.dp))
                    .alpha(contentAlpha)
                    .padding(24.dp)
            ) {
                Icon(
                    imageVector = backgroundIcon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(100.dp)
                        .offset(16.dp, 16.dp)
                )

                Column(
                    modifier = Modifier.align(Alignment.CenterStart),
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = title,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        fontFamily = Poppins,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}