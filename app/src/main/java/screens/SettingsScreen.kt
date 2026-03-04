package com.example.blink.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.ProfileViewModel
import com.google.firebase.auth.FirebaseAuth

// --- 1. EDIT PROFILE SCREEN ---

@Composable
fun EditProfileScreen(navController: NavController) {
    val viewModel: ProfileViewModel = viewModel()
    val context = LocalContext.current

    // State for inputs
    var name by remember { mutableStateOf(viewModel.username) }
    var email by remember { mutableStateOf(viewModel.userEmail) }
    var phone by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("Mathematics Enthusiast") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    // Photo Picker Launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            Toast.makeText(context, "Photo Selected!", Toast.LENGTH_SHORT).show()
            // TODO: Upload 'uri' to Firebase Storage here
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
    ) {
        // Top Bar
        SettingsTopBar(title = "Edit Profile", navController = navController) {
            // Save Action
            Toast.makeText(context, "Profile Updated", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
            // TODO: Update Firestore with 'name', 'email', 'bio', etc.
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Profile Picture Section
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(100.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.linearGradient(listOf(Red500, Orange500))),
                        contentAlignment = Alignment.Center
                    ) {
                        // Show User Icon (In a real app, use Coil/Glide to show selectedImageUri here)
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(50.dp)
                        )
                    }

                    // Edit Icon Button
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Zinc800)
                            .clickable {
                                // Launch Photo Picker
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = "Change Photo",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Change Profile Photo",
                    fontFamily = Poppins,
                    color = Orange500,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Input Fields
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ProfileInputField(
                    label = "Full Name",
                    value = name,
                    onValueChange = { name = it },
                    icon = Icons.Outlined.Person
                )
                ProfileInputField(
                    label = "Email",
                    value = email,
                    onValueChange = { email = it },
                    icon = Icons.Outlined.Email,
                    keyboardType = KeyboardType.Email
                )
                ProfileInputField(
                    label = "Phone Number",
                    value = phone,
                    onValueChange = { phone = it },
                    icon = Icons.Outlined.Phone,
                    keyboardType = KeyboardType.Phone
                )
                ProfileInputField(
                    label = "Bio",
                    value = bio,
                    onValueChange = { bio = it },
                    icon = Icons.Outlined.Info,
                    singleLine = false
                )
            }

            // Danger Zone
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Zinc800, thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Danger Zone",
                fontFamily = Poppins,
                color = Red500,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            // Delete Account
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Zinc900)
                    .clickable {
                        FirebaseAuth.getInstance().signOut()
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Delete, contentDescription = null, tint = Red500)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Delete Account",
                    fontFamily = Poppins,
                    color = Red500,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// --- 2. NOTIFICATIONS SCREEN ---

@Composable
fun NotificationsScreen(navController: NavController) {
    // State is preserved using rememberSaveable so it survives screen rotation
    var pushEnabled by rememberSaveable { mutableStateOf(true) }
    var emailEnabled by rememberSaveable { mutableStateOf(false) }
    var streakReminders by rememberSaveable { mutableStateOf(true) }
    var newCourses by rememberSaveable { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
    ) {
        SettingsTopBar(title = "Notifications", navController = navController)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SettingsSectionHeader(title = "General")

            NotificationToggleItem(
                title = "Push Notifications",
                subtitle = "Receive alerts on your device",
                icon = Icons.Outlined.Notifications,
                checked = pushEnabled,
                onCheckedChange = { pushEnabled = it }
            )
            NotificationToggleItem(
                title = "Email Notifications",
                subtitle = "Receive updates via email",
                icon = Icons.Outlined.Email,
                checked = emailEnabled,
                onCheckedChange = { emailEnabled = it }
            )

            SettingsSectionHeader(title = "Learning Reminders")

            NotificationToggleItem(
                title = "Streak Reminders",
                subtitle = "Get reminded to keep your streak",
                icon = Icons.Outlined.LocalFireDepartment,
                checked = streakReminders,
                onCheckedChange = { streakReminders = it }
            )
            NotificationToggleItem(
                title = "New Courses",
                subtitle = "When new content is available",
                icon = Icons.Outlined.School,
                checked = newCourses,
                onCheckedChange = { newCourses = it }
            )
        }
    }
}

