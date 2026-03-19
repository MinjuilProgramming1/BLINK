package com.example.blink.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blink.data.Lesson
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class LessonDetailViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _lesson = MutableStateFlow<Lesson?>(null)
    val lesson = _lesson.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    fun loadLesson(lessonId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val doc = db.collection("lessons").document(lessonId).get().await()
            _lesson.value = doc.toObject(Lesson::class.java)?.copy(id = doc.id)
            _isLoading.value = false
        }
    }
}