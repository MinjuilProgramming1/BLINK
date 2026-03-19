package com.example.blink.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.example.blink.data.MockExam
import com.example.blink.data.Question
import com.example.blink.ui.theme.*
import kotlinx.coroutines.delay
//import kotlin.math.lerp as mathLerp

// --- Constants & Theme ---
val OrangePrimary = Color(0xFFFF6B00)
val OrangeGlow = Color(0xFFFF8C42)
val SuccessGreen = Color(0xFF10B981)
val ErrorRed = Color(0xFFFF4D4D)
val Zinc950 = Color(0xFF09090B)
val Zinc900 = Color(0xFF18181B)
val Zinc800 = Color(0xFF27272A)
val Zinc700 = Color(0xFF3F3F46)
val Zinc500 = Color(0xFF71717A)
val Zinc400 = Color(0xFFA1A1AA)
val Zinc300 = Color(0xFFD4D4D8)

fun formatTime(seconds: Long): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", mins, secs)
}

@Composable
fun MockExamScreen(
    subjectNames: String,
    allExams: List<MockExam>,
    onBackClick: () -> Unit
) {
    // --- Sound Helper ---
    val toneGenerator = remember {
        try { ToneGenerator(AudioManager.STREAM_MUSIC, 100) } catch (e: Exception) { null }
    }
    DisposableEffect(Unit) { onDispose { toneGenerator?.release() } }

    // --- Data Preparation ---
    val selectedSubjects = subjectNames.split(",").map { it.trim().lowercase() }

    val mixedQuestions = remember(allExams, selectedSubjects) {
        val list = mutableListOf<Question>()
        allExams.filter { exam ->
            val sub = exam.subject?.trim()?.lowercase() ?: ""
            selectedSubjects.contains(sub) && exam.status == "Active"
        }.forEach { exam ->
            exam.questions?.forEach { q -> list.add(q.copy(subject = exam.subject)) }
        }
        list.shuffled()
    }

    // --- State ---
    var currentIndex by remember { mutableStateOf(0) }
    var selectedAnswers by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var bookmarkedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isSubmitted by remember { mutableStateOf(false) }
    var showResult by remember { mutableStateOf(false) }
    var showQuestionMap by remember { mutableStateOf(false) }

    val totalDurationSecs = 3600L
    var timeLeft by remember { mutableStateOf(totalDurationSecs) }

    // --- Timer Logic ---
    LaunchedEffect(key1 = timeLeft, key2 = isSubmitted) {
        if (!isSubmitted && timeLeft > 0) {
            delay(1000L)
            timeLeft--
            if (timeLeft <= 10 && timeLeft > 0) {
                try { toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200) } catch (_: Exception) {}
            } else if (timeLeft == 0L) {
                isSubmitted = true
                try { toneGenerator?.startTone(ToneGenerator.TONE_CDMA_CALL_SIGNAL_ISDN_PAT3, 500) } catch (_: Exception) {}
            }
        }
    }

    // --- Derived State ---
    val score = remember(selectedAnswers, mixedQuestions, isSubmitted) {
        if (isSubmitted) {
            mixedQuestions.count { q -> selectedAnswers[q.id.toString()] == q.answers?.find { it.correct }?.id.toString() }
        } else 0
    }

    // --- UI ---
    if (mixedQuestions.isEmpty()) {
        EmptyExamState(subjectNames, onBackClick)
        return
    }

    val progress = (currentIndex + 1).toFloat() / mixedQuestions.size

    // Dynamic Gradient for Progress Bar
    val progressGradient = remember(progress) {
        val startColor = when {
            progress < 0.33f -> ErrorRed
            progress < 0.66f -> Color(0xFFFFC107)
            else -> SuccessGreen
        }
        val endColor = when {
            progress < 0.33f -> Color(0xFFFF8C42)
            progress < 0.66f -> OrangePrimary
            else -> Color(0xFF34D399)
        }
        Brush.horizontalGradient(listOf(startColor, endColor))
    }

    Box(modifier = Modifier.fillMaxSize().background(Zinc950)) {
        Column(modifier = Modifier.fillMaxSize()) {

            // --- Premium Header ---
            PremiumExamHeader(
                timeLeft = timeLeft,
                totalTime = totalDurationSecs,
                progress = progress,
                progressGradient = progressGradient,
                onBackClick = onBackClick,
                onMapClick = { showQuestionMap = true }
            )

            if (showResult) {
                PremiumResultScreen(
                    score = score,
                    total = mixedQuestions.size,
                    onRetry = {
                        selectedAnswers = emptyMap()
                        bookmarkedIds = emptySet()
                        isSubmitted = false
                        showResult = false
                        currentIndex = 0
                        timeLeft = totalDurationSecs
                    },
                    onFinish = onBackClick
                )
            } else {
                // --- Question Content ---
                AnimatedContent(
                    targetState = currentIndex,
                    transitionSpec = {
                        if (targetState > initialState) {
                            slideInHorizontally { width -> width } togetherWith slideOutHorizontally { width -> -width }
                        } else {
                            slideInHorizontally { width -> -width } togetherWith slideOutHorizontally { width -> width }
                        }.using(SizeTransform(clip = false))
                    },
                    modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                    label = "QuestionTransition"
                ) { targetIndex ->
                    val question = mixedQuestions[targetIndex]
                    PremiumQuestionCard(
                        index = targetIndex,
                        total = mixedQuestions.size,
                        question = question,
                        selectedId = selectedAnswers[question.id.toString()],
                        isBookmarked = bookmarkedIds.contains(question.id.toString()),
                        isSubmitted = isSubmitted,
                        onAnswerSelected = { ansId ->
                            if (!isSubmitted) {
                                selectedAnswers = selectedAnswers + (question.id.toString() to ansId)
                            }
                        },
                        onBookmarkToggle = {
                            val id = question.id.toString()
                            bookmarkedIds = if (bookmarkedIds.contains(id)) bookmarkedIds - id else bookmarkedIds + id
                        }
                    )
                }

                // --- Navigation ---
                EnhancedNavigationControls(
                    currentIndex = currentIndex,
                    totalQuestions = mixedQuestions.size,
                    isSubmitted = isSubmitted,
                    selectedAnswersCount = selectedAnswers.size,
                    onPrevClick = { if (currentIndex > 0) currentIndex-- },
                    onNextClick = { if (currentIndex < mixedQuestions.size - 1) currentIndex++ },
                    onSubmitClick = { isSubmitted = true },
                    onViewResultClick = { showResult = true }
                )
            }
        }

        if (showQuestionMap) {
            QuestionMapBottomSheet(
                questions = mixedQuestions,
                selectedAnswers = selectedAnswers,
                bookmarkedIds = bookmarkedIds,
                currentIndex = currentIndex,
                onQuestionClick = { index ->
                    currentIndex = index
                    showQuestionMap = false
                },
                onDismiss = { showQuestionMap = false }
            )
        }
    }
}

