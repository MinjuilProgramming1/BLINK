package com.example.blink.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class StudyProgressViewModel : ViewModel() {
    // Stores IDs of completed lessons
    private val _completedLessons = MutableStateFlow<Set<String>>(emptySet())
    val completedLessons = _completedLessons.asStateFlow()

    fun markLessonCompleted(lessonId: String) {
        _completedLessons.value = _completedLessons.value + lessonId
    }
}