package screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blink.R
import com.example.blink.ui.theme.CBTAppTheme
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onNextClicked: () -> Unit = {}
) {
    CBTAppTheme {
        val gradientBrush = Brush.linearGradient(
            colors = listOf(Color(0xFF121212), Color(0xFFB71C1C), Color(0xFF1C1C1C)),
            start = androidx.compose.ui.geometry.Offset(0f, 0f),
            end = androidx.compose.ui.geometry.Offset(1000f, 2000f)
        )

        val pages = listOf(
            Triple("Welcome to Blink", "Your personal exam companion.\nRead. Reflect. Grow.", R.drawable.logo_white_book),
            Triple("Plan Your Study", "Track progress, stay ahead.", R.drawable.logo_white_book),
            Triple("Achieve More", "Prepare efficiently and confidently.", R.drawable.logo_white_book)
        )

        val pagerState = rememberPagerState(initialPage = 0, pageCount = { pages.size })
        val coroutineScope = rememberCoroutineScope()

        Box(
            modifier = Modifier.fillMaxSize().background(gradientBrush)
        ) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                val scale = remember { Animatable(0.9f) }
                LaunchedEffect(Unit) {
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 1600, easing = LinearOutSlowInEasing)
                    )
                }

                val pageData = pages[page]

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(32.dp),
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 48.dp)
                ) {
                    Spacer(modifier = Modifier.height(48.dp))

                    Image(
                        painter = painterResource(id = pageData.third),
                        contentDescription = "Onboarding Image",
                        modifier = Modifier.size(240.dp).graphicsLayer(scaleX = scale.value, scaleY = scale.value)
                    )

                    Text(
                        text = pageData.first,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                        color = Color.White
                    )

                    Text(
                        text = pageData.second,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Normal,
                        fontSize = 18.sp,
                        lineHeight = 26.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (page == pages.lastIndex) {
                        Button(
                            onClick = onNextClicked,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                        ) {
                            Text("Get Started", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp)
            ) {
                repeat(pages.size) { index ->
                    val color = if (pagerState.currentPage == index) Color.White else Color.White.copy(alpha = 0.3f)
                    Box(
                        modifier = Modifier.size(8.dp).clip(CircleShape).background(color).clickable {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        }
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