// --- Premium Header with Rotating Border ---
// --- Premium Exam Header with Bright Pulsing Glowing Border ---
@Composable
fun PremiumExamHeader(
    timeLeft: Long,
    totalTime: Long,
    progress: Float,
    progressGradient: Brush,
    onBackClick: () -> Unit,
    onMapClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "HeaderAnim")

    // 1. Color Transition based on Time
    val timeFraction = (timeLeft.toFloat() / totalTime).coerceIn(0f, 1f)
    val timerColor = lerp(ErrorRed, OrangePrimary, timeFraction)

    // 2. Slow breathing scale pulse
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // 3. Glow alpha pulse (brightness)
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Zinc950)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Rounded.Close, "Close", tint = Color.White, modifier = Modifier.size(26.dp))
            }

            Spacer(Modifier.weight(1f))

            // Animated Timer Box with glowing border
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = if (timeLeft < 60) pulseScale else 1f
                        scaleY = if (timeLeft < 60) pulseScale else 1f
                    }
                    .drawWithCache {
                        val cornerRadius = 16.dp.toPx()
                        val borderWidth = 3.dp.toPx()

                        // Bright glowing brush around edges
                        val borderBrush = Brush.sweepGradient(
                            colors = listOf(
                                timerColor.copy(alpha = glowAlpha),
                                timerColor.copy(alpha = glowAlpha * 0.8f),
                                timerColor.copy(alpha = glowAlpha)
                            ),
                            center = Offset(size.width / 2f, size.height / 2f)
                        )

                        onDrawBehind {
                            // Timer body
                            drawRoundRect(
                                color = Zinc900,
                                cornerRadius = CornerRadius(cornerRadius)
                            )

                            // Glowing border pulse around all edges
                            drawRoundRect(
                                brush = borderBrush,
                                cornerRadius = CornerRadius(cornerRadius),
                                style = Stroke(width = borderWidth)
                            )
                        }
                    }
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = timerColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = formatTime(timeLeft),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        color = timerColor,
                        fontSize = 18.sp,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(Modifier.weight(1f))
            IconButton(onClick = onMapClick) {
                Icon(Icons.Rounded.Dashboard, "View All", tint = Zinc400, modifier = Modifier.size(24.dp))
            }
        }

        Spacer(Modifier.height(16.dp))

        // Gradient Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Zinc800)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .background(progressGradient)
            )
        }
    }
}

