package com.example.blink.screens

import android.app.Activity
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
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
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.delay

// --- UI Color Palette ---
private val TealGlow = Color(0xFF14B8A6)
private val TealLight = Color(0xFF5EEAD4)
private val SunYellow = Color(0xFFFACC15)
private val SunsetOrange = Color(0xFFF97316)
private val SunsetRed = Color(0xFFEF4444)
private val DeepBackground = Color(0xFF09090B)

@Composable
fun ForgotPasswordScreen(
    onBackClicked: () -> Unit = {},
    onEmailSent: () -> Unit = {}
) {
    CBTAppTheme {
        val view = LocalView.current
        val context = LocalContext.current
        val isInPreview = LocalInspectionMode.current

        // System UI Setup
        SideEffect {
            val window = (context as? Activity)?.window
            window?.let {
                WindowCompat.setDecorFitsSystemWindows(it, false)
                val controller = WindowCompat.getInsetsController(it, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }

        // --- Logic & State ---
        val auth = if (isInPreview) null else Firebase.auth
        var email by remember { mutableStateOf("") }
        var isLoading by remember { mutableStateOf(false) }
        var errorMessage by remember { mutableStateOf<String?>(null) }
        var successMessage by remember { mutableStateOf<String?>(null) }

        // Animation States
        val contentAlpha = remember { Animatable(0f) }
        val contentOffset = remember { Animatable(50f) }

        LaunchedEffect(Unit) {
            delay(200)
            contentAlpha.animateTo(1f, animationSpec = tween(800, easing = FastOutSlowInEasing))
            contentOffset.animateTo(0f, animationSpec = tween(800, easing = FastOutSlowInEasing))
        }

        // --- UI Structure ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepBackground)
        ) {
            // Ambient Background Glows
            Box(
                modifier = Modifier
                    .offset(x = (-100).dp, y = (-200).dp)
                    .size(350.dp)
                    .background(TealGlow.copy(alpha = 0.15f), shape = RoundedCornerShape(200.dp))
            )
            Box(
                modifier = Modifier
                    .offset(x = 120.dp, y = 250.dp)
                    .size(300.dp)
                    .background(SunsetOrange.copy(alpha = 0.08f), shape = RoundedCornerShape(200.dp))
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .graphicsLayer {
                        alpha = contentAlpha.value
                        translationY = contentOffset.value
                    }
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Zinc900.copy(alpha = 0.6f))
                            .clickable { onBackClicked() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Glass Card Container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Zinc900.copy(alpha = 0.8f))
                        .border(1.dp, Zinc800.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(28.dp)
                    ) {

                        // Header Icon
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(SunYellow, SunsetOrange, SunsetRed)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Key,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            "Forgot Password?",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = Color.White
                        )
                        Text(
                            "Enter your email to reset your password",
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                            color = Zinc500,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(28.dp))

                        // Success Message
                        if (successMessage != null) {
                            Text(
                                text = successMessage ?: "",
                                color = TealLight,
                                fontSize = 12.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        // Error Message
                        if (errorMessage != null) {
                            Text(
                                text = errorMessage ?: "",
                                color = SunsetRed,
                                fontSize = 12.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        // Email Input
                        CustomInputFieldReset(
                            value = email,
                            onValueChange = { email = it },
                            placeholder = "Email Address",
                            leadingIcon = Icons.Default.Email,
                            keyboardType = KeyboardType.Email
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Reset Button
                        Button(
                            onClick = {
                                if (email.isBlank()) {
                                    errorMessage = "Please enter your email"
                                    return@Button
                                }
                                if (isInPreview) return@Button

                                isLoading = true
                                errorMessage = null
                                successMessage = null

                                auth?.sendPasswordResetEmail(email)
                                    ?.addOnCompleteListener { task ->
                                        isLoading = false
                                        if (task.isSuccessful) {
                                            successMessage = "Reset link sent to your email!"
                                            // Optional: Navigate back after delay
                                            // onEmailSent()
                                        } else {
                                            errorMessage = task.exception?.localizedMessage ?: "Failed to send reset email"
                                        }
                                    }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            enabled = !isLoading
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(SunYellow, SunsetOrange, SunsetRed)
                                        ),
                                        shape = RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        "Send Reset Link",
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))

                // Footer
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    Text(
                        "Remember password?",
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        color = Zinc500
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sign In",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TealLight,
                        modifier = Modifier.clickable { onBackClicked() }
                    )
                }
            }
        }
    }
}

// --- Custom Input Field for Reset Screen ---
@Composable
private fun CustomInputFieldReset(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val borderBrush = if (isFocused) {
        Brush.linearGradient(listOf(TealLight, TealGlow))
    } else {
        Brush.linearGradient(listOf(Zinc800, Zinc800))
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
        leadingIcon = {
            Icon(
                leadingIcon,
                null,
                tint = if (isFocused) TealLight else Zinc500,
                modifier = Modifier.size(20.dp)
            )
        },
        placeholder = {
            Text(placeholder, color = Zinc700, fontFamily = Poppins)
        },
        modifier = Modifier
            .fillMaxWidth()
            .background(Zinc950.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .drawBehind {
                val strokeWidth = if (isFocused) 2.dp.toPx() else 1.dp.toPx()
                drawRoundRect(
                    brush = borderBrush,
                    style = Stroke(width = strokeWidth),
                    cornerRadius = CornerRadius(16.dp.toPx())
                )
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
fun ForgotPasswordScreenPreview() {
    ForgotPasswordScreen()
}