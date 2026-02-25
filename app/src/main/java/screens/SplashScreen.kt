package com.example.blink.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blink.R
import com.example.blink.ui.theme.CBTAppTheme

@Composable
fun SplashScreen() {
    CBTAppTheme {
        val gradientBrush = Brush.linearGradient(
            colors = listOf(Color(0xFF121212), Color(0xFFB71C1C), Color(0xFF1C1C1C)),
            start = Offset(0f, 0f),
            end = Offset(1000f, 2000f)
        )

        val scale = remember { Animatable(0.8f) }
        LaunchedEffect(Unit) {
            scale.animateTo(1f, animationSpec = tween(2000, easing = FastOutSlowInEasing))
        }

        Box(
            modifier = Modifier.fillMaxSize().background(gradientBrush),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(28.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.logo_white_book),
                    contentDescription = "Logo",
                    modifier = Modifier.size(280.dp).graphicsLayer(scaleX = scale.value, scaleY = scale.value)
                )
                Text("BLINK", fontWeight = FontWeight.Bold, fontSize = 36.sp, color = Color.White)
                Text("Read. Reflect. Grow.", fontSize = 18.sp, color = Color.White.copy(alpha = 0.85f))
                CircularProgressIndicator(color = Color(0xFFB71C1C), modifier = Modifier.padding(top = 40.dp))
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    SplashScreen()
}
