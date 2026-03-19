package com.example.blink.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.StudyViewModel

@Composable
fun LessonStudyScreen(
    lessonId: String,
    onBackClick: () -> Unit,
    onStartQuiz: () -> Unit
) {
    // Get the ViewModel
    val viewModel: StudyViewModel = viewModel()

    // Collect the list of lessons from the ViewModel
    val lessons by viewModel.lessons.collectAsState()

    // Find the specific lesson by ID from the list
    val lesson = remember(lessons, lessonId) {
        lessons.find { it.id == lessonId }
    }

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
            Text(
                text = lesson?.title ?: "Loading...",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White
            )
        }

        // Content
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = lesson?.content ?: "No content available.",
                fontFamily = Poppins,
                fontSize = 16.sp,
                color = Zinc300,
                lineHeight = 28.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Bottom Action
        Column(modifier = Modifier.padding(24.dp)) {
            Button(
                onClick = onStartQuiz,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                // Check if quiz exists before enabling
                enabled = lesson?.quiz?.isNotEmpty() == true
            ) {
                Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Take Quiz",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}