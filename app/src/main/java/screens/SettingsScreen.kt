package com.example.blink.screens

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.example.blink.MainActivity
import com.example.blink.R
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.DashboardViewModel
import com.example.blink.viewmodel.ProfileViewModel
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import kotlin.math.absoluteValue

// --- HELPER FUNCTION: Copies URI to local file for upload ---
private fun copyUriToFile(context: Context, uri: Uri): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val tempFile = File.createTempFile("upload_image", ".jpg", context.cacheDir)
        inputStream?.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }
        tempFile
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

// --- 1. EDIT PROFILE SCREEN ---

@Composable
fun EditProfileScreen(navController: NavController, dashboardViewModel: DashboardViewModel) {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val scope = rememberCoroutineScope()
    val uid = FirebaseAuth.getInstance().currentUser?.uid

    // State
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var remotePhotoUrl by remember { mutableStateOf<String?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    var isFetching by remember { mutableStateOf(true) }

    // --- PERMISSION LOGIC ---
    val permissionToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    val settingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (ContextCompat.checkSelfPermission(context, permissionToRequest) == PackageManager.PERMISSION_GRANTED) {
            imagePickerLauncher.launch("image/*")
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            imagePickerLauncher.launch("image/*")
        } else {
            if (!ActivityCompat.shouldShowRequestPermissionRationale(activity, permissionToRequest)) {
                Toast.makeText(context, "Permission blocked. Opening Settings...", Toast.LENGTH_LONG).show()
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                val uri = Uri.fromParts("package", context.packageName, null)
                intent.data = uri
                settingsLauncher.launch(intent)
            } else {
                Toast.makeText(context, "Permission Denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun checkPermissionAndLaunchGallery() {
        if (ContextCompat.checkSelfPermission(context, permissionToRequest) == PackageManager.PERMISSION_GRANTED) {
            imagePickerLauncher.launch("image/*")
        } else {
            permissionLauncher.launch(permissionToRequest)
        }
    }

    // --- SYNC DATA FROM FIRESTORE ---
    LaunchedEffect(uid) {
        if (uid != null) {
            try {
                val document = FirebaseFirestore.getInstance().collection("users").document(uid).get().await()
                if (document.exists()) {
                    name = document.getString("username") ?: document.getString("name") ?: ""
                    email = document.getString("email") ?: ""
                    remotePhotoUrl = document.getString("photoUrl")
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load data", Toast.LENGTH_SHORT).show()
            } finally {
                isFetching = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
    ) {
        SettingsHeader(
            title = "Edit Profile",
            navController = navController,
            actionText = "Save",
            onActionClick = {
                if (isLoading) return@SettingsHeader
                isLoading = true

                if (uid == null) {
                    Toast.makeText(context, "Error: User not logged in", Toast.LENGTH_SHORT).show()
                    isLoading = false
                    return@SettingsHeader
                }

                scope.launch {
                    try {
                        var newPhotoUrl: String? = null
                        if (selectedImageUri != null) {
                            val fileToUpload = copyUriToFile(context, selectedImageUri!!)

                            if (fileToUpload != null) {
                                try {
                                    val bucket = SupabaseClient.storage.from("profile_images")
                                    val bytes = fileToUpload.readBytes()

                                    bucket.upload("$uid.jpg", bytes, upsert = true)

                                    // --- FIX: CACHE BUSTING ---
                                    // Add a timestamp query parameter to force the image to reload instantly
                                    newPhotoUrl = bucket.publicUrl("$uid.jpg") + "?t=${System.currentTimeMillis()}"

                                } catch (e: Exception) {
                                    Log.e("SupabaseError", "Upload failed", e)
                                    Toast.makeText(context, "Image upload failed: ${e.message}", Toast.LENGTH_SHORT).show()
                                    isLoading = false
                                    return@launch
                                }
                            } else {
                                Toast.makeText(context, "Failed to process image", Toast.LENGTH_SHORT).show()
                                isLoading = false
                                return@launch
                            }
                        }

                        val finalPhotoUrl = newPhotoUrl ?: remotePhotoUrl

                        val userMap = hashMapOf<String, Any>(
                            "name" to name,
                            "username" to name,
                            "email" to email
                        )
                        if (finalPhotoUrl != null) userMap["photoUrl"] = finalPhotoUrl

                        FirebaseFirestore.getInstance().collection("users").document(uid)
                            .set(userMap, com.google.firebase.firestore.SetOptions.merge())
                            .await()

                        // --- INSTANT UPDATE ---
                        dashboardViewModel.updateLocalUserProfile(
                            newName = name,
                            newEmail = email,
                            newPhotoUrl = finalPhotoUrl
                        )

                        Toast.makeText(context, "Profile Updated", Toast.LENGTH_SHORT).show()
                        navController.popBackStack()

                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    } finally {
                        isLoading = false
                    }
                }
            },
            isLoading = isLoading
        )

        if (isFetching) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Orange500, strokeWidth = 3.dp, modifier = Modifier.size(40.dp))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // --- Profile Hero Section ---
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
                    val scale by infiniteTransition.animateFloat(1f, 1.15f, infiniteRepeatable(tween(1000), RepeatMode.Reverse), label = "Scale")
                    val alpha by infiniteTransition.animateFloat(0.2f, 0.05f, infiniteRepeatable(tween(1000), RepeatMode.Reverse), label = "Alpha")

                    Box(modifier = Modifier.size(170.dp).scale(scale).background(Brush.radialGradient(colors = listOf(Orange500.copy(alpha = alpha), Color.Transparent)), CircleShape))

                    Box(modifier = Modifier.size(140.dp), contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier.size(140.dp).clip(CircleShape).border(4.dp, Zinc900, CircleShape).border(2.dp, Orange500.copy(alpha = 0.5f), CircleShape).shadow(20.dp, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            val displayImage = selectedImageUri ?: remotePhotoUrl

                            if (displayImage != null) {
                                SubcomposeAsyncImage(
                                    model = displayImage,
                                    contentDescription = "Profile",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                ) {
                                    val state = painter.state
                                    if (state is AsyncImagePainter.State.Loading) {
                                        CircularProgressIndicator(color = Orange500, modifier = Modifier.size(20.dp))
                                    } else if (state is AsyncImagePainter.State.Error || state is AsyncImagePainter.State.Empty) {
                                        Box(modifier = Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Red500, Orange500))), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Person, null, tint = Color.White, modifier = Modifier.size(60.dp))
                                        }
                                    } else {
                                        SubcomposeAsyncImageContent()
                                    }
                                }
                            } else {
                                Box(modifier = Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Red500, Orange500))), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Person, null, tint = Color.White, modifier = Modifier.size(60.dp))
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.offset(6.dp, 6.dp).shadow(10.dp, CircleShape).size(46.dp).clip(CircleShape).background(Orange500).clickable {
                                checkPermissionAndLaunchGallery()
                            },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.CameraAlt, "Change Photo", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }

                // --- Input Sections ---
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    AnimatedVisibility(visible = true, enter = slideInVertically { 40 } + fadeIn(), exit = fadeOut()) {
                        SettingsCard {
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text("Personal Info", fontFamily = Poppins, color = Zinc400, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                ProfileInputField("Full Name", name, { name = it }, Icons.Outlined.Person)
                                ProfileInputField("Email", email, { email = it }, Icons.Outlined.Email, KeyboardType.Email)
                            }
                        }
                    }

                    AnimatedVisibility(visible = true, enter = slideInVertically { 60 } + fadeIn(), exit = fadeOut()) {
                        SettingsCard {
                            Row(modifier = Modifier.fillMaxWidth().clickable { navController.navigate("change_password") }.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(Zinc800), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Lock, "Lock", tint = Orange500, modifier = Modifier.size(22.dp)) }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Change Password", fontFamily = Poppins, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                                    Text("Update your security credentials", fontFamily = Poppins, color = Zinc500, fontSize = 12.sp)
                                }
                                Icon(Icons.Filled.ChevronRight, "Arrow", tint = Zinc600, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    AnimatedVisibility(visible = true, enter = slideInVertically { 80 } + fadeIn(), exit = fadeOut()) {
                        SettingsCard {
                            Column {
                                SettingsActionRow(Icons.Outlined.ExitToApp, "Sign Out", "Log out of your account", Color.White) { FirebaseAuth.getInstance().signOut(); navController.navigate("login") { popUpTo(0) { inclusive = true } } }
                                HorizontalDivider(color = Zinc800, modifier = Modifier.padding(start = 72.dp))
                                SettingsActionRow(Icons.Outlined.DeleteForever, "Delete Account", "Permanently remove your data", Red500) { Toast.makeText(context, "Account deletion requested", Toast.LENGTH_SHORT).show() }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// --- 2. CHANGE PASSWORD SCREEN ---

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ChangePasswordScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val user = FirebaseAuth.getInstance().currentUser

    var isPasswordVerified by remember { mutableStateOf(false) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var currentPassVisible by remember { mutableStateOf(false) }
    var newPassVisible by remember { mutableStateOf(false) }
    var confirmPassVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
            .padding(horizontal = 20.dp)
    ) {
        SettingsHeader(title = if (isPasswordVerified) "New Password" else "Verify Identity", navController = navController)

        Spacer(modifier = Modifier.height(24.dp))

        AnimatedContent(
            targetState = isPasswordVerified,
            transitionSpec = {
                if (targetState) {
                    slideInHorizontally { width -> width } + fadeIn() with slideOutHorizontally { width -> -width } + fadeOut()
                } else {
                    slideInHorizontally { width -> -width } + fadeIn() with slideOutHorizontally { width -> width } + fadeOut()
                }.using(SizeTransform(clip = false))
            },
            label = "PasswordStep"
        ) { targetState ->
            if (!targetState) {
                // Step 1: Verify
                Column {
                    Text("Enter your current password to continue.", fontFamily = Poppins, color = Zinc500, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(32.dp))
                    PasswordInputField(currentPassword, { currentPassword = it }, "Current Password", currentPassVisible) { currentPassVisible = !currentPassVisible }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Forgot Password?",
                        fontFamily = Poppins, color = Orange500, fontWeight = FontWeight.Medium, fontSize = 14.sp,
                        modifier = Modifier.clickable {
                            if (user?.email != null) {
                                FirebaseAuth.getInstance().sendPasswordResetEmail(user.email!!)
                                    .addOnSuccessListener { Toast.makeText(context, "Reset email sent", Toast.LENGTH_SHORT).show() }
                                    .addOnFailureListener { Toast.makeText(context, it.localizedMessage, Toast.LENGTH_SHORT).show() }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = {
                            isLoading = true
                            scope.launch {
                                try {
                                    val credential = EmailAuthProvider.getCredential(user!!.email!!, currentPassword)
                                    user.reauthenticate(credential).await()
                                    isPasswordVerified = true
                                } catch (e: Exception) { Toast.makeText(context, "Incorrect password", Toast.LENGTH_SHORT).show() }
                                finally { isLoading = false }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Orange500),
                        shape = RoundedCornerShape(16.dp),
                        enabled = !isLoading && currentPassword.isNotEmpty()
                    ) {
                        if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        else Text("Next", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            } else {
                // Step 2: Update
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, null, tint = Green400, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Identity Verified", fontFamily = Poppins, color = Green400, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Create a strong new password.", fontFamily = Poppins, color = Zinc500, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(24.dp))
                    PasswordInputField(newPassword, { newPassword = it }, "New Password", newPassVisible) { newPassVisible = !newPassVisible }
                    Spacer(modifier = Modifier.height(16.dp))
                    PasswordInputField(confirmPassword, { confirmPassword = it }, "Confirm Password", confirmPassVisible) { confirmPassVisible = !confirmPassVisible }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = {
                            if (newPassword.length < 6) { Toast.makeText(context, "Password too short", Toast.LENGTH_SHORT).show(); return@Button }
                            if (newPassword != confirmPassword) { Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show(); return@Button }
                            isLoading = true
                            scope.launch {
                                try {
                                    user!!.updatePassword(newPassword).await()
                                    Toast.makeText(context, "Password Updated", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                } catch (e: Exception) { Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show() }
                                finally { isLoading = false }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Orange500),
                        shape = RoundedCornerShape(16.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        else Text("Update Password", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
fun PasswordInputField(value: String, onValueChange: (String) -> Unit, label: String, isVisible: Boolean, onToggle: () -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(), singleLine = true,
        label = { Text(label, fontFamily = Poppins, color = Zinc500) },
        visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = onToggle) {
                Icon(if (isVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, null, tint = Zinc500)
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Orange500, unfocusedBorderColor = Zinc800,
            focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = Orange500
        ),
        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = Poppins, fontSize = 14.sp),
        shape = RoundedCornerShape(12.dp)
    )
}

// --- 3. NOTIFICATIONS SCREEN ---

@Composable
fun NotificationsScreen(navController: NavController) {
    val context = LocalContext.current
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    val sharedPreferences = context.getSharedPreferences("blink_settings", Context.MODE_PRIVATE)

    // State: Defaults to FALSE
    var pushEnabled by remember { mutableStateOf(sharedPreferences.getBoolean("push_enabled", false)) }
    var emailEnabled by remember { mutableStateOf(sharedPreferences.getBoolean("email_enabled", false)) }
    var streakReminders by remember { mutableStateOf(sharedPreferences.getBoolean("streak_enabled", false)) }
    var newCourses by remember { mutableStateOf(sharedPreferences.getBoolean("new_courses_enabled", false)) }

    // Banner State
    var showBanner by remember { mutableStateOf(false) }
    var bannerMessage by remember { mutableStateOf("") }

    // Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        sharedPreferences.edit().putBoolean("push_enabled", isGranted).apply()
        pushEnabled = isGranted

        if (isGranted) {
            scheduleStreakReminder(context)
            bannerMessage = "Notifications Enabled"
            showBanner = true
        } else {
            Toast.makeText(context, "Permission Denied", Toast.LENGTH_SHORT).show()
        }
    }

    // --- NEW: AUTO-REQUEST PERMISSION ON ENTRY ---
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // --- SYNC TO FIRESTORE ---
    fun updateFirestoreSettings(key: String, value: Boolean) {
        if (uid != null) {
            val userRef = FirebaseFirestore.getInstance().collection("users").document(uid)
            val updates = mapOf("notificationSettings.$key" to value)
            userRef.update(updates).addOnFailureListener {
                userRef.set(hashMapOf("notificationSettings" to hashMapOf(key to value)), com.google.firebase.firestore.SetOptions.merge())
            }
        }
    }

    // --- TOGGLE LOGIC ---
    fun togglePush(enable: Boolean) {
        if (enable) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                    activateNotifications(true, context, sharedPreferences, { pushEnabled = it }, ::updateFirestoreSettings)
                    bannerMessage = "Notifications Enabled"
                    showBanner = true
                } else {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } else {
                activateNotifications(true, context, sharedPreferences, { pushEnabled = it }, ::updateFirestoreSettings)
                bannerMessage = "Notifications Enabled"
                showBanner = true
            }
        } else {
            activateNotifications(false, context, sharedPreferences, { pushEnabled = it }, ::updateFirestoreSettings)
            bannerMessage = "Notifications Disabled"
            showBanner = true
        }
    }

    fun toggleStreakReminder(enable: Boolean) {
        streakReminders = enable
        sharedPreferences.edit().putBoolean("streak_enabled", enable).apply()
        updateFirestoreSettings("streakReminders", enable)

        if (enable && pushEnabled) {
            scheduleStreakReminder(context)
            bannerMessage = "Reminders Scheduled"
            showBanner = true
        } else {
            cancelStreakReminder(context)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Zinc950)) {
        Column(modifier = Modifier.fillMaxSize()) {
            SettingsHeader(title = "Notifications", navController = navController)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SettingsSectionHeader(title = "General")
                SettingsCard {
                    Column {
                        NotificationToggleRow("Push Notifications", "Receive alerts on your device", Icons.Outlined.Notifications, pushEnabled) { togglePush(it) }
                        HorizontalDivider(color = Zinc800, modifier = Modifier.padding(start = 72.dp))
                        NotificationToggleRow("Email Notifications", "Receive updates via email", Icons.Outlined.Email, emailEnabled) {
                            emailEnabled = it
                            sharedPreferences.edit().putBoolean("email_enabled", it).apply()
                            updateFirestoreSettings("emailEnabled", it)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                SettingsSectionHeader(title = "Learning")
                SettingsCard {
                    Column {
                        NotificationToggleRow(
                            title = "Streak Reminders",
                            subtitle = "Get notified if you miss a day",
                            icon = Icons.Outlined.LocalFireDepartment,
                            checked = streakReminders && pushEnabled,
                            enabled = pushEnabled
                        ) { toggleStreakReminder(it) }

                        HorizontalDivider(color = Zinc800, modifier = Modifier.padding(start = 72.dp))

                        NotificationToggleRow(
                            title = "New Courses",
                            subtitle = "When new content is available",
                            icon = Icons.Outlined.School,
                            checked = newCourses && pushEnabled,
                            enabled = pushEnabled
                        ) {
                            newCourses = it
                            sharedPreferences.edit().putBoolean("new_courses_enabled", it).apply()
                            updateFirestoreSettings("newCourses", it)
                        }
                    }
                }
            }
        }

        // --- STYLED BANNER (SLIDE FROM TOP) ---
        NotificationBanner(
            visible = showBanner,
            message = bannerMessage,
            onDismiss = { showBanner = false }
        )
    }
}

// --- BANNER COMPONENT ---
@Composable
fun NotificationBanner(
    visible: Boolean,
    message: String,
    onDismiss: () -> Unit
) {
    LaunchedEffect(visible) {
        if (visible) {
            delay(2000)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { -it },
            animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = { -it },
            animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
        ) + fadeOut()
    ) {
        var offsetX by remember { mutableStateOf(0f) }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 80.dp, start = 16.dp, end = 16.dp)
                .offset { IntOffset(x = offsetX.toInt(), y = 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            offsetX += dragAmount
                        },
                        onDragEnd = {
                            if (offsetX.absoluteValue > 200) {
                                onDismiss()
                            } else {
                                offsetX = 0f
                            }
                        }
                    )
                }
                .clickable { onDismiss() }
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Zinc900),
                border = BorderStroke(1.dp, Orange500.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Green400,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = message,
                        fontFamily = Poppins,
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}


private fun activateNotifications(
    enable: Boolean,
    context: Context,
    prefs: android.content.SharedPreferences,
    updateState: (Boolean) -> Unit,
    updateFirestore: (String, Boolean) -> Unit
) {
    prefs.edit().putBoolean("push_enabled", enable).apply()
    updateState(enable)
    updateFirestore("pushEnabled", enable)
    if (!enable) cancelStreakReminder(context)
}

// --- WORKER SCHEDULING FUNCTIONS ---

private fun scheduleStreakReminder(context: Context) {
    val workRequest = PeriodicWorkRequestBuilder<StreakReminderWorker>(1, TimeUnit.DAYS)
        .setInitialDelay(1, TimeUnit.HOURS)
        .build()

    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "streak_reminder_work",
        ExistingPeriodicWorkPolicy.KEEP,
        workRequest
    )
}

private fun cancelStreakReminder(context: Context) {
    WorkManager.getInstance(context).cancelUniqueWork("streak_reminder_work")
}

class StreakReminderWorker(context: Context, workerParams: WorkerParameters) : Worker(context, workerParams) {
    override fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("blink_user_stats", Context.MODE_PRIVATE)
        val settingsPrefs = applicationContext.getSharedPreferences("blink_settings", Context.MODE_PRIVATE)

        if (!settingsPrefs.getBoolean("push_enabled", false) || !settingsPrefs.getBoolean("streak_enabled", false)) return Result.success()

        val lastActiveTime = prefs.getLong("last_active_time", 0L)
        val currentTime = System.currentTimeMillis()
        val diffDays = TimeUnit.MILLISECONDS.toDays(currentTime - lastActiveTime)

        when {
            diffDays == 1L -> showNotification(applicationContext, "Don't lose your streak!", "You haven't logged in today. Come back to keep your streak alive!")
            diffDays >= 2L -> showNotification(applicationContext, "We miss you!", "Your learning streak is waiting for you. Jump back in now!")
        }
        return Result.success()
    }

    private fun showNotification(context: Context, title: String, message: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("blink_streak_channel", "Streak Reminders", NotificationManager.IMPORTANCE_DEFAULT)
            val notificationManager: NotificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val builder = NotificationCompat.Builder(context, "blink_streak_channel")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                NotificationManagerCompat.from(context).notify(1001, builder.build())
            }
        } else {
            NotificationManagerCompat.from(context).notify(1001, builder.build())
        }
    }
}

// --- 4. PRIVACY POLICY SCREEN ---

@Composable
fun PrivacyPolicyScreen(navController: NavController) {
    Column(modifier = Modifier.fillMaxSize().background(Zinc950)) {
        SettingsHeader(title = "Privacy Policy", navController = navController)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                "Last updated: October 26, 2023",
                fontFamily = Poppins,
                color = Zinc500,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            PolicySection(
                "1. Information We Collect",
                "We collect information you provide directly to us, such as your name, email address, phone number, and payment details when you register, subscribe, or contact support. We may also collect technical information automatically, including device type, operating system, IP address, browser type, and usage data through cookies, log files, and analytics tools. In some cases, we may gather location data to improve personalized services. If you interact with us via social media or third-party platforms, we may also receive information from those sources."
            )

            PolicySection(
                "2. How We Use Your Information",
                "We use the information we collect to provide, maintain, and improve our services, process transactions, and deliver personalized experiences. This includes tailoring content, recommending features, and sending important updates. We also use data to communicate with you about promotions, respond to inquiries, and provide customer support. Additionally, aggregated and anonymized data may be used for analytics, research, and product development to better understand user behavior and enhance our offerings."
            )

            PolicySection(
                "3. Data Sharing",
                "We do not sell your personal information. However, we may share data with trusted third-party service providers such as payment processors, cloud hosting providers, analytics partners, and customer support tools. These partners are contractually obligated to protect your information and use it only for the purposes we specify. We may also disclose information if required by law, regulation, or legal process, or to protect the rights, property, or safety of our users and the public."
            )

            PolicySection(
                "4. Data Security",
                "We implement industry-standard safeguards to protect your information, including encryption (SSL/TLS), secure servers, and restricted access protocols. Our systems are regularly monitored for vulnerabilities, and we take steps to ensure that your data is handled responsibly. While we strive to maintain strong security, no method of transmission or storage over the internet can be guaranteed to be 100% secure."
            )

            PolicySection(
                "5. Your Rights",
                "You have the right to access, update, or delete your personal information. Depending on your location, you may also have rights under applicable data protection laws such as the General Data Protection Regulation (GDPR) or the California Consumer Privacy Act (CCPA). These rights may include data portability, the right to restrict processing, and the right to object to certain uses of your data. To exercise these rights, please contact us using the details provided below."
            )

            PolicySection(
                "6. Cookies & Tracking",
                "We use cookies, pixels, and similar technologies to improve functionality, analyze usage patterns, and deliver personalized content and advertising. Cookies help us remember your preferences, keep you signed in, and measure the effectiveness of our campaigns. You can manage or disable cookies through your browser settings, but please note that some features of our services may not function properly without them."
            )

            PolicySection(
                "7. Changes to This Policy",
                "We may update this Privacy Policy from time to time to reflect changes in our practices, technology, or legal requirements. Any updates will be posted here with a revised 'Last updated' date. We encourage you to review this page periodically to stay informed about how we protect your information."
            )

            PolicySection(
                "8. Contact Us",
                "If you have any questions, concerns, or requests regarding this Privacy Policy or our data practices, please reach out to us at support@example.com. We are committed to addressing your inquiries promptly and transparently."
            )
        }
    }
}


// --- 5. HELP & SUPPORT SCREEN ---

@Composable
fun HelpSupportScreen(navController: NavController) {
    var expandedFaq by remember { mutableStateOf(-1) }
    Column(modifier = Modifier.fillMaxSize().background(Zinc950)) {
        SettingsHeader(title = "Help & Support", navController = navController)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    Modifier.weight(1f),
                    Icons.Outlined.Email,
                    "Email Us",
                    "support@blink.com"
                )
                QuickActionCard(
                    Modifier.weight(1f),
                    Icons.Outlined.Chat,
                    "Live Chat",
                    "Talk to an agent"
                )
            }

            HorizontalDivider(color = Zinc800)

            Text(
                "Frequently Asked Questions",
                fontFamily = Poppins,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            val faqs = listOf(
                Pair(
                    "How do I reset my password?",
                    "To reset your password, go to the login screen and tap 'Forgot Password'. Enter the email address linked to your account and follow the instructions sent to your inbox. If you don’t see the email, check your spam or promotions folder. For added security, we recommend choosing a strong password with a mix of letters, numbers, and symbols."
                ),
                Pair(
                    "Can I download videos?",
                    "Currently, offline caching is available for Premium subscribers only. You can download videos by tapping the 'Download' icon on the video page. Downloads are stored securely within the app and can be accessed without an internet connection. Please note that downloaded content may expire after a certain period due to licensing agreements."
                ),
                Pair(
                    "How do I cancel my subscription?",
                    "To cancel your subscription, go to Profile > Subscription > Manage Plan. From there, you can select 'Cancel Subscription'. If you subscribed through a third-party platform (such as Google Play or Apple App Store), you’ll need to manage your subscription directly through that service. Once canceled, you’ll retain access until the end of your current billing cycle."
                ),
                Pair(
                    "How do I contact support?",
                    "You can reach us directly via the 'Email Us' option above or by starting a Live Chat with one of our agents. Our support team is available 24/7 to assist with account issues, billing inquiries, or technical troubleshooting."
                ),
                Pair(
                    "Is my data secure?",
                    "Yes. We use industry-standard encryption and secure servers to protect your personal information. Your data is never sold to third parties, and we only share information with trusted partners when necessary to deliver our services."
                )
            )

            faqs.forEachIndexed { index, (q, a) ->
                FAQItem(q, a, expandedFaq == index) {
                    expandedFaq = if (expandedFaq == index) -1 else index
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}


// --- REUSABLE COMPONENTS ---

@Composable
fun SettingsHeader(
    title: String,
    navController: NavController,
    actionText: String? = null,
    isLoading: Boolean = false,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        Text(text = title, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White, modifier = Modifier.weight(1f))
        if (actionText != null && onActionClick != null) {
            TextButton(onClick = onActionClick, enabled = !isLoading) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Orange500, strokeWidth = 2.dp)
                else Text(actionText, fontFamily = Poppins, color = Orange500, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Zinc900),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(content = content)
    }
}

@Composable
fun ProfileInputField(label: String, value: String, onValueChange: (String) -> Unit, icon: ImageVector, keyboardType: KeyboardType = KeyboardType.Text, singleLine: Boolean = true) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    OutlinedTextField(
        value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(), singleLine = singleLine,
        leadingIcon = { Icon(icon, null, tint = if (isFocused) Orange500 else Zinc500, modifier = Modifier.size(20.dp)) },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Orange500, unfocusedBorderColor = Zinc800,
            focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = Orange500
        ),
        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = Poppins, fontSize = 14.sp),
        shape = RoundedCornerShape(12.dp),
        interactionSource = interactionSource,
        placeholder = { Text(label, fontFamily = Poppins, color = Zinc700) }
    )
}

@Composable
fun NotificationToggleRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    enabled: Boolean = true,
    onCheck: (Boolean) -> Unit
) {
    val alpha = if (enabled) 1f else 0.5f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled) { onCheck(!checked) }
            .padding(16.dp)
            .alpha(alpha),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
                .background(if (checked) Orange500.copy(alpha = 0.15f) else Zinc800),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = if (checked) Orange500 else Zinc400, modifier = Modifier.size(22.dp)) }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontFamily = Poppins, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 16.sp)
            Text(subtitle, fontFamily = Poppins, color = Zinc500, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Orange500,
                uncheckedThumbColor = Zinc500,
                uncheckedTrackColor = Zinc800,
                disabledCheckedThumbColor = Zinc600,
                disabledCheckedTrackColor = Zinc800
            )
        )
    }
}

