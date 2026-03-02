package com.example.blink.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.blink.R
import com.example.blink.ui.theme.CBTAppTheme
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.delay

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit = {},
    onForgotPasswordClicked: () -> Unit = {},
    onSignUpClicked: () -> Unit = {}
) {
    CBTAppTheme {
        val view = LocalView.current
        val context = LocalContext.current
        // Check if we are in Preview Mode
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
        // Use dummy auth if in preview, real auth if on device
        val auth = if (isInPreview) null else Firebase.auth

        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var passwordVisible by remember { mutableStateOf(false) }
        var isLoading by remember { mutableStateOf(false) }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        // Animation States
        val contentAlpha = remember { Animatable(0f) }
        val contentOffset = remember { Animatable(50f) }

        LaunchedEffect(Unit) {
            delay(200)
            contentAlpha.animateTo(1f, animationSpec = tween(800, easing = FastOutSlowInEasing))
            contentOffset.animateTo(0f, animationSpec = tween(800, easing = FastOutSlowInEasing))
        }

        // Google Sign-In Setup (Skip if in Preview)
        val gso = remember {
            GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken("YOUR_WEB_CLIENT_ID")
                .requestEmail()
                .build()
        }

        // Only initialize client if not in preview
        val googleSignInClient = remember {
            if (isInPreview) null else GoogleSignIn.getClient(context, gso)
        }

        val googleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && auth != null && googleSignInClient != null) {
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                handleGoogleResult(task, auth, onLoginSuccess, context) { error ->
                    errorMessage = error
                    isLoading = false
                }
            } else {
                isLoading = false
                errorMessage = "Google Sign-In cancelled."
            }
        }

        // --- UI Structure ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Zinc950),
            contentAlignment = Alignment.Center
        ) {
            // Ambient Background Glows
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

                Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Zinc900.copy(alpha = 0.9f))) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {

                        // Header
                        Box(modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(Red500.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Login, contentDescription = null, tint = Red500, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Welcome Back", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color.White)
                        Text("Sign in to manage your dashboard", fontFamily = Poppins, fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(24.dp))

                        // Error Message
                        if (errorMessage != null) {
                            Text(text = errorMessage ?: "", color = Red500, fontSize = 12.sp, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        // Inputs
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            OutlinedTextField(value = email, onValueChange = { email = it }, singleLine = true, leadingIcon = { Icon(Icons.Default.Email, null, tint = Zinc500, modifier = Modifier.size(18.dp)) }, placeholder = { Text("admin@blink.com", color = Zinc700) }, modifier = Modifier.fillMaxWidth(), colors = darkInputColors(), shape = RoundedCornerShape(12.dp))
                            OutlinedTextField(value = password, onValueChange = { password = it }, singleLine = true, visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(), leadingIcon = { Icon(Icons.Default.Lock, null, tint = Zinc500, modifier = Modifier.size(18.dp)) }, trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = null, tint = Zinc500, modifier = Modifier.size(18.dp)) } }, placeholder = { Text("••••••••", color = Zinc700) }, modifier = Modifier.fillMaxWidth(), colors = darkInputColors(), shape = RoundedCornerShape(12.dp))
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Forgot Password?", fontFamily = Poppins, fontSize = 12.sp, color = Red500, modifier = Modifier.align(Alignment.End))
                        Spacer(modifier = Modifier.height(24.dp))

                        // Login Button
                        Button(onClick = {
                            if (email.isBlank() || password.isBlank()) { errorMessage = "Please fill all fields"; return@Button }
                            if (isInPreview) return@Button // Skip logic in preview

                            isLoading = true; errorMessage = null
                            auth?.signInWithEmailAndPassword(email, password)?.addOnCompleteListener { task ->
                                isLoading = false
                                if (task.isSuccessful) onLoginSuccess() else errorMessage = task.exception?.localizedMessage ?: "Login Failed"
                            }
                        }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Red600), enabled = !isLoading) {
                            if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp) else Text("Sign In", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) { HorizontalDivider(modifier = Modifier.weight(1f), color = Zinc800); Text("  OR  ", color = Zinc700, fontSize = 10.sp, fontFamily = Poppins); HorizontalDivider(modifier = Modifier.weight(1f), color = Zinc800) }
                        Spacer(modifier = Modifier.height(16.dp))

                        // Google Button
                        OutlinedButton(onClick = {
                            if (isInPreview) return@OutlinedButton // Skip logic in preview
                            isLoading = true; errorMessage = null
                            googleSignInClient?.signInIntent?.let { googleLauncher.launch(it) }
                        }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White), border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(Zinc700, Zinc700)))) {
                            Image(painter = painterResource(id = R.drawable.ic_google), contentDescription = "Google Icon", modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sign in with Google", fontFamily = Poppins)
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                // ... (inside LoginScreen Column, at the bottom)

                // Footer Sign Up
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    Text("Don't have an account?", fontFamily = Poppins, fontSize = 12.sp, color = Zinc500)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Sign Up",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Red500,
                        modifier = Modifier.clickable { onSignUpClicked() } // THIS WAS ADDED
                    )
                }
            }
        }
    }
}

private fun handleGoogleResult(task: Task<GoogleSignInAccount>, auth: FirebaseAuth, onSuccess: () -> Unit, context: Context, onError: (String) -> Unit) {
    try {
        val account = task.getResult(Exception::class.java)
        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
        auth.signInWithCredential(credential).addOnCompleteListener { authTask ->
            if (authTask.isSuccessful) onSuccess() else onError(authTask.exception?.localizedMessage ?: "Google Auth Failed")
        }
    } catch (e: Exception) { onError(e.localizedMessage ?: "Google Sign In Failed") }
}

@Composable
fun darkInputColors() = TextFieldDefaults.colors(
    cursorColor = Red500, focusedTextColor = Color.White, unfocusedTextColor = Color.White,
    focusedContainerColor = Zinc950.copy(alpha = 0.5f), unfocusedContainerColor = Zinc950.copy(alpha = 0.5f),
    focusedIndicatorColor = Red500, unfocusedIndicatorColor = Zinc700,
    focusedLeadingIconColor = Zinc500, unfocusedLeadingIconColor = Zinc500,
    focusedPlaceholderColor = Zinc700, unfocusedPlaceholderColor = Zinc700
)

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun LoginScreenPreview() { LoginScreen() }