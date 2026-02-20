package screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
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
//import com.example.blink.ui.theme.Poppins   // import the shared font family

@Composable
fun OnboardingScreen(
    onNextClicked: () -> Unit = {}
) {
    CBTAppTheme {
        val gradientBrush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF121212), // dark
                Color(0xFFB71C1C), // deep red
                Color(0xFF1C1C1C)  // dark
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
                verticalArrangement = Arrangement.spacedBy(32.dp),
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
            ) {
                // Enlarged logo with animation
                Image(
                    painter = painterResource(id = R.drawable.logo_white_book),
                    contentDescription = "Blink Logo",
                    modifier = Modifier
                        .size(240.dp)
                        .graphicsLayer(scaleX = scale.value, scaleY = scale.value)
                )

                // Title
                Text(
                    text = "Welcome to Blink",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    color = Color.White
                )

                // Subtitle / tagline
                Text(
                    text = "Your personal exam companion.\nRead. Reflect. Grow.",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 18.sp,
                    lineHeight = 26.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                // CTA button: black with silver gradient border
                Button(
                    onClick = onNextClicked,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black
                    ),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFD9D9D9), Color(0xFFB0B0B0)) // silver gradient
                        )
                    )
                ) {
                    Text(
                        text = "Get Started",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingScreenPreview() {
    OnboardingScreen()
}
