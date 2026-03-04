package com.example.blink.viewmodel

data class QuestionModel(
    val id: String = "",
    val questionText: String = "",
    val options: List<String> = emptyList(),
    val correctAnswerIndex: Int = 0
)