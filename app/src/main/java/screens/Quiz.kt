package com.example.blink.screens

import GlassCard
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.MockExamViewModel

// Data class for a Subject
data class SubjectItem(
    val name: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun QuizScreen(
    onSubjectSelected: (String) -> Unit,
    onMockExamSelected: () -> Unit
) {
    // List of 20 Subjects
    val subjects = listOf(
        SubjectItem("Mathematics", Icons.Filled.Calculate, Red500),
        SubjectItem("English", Icons.Filled.MenuBook, Orange500),
        SubjectItem("Physics", Icons.Filled.Science, Yellow500),
        SubjectItem("Chemistry", Icons.Filled.Biotech, Green500),
        SubjectItem("Biology", Icons.Filled.Grass, Color(0xFF009688)),
        SubjectItem("Economics", Icons.Filled.TrendingUp, Color(0xFF2196F3)),
        SubjectItem("Geography", Icons.Filled.Public, Color(0xFF673AB7)),
        SubjectItem("Literature", Icons.Filled.AutoStories, Color(0xFFE91E63)),
        SubjectItem("Government", Icons.Filled.AccountBalance, Color(0xFF795548)),
        SubjectItem("Commerce", Icons.Filled.Store, Color(0xFF607D8B)),
        SubjectItem("Accounting", Icons.Filled.AttachMoney, Color(0xFF4CAF50)),
        SubjectItem("Civic Ed", Icons.Filled.School, Color(0xFFFF5722)),
        SubjectItem("Computer", Icons.Filled.Computer, Color(0xFF00BCD4)),
        SubjectItem("Agric Sci", Icons.Filled.Agriculture, Color(0xFF8BC34A)),
        SubjectItem("History", Icons.Filled.HistoryEdu, Color(0xFF9C27B0)),
        SubjectItem("CRS", Icons.Filled.Church, Color(0xFFFFEB3B)),
        SubjectItem("IRS", Icons.Filled.Mosque, Color(0xFFF44336)),
        SubjectItem("French", Icons.Filled.Language, Color(0xFF3F51B5)),
        SubjectItem("Further Math", Icons.Filled.Functions, Color(0xFFFF9800)),
        SubjectItem("Yoruba", Icons.Filled.RecordVoiceOver, Color(0xFF009688))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
            .padding(24.dp)
    ) {
        // Header
        Text(
            text = "Practice Arena",
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = Color.White
        )
        Text(
            text = "Select a subject or start a mock exam",
            fontFamily = Poppins,
            fontSize = 14.sp,
            color = Zinc500
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Mock Exam Card
        MockExamCard(onClick = onMockExamSelected)

        Spacer(modifier = Modifier.height(28.dp))

        // Subjects Header
        Text(
            text = "Select Subject",
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Subjects Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(subjects) { subject ->
                SubjectCard(
                    subject = subject,
                    onClick = { onSubjectSelected(subject.name) }
                )
            }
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
                .background(
                    Brush.linearGradient(
                        colors = listOf(Red500, Orange500)
                    )
                )
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Mock Exam",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Color.White
                )
                Text(
                    text = "Test yourself with real past questions",
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            // Decorative Icon
            Icon(
                imageVector = Icons.Filled.Quiz,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.1f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(100.dp)
                    .offset(x = 16.dp, y = 16.dp)
            )
        }
    }
}

@Composable
fun SubjectCard(subject: SubjectItem, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(subject.color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    subject.icon,
                    contentDescription = null,
                    tint = subject.color,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = subject.name,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = Color.White
            )

            Text(
                text = "10 Questions",
                fontFamily = Poppins,
                fontSize = 11.sp,
                color = Zinc500
            )
        }
    }
}