package com.example.blink.viewmodel

import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blink.data.Subject
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class SubjectViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _subjects = MutableStateFlow<List<Subject>>(emptyList())
    val subjects = _subjects.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    init {
        loadSubjects()
    }

    private fun loadSubjects() {
        viewModelScope.launch {
            try {
                // 1. Fetch all necessary collections in parallel
                val subjectsSnapshot = db.collection("subjects").get().await()
                val examsSnapshot = db.collection("exams").get().await()
                val lessonsSnapshot = db.collection("lessons").get().await()
                val flashcardsSnapshot = db.collection("flashcards").get().await()

                // 2. Helper function to count documents based on the "subject" field
                fun getCount(snapshot: com.google.firebase.firestore.QuerySnapshot): Map<String, Int> {
                    return snapshot.documents.mapNotNull { doc ->
                        doc.getString("subject") // CORRECT: Using "subject" for all 3 collections
                    }.groupingBy { it }.eachCount()
                }

                // 3. Calculate counts
                val examCounts = getCount(examsSnapshot)
                val lessonCounts = getCount(lessonsSnapshot)
                val flashcardCounts = getCount(flashcardsSnapshot)

                // 4. Build the Subject list
                val rawList = subjectsSnapshot.documents.mapNotNull { doc ->
                    val name = doc.getString("name") ?: return@mapNotNull null

                    Subject(
                        name = name,
                        icon = getIconForSubject(name),
                        color = getColorForSubject(name),
                        examCount = examCounts[name] ?: 0,
                        topicCount = lessonCounts[name] ?: 0,       // Lessons map to Topics
                        flashcardCount = flashcardCounts[name] ?: 0
                    )
                }

                // 5. Sorting Logic
                val sortedList = rawList.sortedBy { subject ->
                    when (subject.name) {
                        "Mathematics" -> 0
                        "English" -> 1
                        else -> 99
                    }
                }

                _subjects.value = sortedList
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun getColorForSubject(name: String): Color {
        return when (name.lowercase()) {
            "mathematics" -> Color(0xFF4CAF50)
            "english" -> Color(0xFF2196F3)
            "physics" -> Color(0xFFFF9800)
            "chemistry" -> Color(0xFFE91E63)
            "biology" -> Color(0xFF00BCD4)
            else -> Color(0xFF9E9E9E)
        }
    }

    private fun getIconForSubject(name: String): ImageVector {
        return when (name.lowercase()) {
            "mathematics" -> androidx.compose.material.icons.Icons.Default.Calculate
            "english" -> androidx.compose.material.icons.Icons.Default.MenuBook
            "physics" -> androidx.compose.material.icons.Icons.Default.Science
            "chemistry" -> androidx.compose.material.icons.Icons.Default.Biotech
            "biology" -> androidx.compose.material.icons.Icons.Default.Eco
            else -> androidx.compose.material.icons.Icons.Default.School
        }
    }
}