//package com.example.blink.viewmodel
//
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.setValue
//import androidx.lifecycle.ViewModel
//import com.example.blink.screens.StudyData
//import com.example.blink.screens.StudyTopic
//
//class StudyViewModel : ViewModel() {
//
//    var topics by mutableStateOf<List<StudyTopic>>(emptyList())
//        private set
//
//    var currentTopic by mutableStateOf<StudyTopic?>(null)
//        private set
//
//    // Stores the index of the selected answer for each question. -1 means unanswered.
//    var userAnswers by mutableStateOf<List<Int>>(emptyList())
//        private set
//
//    var quizScore by mutableStateOf(-1) // -1 means not taken yet
//        private set
//
//    fun loadTopics(subjectName: String) {
//        topics = StudyData.getTopics(subjectName)
//    }
//
//    fun loadTopic(subjectName: String, topicId: Int) {
//        // Fetch the specific topic
//        val list = StudyData.getTopics(subjectName)
//        currentTopic = list.find { it.id == topicId }
//
//        // Dynamically size the answers list based on the actual number of questions
//        // This prevents crashes if you later change quizzes to have 10 questions
//        userAnswers = List(currentTopic?.quizQuestions?.size ?: 0) { -1 }
//
//        quizScore = -1
//    }
//
//    fun setAnswer(questionIndex: Int, answerIndex: Int) {
//        // Safety check to ensure we don't crash on index out of bounds
//        if (questionIndex in userAnswers.indices) {
//            val current = userAnswers.toMutableList()
//            current[questionIndex] = answerIndex
//            userAnswers = current
//        }
//    }
//
//    fun submitQuiz(): Boolean {
//        if (currentTopic == null) return false
//
//        var score = 0
//        currentTopic?.quizQuestions?.forEachIndexed { index, question ->
//            if (userAnswers.getOrNull(index) == question.correctAnswerIndex) {
//                score++
//            }
//        }
//        quizScore = score
//
//        // Calculate pass/fail dynamically (e.g., Pass if 60% or higher)
//        val totalQuestions = currentTopic?.quizQuestions?.size ?: 1
//        val passingScore = (totalQuestions * 0.6).toInt() // 60% threshold
//
//        return score >= passingScore
//    }
//
//    fun resetQuiz() {
//        userAnswers = List(currentTopic?.quizQuestions?.size ?: 0) { -1 }
//        quizScore = -1
//    }
//}