package com.example.blink.repository

import com.example.blink.data.Lesson
import com.example.blink.data.Flashcard
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

// Changed from 'class' to 'object' so it can be accessed statically
object StudyRepository {
    private val db = FirebaseFirestore.getInstance()

    // --- LESSONS ---
    // Renamed to match what ViewModel expects, or keep as is and update VM
    fun getLessons(): Flow<List<Lesson>> = callbackFlow {
        val query = db.collection("lessons")
            .orderBy("createdAt", Query.Direction.DESCENDING)

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) { close(error); return@addSnapshotListener }
            if (snapshot != null) {
                val lessons = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Lesson::class.java)?.copy(id = doc.id)
                }
                trySend(lessons)
            }
        }
        awaitClose { listener.remove() }
    }

    // Specific query for subject (Efficient)
    fun getLessonsForSubject(subjectName: String): Flow<List<Lesson>> = callbackFlow {
        val query = db.collection("lessons")
            .whereEqualTo("subject", subjectName)
            .orderBy("createdAt", Query.Direction.DESCENDING)

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) { close(error); return@addSnapshotListener }
            if (snapshot != null) {
                val lessons = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Lesson::class.java)?.copy(id = doc.id)
                }
                trySend(lessons)
            }
        }
        awaitClose { listener.remove() }
    }

    // Fetch a single lesson by ID
    suspend fun getLessonById(lessonId: String): Lesson? {
        return try {
            val doc = db.collection("lessons").document(lessonId).get().await()
            doc.toObject(Lesson::class.java)?.copy(id = doc.id)
        } catch (e: Exception) {
            null
        }
    }

    // --- FLASHCARDS ---
    fun getFlashcardsForSubject(subjectName: String): Flow<List<Flashcard>> = callbackFlow {
        val query = db.collection("flashcards")
            .whereEqualTo("subject", subjectName)
            .orderBy("createdAt", Query.Direction.DESCENDING)

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) { close(error); return@addSnapshotListener }
            if (snapshot != null) {
                val cards = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Flashcard::class.java)?.copy(id = doc.id)
                }
                trySend(cards)
            }
        }
        awaitClose { listener.remove() }
    }
}