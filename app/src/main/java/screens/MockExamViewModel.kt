package com.example.blink.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blink.repository.MockExamRepository
import com.example.blink.screens.MockExamState
import com.example.blink.screens.MockQuestion
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MockExamViewModel : ViewModel() {

    private val _state = mutableStateOf(MockExamState())
    val state: androidx.compose.runtime.State<MockExamState> = _state

    private var timerJob: Job? = null

    fun startExam(subjects: List<String>) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val questions = MockExamRepository.getQuestionsForSubjects(subjects)

            // Calculate time: e.g., 1 minute per question
            val totalTime = questions.size * 60L

            _state.value = _state.value.copy(
                isLoading = false,
                questions = questions,
                timeRemainingInSeconds = totalTime
            )

            startTimer()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_state.value.timeRemainingInSeconds > 0 && isActive) {
                delay(1000)
                _state.value = _state.value.copy(
                    timeRemainingInSeconds = _state.value.timeRemainingInSeconds - 1
                )
            }
            if (_state.value.timeRemainingInSeconds <= 0) {
                finishExam()
            }
        }
    }

    fun selectAnswer(optionIndex: Int) {
        val currentQuestion = _state.value.questions.getOrNull(_state.value.currentQuestionIndex) ?: return
        val newAnswers = _state.value.selectedAnswers.toMutableMap()
        newAnswers[currentQuestion.id] = optionIndex
        _state.value = _state.value.copy(selectedAnswers = newAnswers)
    }

    fun nextQuestion() {
        if (_state.value.currentQuestionIndex < _state.value.questions.size - 1) {
            _state.value = _state.value.copy(currentQuestionIndex = _state.value.currentQuestionIndex + 1)
        }
    }

    fun previousQuestion() {
        if (_state.value.currentQuestionIndex > 0) {
            _state.value = _state.value.copy(currentQuestionIndex = _state.value.currentQuestionIndex - 1)
        }
    }

    fun finishExam() {
        timerJob?.cancel()
        _state.value = _state.value.copy(isFinished = true)
    }

    fun calculateScore(): Int {
        var score = 0
        _state.value.questions.forEach { question ->
            val userAnswer = _state.value.selectedAnswers[question.id]
            if (userAnswer == question.correctAnswerIndex) {
                score++
            }
        }
        return score
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}