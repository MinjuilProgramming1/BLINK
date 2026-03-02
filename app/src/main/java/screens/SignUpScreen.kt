package com.example.blink.screens

import android.app.Activity
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.blink.R
import com.example.blink.ui.theme.CBTAppTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.delay

@Composable
fun SignUpScreen(
    onSignUpSuccess: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    CBTAppTheme {
        val view = LocalView.current
        val context = LocalContext.current

        // System UI Configuration
        SideEffect {
            val window = (context as? Activity)?.window
            window?.let {
                WindowCompat.setDecorFitsSystemWindows(it, false)
                val controller = WindowCompat.getInsetsController(it, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }

        // Logic & State
        val auth = Firebase.auth
        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var passwordVisible by remember { mutableStateOf(false) }
        var isLoading by remember { mutableStateOf(false) }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        // Animation
        val contentAlpha = remember { Animatable(0f) }
        val contentOffset = remember { Animatable(50f) }

        LaunchedEffect(Unit) {
            delay(200)
            contentAlpha.animateTo(1f, animationSpec = tween(800, easing = FastOutSlowInEasing))
            contentOffset.animateTo(0f, animationSpec = tween(800, easing = FastOutSlowInEasing))
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Zinc950),
            contentAlignment = Alignment.Center
        ) {
            // Ambient Glows
            Box(modifier = Modifier.offset(x = (-100).dp, y = (-200).dp).size(350.dp).background(Red600.copy(alpha = 0.15f), shape = RoundedCornerShape(200.dp)))
            Box(modifier = Modifier.offset(x = 120.dp, y = 250.dp).size(300.dp).background(Orange500.copy(alpha = 0.1f), shape = RoundedCornerShape(200.dp)))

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
                Spacer(modifier = Modifier.weight(1f))

                // Card
                Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Zinc900.copy(alpha = 0.9f))) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {

                        // Header
                        Box(modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(Red500.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = Red500, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Create Account", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color.White)
                        Text("Join Blink today", fontFamily = Poppins, fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(24.dp))

                        // Error
                        if (errorMessage != null) {
                            Text(text = errorMessage ?: "", color = Red500, fontSize = 12.sp, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        // Inputs
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            // Name
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Person, null, tint = Zinc500, modifier = Modifier.size(18.dp)) },
                                placeholder = { Text("Full Name", color = Zinc700) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = darkInputColors(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            // Email
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Email, null, tint = Zinc500, modifier = Modifier.size(18.dp)) },
                                placeholder = { Text("Email Address", color = Zinc700) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = darkInputColors(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            // Password
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                singleLine = true,
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                leadingIcon = { Icon(Icons.Default.Lock, null, tint = Zinc500, modifier = Modifier.size(18.dp)) },
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = null, tint = Zinc500, modifier = Modifier.size(18.dp))
                                    }
                                },
                                placeholder = { Text("Password", color = Zinc700) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = darkInputColors(),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Sign Up Button
                        Button(
                            onClick = {
                                if (email.isBlank() || password.isBlank() || name.isBlank()) {
                                    errorMessage = "Please fill all fields"
                                    return@Button
                                }
                                isLoading = true
                                errorMessage = null
                                auth.createUserWithEmailAndPassword(email, password)
                                    .addOnCompleteListener { task ->
                                        isLoading = false
                                        if (task.isSuccessful) {
                                            onSignUpSuccess()
                                        } else {
                                            errorMessage = task.exception?.localizedMessage ?: "Sign Up Failed"
                                        }
                                    }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Red600),
                            enabled = !isLoading
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Create Account", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
                    Text("Already have an account? ", fontFamily = Poppins, fontSize = 12.sp, color = Zinc500)
                    Text(
                        text = "Login",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Red500,
                        modifier = Modifier.clickable { onNavigateToLogin() }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun SignUpScreenPreview() {
    SignUpScreen()
}