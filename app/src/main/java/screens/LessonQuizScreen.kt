package com.example.blink.screens

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.blink.SoundManager
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.StudyViewModel
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun LessonQuizScreen(
    lessonId: String,
    onBackClick: () -> Unit,
    onQuizPassed: () -> Unit,
    onQuizFailed: () -> Unit
) {
    // FIX: Connect to ViewModel to get live data
    val viewModel: StudyViewModel = viewModel()
    val lessons by viewModel.lessons.collectAsState()

    // FIX: Find the specific lesson from the live list
    val lesson = remember(lessons, lessonId) {
        lessons.find { it.id == lessonId }
    }
    val questions = lesson?.quiz ?: emptyList()

    var currentIndex by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var selectedOption by remember { mutableStateOf(-1) }
    var isFinished by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableStateOf(60) }

    // Animations
    val infiniteTransition = rememberInfiniteTransition(label = "timer")
    val timerColor by infiniteTransition.animateColor(
        initialValue = Color(0xFFFF0040),
        targetValue = Color(0xFFFF6B00),
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing), RepeatMode.Reverse),
        label = "color"
    )
    val ledGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.7f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "glow"
    )

    // Timer Logic
    LaunchedEffect(key1 = timeLeft, key2 = isFinished) {
        if (!isFinished) {
            if (timeLeft > 0) {
                if (timeLeft <= 10) SoundManager.playUrgentTick() else SoundManager.playTick()
                delay(1000L)
                timeLeft--
            } else {
                SoundManager.playFailSound()
                isFinished = true
            }
        }
    }

    // Result Dialog
    if (isFinished || questions.isEmpty()) {
        if (questions.isEmpty() && lesson == null) {
            // Loading state or not found
            if (lessons.isNotEmpty()) {
                LaunchedEffect(Unit) { onBackClick() }
            }
        } else if (questions.isEmpty()) {
            LaunchedEffect(Unit) { onBackClick() }
        } else {
            val percentage = (score.toFloat() / questions.size * 100).roundToInt()
            val passed = percentage >= 60

            // Play sound
            LaunchedEffect(passed) {
                if (passed) {
                    SoundManager.playPassSound()
                } else {
                    SoundManager.playFailSound()
                }
            }

            AlertDialog(
                onDismissRequest = { },
                containerColor = Zinc900,
                title = {
                    Text(
                        text = if (passed) "Congratulations!" else "Time's Up or Failed",
                        color = if (passed) Color(0xFF10B981) else Color(0xFFFF4D4D),
                        fontWeight = FontWeight.Bold, fontFamily = Poppins
                    )
                },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Score: $percentage%", color = Color.White, fontFamily = Poppins, fontSize = 24.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (passed) "You unlocked the next lesson!" else "You need 60% to pass. Please study and try again.",
                            color = Zinc400, fontFamily = Poppins, textAlign = TextAlign.Center
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { if (passed) onQuizPassed() else onQuizFailed() },
                        colors = ButtonDefaults.buttonColors(containerColor = if (passed) Color(0xFF10B981) else Color(0xFFFF4D4D))
                    ) {
                        Text(text = if (passed) "Continue" else "Retry", fontFamily = Poppins)
                    }
                }
            )
        }
    }

    if (questions.isEmpty()) return // Stop rendering if no questions

    // Quiz UI
    Column(modifier = Modifier.fillMaxSize().background(Zinc950)) {
        // Header & Timer
        Row(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.clickable { onBackClick() })
            if (timeLeft > 10) {
                DigitalLedTimer(seconds = timeLeft, glowAlpha = ledGlowAlpha)
            } else {
                Box(
                    modifier = Modifier.background(Zinc900, RoundedCornerShape(12.dp)).border(2.dp, timerColor, RoundedCornerShape(12.dp)).padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "${timeLeft}s", color = timerColor, fontWeight = FontWeight.Bold, fontSize = 20.sp, fontFamily = Poppins)
                }
            }
        }

        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / questions.size },
            modifier = Modifier.fillMaxWidth().height(4.dp).padding(horizontal = 24.dp),
            color = Color(0xFF10B981),
            trackColor = Zinc800
        )

        val currentQuestion = questions[currentIndex]

        Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Question ${currentIndex + 1}", color = Zinc500, fontFamily = Poppins)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = currentQuestion.question,
                color = Color.White, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 22.sp, textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            currentQuestion.options.forEachIndexed { index, answerText ->
                val isSelected = selectedOption == index
                // correctAnswer is the INDEX from the data model
                val isCorrect = index == currentQuestion.correctAnswer

                val bg = if (isSelected) { if (isCorrect) Color(0xFF10B981) else Color(0xFFFF4D4D) } else Zinc900
                val border = if (isSelected) { if (isCorrect) Color(0xFF10B981) else Color(0xFFFF4D4D) } else Zinc800

                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable { selectedOption = index },
                    colors = CardDefaults.cardColors(containerColor = bg),
                    border = androidx.compose.foundation.BorderStroke(1.dp, border),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(text = answerText, color = if (isSelected) Color.White else Zinc200, fontFamily = Poppins, fontSize = 16.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (selectedOption == currentQuestion.correctAnswer) {
                        score++
                    }

                    if (currentIndex < questions.size - 1) {
                        currentIndex++
                        selectedOption = -1
                    } else {
                        isFinished = true
                    }
                },
                enabled = selectedOption != -1,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5))
            ) {
                Text(
                    text = if (currentIndex < questions.size - 1) "Next Question" else "Submit Quiz",
                    fontFamily = Poppins, fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// FIX: Added the missing DigitalLedTimer composable
@Composable
fun DigitalLedTimer(seconds: Int, glowAlpha: Float) {
    val minutes = seconds / 60
    val secs = seconds % 60
    val timeString = String.format("%02d:%02d", minutes, secs)

    Box(
        modifier = Modifier
            .background(Zinc900, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = timeString,
            color = Color(0xFF00FF00).copy(alpha = glowAlpha), // LED Green color
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            fontFamily = Poppins
        )
    }
}