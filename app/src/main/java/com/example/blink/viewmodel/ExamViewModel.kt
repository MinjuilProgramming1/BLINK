//package com.example.blink.viewmodel
//
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.example.blink.data.Exam
//import com.example.blink.data.Subject
//import com.example.blink.repository.MockExamRepository
//import kotlinx.coroutines.flow.SharingStarted
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.stateIn
//
//class ExamViewModel : ViewModel() {
//
//    // Expose subjects as StateFlow to the UI
//    val subjects: StateFlow<List<Subject>> = MockExamRepository.getSubjects()
//        .stateIn(viewModelScope, SharingStarted.Companion.Lazily, emptyList())
//
//    // Expose exams as StateFlow to the UI
//    val exams: StateFlow<List<Exam>> = MockExamRepository.getExams()
//        .stateIn(viewModelScope, SharingStarted.Companion.Lazily, emptyList())
//}