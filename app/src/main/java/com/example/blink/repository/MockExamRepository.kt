package com.example.blink.repository

import com.example.blink.data.MockExam
import com.example.blink.data.SubjectItem
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject // <--- THIS WAS MISSING
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

object MockExamRepository {

    private val db = FirebaseFirestore.getInstance()

    // 1. Fetch Subjects (Real-time)
    fun getSubjects(): Flow<List<SubjectItem>> = callbackFlow {
        val subscription = db.collection("subjects")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val subjectsList = snapshot?.documents?.mapNotNull { doc ->
                    val name = doc.getString("name")
                    if (name != null) {
                        SubjectItem(
                            name = name,
                            icon = getIconForSubject(name),
                            color = getColorForSubject(name)
                        )
                    } else null
                } ?: emptyList()

                trySend(subjectsList).isSuccess
            }
        awaitClose { subscription.remove() }
    }

    // 2. Fetch Exams (Real-time)
    fun getExams(): Flow<List<MockExam>> = callbackFlow {
        val subscription = db.collection("exams")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val examsList = snapshot?.documents?.mapNotNull { doc ->
                    // The import above fixes the issue here
                    val exam = doc.toObject<MockExam>()
                    exam?.copy(id = doc.id)
                } ?: emptyList()

                trySend(examsList).isSuccess
            }
        awaitClose { subscription.remove() }
    }

    // --- Helper functions ---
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

    private fun getIconForSubject(name: String): androidx.compose.ui.graphics.vector.ImageVector {
        return when (name.lowercase()) {
            "mathematics" -> Icons.Default.Calculate
            "english" -> Icons.Default.MenuBook
            "physics" -> Icons.Default.Science
            "chemistry" -> Icons.Default.Biotech
            "biology" -> Icons.Default.Eco
            else -> Icons.Default.School
        }
    }
}