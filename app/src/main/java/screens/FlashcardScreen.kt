package com.example.blink.screens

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blink.data.Flashcard
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.FlashcardViewModel

@Composable
fun FlashcardScreen(
    subjectName: String,
    viewModel: FlashcardViewModel,
    onBackClick: () -> Unit
) {
    // ✅ Correct way to collect StateFlow
    val allCards by viewModel.flashcards.collectAsState(initial = emptyList())
    val flashcards = remember(allCards, subjectName) {
        allCards.filter { it.subject.equals(subjectName, ignoreCase = true) }
    }

    var currentIndex by remember { mutableStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    val flipRotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "flipRotation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier
                    .clickable { onBackClick() }
                    .size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = subjectName,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Color.White
                )
                Text(
                    text = if (flashcards.isEmpty()) "No cards available" else "Card ${currentIndex + 1} of ${flashcards.size}",
                    fontFamily = Poppins,
                    fontSize = 14.sp,
                    color = Zinc400
                )
            }
        }

        // Content Area
        if (flashcards.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No flashcards for this subject yet.",
                    color = Zinc500,
                    fontFamily = Poppins
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                val currentCard = flashcards[currentIndex]

                // Flip Card Container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.6f)
                        .graphicsLayer {
                            rotationY = flipRotation
                            cameraDistance = 12f * density
                        }
                        .clickable { isFlipped = !isFlipped }
                ) {
                    if (flipRotation <= 90f) {
                        FlashcardFace(
                            text = currentCard.question,
                            isQuestion = true
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationY = 180f }
                        ) {
                            FlashcardFace(
                                text = currentCard.answer,
                                isQuestion = false
                            )
                        }
                    }
                }
            }

            // Navigation Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingActionButton(
                    onClick = {
                        if (currentIndex > 0) {
                            currentIndex--
                            isFlipped = false
                        }
                    },
                    containerColor = Zinc800,
                    contentColor = Color.White,
                    modifier = Modifier.size(60.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Previous",
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = "Tap card to flip",
                    fontFamily = Poppins,
                    fontSize = 14.sp,
                    color = Zinc500
                )

                FloatingActionButton(
                    onClick = {
                        if (currentIndex < flashcards.size - 1) {
                            currentIndex++
                            isFlipped = false
                        }
                    },
                    containerColor = Zinc800,
                    contentColor = Color.White,
                    modifier = Modifier.size(60.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowForward,
                        contentDescription = "Next",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FlashcardFace(text: String, isQuestion: Boolean) {
    val gradient = if (isQuestion) {
        Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF0EA5E9)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF34D399)))
    }

    val label = if (isQuestion) "Question" else "Answer"
    val labelColor = if (isQuestion) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.9f)

    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Text(
                text = label,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = labelColor,
                modifier = Modifier.align(Alignment.TopEnd)
            )

            Text(
                text = text,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}
