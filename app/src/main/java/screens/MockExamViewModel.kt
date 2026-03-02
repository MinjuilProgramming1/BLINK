package com.example.blink.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class QuestionModel(
    val id: String = "",
    val questionText: String = "",
    val options: List<String> = emptyList(),
    val correctAnswerIndex: Int = 0
)

class MockExamViewModel : ViewModel() {

    var questions by mutableStateOf<List<QuestionModel>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadMockExam() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val snapshot = FirebaseFirestore.getInstance()
                    .collection("questions") // Ensure this collection exists
                    .limit(10) // Load 10 questions for the mock
                    .get()
                    .await()

                val questionList = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(QuestionModel::class.java)?.copy(id = doc.id)
                }

                questions = questionList
                if (questions.isEmpty()) {
                    errorMessage = "No questions found in database."
                }
            } catch (e: Exception) {
                errorMessage = "Failed to load questions: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}