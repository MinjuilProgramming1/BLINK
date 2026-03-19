package com.example.blink.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blink.data.Flashcard
import com.example.blink.repository.FlashcardRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class FlashcardViewModel : ViewModel() {

    val flashcards: StateFlow<List<Flashcard>> = FlashcardRepository.getFlashcards()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun getCardsForSubject(subjectName: String): List<Flashcard> {
        return flashcards.value.filter { it.subject.equals(subjectName, ignoreCase = true) }
    }
}
