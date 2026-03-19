package com.example.blink.data

import com.google.firebase.Timestamp
import java.util.Date

data class Lesson(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val subject: String = "",
    val quiz: List<StudyQuestion> = emptyList(),
    val createdAt: Date? = null
)

data class StudyQuestion(
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctAnswer: Int = 0 // Index of the correct answer (0-3)
)