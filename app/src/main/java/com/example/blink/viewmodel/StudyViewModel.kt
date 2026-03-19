package com.example.blink.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blink.data.Lesson
import com.example.blink.repository.StudyRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class StudyViewModel : ViewModel() {

    // This connects to the repository function 'getLessons()'
    val lessons: StateFlow<List<Lesson>> = StudyRepository.getLessons()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun getLessonsForSubject(subjectName: String): List<Lesson> {
        return lessons.value.filter { it.subject.equals(subjectName, ignoreCase = true) }
    }
}