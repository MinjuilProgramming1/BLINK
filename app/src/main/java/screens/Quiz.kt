package com.example.blink.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blink.ui.theme.*

@Composable
fun QuizScreen(
    onMockExamSelected: () -> Unit,
    onFlashcardSelected: () -> Unit,
    onStudySelected: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
            .padding(24.dp)
    ) {
        // Header Section
        Text(
            text = "Practice Arena",
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = Color.White
        )
        Text(
            text = "Select an option to begin",
            fontFamily = Poppins,
            fontSize = 14.sp,
            color = Zinc500
        )

        // Cards Container - Uses weight to fill remaining space
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f), // This forces the column to fill the rest of the screen
            verticalArrangement = Arrangement.SpaceEvenly, // Distributes items evenly vertically
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MockExamCard(onClick = onMockExamSelected)
            FlashcardCard(onClick = onFlashcardSelected)
            StudyCard(onClick = onStudySelected)
        }
    }
}

@Composable
fun MockExamCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(colors = listOf(Red500, Orange500)))
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.Filled.Timer, null, tint = Color.White, modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Mock Exam", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
                Text("Test yourself with real past questions", fontFamily = Poppins, fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f))
            }
            Icon(Icons.Filled.Quiz, null, tint = Color.White.copy(alpha = 0.1f), modifier = Modifier.align(Alignment.BottomEnd).size(100.dp).offset(16.dp, 16.dp))
        }
    }
}

@Composable
fun FlashcardCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(colors = listOf(Color(0xFF3F51B5), Color(0xFF00BCD4))))
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.Filled.Flip, null, tint = Color.White, modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Flashcards", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
                Text("Reinforce memory with active recall", fontFamily = Poppins, fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f))
            }
            Icon(Icons.Filled.Style, null, tint = Color.White.copy(alpha = 0.1f), modifier = Modifier.align(Alignment.BottomEnd).size(100.dp).offset(16.dp, 16.dp))
        }
    }
}

@Composable
fun StudyCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(colors = listOf(Green500, Color(0xFF00E676))))
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.Filled.MenuBook, null, tint = Color.White, modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Study", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
                Text("Read lesson notes and theory", fontFamily = Poppins, fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f))
            }
            Icon(Icons.Filled.AutoStories, null, tint = Color.White.copy(alpha = 0.1f), modifier = Modifier.align(Alignment.BottomEnd).size(100.dp).offset(16.dp, 16.dp))
        }
    }
}