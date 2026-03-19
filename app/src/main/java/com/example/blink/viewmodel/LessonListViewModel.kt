package com.example.blink.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blink.data.Lesson
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LessonListViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _lessons = MutableStateFlow<List<Lesson>>(emptyList())
    val lessons = _lessons.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    fun loadLessons(subjectName: String) {
        viewModelScope.launch {
            val query = db.collection("lessons")
                .whereEqualTo("subject", subjectName)
                .orderBy("createdAt", Query.Direction.DESCENDING)

            query.addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val lessonsList = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Lesson::class.java)?.copy(id = doc.id)
                    }
                    _lessons.value = lessonsList
                    _isLoading.value = false
                }
            }
        }
    }
}