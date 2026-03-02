package com.example.blink.screens

import android.app.Activity
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.blink.R
import com.example.blink.ui.theme.CBTAppTheme
import kotlinx.coroutines.launch

data class OnboardingPage(
    val icon: ImageVector,
    val title: String,
    val description: String
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onNextClicked: () -> Unit = {}
) {
    CBTAppTheme {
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

        val pages = listOf(
            OnboardingPage(
                icon = Icons.Filled.AutoStories,
                title = "Welcome to Blink",
                description = "Your personal exam companion.\nRead. Reflect. Grow."
            ),
            OnboardingPage(
                icon = Icons.Filled.Lightbulb,
                title = "Smart Learning",
                description = "AI-powered quizzes tailored\njust for you."
            ),
            OnboardingPage(
                icon = Icons.Filled.TrendingUp,
                title = "Track Progress",
                description = "Visual insights to help you\nimprove every day."
            ),
            OnboardingPage(
                icon = Icons.Filled.EmojiEvents,
                title = "Achieve Goals",
                description = "Earn streaks, badges, and\nace your exams."
            )
        )

        val pagerState = rememberPagerState(pageCount = { pages.size })
        val scope = rememberCoroutineScope()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Zinc950),
            contentAlignment = Alignment.Center
        ) {
            // Ambient Background Glows
            Box(
                modifier = Modifier
                    .offset(x = (-100).dp, y = (-200).dp)
                    .size(350.dp)
                    .background(Red600.copy(alpha = 0.15f), shape = RoundedCornerShape(200.dp))
            )
            Box(
                modifier = Modifier
                    .offset(x = 120.dp, y = 250.dp)
                    .size(300.dp)
                    .background(Orange500.copy(alpha = 0.1f), shape = RoundedCornerShape(200.dp))
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Spacer(modifier = Modifier.weight(1f))

                // --- Horizontal Pager ---
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) { page ->
                    val pageData = pages[page]
                    val isVisible = pagerState.currentPage == page

                    val logoScale = remember { Animatable(0.5f) }
                    val logoRotation = remember { Animatable(-90f) }
                    val contentAlpha = remember { Animatable(0f) }

                    LaunchedEffect(isVisible) {
                        if (isVisible) {
                            logoScale.snapTo(0.5f)
                            logoRotation.snapTo(-90f)
                            contentAlpha.snapTo(0f)

                            // FASTER ANIMATIONS HERE
                            // Increased stiffness (300f vs 100f) makes it snappier
                            logoScale.animateTo(
                                1f,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f)
                            )
                            logoRotation.animateTo(
                                0f,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f)
                            )
                            // Reduced duration (300ms vs 600ms) makes text appear faster
                            contentAlpha.animateTo(
                                1f,
                                animationSpec = tween(300, easing = FastOutSlowInEasing)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        ) {
                            Box(
                                modifier = Modifier.graphicsLayer {
                                    scaleX = logoScale.value
                                    scaleY = logoScale.value
                                    rotationZ = logoRotation.value
                                },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(160.dp)
                                        .clip(RoundedCornerShape(40.dp))
                                        .background(Zinc900.copy(alpha = 0.6f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = pageData.icon,
                                        contentDescription = null,
                                        tint = Red500,
                                        modifier = Modifier.size(80.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(48.dp))

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.graphicsLayer { alpha = contentAlpha.value }
                            ) {
                                Text(
                                    text = pageData.title,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 32.sp,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = pageData.description,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 16.sp,
                                    lineHeight = 24.sp,
                                    color = Color.White.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // --- Controls: Indicators & Button ---
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 24.dp)
                    ) {
                        repeat(pagerState.pageCount) { iteration ->
                            val color = if (pagerState.currentPage == iteration) Red500 else Zinc700
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                        }
                    }

                    val isLastPage = pagerState.currentPage == pages.lastIndex

                    Button(
                        onClick = {
                            if (isLastPage) {
                                onNextClicked()
                            } else {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 32.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Red600, Red500)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isLastPage) "Get Started" else "Next",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun OnboardingScreenPreview() {
    OnboardingScreen()
}