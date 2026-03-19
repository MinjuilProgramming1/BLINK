package com.example.blink.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.blink.ui.theme.Zinc900

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Zinc900.copy(alpha = 0.7f),
                        Zinc900.copy(alpha = 0.4f)
                    )
                )
            )
            .padding(16.dp),
        content = content
    )
}

// NOTE: AnimatedCircularProgress is removed from here to avoid conflict.
// It is defined in your 'AnimatedCircularProgress.kt' file.