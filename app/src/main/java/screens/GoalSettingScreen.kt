package com.example.blink.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.DashboardViewModel

import kotlinx.coroutines.launch

@Composable
fun GoalSettingScreen(navController: NavController) {
    // Get the existing ViewModel instance to read/update the goal
    val viewModel: DashboardViewModel = viewModel()

    // Initialize selected state from the ViewModel
    var selectedGoal by remember { mutableStateOf(viewModel.dailyGoalMinutes) }

    // Keep selectedGoal in sync with ViewModel (in case it loads after screen opens)
    LaunchedEffect(viewModel.dailyGoalMinutes) {
        selectedGoal = viewModel.dailyGoalMinutes
    }

    val goalOptions = listOf(
        Pair("Casual", 30),   // 30 mins
        Pair("Regular", 60),  // 1 hour
        Pair("Serious", 120), // 2 hours
        Pair("Intense", 180)  // 3 hours
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
            .padding(24.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Set Daily Goal",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "How much time do you want to spend learning today?",
            fontFamily = Poppins,
            color = Zinc400,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Goal Options
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            goalOptions.forEach { (name, minutes) ->
                GoalOptionItem(
                    title = name,
                    subtitle = formatTime(minutes),
                    selected = selectedGoal == minutes,
                    onClick = { selectedGoal = minutes }
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Save Button
        Button(
            onClick = {
                viewModel.setDailyGoal(selectedGoal)
                navController.popBackStack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Orange500)
        ) {
            Text(
                text = "Save Goal",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                fontSize = 16.sp
            )
        }
    }
}

private fun formatTime(minutes: Int): String {
    val hours = minutes / 60
    val mins = minutes % 60
    return if (hours > 0) {
        "${hours}h ${if (mins > 0) "${mins}m" else ""} per day"
    } else {
        "${mins}m per day"
    }
}

@Composable
fun GoalOptionItem(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    val backgroundColor = if (selected) Orange500.copy(alpha = 0.2f) else Zinc900
    val borderColor = if (selected) Orange500 else Zinc800

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp),
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = title, fontFamily = Poppins, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = subtitle, fontFamily = Poppins, color = Zinc500, fontSize = 12.sp)
            }
            if (selected) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Orange500)
            }
        }
    }
}