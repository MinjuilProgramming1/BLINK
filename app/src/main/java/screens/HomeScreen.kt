package screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blink.ui.theme.CBTAppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen() {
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

        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = Color(0xFF1C1C1C)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            "Daniel",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        Text(
                            "Learner Mode",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }

                    Divider(color = Color.White.copy(alpha = 0.2f))

                    DrawerItem("📈 Performance")
                    DrawerItem("📰 News")
                    DrawerItem("🎓 Tutorials")
                    DrawerItem("⚙️ Settings")
                    DrawerItem("💡 Tips & Tricks")
                    DrawerItem("📊 Analytics")
                    DrawerItem("⭐ Favorites")

                    Spacer(modifier = Modifier.weight(1f))

                    Divider(color = Color.White.copy(alpha = 0.2f))
                    DrawerItem("🚪 Logout")
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {},
                        navigationIcon = {
                            IconButton(
                                onClick = {
                                    scope.launch { drawerState.open() }
                                }
                            ) {
                                Icon(
                                    Icons.Default.Menu,
                                    contentDescription = "Menu",
                                    tint = Color.White
                                )
                            }
                        },
                        colors = topAppBarColors(containerColor = Color.Transparent)
                    )
                },
                bottomBar = { SleekBottomNav() }
            ) { paddingValues ->

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(gradientBrush)
                        .padding(paddingValues)
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {

                    Text(
                        text = "🎉 Welcome Back, Daniel!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = Color.White
                    )

                    Text(
                        text = "Ready to conquer today? Choose your path below.",
                        fontSize = 16.sp,
                        color = Color(0xFFB0B0B0)
                    )

                    MotivationalBanner()
                    DashboardGrid()
                }
            }
        }
    }
}

@Composable
fun DrawerItem(label: String) {
    Text(
        text = label,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(16.dp)
    )
}

@Composable
fun MotivationalBanner() {
    val quotes = listOf(
        "🚀 Keep pushing, success is near!",
        "🔥 Consistency beats intensity!",
        "📚 Every step counts toward mastery!",
        "🏆 Greatness is built daily!"
    )

    var currentQuoteIndex by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            currentQuoteIndex =
                (currentQuoteIndex + 1) % quotes.size
        }
    }

    Text(
        text = quotes[currentQuoteIndex],
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = Color(0xFFFF6B6B),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun DashboardGrid() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            SquareButton(
                "🧠 Quiz",
                "Test your skills with timed challenges.",
                Color(0xFFFF6B6B),
                Modifier.weight(1f)
            )

            SquareButton(
                "📚 Study",
                "Review notes and master concepts.",
                Color(0xFF4A90E2),
                Modifier.weight(1f)
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            SquareButton(
                "📄 Brochure",
                "Explore guides and exam tips.",
                Color(0xFF50E3C2),
                Modifier.weight(1f)
            )

            SquareButton(
                "🏅 Achievements",
                "Track milestones and unlock badges.",
                Color(0xFFF5A623),
                Modifier.weight(1f),
                extraContent = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Icon(Icons.Default.Star, null, tint = Color.Yellow)
                        Icon(Icons.Default.Star, null, tint = Color.Gray)
                        Icon(Icons.Default.Star, null, tint = Color.Gray)
                    }
                }
            )
        }
    }
}

@Composable
fun SquareButton(
    title: String,
    description: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    extraContent: @Composable (() -> Unit)? = null
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF2A2A2A)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.aspectRatio(1f),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            // TOP
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = accentColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            // CENTER
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = Color.White,
                    maxLines = 2
                )

                extraContent?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    it()
                }
            }

            // BOTTOM
            Button(
                onClick = { },
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    "Explore",
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun SleekBottomNav() {
    var selectedItem by remember { mutableStateOf(0) }

    val items = listOf(
        "Home" to Icons.Filled.Home,
        "Study" to Icons.Filled.School,
        "Quiz" to Icons.Filled.TaskAlt,
        "Profile" to Icons.Filled.Person
    )

    val glowColor = Color(0xFFFF6B6B)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF121212)),
        contentAlignment = Alignment.BottomCenter
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            items.forEachIndexed { index, item ->

                val isSelected = selectedItem == index

                val bgColor by animateColorAsState(
                    if (isSelected)
                        glowColor.copy(alpha = 0.2f)
                    else Color.Transparent
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { selectedItem = index }
                        .background(
                            color = bgColor,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        )
                ) {

                    Icon(
                        item.second,
                        contentDescription = item.first,
                        tint = if (isSelected)
                            glowColor
                        else Color(0xFFB0B0B0)
                    )

                    Text(
                        text = item.first,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected)
                            FontWeight.Bold
                        else FontWeight.Normal,
                        color = if (isSelected)
                            glowColor
                        else Color(0xFFB0B0B0)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    DashboardScreen()
}