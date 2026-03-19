package com.example.blink.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blink.data.Lesson
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.StudyViewModel

@Composable
fun LessonListScreen(
    subjectName: String,
    viewModel: StudyViewModel,
    onBackClick: () -> Unit,
    onLessonClick: (Lesson) -> Unit
) {
    val allLessons = viewModel.lessons.collectAsState().value

    // Filter lessons by subject
    val lessons = remember(allLessons, subjectName) {
        allLessons.filter { it.subject.equals(subjectName, ignoreCase = true) }
    }

    val silverGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF757575), Color(0xFFBDBDBD), Color(0xFF757575))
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
                imageVector = Icons.Rounded.ArrowBackIos,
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
                    fontSize = 24.sp,
                    color = Color.White
                )
                Text(
                    text = "${lessons.size} Lessons Available",
                    fontFamily = Poppins,
                    fontSize = 14.sp,
                    color = Zinc500
                )
            }
        }

        // List
        if (lessons.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = Zinc700,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("No Lessons Found", fontFamily = Poppins, color = Zinc500, fontSize = 16.sp)
                    Text("Check back later for $subjectName", fontFamily = Poppins, color = Zinc700, fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(lessons) { lesson ->
                    LessonCard(lesson = lesson, onClick = { onLessonClick(lesson) })
                }
            }
        }
    }
}

@Composable
fun LessonCard(lesson: Lesson, onClick: () -> Unit) {
    val silverGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF757575), Color(0xFFBDBDBD), Color(0xFF757575))
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, silverGradient, RoundedCornerShape(20.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(Zinc900),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF34D399))),
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Article,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lesson.title,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 18.sp
                    )

                    Spacer(Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Quiz indicator
                        if (lesson.quiz.isNotEmpty()) {
                            Text(
                                text = "${lesson.quiz.size} Quiz Questions",
                                fontFamily = Poppins,
                                color = Color(0xFF10B981),
                                fontSize = 12.sp
                            )
                        } else {
                            Text(
                                text = "Read Only",
                                fontFamily = Poppins,
                                color = Zinc500,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Zinc600
                )
            }
        }
    }
}