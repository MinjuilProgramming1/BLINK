package com.example.blink.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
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

// --- UI Color Palette ---
private val TealGlow = Color(0xFF14B8A6)
private val TealLight = Color(0xFF5EEAD4)
private val SunYellow = Color(0xFFFACC15)
private val SunsetOrange = Color(0xFFF97316)
private val SunsetRed = Color(0xFFEF4444)
private val DeepBackground = Color(0xFF09090B)

// Zinc Shades
//private val Zinc900 = Color(0xFF18181B)
//private val Zinc800 = Color(0xFF27272A

// Font
val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

@Composable
fun SplashScreen() {
    CBTAppTheme {
        // --- 1. System UI Configuration ---
        val view = LocalView.current
        val context = LocalContext.current

        SideEffect {
            val window = (context as? Activity)?.window
            window?.let {
                WindowCompat.setDecorFitsSystemWindows(it, false)
                val controller = WindowCompat.getInsetsController(it, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }

        // --- 2. Animations ---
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

        // Progress Bar Animation
        val progressTransition = rememberInfiniteTransition(label = "Progress")
        val progressWidth by progressTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2000, easing = LinearEasing), // Faster flow
                repeatMode = RepeatMode.Restart
            ),
            label = "ProgressWidth"
        )

        // --- 3. UI Structure ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepBackground),
            contentAlignment = Alignment.Center
        ) {
            // Ambient Background Glows (Matching Dashboard/Login)
            Box(
                modifier = Modifier
                    .offset(x = (-100).dp, y = (-150).dp)
                    .size(300.dp)
                    .background(TealGlow.copy(alpha = 0.15f), shape = RoundedCornerShape(150.dp))
            )
            Box(
                modifier = Modifier
                    .offset(x = 100.dp, y = 200.dp)
                    .size(300.dp)
                    .background(SunsetOrange.copy(alpha = 0.1f), shape = RoundedCornerShape(150.dp))
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Logo Container with Glassmorphism
                Box(
                    modifier = Modifier
                        .graphicsLayer(
                            scaleX = logoScale.value,
                            scaleY = logoScale.value,
                            rotationZ = logoRotation.value
                        )
                        .clip(RoundedCornerShape(32.dp))
                        .background(Zinc900.copy(alpha = 0.7f))
                        .border(1.dp, Zinc800.copy(alpha = 0.5f), RoundedCornerShape(32.dp))
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Inner Gradient Box for Icon
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(SunYellow, SunsetOrange, SunsetRed)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = "Logo",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                // Animated Letters
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    letters.forEachIndexed { index, letter ->
                        var visible by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) {
                            delay(150L * index) // Faster stagger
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

                    // Blinking Dot (Teal Accent)
                    val infiniteTransition = rememberInfiniteTransition(label = "Blink")
                    val alpha by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(animation = tween(800), repeatMode = RepeatMode.Reverse),
                        label = "DotAlpha"
                    )
                    Text(
                        text = ".",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp,
                        color = TealLight.copy(alpha = alpha)
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))

                // Progress Line (Gradient Animation)
                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Zinc800)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressWidth)
                            .height(4.dp)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(SunYellow, SunsetOrange, SunsetRed)
                                )
                            )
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