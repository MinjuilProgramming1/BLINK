package com.example.blink.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.blink.R
import com.example.blink.ui.theme.CBTAppTheme
import kotlinx.coroutines.delay

// Define colors locally if not in your Theme.kt
val Zinc950 = Color(0xFF09090B)
val Zinc900 = Color(0xFF18181B)
val Zinc800 = Color(0xFF27272A)
val Red500 = Color(0xFFEF4444)
val Red600 = Color(0xFFDC2626)
val Zinc700 = Color(0xFF3F3F46) // <--- ADDED THIS
val Zinc500 = Color(0xFF71717A)

// In SplashScreen.kt
val Orange500 = Color(0xFFF97316)
val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

@Composable
fun SplashScreen() {
    CBTAppTheme {
        // --- 1. System UI Configuration (Dark Status Bar) ---
        val view = LocalView.current
        val context = LocalContext.current

        // This side effect runs once to update the system bars
        SideEffect {
            val window = (context as? Activity)?.window
            window?.let {
                // Tell the window to draw behind system bars
                WindowCompat.setDecorFitsSystemWindows(it, false)

                // Get the controller
                val controller = WindowCompat.getInsetsController(it, view)

                // Set Status Bar and Navigation Bar icons to LIGHT (White)
                // This makes them visible on the dark background
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }

        // --- 2. Splash Screen Content ---
        val letters = listOf("B", "L", "I", "N", "K")

        // Logo Animation
        val logoScale = remember { Animatable(0f) }
        val logoRotation = remember { Animatable(-180f) }

        LaunchedEffect(Unit) {
            // Animate logo entrance
            logoScale.animateTo(
                1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
            logoRotation.animateTo(
                0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }

        // Progress Bar Animation (Looping forever or until navigated away)
        val progressTransition = rememberInfiniteTransition(label = "Progress")
        val progressWidth by progressTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ProgressWidth"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Zinc950), // Dark background
            contentAlignment = Alignment.Center
        ) {
            // Ambient Background Blurs
            Box(
                modifier = Modifier
                    .offset(x = (-100).dp, y = (-150).dp)
                    .size(300.dp)
                    .background(Red600.copy(alpha = 0.15f), shape = RoundedCornerShape(150.dp))
            )
            Box(
                modifier = Modifier
                    .offset(x = 100.dp, y = 200.dp)
                    .size(300.dp)
                    .background(Color(0xFFF97316).copy(alpha = 0.15f), shape = RoundedCornerShape(150.dp))
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Logo Container
                Box(
                    modifier = Modifier
                        .graphicsLayer(
                            scaleX = logoScale.value,
                            scaleY = logoScale.value,
                            rotationZ = logoRotation.value
                        )
                        .padding(16.dp)
                        .background(Zinc900.copy(alpha = 0.5f), shape = RoundedCornerShape(24.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = "Logo",
                        tint = Red500,
                        modifier = Modifier.size(64.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Animated Letters
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    letters.forEachIndexed { index, letter ->
                        var visible by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) {
                            delay(200L * index)
                            visible = true
                        }

                        AnimatedVisibility(visible = visible, enter = fadeIn() + slideInVertically()) {
                            Text(
                                text = letter,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 48.sp,
                                color = Color.White
                            )
                        }
                    }
                    // Blinking Dot
                    val infiniteTransition = rememberInfiniteTransition(label = "Blink")
                    val alpha by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(animation = tween(1000), repeatMode = RepeatMode.Reverse),
                        label = "DotAlpha"
                    )
                    Text(
                        text = ".",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp,
                        color = Red500.copy(alpha = alpha)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Progress Line
                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .height(2.dp)
                        .background(Zinc800)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressWidth)
                            .height(2.dp)
                            .background(Brush.linearGradient(listOf(Color.Transparent, Red500, Color.Transparent)))
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun SplashScreenPreview() {
    SplashScreen()
}