package com.example.blink.data

data class MockExam(
    val id: String = "",
    val title: String = "",
    val duration: String = "",
    val subject: String = "",
    val status: String = "",
    val questions: List<Question> = emptyList()
)

data class Question(
    val id: Double = 0.0,
    val text: String = "",
    val answers: List<Answer> = emptyList(),
    val subject: String = "" // <--- ADDED THIS
)

data class Answer(
    val id: Double = 0.0,
    val text: String = "",
    val correct: Boolean = false
)