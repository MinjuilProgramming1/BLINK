package com.example.blink.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class Subject(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val topicCount: Int = 0,
    val examCount: Int = 0,
    val flashcardCount: Int = 0 // <--- MAKE SURE THIS EXISTS
)