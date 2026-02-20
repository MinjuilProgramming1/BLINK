package com.example.blink.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blink.R
import com.example.blink.ui.theme.CBTAppTheme

val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

@Composable
fun SplashScreen() {
    CBTAppTheme {
        val gradientBrush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF121212),
                Color(0xFFB71C1C),
                Color(0xFF1C1C1C)
            ),
            start = Offset(0f, 0f),
            end = Offset(1000f, 2000f)
        )

        val scale = remember { Animatable(0.8f) }
        LaunchedEffect(Unit) {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradientBrush),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 60.dp)
            ) {
                // Logo centered and scaled
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .graphicsLayer(scaleX = scale.value, scaleY = scale.value),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_white_book),
                        contentDescription = "White Book Logo",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // App name
                Text(
                    text = "BLINK",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    color = Color.White
                )

                // Tagline
                Text(
                    text = "Read. Reflect. Grow.",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 18.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )

                // Progress indicator
                CircularProgressIndicator(
                    color = Color(0xFFB71C1C),
                    modifier = Modifier.padding(top = 40.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    SplashScreen()
}
