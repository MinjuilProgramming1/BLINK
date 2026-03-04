package com.example.blink.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blink.components.AnimatedCircularProgress
import com.example.blink.components.GlassCard
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.QuestionModel

@Composable
fun QuestionDisplayScreen(
    title: String,
    questions: List<QuestionModel>,
    isLoading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onExit: () -> Unit
) {
    var currentIndex by remember { mutableStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }

    // Calculate progress
    val progress = if (questions.isNotEmpty()) (currentIndex + 1).toFloat() / questions.size else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
            .padding(24.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onExit, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = Zinc400)
            }

            Text(
                text = title,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White
            )

            AnimatedCircularProgress(
                modifier = Modifier.size(56.dp),
                progress = progress,
                progressColor = Red500,
                strokeWidth = 4.dp,
                title = "${currentIndex + 1}/${questions.size}",
                titleSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        when {
            isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Red500)
                }
            }
            error != null -> {
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = error, color = Red500, fontFamily = Poppins)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = Red500)) {
                        Text("Retry")
                    }
                }
            }
            questions.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No questions available", color = Zinc500, fontFamily = Poppins)
                }
            }
            else -> {
                // Display Question
                val currentQuestion = questions[currentIndex]

                GlassCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Question ${currentIndex + 1}",
                            fontFamily = Poppins,
                            fontSize = 14.sp,
                            color = Red500,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = currentQuestion.questionText,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color.White,
                            lineHeight = 28.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Options
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    currentQuestion.options.forEach { option ->
                        QuizOption(
                            text = option,
                            isSelected = selectedOption == option,
                            onSelect = { selectedOption = option }
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Navigation Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (currentIndex > 0) {
                        OutlinedButton(
                            onClick = {
                                selectedOption = null
                                currentIndex--
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Zinc400),
                            border = BorderStroke(1.dp, Zinc700)
                        ) {
                            Text("Previous", fontFamily = Poppins, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Button(
                        onClick = {
                            if (currentIndex < questions.size - 1) {
                                selectedOption = null
                                currentIndex++
                            } else {
                                // TODO: Handle Finish
                                onExit()
                            }
                        },
                        modifier = Modifier
                            .weight(2f)
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Red500)
                    ) {
                        Text(
                            text = if (currentIndex == questions.size - 1) "Finish" else "Next",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizOption(text: String, isSelected: Boolean, onSelect: () -> Unit) {
    val borderColor = if (isSelected) Red500 else Zinc800
    val bgColor = if (isSelected) Red500.copy(alpha = 0.1f) else Zinc900.copy(alpha = 0.5f)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable { onSelect() }
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (isSelected) Red500 else Zinc800),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = if (isSelected) Color.White else Zinc300
        )
    }
}