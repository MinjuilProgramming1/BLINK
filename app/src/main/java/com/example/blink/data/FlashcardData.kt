//package com.example.blink.data
//
//object FlashcardDataProvider {
//    fun getFlashcardsForSubject(subjectName: String): List<Flashcard> {
//        return when (subjectName) {
//            "Mathematics" -> listOf(
//                Flashcard(id = "1", question = "What is the derivative of sin(x)?", answer = "cos(x)"),
//                Flashcard(id = "2", question = "What is the Pythagorean theorem?", answer = "a² + b² = c²")
//            )
//            "Physics" -> listOf(
//                Flashcard(id = "1", question = "What is Newton's First Law?", answer = "An object in motion stays in motion."),
//                Flashcard(id = "2", question = "Formula for Kinetic Energy?", answer = "KE = 1/2 mv²")
//            )
//            "Biology" -> listOf(
//                Flashcard(id = "1", question = "Powerhouse of the cell?", answer = "Mitochondria")
//            )
//            else -> listOf(
//                Flashcard(id = "1", question = "Sample Question for $subjectName", answer = "Sample Answer")
//            )
//        }
//    }
//}