package com.example.blink.data // FIXED: Moved from .screens to .data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

// Data class for a single question (used in Mock Exams)
data class MockQuestion(
    val id: Long,
    val questionText: String,
    val options: List<String>,
    val correctAnswerIndex: Int, // Needed for scoring
    val subject: String
)

// Data class for the entire exam state
data class MockExamState(
    val isLoading: Boolean = true,
    val questions: List<MockQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedAnswers: Map<Long, Int> = emptyMap(),
    val timeRemainingInSeconds: Long = 0L,
    val isFinished: Boolean = false
)

// Data class for the subject list (used in SubjectSelectionScreen)
// Note: You also have a 'Subject' class. Ensure you use the correct one in your UI.
data class SubjectItem(
    val name: String,
    val icon: ImageVector,
    val color: Color
)