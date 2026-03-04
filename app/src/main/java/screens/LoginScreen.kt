package com.example.blink.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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

// --- UI Color Palette ---
private val TealGlow = Color(0xFF14B8A6)
private val TealLight = Color(0xFF5EEAD4)
private val SunYellow = Color(0xFFFACC15)
private val SunsetOrange = Color(0xFFF97316)
private val SunsetRed = Color(0xFFEF4444)
private val DeepBackground = Color(0xFF09090B)

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit = {},
    onForgotPasswordClicked: () -> Unit = {},
    onSignUpClicked: () -> Unit = {}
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
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var passwordVisible by remember { mutableStateOf(false) }
        var isLoading by remember { mutableStateOf(false) }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        val contentAlpha = remember { Animatable(0f) }
        val contentOffset = remember { Animatable(50f) }

        LaunchedEffect(Unit) {
            delay(200)
            contentAlpha.animateTo(1f, animationSpec = tween(800, easing = FastOutSlowInEasing))
            contentOffset.animateTo(0f, animationSpec = tween(800, easing = FastOutSlowInEasing))
        }

        val gso = remember {
            GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken("YOUR_WEB_CLIENT_ID") // TODO: Replace
                .requestEmail()
                .build()
        }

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

        Box(
            modifier = Modifier.fillMaxSize().background(DeepBackground),
            contentAlignment = Alignment.Center
        ) {
            // Glows
            Box(modifier = Modifier.offset(x = (-100).dp, y = (-200).dp).size(350.dp).background(TealGlow.copy(alpha = 0.15f), shape = RoundedCornerShape(200.dp)))
            Box(modifier = Modifier.offset(x = 120.dp, y = 250.dp).size(300.dp).background(SunsetOrange.copy(alpha = 0.08f), shape = RoundedCornerShape(200.dp)))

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
                            Icon(Icons.Filled.Login, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Welcome Back", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Color.White)
                        Text("Sign in to manage your dashboard", fontFamily = Poppins, fontSize = 13.sp, color = Zinc500)
                        Spacer(modifier = Modifier.height(28.dp))

                        if (errorMessage != null) {
                            Text(text = errorMessage ?: "", color = SunsetRed, fontSize = 12.sp, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            CustomInputField(email, { email = it }, "admin@blink.com", Icons.Default.Email, false)
                            CustomInputField(password, { password = it }, "••••••••", Icons.Default.Lock, true, passwordVisible) { passwordVisible = !passwordVisible }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Forgot Password?", fontFamily = Poppins, fontSize = 12.sp, color = TealLight, fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.End).clickable { onForgotPasswordClicked() })
                        Spacer(modifier = Modifier.height(24.dp))

                        // Button
                        Button(
                            onClick = {
                                if (email.isBlank() || password.isBlank()) { errorMessage = "Please fill all fields"; return@Button }
                                if (isInPreview) return@Button
                                isLoading = true; errorMessage = null
                                auth?.signInWithEmailAndPassword(email, password)?.addOnCompleteListener { task ->
                                    isLoading = false
                                    if (task.isSuccessful) onLoginSuccess() else errorMessage = task.exception?.localizedMessage ?: "Login Failed"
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
                                else Text("Sign In", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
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
                            onClick = {
                                if (isInPreview) return@OutlinedButton
                                isLoading = true; errorMessage = null
                                googleSignInClient?.signInIntent?.let { googleLauncher.launch(it) }
                            },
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
                Spacer(modifier = Modifier.weight(1f))

                Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.padding(bottom = 32.dp)) {
                    Text("Don't have an account?", fontFamily = Poppins, fontSize = 13.sp, color = Zinc500)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Sign Up", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TealLight, modifier = Modifier.clickable { onSignUpClicked() })
                }
            }
        }
    }
}

// MARKED PRIVATE TO AVOID CONFLICTS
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
        value = value, onValueChange = onValueChange, singleLine = true,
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
        modifier = Modifier.fillMaxWidth().background(Zinc950.copy(alpha = 0.3f), RoundedCornerShape(16.dp)).drawBehind {
            val strokeWidth = if (isFocused) 2.dp.toPx() else 1.dp.toPx()
            drawRoundRect(brush = borderBrush, style = Stroke(width = strokeWidth), cornerRadius = CornerRadius(16.dp.toPx()))
        },
        colors = TextFieldDefaults.colors(cursorColor = TealLight, focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent),
        shape = RoundedCornerShape(16.dp), interactionSource = interactionSource
    )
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

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun LoginScreenPreview() { LoginScreen() }