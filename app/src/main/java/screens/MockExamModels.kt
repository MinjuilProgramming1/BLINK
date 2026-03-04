package com.example.blink.screens

data class MockQuestion(
    val id: String,
    val subject: String,
    val questionText: String,
    val options: List<String>,
    val correctAnswerIndex: Int
)

data class MockExamState(
    val isLoading: Boolean = true,
    val questions: List<MockQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedAnswers: Map<String, Int> = mapOf(), // QuestionID -> OptionIndex
    val timeRemainingInSeconds: Long = 0L,
    val isFinished: Boolean = false
)