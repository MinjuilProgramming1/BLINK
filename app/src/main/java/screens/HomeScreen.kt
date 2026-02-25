package screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.blink.R

// ----------------------
// Custom Poppins Font
// ----------------------
val poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

// ----------------------
// Gradient Background
// ----------------------
val gradientBrush = Brush.linearGradient(
    colors = listOf(Color(0xFF121212), Color(0xFFB71C1C), Color(0xFF1C1C1C)),
    start = Offset(0f, 0f),
    end = Offset(1000f, 2000f)
)

// ----------------------
// Colors and accents
// ----------------------
val cardRed = Color(0xFFB71C1C)
val accentRed = Color(0xFFFF5252)
val outlineColor = Color.White.copy(alpha = 0.12f)

// ----------------------
// Dashboard Screen
// ----------------------
@Composable
fun DashboardScreen(navController: NavHostController, profileImage: Painter? = null) {
    // Root box now fills the entire window and draws the gradient behind system bars.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBrush)
            .systemBarsPadding() // keeps content away from status/navigation bars while background fills whole screen
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = { DashboardBottomNav(navController) }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Greeting Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (profileImage != null) {
                        Image(
                            painter = profileImage,
                            contentDescription = "Profile Picture",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.Gray)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.Gray)
                        )
                    }

                    Text(
                        "Good Morning",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = poppins,
                        color = Color.White
                    )
                }

                // Stats Row
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    SmallStatCard(
                        value = "12",
                        label = "Day Streak",
                        icon = Icons.Outlined.CalendarToday,
                        modifier = Modifier.weight(1f)
                    )
                    SmallStatCard(
                        value = "2.5",
                        label = "Hours Today",
                        icon = Icons.Outlined.Alarm,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Progress Card
                BlockProgressCard(
                    title = "Quadratic Equation",
                    progress = 0.6f,
                    icon = Icons.Outlined.Check
                )

                // Recent Activity
                Text(
                    "Recent Activity",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = poppins,
                    color = Color.White
                )
                RecentActivityCard(
                    title = "Last Quiz Taken",
                    description = "Recent assessment",
                    result = "60%"
                )
            }
        }
    }
}

// ----------------------
// Empty Page Placeholder
// ----------------------
@Composable
fun EmptyPage(title: String, navController: NavHostController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBrush)
            .systemBarsPadding()
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = { DashboardBottomNav(navController) }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontFamily = poppins,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

// ----------------------
// Small Stat Card
// ----------------------
@Composable
fun SmallStatCard(
    value: String,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.elevatedCardColors(containerColor = cardRed),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.height(100.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    label,
                    fontSize = 14.sp,
                    fontFamily = poppins,
                    fontWeight = FontWeight.Normal,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    value,
                    fontSize = 24.sp,
                    fontFamily = poppins,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

// ----------------------
// Block Progress Card (uniform-shaped bars, outlined unfilled parts)
// ----------------------
@Composable
fun BlockProgressCard(
    title: String,
    progress: Float,
    icon: ImageVector
) {
    Card(
        colors = CardDefaults.elevatedCardColors(containerColor = cardRed),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        elevation = CardDefaults.cardElevation(10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Title row with improved checkmark
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(accentRed),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = "Completed",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    fontFamily = poppins,
                    color = Color.White
                )
            }

            // Progress percentage
            Text(
                text = "${(progress * 100).toInt()}%",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = poppins,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            // Uniform bars: same rounded shape and height; unfilled bars are outlined
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val totalBars = 20
                val filledBars = (totalBars * progress).toInt()
                val barCorner = RoundedCornerShape(8.dp)

                for (i in 0 until totalBars) {
                    if (i < filledBars) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(28.dp)
                                .clip(barCorner)
                                .background(accentRed)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(28.dp)
                                .clip(barCorner)
                                .background(Color.Transparent)
                                .border(BorderStroke(1.dp, outlineColor), shape = barCorner)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "View Progress",
                    fontSize = 16.sp,
                    fontFamily = poppins,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

// ----------------------
// Recent Activity Card (static percentage)
// ----------------------
@Composable
fun RecentActivityCard(title: String, description: String, result: String) {
    Card(
        colors = CardDefaults.elevatedCardColors(containerColor = cardRed),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Check,
                        contentDescription = "Completed",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        title,
                        fontSize = 16.sp,
                        fontFamily = poppins,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        description,
                        fontSize = 14.sp,
                        fontFamily = poppins,
                        fontWeight = FontWeight.Normal,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.2f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    result,
                    fontSize = 14.sp,
                    fontFamily = poppins,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

// ----------------------
// Bottom Navigation with oval background matching original size/position
// and pop animation for items when selection changes
// ----------------------
@Composable
fun DashboardBottomNav(navController: NavHostController) {

    val items = listOf(
        "dashboard" to Icons.Filled.Home,
        "quiz" to Icons.Filled.Quiz,
        "settings" to Icons.Filled.Settings
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navBrush = Brush.verticalGradient(
        colors = listOf(cardRed, cardRed.copy(alpha = 0.9f), Color.White.copy(alpha = 0.05f))
    )

    // Match original size/position: same horizontal padding, vertical padding, shadow and rounded corner
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .shadow(14.dp, RoundedCornerShape(32.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(navBrush, RoundedCornerShape(32.dp))
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (route, icon) ->
                val isSelected = currentRoute == route

                // pop animation: scale with spring for a snappy pop when selected
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.18f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )

                val tint by animateColorAsState(
                    targetValue = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
                    animationSpec = tween(300)
                )

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(if (isSelected) accentRed else Color.Transparent)
                        .clickable {
                            if (currentRoute != route) {
                                navController.navigate(route) {
                                    launchSingleTop = true
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    restoreState = true
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = route,
                        tint = tint,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

// ----------------------
// Navigation Graph
// ----------------------
@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "dashboard") {
        composable("dashboard") { DashboardScreen(navController) }
        composable("quiz") { EmptyPage("Quiz", navController) }
        composable("settings") { EmptyPage("Settings", navController) }
    }
}

// ----------------------
// Preview
// ----------------------
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardPreview() {
    AppNavGraph()
}
