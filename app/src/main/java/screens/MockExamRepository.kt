package com.example.blink.repository

import com.example.blink.screens.MockQuestion
import kotlin.random.Random

object MockExamRepository {

    // Simulates fetching questions from a database
    suspend fun getQuestionsForSubjects(subjects: List<String>): List<MockQuestion> {
        // Simulate network delay
        kotlinx.coroutines.delay(1000)

        val questions = mutableListOf<MockQuestion>()
        var idCounter = 0

        subjects.forEach { subject ->
            // Generate 5 questions per subject for the mock
            (1..5).forEach { qNum ->
                questions.add(
                    MockQuestion(
                        id = "q_${idCounter++}",
                        subject = subject,
                        questionText = "$subject Question $qNum: What is the correct answer?",
                        options = listOf("Option A", "Option B", "Option C", "Option D"),
                        correctAnswerIndex = Random.nextInt(0, 4) // Random correct answer for demo
                    )
                )
            }
        }

        // Shuffle questions so subjects are mixed
        return questions.shuffled()
    }
}