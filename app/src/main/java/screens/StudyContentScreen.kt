package com.example.blink.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blink.ui.theme.Poppins
import com.example.blink.ui.theme.Zinc800
import com.example.blink.ui.theme.Zinc950

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyContentScreen(
    subjectName: String,
    onBackClick: () -> Unit
) {
    val lessons = remember { generateLessons(subjectName) }

    Scaffold(
        containerColor = Zinc950,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = subjectName,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Zinc950)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Lesson Notes",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                color = Color.White
            )

            lessons.forEach { lesson ->
                LessonCard(title = lesson.title, content = lesson.content)
            }
        }
    }
}

data class Lesson(val title: String, val content: String)

@Composable
fun LessonCard(title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Zinc800)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = content,
                fontFamily = Poppins,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                lineHeight = 22.sp
            )
        }
    }
}

// Helper to generate dummy content based on subject
fun generateLessons(subject: String): List<Lesson> {
    return listOf(
        Lesson(
            title = "Introduction to $subject",
            content = "This is an introductory lesson on $subject. Here we cover the fundamental concepts and basic definitions that form the foundation of the topic. Understanding these basics is crucial for mastering more complex theories."
        ),
        Lesson(
            title = "Core Concepts",
            content = "In this section, we dive deeper into the core mechanisms of $subject. We explore the relationships between different variables and how they interact in real-world scenarios. Pay attention to the key terms highlighted in your textbooks."
        ),
        Lesson(
            title = "Practical Applications",
            content = "Theory is nothing without practice. This module covers practical examples and case studies related to $subject. We analyze past questions and show step-by-step methods to arrive at the correct solutions."
        )
    )
}