// --- 3. PRIVACY POLICY SCREEN ---

@Composable
fun PrivacyPolicyScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
    ) {
        SettingsTopBar(title = "Privacy Policy", navController = navController)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Last updated: October 26, 2023",
                fontFamily = Poppins,
                color = Zinc500,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            PolicySection(
                title = "1. Information We Collect",
                content = "We collect information you provide directly to us, such as when you create an account, fill out a form, or communicate with us."
            )
            PolicySection(
                title = "2. How We Use Your Information",
                content = "We use the information we collect to provide, maintain, and improve our services, to communicate with you, and to protect our community."
            )
            PolicySection(
                title = "3. Data Security",
                content = "We use encryption (SSL/TLS) to protect your data during transmission. We also take reasonable measures to protect your information."
            )
        }
    }
}

// --- 4. HELP & SUPPORT SCREEN ---

@Composable
fun HelpSupportScreen(navController: NavController) {
    var expandedFaqIndex by remember { mutableStateOf(-1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
    ) {
        SettingsTopBar(title = "Help & Support", navController = navController)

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
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Email,
                    title = "Email Us",
                    description = "Get support via mail"
                )
                QuickActionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Chat,
                    title = "Live Chat",
                    description = "Chat with our team"
                )
            }

            HorizontalDivider(color = Zinc800, thickness = 1.dp)

            Text(
                text = "Frequently Asked Questions",
                fontFamily = Poppins,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            // Removed Subscription FAQ
            val faqs = listOf(
                Pair("How do I reset my password?", "Go to Settings > Account > Reset Password. You will receive an email with instructions to reset your credentials securely."),
                Pair("Can I download videos?", "Currently, we support offline caching for Premium users only. Regular users require an active internet connection.")
            )

            faqs.forEachIndexed { index, (question, answer) ->
                FAQItem(
                    question = question,
                    answer = answer,
                    isExpanded = expandedFaqIndex == index,
                    onClick = {
                        expandedFaqIndex = if (expandedFaqIndex == index) -1 else index
                    }
                )
            }
        }
    }
}

// --- HELPER COMPONENTS ---

@Composable
fun SettingsTopBar(title: String, navController: NavController, onSaveClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        Text(
            text = title,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )
        if (onSaveClick != null) {
            TextButton(onClick = onSaveClick) {
                Text("Save", fontFamily = Poppins, color = Orange500, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ProfileInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true
) {
    Column {
        Text(text = label, fontFamily = Poppins, color = Zinc400, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine,
            leadingIcon = { Icon(icon, contentDescription = null, tint = Zinc500) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Orange500,
                unfocusedBorderColor = Zinc800,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = Orange500
            ),
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
fun NotificationToggleItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Zinc900)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Zinc800),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontFamily = Poppins, color = Color.White, fontWeight = FontWeight.Medium)
            Text(text = subtitle, fontFamily = Poppins, color = Zinc500, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Orange500,
                uncheckedThumbColor = Zinc500,
                uncheckedTrackColor = Zinc800
            )
        )
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontFamily = Poppins,
        color = Zinc400,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
fun PolicySection(title: String, content: String) {
    Column {
        Text(text = title, fontFamily = Poppins, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = content, fontFamily = Poppins, color = Zinc500, fontSize = 14.sp, lineHeight = 22.sp)
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun QuickActionCard(modifier: Modifier, icon: ImageVector, title: String, description: String) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Zinc900),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.Start) {
            Icon(icon, contentDescription = null, tint = Orange500)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, fontFamily = Poppins, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(text = description, fontFamily = Poppins, color = Zinc500, fontSize = 11.sp)
        }
    }
}

@Composable
fun FAQItem(question: String, answer: String, isExpanded: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Zinc900)
            .clickable { onClick() }
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text = question, fontFamily = Poppins, color = Color.White, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Icon(imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = Zinc500)
        }

        AnimatedVisibility(visible = isExpanded, enter = expandVertically(), exit = shrinkVertically()) {
            Text(text = answer, fontFamily = Poppins, color = Zinc400, fontSize = 14.sp, modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp))
        }
    }
}