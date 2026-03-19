package com.example.blink.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DashboardViewModel : ViewModel(), DefaultLifecycleObserver {

    var username by mutableStateOf("User")
        private set

    // ADDED: Email State
    var email by mutableStateOf("")
        private set

    // ADDED: Photo URL State
    var photoUrl by mutableStateOf<String?>(null)
        private set

    // Stats State
    var currentStreak by mutableStateOf(0)
        private set

    var studyTimeMinutes by mutableStateOf(0)
        private set

    var dailyGoalMinutes by mutableStateOf(60) // Default 1 hour
        private set

    var correctAnswers by mutableStateOf(0)
        private set
    var totalAnswers by mutableStateOf(0)
        private set
    var recentTestName by mutableStateOf("No recent test")
        private set
    var recentTestScore by mutableStateOf(0.0f)
        private set

    // Flag to ensure data is loaded before timer starts
    private var isDataLoaded by mutableStateOf(false)

    private var timerJob: Job? = null
    private val dateFormatter = SimpleDateFormat("yyyyMMdd", Locale.getDefault())

    // --- FIX: AUTH STATE LISTENER ---
    private val auth = FirebaseAuth.getInstance()

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        if (user != null) {
            // User is logged in (or just logged in), fetch data immediately
            fetchUserName()
            fetchAndCalculateStats()
        } else {
            // User logged out, reset state
            resetLocalData()
        }
    }

    init {
        // Register this ViewModel as an observer of the Application Process Lifecycle
        ProcessLifecycleOwner.Companion.get().lifecycle.addObserver(this)

        // Register Auth Listener to detect login changes
        auth.addAuthStateListener(authStateListener)

        scheduleMidnightReset()
    }

    // --- Lifecycle Events ---

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        // App came to foreground: Start counting time
        if (isDataLoaded) {
            startTimer()
        }
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        // App went to background: Stop counting time
        stopTimer()
    }

    override fun onCleared() {
        super.onCleared()
        // Safety save in case the app is killed
        saveTimeToFirestore(studyTimeMinutes)

        // Remove observers
        ProcessLifecycleOwner.Companion.get().lifecycle.removeObserver(this)
        auth.removeAuthStateListener(authStateListener)
    }

    // --- Timer Logic ---

    private fun startTimer() {
        // Cancel any existing job to prevent duplicates
        timerJob?.cancel()

        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(60_000) // Wait for 1 minute

                // Use the state variable directly, NOT a local copy.
                // This ensures if a Reset happens elsewhere, this timer sees the 0 value.
                studyTimeMinutes++

                // OPTIMIZATION: Save every 5 minutes to reduce Firestore costs
                if (studyTimeMinutes % 5 == 0) {
                    saveTimeToFirestore(studyTimeMinutes)
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
        // Save immediately when pausing to ensure data isn't lost
        saveTimeToFirestore(studyTimeMinutes)
    }

    private fun resetLocalData() {
        username = "Guest"
        email = ""
        photoUrl = null
        currentStreak = 0
        studyTimeMinutes = 0
        correctAnswers = 0
        totalAnswers = 0
        recentTestName = "No recent test"
        recentTestScore = 0.0f
        isDataLoaded = false
    }

    // --- Data Fetching ---

    private fun fetchUserName() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            FirebaseFirestore.getInstance().collection("users").document(userId)
                .get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val name = document.getString("username")
                            ?: document.getString("name")
                            ?: auth.currentUser?.displayName
                        username = name ?: "User"

                        // ADDED: Fetch email and photoUrl
                        email = document.getString("email") ?: auth.currentUser?.email ?: ""
                        photoUrl = document.getString("photoUrl")
                    } else {
                        username = auth.currentUser?.displayName ?: "User"
                        email = auth.currentUser?.email ?: ""
                    }
                }
                .addOnFailureListener {
                    username = auth.currentUser?.displayName ?: "User"
                    email = auth.currentUser?.email ?: ""
                }
        } else {
            username = "Guest"
            email = ""
        }
    }

    // ADDED: Function to update profile locally for instant UI refresh
    fun updateLocalUserProfile(newName: String, newEmail: String, newPhotoUrl: String?) {
        username = newName
        email = newEmail
        if (newPhotoUrl != null) {
            photoUrl = newPhotoUrl
        }
    }

    private fun fetchAndCalculateStats() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            // No user logged in, do not start timer automatically
            return
        }

        val userRef = FirebaseFirestore.getInstance().collection("users").document(userId)

        userRef.get().addOnSuccessListener { document ->
            if (document != null && document.exists()) {

                // --- Streak Logic ---
                val lastLoginTimestamp = document.getLong("lastLoginTimestamp") ?: 0L
                val savedStreak = document.getLong("currentStreak")?.toInt() ?: 0

                val calendar = Calendar.getInstance()
                val today = calendar.get(Calendar.DAY_OF_YEAR)

                calendar.timeInMillis = lastLoginTimestamp
                val lastLoginDay = calendar.get(Calendar.DAY_OF_YEAR)

                val newStreak = when {
                    lastLoginTimestamp == 0L -> 1
                    lastLoginDay == today -> savedStreak
                    lastLoginDay == today - 1 -> savedStreak + 1
                    else -> 1
                }
                currentStreak = newStreak

                if (lastLoginDay != today) {
                    userRef.update(
                        "currentStreak", newStreak,
                        "lastLoginTimestamp", System.currentTimeMillis()
                    )
                }

                // --- Time Today Logic ---
                val lastSessionDate = document.getString("lastSessionDate")
                val currentDate = dateFormatter.format(Date())

                val savedTimeToday = if (lastSessionDate == currentDate) {
                    document.getLong("timeTodayMinutes")?.toInt() ?: 0
                } else {
                    0
                }
                studyTimeMinutes = savedTimeToday

                if (lastSessionDate != currentDate) {
                    userRef.update("timeTodayMinutes", 0, "lastSessionDate", currentDate)
                }

                // --- Daily Goal ---
                dailyGoalMinutes = document.getLong("dailyGoalMinutes")?.toInt() ?: 60

                // --- Other Stats ---
                correctAnswers = document.getLong("correctAnswers")?.toInt() ?: 0
                totalAnswers = document.getLong("totalAnswers")?.toInt() ?: 0
                recentTestName = document.getString("recentTestName") ?: "No recent test"
                recentTestScore = document.getDouble("recentTestScore")?.toFloat() ?: 0.0f

                // Mark data as loaded
                isDataLoaded = true

                // If app is currently in foreground, start timer now
                if (ProcessLifecycleOwner.Companion.get().lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    startTimer()
                }
            }
        }
    }

    fun setDailyGoal(minutes: Int) {
        dailyGoalMinutes = minutes

        val userId = auth.currentUser?.uid ?: return
        val userRef = FirebaseFirestore.getInstance().collection("users").document(userId)
        userRef.update("dailyGoalMinutes", minutes)
    }

    private fun saveTimeToFirestore(todayMinutes: Int) {
        val userId = auth.currentUser?.uid ?: return
        val userRef = FirebaseFirestore.getInstance().collection("users").document(userId)
        val currentDate = dateFormatter.format(Date())

        userRef.update(
            "timeTodayMinutes", todayMinutes,
            "lastSessionDate", currentDate
        )
    }

    fun getAccuracyPercent(): Int {
        if (totalAnswers == 0) return 0
        return ((correctAnswers.toFloat() / totalAnswers) * 100).toInt()
    }

    fun getFormattedTime(totalMinutes: Int): String {
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
    }

    fun getGoalProgressPercent(): Float {
        return if (dailyGoalMinutes == 0) 0f else studyTimeMinutes.toFloat() / dailyGoalMinutes
    }

    // --- Reset Stats ---
    private fun resetStats() {
        studyTimeMinutes = 0
        currentStreak = 0
        correctAnswers = 0
        totalAnswers = 0
        recentTestName = "No recent test"
        recentTestScore = 0.0f

        val userId = auth.currentUser?.uid ?: return
        val userRef = FirebaseFirestore.getInstance().collection("users").document(userId)
        userRef.update(
            mapOf(
                "currentStreak" to 0,
                "timeTodayMinutes" to 0,
                "correctAnswers" to 0,
                "totalAnswers" to 0,
                "recentTestName" to "No recent test",
                "recentTestScore" to 0.0f,
                "lastSessionDate" to dateFormatter.format(Date())
            )
        )
    }

    // --- Schedule Reset at Midnight ---
    private fun scheduleMidnightReset() {
        viewModelScope.launch {
            while (isActive) {
                val now = Calendar.getInstance()
                val millisUntilMidnight = now.apply {
                    add(Calendar.DAY_OF_YEAR, 1)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis - System.currentTimeMillis()

                delay(millisUntilMidnight)
                resetStats()
            }
        }
    }
}