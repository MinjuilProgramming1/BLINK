package com.example.blink.repository

import com.example.blink.data.Flashcard
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

object FlashcardRepository {

    private val db = FirebaseFirestore.getInstance()

    fun getFlashcards(): Flow<List<Flashcard>> = callbackFlow {
        val subscription = db.collection("flashcards")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val cardsList = snapshot?.documents?.mapNotNull { doc ->
                    val card = doc.toObject<Flashcard>()
                    card?.copy(id = doc.id)
                } ?: emptyList()

                trySend(cardsList).isSuccess
            }
        awaitClose { subscription.remove() }
    }
}
