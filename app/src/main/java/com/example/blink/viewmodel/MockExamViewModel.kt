package com.example.blink.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blink.data.MockExam
import com.example.blink.repository.MockExamRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ExamViewModel : ViewModel() {

    val exams: StateFlow<List<MockExam>> = MockExamRepository.getExams()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}