// --- Premium Question Card ---
@Composable
fun PremiumQuestionCard(
    index: Int,
    total: Int,
    question: Question,
    selectedId: String?,
    isBookmarked: Boolean,
    isSubmitted: Boolean,
    onAnswerSelected: (String) -> Unit,
    onBookmarkToggle: () -> Unit
) {
    val silverGradient = Brush.linearGradient(
        colors = listOf(Zinc700, Zinc400, Zinc700)
    )

    Column(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Question ${index + 1} of $total",
                    fontFamily = Poppins,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                if (question.subject.isNotEmpty()) {
                    Text(
                        text = question.subject,
                        fontFamily = Poppins,
                        color = Zinc500,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            IconButton(onClick = onBookmarkToggle) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = "Bookmark",
                    tint = if (isBookmarked) Color(0xFFFFD700) else Zinc500,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, silverGradient, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(Zinc900),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = question.text ?: "",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    fontSize = 18.sp,
                    lineHeight = 26.sp
                )
                Spacer(Modifier.height(28.dp))

                question.answers?.forEach { answer ->
                    val isSelected = selectedId == answer.id.toString()
                    val isCorrect = answer.correct

                    AnimatedAnswerOption(
                        text = answer.text ?: "",
                        isSelected = isSelected,
                        isCorrect = isCorrect,
                        isSubmitted = isSubmitted,
                        onClick = { onAnswerSelected(answer.id.toString()) }
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
fun AnimatedAnswerOption(
    text: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    isSubmitted: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "Scale"
    )

    val bgColor = when {
        isSubmitted && isCorrect -> SuccessGreen
        isSubmitted && isSelected && !isCorrect -> ErrorRed
        isSelected -> OrangePrimary
        else -> Zinc950
    }

    val contentColor = when {
        isSubmitted && (isCorrect || isSelected) -> Color.White
        isSelected -> Color.White
        else -> Zinc300
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable(interactionSource = interactionSource, indication = null, enabled = !isSubmitted, onClick = onClick)
            .padding(vertical = 18.dp, horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .border(2.dp, contentColor, CircleShape)
                .padding(3.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Box(Modifier.fillMaxSize().background(contentColor, CircleShape))
            }
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text = text,
            fontFamily = Poppins,
            color = contentColor,
            fontSize = 15.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

// --- Navigation Controls (Kept consistent but tweaked colors) ---
@Composable
fun EnhancedNavigationControls(
    currentIndex: Int,
    totalQuestions: Int,
    isSubmitted: Boolean,
    selectedAnswersCount: Int,
    onPrevClick: () -> Unit,
    onNextClick: () -> Unit,
    onSubmitClick: () -> Unit,
    onViewResultClick: () -> Unit
) {
    val isLastQuestion = currentIndex == totalQuestions - 1

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Transparent, Zinc950)))
            .padding(top = 16.dp, bottom = 28.dp, start = 16.dp, end = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NavArrowButton(
                icon = Icons.Rounded.ArrowBackIosNew,
                label = "Prev",
                enabled = currentIndex > 0,
                onClick = onPrevClick
            )

            if (isSubmitted) {
                Button(
                    onClick = onViewResultClick,
                    modifier = Modifier.height(54.dp).weight(1f).padding(horizontal = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary),
                    elevation = ButtonDefaults.buttonElevation(8.dp)
                ) {
                    Text("View Results", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            } else {
                if (isLastQuestion) {
                    Button(
                        onClick = onSubmitClick,
                        modifier = Modifier.height(54.dp).weight(1f).padding(horizontal = 12.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary),
                        elevation = ButtonDefaults.buttonElevation(8.dp),
                        enabled = selectedAnswersCount == totalQuestions
                    ) {
                        Text("Submit Exam", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            if (!isLastQuestion && !isSubmitted) {
                NavArrowButton(
                    icon = Icons.Rounded.ArrowForwardIos,
                    label = "Next",
                    enabled = true,
                    onClick = onNextClick
                )
            } else {
                Spacer(modifier = Modifier.width(52.dp))
            }
        }
    }
}

@Composable
fun NavArrowButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.9f else 1f, label = "scale")
    val alpha = if (enabled) 1f else 0.3f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(interactionSource = interactionSource, indication = null, enabled = enabled, onClick = onClick)
            .scale(scale)
            .alpha(alpha)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(Zinc800.copy(alpha = 0.5f), CircleShape)
                .border(1.dp, Zinc700.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontFamily = Poppins, color = Zinc400, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

// --- Result Screen & Bottom Sheet (Polished) ---

@Composable
fun PremiumResultScreen(score: Int, total: Int, onRetry: () -> Unit, onFinish: () -> Unit) {
    val percentage = if (total > 0) (score * 100 / total) else 0
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(percentage) {
        animatedProgress.animateTo(percentage / 100f, animationSpec = tween(1200, easing = FastOutSlowInEasing))
    }

    val resultColor = if (percentage >= 50) SuccessGreen else ErrorRed
    val resultGradient = Brush.linearGradient(listOf(resultColor, resultColor.copy(alpha = 0.6f)))

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).background(Zinc950),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Session Complete!", fontFamily = Poppins, color = Zinc400, fontSize = 14.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(24.dp))

        Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
            // Background track
            CircularProgressIndicator(
                progress = 1f,
                modifier = Modifier.fillMaxSize(),
                color = Zinc800,
                strokeWidth = 10.dp,
                strokeCap = StrokeCap.Round
            )
            // Animated Progress
            CircularProgressIndicator(
                progress = animatedProgress.value,
                modifier = Modifier.fillMaxSize(),
                color = resultColor,
                strokeWidth = 10.dp,
                strokeCap = StrokeCap.Round
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$percentage%", fontFamily = Poppins, color = Color.White, fontSize = 52.sp, fontWeight = FontWeight.Black)
                Text("Score", fontFamily = Poppins, color = Zinc500, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(Modifier.height(32.dp))

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(Zinc900), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(24.dp), Arrangement.SpaceEvenly) {
                StatItem("Correct", score.toString(), SuccessGreen)
                StatItem("Wrong", (total - score).toString(), ErrorRed)
                StatItem("Total", total.toString(), Color.White)
            }
        }

        Spacer(Modifier.height(40.dp))

        Button(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(Zinc800),
            border = BorderStroke(1.dp, Zinc700)
        ) {
            Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Try Again", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }

        Spacer(Modifier.height(12.dp))

        TextButton(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
            Text("Exit Exam", fontFamily = Poppins, color = Zinc500, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontFamily = Poppins, color = color, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(label, fontFamily = Poppins, color = Zinc500, fontSize = 12.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionMapBottomSheet(
    questions: List<Question>,
    selectedAnswers: Map<String, String>,
    bookmarkedIds: Set<String>,
    currentIndex: Int,
    onQuestionClick: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Zinc900,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(Modifier.padding(top = 12.dp).size(40.dp, 4.dp).background(Zinc700, RoundedCornerShape(2.dp)))
        }
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text("Navigator", fontFamily = Poppins, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Green = Answered, Yellow = Bookmarked", fontFamily = Poppins, color = Zinc500, fontSize = 12.sp)
            Spacer(Modifier.height(16.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.height(300.dp)
            ) {
                itemsIndexed(questions) { index, question ->
                    val isAnswered = selectedAnswers.containsKey(question.id.toString())
                    val isBookmarked = bookmarkedIds.contains(question.id.toString())
                    val isCurrent = index == currentIndex

                    val bg = when {
                        isCurrent -> OrangePrimary
                        isBookmarked -> Color(0xFFFFD700)
                        isAnswered -> SuccessGreen
                        else -> Zinc800
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(bg, RoundedCornerShape(12.dp))
                            .clickable { onQuestionClick(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            fontFamily = Poppins,
                            color = if (isBookmarked && !isCurrent) Color.Black else Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun EmptyExamState(subjectNames: String, onBackClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Zinc950), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.HourglassEmpty, null, tint = Zinc600, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(16.dp))
            Text("No Active Exams", fontFamily = Poppins, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Check back later for ${subjectNames.replace(",", " & ")}", fontFamily = Poppins, color = Zinc500, fontSize = 14.sp)
            Spacer(Modifier.height(24.dp))
            Button(onClick = onBackClick, colors = ButtonDefaults.buttonColors(Zinc800)) { Text("Go Back", fontFamily = Poppins) }
        }
    }
}