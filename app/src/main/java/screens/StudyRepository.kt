//package com.example.blink.repository
//
//import com.example.blink.data.Lesson
//import com.google.firebase.firestore.FirebaseFirestore
//import com.google.firebase.firestore.ktx.toObject
//import kotlinx.coroutines.channels.awaitClose
//import kotlinx.coroutines.flow.Flow
//import kotlinx.coroutines.flow.callbackFlow
//
//object StudyRepository {
//
//    private val db = FirebaseFirestore.getInstance()
//
//    fun getLessons(): Flow<List<Lesson>> = callbackFlow {
//        val subscription = db.collection("lessons")
//            // Optional: Order by creation date if you have that field
//            // .orderBy("createdAt", Query.Direction.DESCENDING)
//            .addSnapshotListener { snapshot, error ->
//                if (error != null) {
//                    close(error)
//                    return@addSnapshotListener
//                }
//
//                val lessonsList = snapshot?.documents?.mapNotNull { doc ->
//                    val lesson = doc.toObject<Lesson>()
//                    lesson?.copy(id = doc.id)
//                } ?: emptyList()
//
//                trySend(lessonsList).isSuccess
//            }
//        awaitClose { subscription.remove() }
//    }
//}