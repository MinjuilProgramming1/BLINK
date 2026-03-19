package com.example.blink.screens

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.blink.R
import com.example.blink.ui.theme.CBTAppTheme
import com.example.blink.ui.theme.Poppins
import com.example.blink.ui.theme.Zinc500
import com.example.blink.ui.theme.Zinc700
import com.example.blink.ui.theme.Zinc800
import com.example.blink.ui.theme.Zinc900
import com.example.blink.ui.theme.Zinc950
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await

// --- UI Color Palette ---
private val TealGlow = Color(0xFF14B8A6)
private val TealLight = Color(0xFF5EEAD4)
private val SunYellow = Color(0xFFFACC15)
private val SunsetOrange = Color(0xFFF97316)
private val SunsetRed = Color(0xFFEF4444)
private val DeepBackground = Color(0xFF09090B)

@Composable
fun SignUpScreen(
    onSignUpSuccess: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    CBTAppTheme {
        val view = LocalView.current
        val context = LocalContext.current
        val isInPreview = LocalInspectionMode.current

        SideEffect {
            val window = (context as? Activity)?.window
            window?.let {
                WindowCompat.setDecorFitsSystemWindows(it, false)
                val controller = WindowCompat.getInsetsController(it, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }

        val auth = if (isInPreview) null else Firebase.auth
        val firestore = if (isInPreview) null else Firebase.firestore

        // Form State
        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }
        var passwordVisible by remember { mutableStateOf(false) }
        var confirmPasswordVisible by remember { mutableStateOf(false) }
        var isLoading by remember { mutableStateOf(false) }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        // Confirmation State
        var isWaitingForVerification by remember { mutableStateOf(false) }
        var canResend by remember { mutableStateOf(true) }
        var countdown by remember { mutableStateOf(0) }
        var isCheckingVerification by remember { mutableStateOf(false) }

        // Entrance Animation State
        val contentAlpha = remember { Animatable(0f) }
        val contentOffsetY = remember { Animatable(50f) }

        // Trigger Entrance Animation
        LaunchedEffect(Unit) {
            delay(200)
            contentAlpha.animateTo(1f, animationSpec = tween(800, easing = FastOutSlowInEasing))
            contentOffsetY.animateTo(0f, animationSpec = tween(800, easing = FastOutSlowInEasing))
        }

        // --- Auto-Check Verification Logic ---
        LaunchedEffect(isWaitingForVerification) {
            if (isWaitingForVerification && auth != null) {
                while (true) {
                    delay(3000) // Check every 3 seconds
                    try {
                        val user = auth.currentUser
                        user?.reload()?.await()
                        if (user?.isEmailVerified == true) {
                            onSignUpSuccess()
                            break // Stop the loop
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }

        // --- Countdown Timer for Resend ---
        LaunchedEffect(countdown) {
            if (countdown > 0) {
                delay(1000)
                countdown--
            }
            if (countdown == 0) {
                canResend = true
            }
        }

        Box(
            modifier = Modifier.fillMaxSize().background(DeepBackground),
            contentAlignment = Alignment.Center
        ) {
            // Glows
            Box(modifier = Modifier.offset(x = (-100).dp, y = (-200).dp).size(350.dp).background(TealGlow.copy(alpha = 0.15f), shape = RoundedCornerShape(200.dp)))
            Box(modifier = Modifier.offset(x = 120.dp, y = 250.dp).size(300.dp).background(SunsetOrange.copy(alpha = 0.08f), shape = RoundedCornerShape(200.dp)))

            // --- LOGIC: SWITCH BETWEEN FORM AND CONFIRMATION ---
            if (!isWaitingForVerification) {
                // --- SIGN UP FORM ---
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp)
                        .graphicsLayer {
                            alpha = contentAlpha.value
                            translationY = contentOffsetY.value
                        }
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center
                ) {
                    // --- CARD CONTAINER ---
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .background(Zinc900.copy(alpha = 0.8f))
                            .border(1.dp, Zinc800.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(28.dp)) {

                            // Icon
                            Box(
                                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(20.dp))
                                    .background(Brush.linearGradient(colors = listOf(SunYellow, SunsetOrange, SunsetRed))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Create Account", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Color.White)
                            Text("Sign up to get started", fontFamily = Poppins, fontSize = 13.sp, color = Zinc500)
                            Spacer(modifier = Modifier.height(28.dp))

                            if (errorMessage != null) {
                                Text(text = errorMessage ?: "", color = SunsetRed, fontSize = 12.sp, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                CustomInputField(name, { name = it }, "Full Name", Icons.Default.Person, false)
                                CustomInputField(email, { email = it }, "Email Address", Icons.Default.Email, false)
                                CustomInputField(password, { password = it }, "Password", Icons.Default.Lock, true, passwordVisible) { passwordVisible = !passwordVisible }
                                CustomInputField(confirmPassword, { confirmPassword = it }, "Confirm Password", Icons.Default.Lock, true, confirmPasswordVisible) { confirmPasswordVisible = !confirmPasswordVisible }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Button
                            Button(
                                onClick = {
                                    errorMessage = null
                                    if (name.isBlank() || email.isBlank() || password.isBlank()) {
                                        errorMessage = "Please fill all fields"
                                        return@Button
                                    }
                                    if (password != confirmPassword) {
                                        errorMessage = "Passwords do not match"
                                        return@Button
                                    }

                                    isLoading = true
                                    auth?.createUserWithEmailAndPassword(email, password)
                                        ?.addOnSuccessListener { result ->
                                            val user = result.user
                                            val uid = user?.uid

                                            // 1. Save to Firestore
                                            if (uid != null && firestore != null) {
                                                val userMap = hashMapOf<String, Any>(
                                                    "uid" to uid,
                                                    "name" to name,
                                                    "username" to name,
                                                    "email" to email,
                                                    "createdAt" to System.currentTimeMillis()
                                                )
                                                firestore.collection("users").document(uid)
                                                    .set(userMap)
                                                    .addOnFailureListener { e ->
                                                        Toast.makeText(context, "Database Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                                    }
                                            }

                                            // 2. Send Verification Email
                                            user?.sendEmailVerification()
                                                ?.addOnSuccessListener {
                                                    isLoading = false
                                                    Toast.makeText(context, "Verification email sent!", Toast.LENGTH_SHORT).show()
                                                    // Switch to Confirmation UI
                                                    isWaitingForVerification = true
                                                }
                                                ?.addOnFailureListener { e ->
                                                    isLoading = false
                                                    errorMessage = "Failed to send email: ${e.localizedMessage}"
                                                }
                                        }
                                        ?.addOnFailureListener { e ->
                                            isLoading = false
                                            errorMessage = e.localizedMessage ?: "Sign Up Failed"
                                        }
                                },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                contentPadding = PaddingValues(),
                                enabled = !isLoading
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(SunYellow, SunsetOrange, SunsetRed)), shape = RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    else Text("Create Account", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                HorizontalDivider(modifier = Modifier.weight(1f), color = Zinc800)
                                Text("  OR  ", color = Zinc700, fontSize = 11.sp, fontFamily = Poppins)
                                HorizontalDivider(modifier = Modifier.weight(1f), color = Zinc800)
                            }
                            Spacer(modifier = Modifier.height(20.dp))

                            OutlinedButton(
                                onClick = { /* Google Sign Up Logic */ },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = Zinc800.copy(alpha = 0.3f), contentColor = Color.White),
                                border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(Zinc700, Zinc700)))
                            ) {
                                Image(painter = painterResource(id = R.drawable.ic_google), contentDescription = "Google Icon", modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Continue with Google", fontFamily = Poppins, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.padding(bottom = 32.dp)) {
                        Text("Already have an account?", fontFamily = Poppins, fontSize = 13.sp, color = Zinc500)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sign In",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TealLight,
                            modifier = Modifier.clickable { onNavigateToLogin() }
                        )
                    }
                }
            } else {
                // --- CONFIRMATION SCREEN (Embedded) ---
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(24.dp)
                        .graphicsLayer {
                            alpha = contentAlpha.value
                            translationY = contentOffsetY.value
                        },
                    verticalArrangement = Arrangement.Center
                ) {
                    // Icon
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(SunsetOrange.copy(alpha = 0.3f), SunsetOrange.copy(alpha = 0.1f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MarkEmailRead,
                            contentDescription = null,
                            tint = SunsetOrange,
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = "Verify Your Email",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "We've sent a verification link to\n$email",
                        fontFamily = Poppins,
                        fontSize = 14.sp,
                        color = Zinc500,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(40.dp))

                    // Check Status Button
                    Button(
                        onClick = {
                            isCheckingVerification = true
                            auth?.currentUser?.reload()?.addOnSuccessListener {
                                isCheckingVerification = false
                                if (auth.currentUser?.isEmailVerified == true) {
                                    onSignUpSuccess()
                                } else {
                                    Toast.makeText(context, "Not verified yet. Please check your inbox.", Toast.LENGTH_SHORT).show()
                                }
                            }?.addOnFailureListener {
                                isCheckingVerification = false
                                Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange),
                        enabled = !isCheckingVerification
                    ) {
                        if (isCheckingVerification) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        else Text("I've Verified My Email", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Resend Button
                    TextButton(
                        onClick = {
                            auth?.currentUser?.sendEmailVerification()
                                ?.addOnSuccessListener {
                                    Toast.makeText(context, "Verification email resent!", Toast.LENGTH_SHORT).show()
                                    canResend = false
                                    countdown = 60
                                }
                                ?.addOnFailureListener {
                                    Toast.makeText(context, "Failed to resend: ${it.message}", Toast.LENGTH_SHORT).show()
                                }
                        },
                        enabled = canResend
                    ) {
                        Text(
                            text = if (canResend) "Resend Email" else "Resend in $countdown s",
                            fontFamily = Poppins,
                            color = if (canResend) TealLight else Zinc700,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = "Wrong email?",
                        fontFamily = Poppins,
                        color = Zinc500
                    )
                    Text(
                        text = "Go Back",
                        fontFamily = Poppins,
                        color = SunsetRed,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clickable {
                                auth?.signOut()
                                isWaitingForVerification = false
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    isPassword: Boolean,
    passwordVisible: Boolean = false,
    onVisibilityToggle: () -> Unit = {}
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val borderBrush = if (isFocused) Brush.linearGradient(listOf(TealLight, TealGlow)) else Brush.linearGradient(listOf(Zinc800, Zinc800))

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        leadingIcon = { Icon(leadingIcon, null, tint = if (isFocused) TealLight else Zinc500, modifier = Modifier.size(20.dp)) },
        trailingIcon = {
            if (isPassword) {
                IconButton(onClick = onVisibilityToggle) {
                    Icon(imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = null, tint = Zinc500, modifier = Modifier.size(20.dp))
                }
            }
        },
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        placeholder = { Text(placeholder, color = Zinc700, fontFamily = Poppins) },
        modifier = Modifier
            .fillMaxWidth()
            .background(Zinc950.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .drawBehind {
                val strokeWidth = if (isFocused) 2.dp.toPx() else 1.dp.toPx()
                drawRoundRect(brush = borderBrush, style = Stroke(width = strokeWidth), cornerRadius = CornerRadius(16.dp.toPx()))
            },
        colors = TextFieldDefaults.colors(
            cursorColor = TealLight,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        shape = RoundedCornerShape(16.dp),
        interactionSource = interactionSource
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun SignUpScreenPreview() { SignUpScreen() }