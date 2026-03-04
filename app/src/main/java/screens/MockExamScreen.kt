package com.example.blink.screens

//import GlassCard
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.blink.components.GlassCard
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.MockExamViewModel
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MockExamScreen(
    subjectNames: String, // Comma separated string from navigation
    viewModel: MockExamViewModel = viewModel(),
    onBackClick: () -> Unit
) {
    val subjects = remember { subjectNames.split(",") }
    val state by viewModel.state

    // Start exam once
    LaunchedEffect(Unit) {
        viewModel.startExam(subjects)
    }

    // Handle Exam Finish
    if (state.isFinished) {
        MockResultScreen(
            totalQuestions = state.questions.size,
            score = viewModel.calculateScore(),
            onDone = onBackClick
        )
        return
    }

    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Orange500)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Preparing your exam...", color = Color.White, fontFamily = Poppins)
            }
        }
        return
    }

    val currentQuestion = state.questions.getOrNull(state.currentQuestionIndex)

    Scaffold(
        containerColor = Zinc950,
        topBar = {
            TopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Mock Exam",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = currentQuestion?.subject ?: "",
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            color = Zinc500
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.finishExam() // Cancel timer if user leaves early
                        onBackClick()
                    }) {
                        Icon(Icons.Filled.Close, "Close", tint = Color.White)
                    }
                },
                actions = {
                    // Timer
                    Text(
                        text = formatTime(state.timeRemainingInSeconds),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = if (state.timeRemainingInSeconds < 60) Red500 else Orange500,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Zinc950)
            )
        },
        bottomBar = {
            MockBottomBar(
                currentIndex = state.currentQuestionIndex,
                totalQuestions = state.questions.size,
                onPrev = { viewModel.previousQuestion() },
                onNext = { viewModel.nextQuestion() },
                onSubmit = { viewModel.finishExam() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Progress Bar
            LinearProgressIndicator(
                progress = { (state.currentQuestionIndex + 1).toFloat() / state.questions.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = Orange500,
                trackColor = Zinc800,
            )

            Spacer(modifier = Modifier.height(24.dp))

            currentQuestion?.let { question ->
                // Question Card
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Question ${state.currentQuestionIndex + 1}",
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            color = Orange500,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = question.questionText,
                            fontFamily = Poppins,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Options
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    question.options.forEachIndexed { index, option ->
                        val isSelected = state.selectedAnswers[question.id] == index
                        OptionItem(
                            text = option,
                            isSelected = isSelected,
                            onClick = { viewModel.selectAnswer(index) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OptionItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) Orange500 else Zinc800
    val bgColor = if (isSelected) Orange500.copy(alpha = 0.1f) else Zinc900

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(1.dp, borderColor, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = null,
                colors = RadioButtonDefaults.colors(
                    selectedColor = Orange500,
                    unselectedColor = Zinc600
                )
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                fontFamily = Poppins,
                fontSize = 15.sp,
                color = Color.White
            )
        }
    }
}

@Composable
fun MockBottomBar(
    currentIndex: Int,
    totalQuestions: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Zinc950,
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Prev Button
            OutlinedButton(
                onClick = onPrev,
                enabled = currentIndex > 0,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) {
                Icon(Icons.Filled.ArrowBack, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Prev", fontFamily = Poppins)
            }

            // Submit Button (show on last question)
            if (currentIndex == totalQuestions - 1) {
                Button(
                    onClick = onSubmit,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Red500)
                ) {
                    Text("Finish", fontFamily = Poppins, fontWeight = FontWeight.Bold)
                }
            } else {
                Text(
                    text = "${currentIndex + 1}/$totalQuestions",
                    fontFamily = Poppins,
                    color = Zinc500
                )
            }

            // Next Button
            Button(
                onClick = onNext,
                enabled = currentIndex < totalQuestions - 1,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Orange500)
            ) {
                Text("Next", fontFamily = Poppins, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}

@Composable
fun MockResultScreen(
    totalQuestions: Int,
    score: Int,
    onDone: () -> Unit
) {
    val percentage = if (totalQuestions > 0) (score * 100) / totalQuestions else 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Exam Finished!",
                fontFamily = Poppins,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(32.dp))

            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { 1f },
                    color = Zinc800,
                    strokeWidth = 12.dp,
                    modifier = Modifier.fillMaxSize()
                )
                CircularProgressIndicator(
                    progress = { (score.toFloat() / totalQuestions) },
                    color = if (percentage >= 50) Green500 else Red500,
                    strokeWidth = 12.dp,
                    modifier = Modifier.fillMaxSize()
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$score/$totalQuestions",
                        fontFamily = Poppins,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "$percentage%",
                        fontFamily = Poppins,
                        fontSize = 20.sp,
                        color = Zinc500
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = onDone,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Orange500),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .height(50.dp)
            ) {
                Text("Back to Home", fontFamily = Poppins, fontWeight = FontWeight.Bold)
            }
        }
    }
}

fun formatTime(seconds: Long): String {
    val minutes = TimeUnit.SECONDS.toMinutes(seconds)
    val secs = seconds % 60
    return String.format("%02d:%02d", minutes, secs)
}