package com.example.blink.screens

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.blink.ui.theme.Poppins
import com.example.blink.ui.theme.Zinc500
import com.example.blink.ui.theme.Zinc800
import com.example.blink.ui.theme.Zinc900

// --- UI Color Palette ---
private val TealGlow = Color(0xFF14B8A6)
private val TealLight = Color(0xFF5EEAD4)
private val DeepBackground = Color(0xFF09090B)

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

@SuppressLint("RestrictedApi")
@Composable
fun SleekBottomNavBar(
    navController: NavController,
    currentRoute: String?
) {
    val items = listOf(
        BottomNavItem("Home", Icons.Outlined.Home, "dashboard"),
        BottomNavItem("Quiz", Icons.Outlined.TaskAlt, "quiz"),
        BottomNavItem("Stats", Icons.Outlined.EmojiEvents, "achievement"),
        BottomNavItem("Profile", Icons.Outlined.Person, "profile")
    )

    val selectedIndex = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    var rowWidth by remember { mutableStateOf(0f) }
    val density = LocalDensity.current

    // Animate the position of the sliding background pill
    val indicatorOffset by animateFloatAsState(
        targetValue = if (rowWidth == 0f) 0f else (rowWidth / items.size) * selectedIndex,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "IndicatorOffset"
    )

    // Floating Container
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Zinc900.copy(alpha = 0.95f))
                .border(1.dp, Zinc800.copy(alpha = 0.5f), RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp)
            ) {
                // --- Sliding Pill Indicator ---
                if (rowWidth > 0f) {
                    val itemWidth = rowWidth / items.size
                    Box(
                        modifier = Modifier
                            .offset(x = with(density) { indicatorOffset.toDp() })
                            .width(with(density) { itemWidth.toDp() })
                            .height(56.dp)
                            .padding(horizontal = 12.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(TealGlow.copy(alpha = 0.1f)) // Subtle glow background
                    )
                }

                // --- Navigation Items Row ---
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { size -> rowWidth = size.width.toFloat() },
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { index, item ->
                        NavItemAdvanced(
                            icon = item.icon,
                            label = item.label,
                            isSelected = selectedIndex == index,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.NavItemAdvanced(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) TealLight else Zinc500,
        animationSpec = tween(300),
        label = "IconColorAnim"
    )

    // Bouncy scale animation for selection
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.15f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ScaleAnim"
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // Column uses animated visibility for the text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.offset(y = if (isSelected) (-4).dp else 0.dp) // Slight shift up when selected
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier
                    .scale(scale)
                    .size(22.dp)
            )

            // Text appears only when selected
            AnimatedVisibility(
                visible = isSelected,
                enter = fadeIn(animationSpec = tween(200)) + slideInVertically(
                    initialOffsetY = { it / 2 },
                    animationSpec = tween(200)
                ),
                exit = fadeOut(animationSpec = tween(200)) + slideOutVertically(
                    targetOffsetY = { it / 2 },
                    animationSpec = tween(200)
                )
            ) {
                Text(
                    text = label,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = iconColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}