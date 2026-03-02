package com.example.blink.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DashboardViewModel : ViewModel() {

    var username by mutableStateOf("User")
        private set

    init {
        fetchUserName()
    }

    private fun fetchUserName() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId != null) {
            // Try to fetch from Firestore (assuming you have a "users" collection)
            FirebaseFirestore.getInstance().collection("users").document(userId)
                .get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        // Use the "username" field, or "name", or fallback to email
                        val name = document.getString("username")
                            ?: document.getString("name")
                            ?: FirebaseAuth.getInstance().currentUser?.displayName

                        username = name ?: "User"
                    } else {
                        // Fallback to Auth Profile if no Firestore doc
                        username = FirebaseAuth.getInstance().currentUser?.displayName ?: "User"
                    }
                }
                .addOnFailureListener {
                    // Fallback on error
                    username = FirebaseAuth.getInstance().currentUser?.displayName ?: "User"
                }
        } else {
            username = "Guest"
        }
    }
}