@Composable
fun SettingsActionRow(icon: ImageVector, title: String, subtitle: String, textColor: Color, onItemClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.98f else 1f, label = "Scale")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(interactionSource, null) { onItemClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Zinc800), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = textColor, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, fontFamily = Poppins, color = textColor, fontWeight = FontWeight.Medium, fontSize = 16.sp)
            Text(subtitle, fontFamily = Poppins, color = Zinc500, fontSize = 12.sp)
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) { Text(title, fontFamily = Poppins, color = Zinc400, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp)) }

@Composable
fun PolicySection(title: String, content: String) { Column { Text(title, fontFamily = Poppins, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp); Spacer(modifier = Modifier.height(8.dp)); Text(content, fontFamily = Poppins, color = Zinc500, fontSize = 14.sp, lineHeight = 22.sp); Spacer(modifier = Modifier.height(24.dp)) } }

@Composable
fun QuickActionCard(modifier: Modifier, icon: ImageVector, title: String, description: String) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Zinc900), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.Start) {
            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Orange500.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Orange500, modifier = Modifier.size(22.dp)) }
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, fontFamily = Poppins, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(description, fontFamily = Poppins, color = Zinc500, fontSize = 11.sp)
        }
    }
}

@Composable
fun FAQItem(question: String, answer: String, isExpanded: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Zinc900).clickable { onClick() }
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(question, fontFamily = Poppins, color = Color.White, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f), fontSize = 14.sp)
            Icon(if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = Zinc500)
        }
        AnimatedVisibility(visible = isExpanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Text(answer, fontFamily = Poppins, color = Zinc400, fontSize = 14.sp, modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp))
        }
    }
}