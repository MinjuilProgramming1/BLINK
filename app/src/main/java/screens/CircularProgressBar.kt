package com.example.blink.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blink.ui.theme.Poppins

// --- Local Color Definitions (Warm Yellow Theme) ---
private val SunYellow = Color(0xFFFACC15)
private val SunsetOrange = Color(0xFFF97316)
private val Zinc800 = Color(0xFF27272A)
private val Zinc500 = Color(0xFF71717A)

@Composable
fun AnimatedCircularProgress(
    modifier: Modifier = Modifier,
    progress: Float,
    progressColor: Color = SunYellow, // Fallback color
    progressBrush: Brush? = null, // Optional: Pass a custom gradient
    backgroundColor: Color = Zinc800,
    strokeWidth: Dp = 10.dp,
    animationDuration: Int = 1500,
    title: String = "",
    subtitle: String = "",
    titleSize: TextUnit = 28.sp,
    subtitleSize: TextUnit = 12.sp,
    titleColor: Color = Color.White,
    subtitleColor: Color = Zinc500
) {
    var animationPlayed by remember { mutableStateOf(false) }

    val animatedProgress by animateFloatAsState(
        targetValue = if (animationPlayed) progress else 0f,
        animationSpec = tween(durationMillis = animationDuration, easing = EaseOutCubic),
        label = "progress"
    )

    LaunchedEffect(Unit) {
        animationPlayed = true
    }

    // Default to a Bright Yellow/Orange Sweep Gradient
    val finalBrush = progressBrush ?: Brush.sweepGradient(
        colors = listOf(SunYellow, SunsetOrange),
        center = Offset.Unspecified // Center calculated automatically in DrawScope
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            // Background Arc
            drawArc(
                color = backgroundColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(strokeWidth.toPx(), cap = StrokeCap.Round)
            )

            // Progress Arc (Yellow/Orange Gradient)
            drawArc(
                brush = finalBrush,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(strokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (title.isNotEmpty()) {
                Text(
                    text = title,
                    fontSize = titleSize,
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    fontFamily = Poppins
                )
            }
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    fontSize = subtitleSize,
                    color = subtitleColor,
                    fontFamily = Poppins
                )
            }
        }
    }
}