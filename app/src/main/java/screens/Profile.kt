package com.example.blink.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileViewModel : ViewModel() {

    var username by mutableStateOf("User")
        private set

    var userEmail by mutableStateOf("No email available")
        private set

    init {
        fetchUserData()
    }

    private fun fetchUserData() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val userId = currentUser?.uid

        if (userId != null) {
            // 1. Try to fetch from Firestore (same logic as Dashboard)
            FirebaseFirestore.getInstance().collection("users").document(userId)
                .get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        // Use the "username" field, or "name", or fallback to Auth
                        val name = document.getString("username")
                            ?: document.getString("name")
                            ?: currentUser.displayName

                        // Get email from Firestore or Auth
                        val email = document.getString("email")
                            ?: currentUser.email

                        username = name ?: "User"
                        userEmail = email ?: "No email available"
                    } else {
                        // Fallback to Auth Profile if no Firestore doc
                        username = currentUser.displayName ?: "User"
                        userEmail = currentUser.email ?: "No email available"
                    }
                }
                .addOnFailureListener {
                    // Fallback on error
                    username = currentUser.displayName ?: "User"
                    userEmail = currentUser.email ?: "No email available"
                }
        } else {
            username = "Guest"
            userEmail = "No email available"
        }
    }
}