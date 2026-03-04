package com.example.blink.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore

data class SubjectMetaData(
    val name: String,
    val count: Int
)

class SubjectSelectionViewModel : ViewModel() {

    var subjectCounts by mutableStateOf<Map<String, Int>>(emptyMap())
        private set

    init {
        fetchSubjectCounts()
    }

    private fun fetchSubjectCounts() {
        FirebaseFirestore.getInstance().collection("subjects")
            .addSnapshotListener { snapshot, e ->
                if (e != null || snapshot == null) return@addSnapshotListener

                val map = mutableMapOf<String, Int>()
                for (doc in snapshot) {
                    val name = doc.id // Assuming document ID is the subject name (e.g., "Mathematics")
                    val count = doc.getLong("questionCount")?.toInt() ?: 0
                    map[name] = count
                }
                subjectCounts = map
            }
    }
}