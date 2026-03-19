//package com.example.blink.screens
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.border
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.itemsIndexed
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.foundation.verticalScroll
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.text.style.TextDecoration
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.lifecycle.viewmodel.compose.viewModel
//import com.example.blink.ui.theme.*
//import com.example.blink.viewmodel.StudyViewModel
//
//// --- Screen 1: Topic List ---
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun TopicListScreen(
//    subjectName: String,
//    viewModel: StudyViewModel = viewModel(),
//    onTopicClick: (Int) -> Unit,
//    onBackClick: () -> Unit
//) {
//    LaunchedEffect(subjectName) {
//        viewModel.loadTopics(subjectName)
//    }
//
//    Scaffold(
//        containerColor = Zinc950,
//        topBar = {
//            TopAppBar(
//                title = { Text(subjectName, fontFamily = Poppins, fontWeight = FontWeight.Bold, color = Color.White) },
//                navigationIcon = {
//                    IconButton(onClick = onBackClick) { Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White) }
//                },
//                colors = TopAppBarDefaults.topAppBarColors(containerColor = Zinc950)
//            )
//        }
//    ) { padding ->
//        Column(
//            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()
//        ) {
//            Text("20 Topics Available", fontFamily = Poppins, color = Zinc500, fontSize = 14.sp)
//            Spacer(modifier = Modifier.height(16.dp))
//            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
//                itemsIndexed(viewModel.topics) { index, topic ->
//                    TopicItem(index = index + 1, topic = topic) {
//                        onTopicClick(topic.id)
//                    }
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun TopicItem(index: Int, topic: StudyTopic, onClick: () -> Unit) {
//    Card(
//        modifier = Modifier.fillMaxWidth().clickable { onClick() },
//        shape = RoundedCornerShape(16.dp),
//        colors = CardDefaults.cardColors(containerColor = Zinc800)
//    ) {
//        Row(
//            modifier = Modifier.padding(16.dp),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Box(
//                modifier = Modifier.size(40.dp).background(Orange500, RoundedCornerShape(12.dp)),
//                contentAlignment = Alignment.Center
//            ) {
//                Text("$index", fontFamily = Poppins, fontWeight = FontWeight.Bold, color = Color.White)
//            }
//            Spacer(modifier = Modifier.width(16.dp))
//            Column {
//                Text(topic.title, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 15.sp)
//                Text(topic.description, fontFamily = Poppins, color = Zinc500, fontSize = 12.sp, maxLines = 1)
//            }
//        }
//    }
//}
//
//// --- Screen 2: Lesson Detail ---
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun LessonDetailScreen(
//    subjectName: String,
//    topicId: Int,
//    viewModel: StudyViewModel = viewModel(),
//    onStartQuiz: () -> Unit,
//    onBackClick: () -> Unit
//) {
//    LaunchedEffect(topicId) {
//        viewModel.loadTopic(subjectName, topicId)
//    }
//    val topic = viewModel.currentTopic
//
//    Scaffold(
//        containerColor = Zinc950,
//        topBar = {
//            TopAppBar(
//                title = { Text(topic?.title ?: "Loading...", fontFamily = Poppins, fontWeight = FontWeight.Bold, color = Color.White) },
//                navigationIcon = {
//                    IconButton(onClick = onBackClick) { Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White) }
//                },
//                colors = TopAppBarDefaults.topAppBarColors(containerColor = Zinc950)
//            )
//        },
//        bottomBar = {
//            BottomAppBar(containerColor = Zinc950, contentPadding = PaddingValues(16.dp)) {
//                Button(
//                    onClick = onStartQuiz,
//                    modifier = Modifier.fillMaxWidth().height(50.dp),
//                    shape = RoundedCornerShape(14.dp),
//                    colors = ButtonDefaults.buttonColors(containerColor = Orange500)
//                ) {
//                    Text("Proceed to Quiz", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 16.sp)
//                }
//            }
//        }
//    ) { padding ->
//        Column(
//            modifier = Modifier.padding(padding).padding(20.dp).verticalScroll(rememberScrollState())
//        ) {
//            Text(topic?.content ?: "", fontFamily = Poppins, color = Color.White.copy(alpha = 0.9f), fontSize = 15.sp, lineHeight = 24.sp)
//        }
//    }
//}
//
//// --- Screen 3: Quiz ---
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun TopicQuizScreen(
//    subjectName: String,
//    topicId: Int,
//    viewModel: StudyViewModel = viewModel(),
//    onSubmit: () -> Unit,
//    onBackClick: () -> Unit
//) {
//    LaunchedEffect(topicId) {
//        viewModel.loadTopic(subjectName, topicId)
//    }
//    val topic = viewModel.currentTopic
//    val answers = viewModel.userAnswers
//
//    Scaffold(
//        containerColor = Zinc950,
//        topBar = {
//            TopAppBar(
//                title = { Text("Quiz: ${topic?.title}", fontFamily = Poppins, color = Color.White) },
//                navigationIcon = {
//                    IconButton(onClick = onBackClick) { Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White) }
//                },
//                colors = TopAppBarDefaults.topAppBarColors(containerColor = Zinc950)
//            )
//        },
//        bottomBar = {
//            BottomAppBar(containerColor = Zinc950, contentPadding = PaddingValues(16.dp)) {
//                Button(
//                    onClick = onSubmit,
//                    modifier = Modifier.fillMaxWidth().height(50.dp),
//                    shape = RoundedCornerShape(14.dp),
//                    colors = ButtonDefaults.buttonColors(containerColor = Orange500)
//                ) {
//                    Text("Submit Answers", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 16.sp)
//                }
//            }
//        }
//    ) { padding ->
//        Column(modifier = Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState())) {
//            topic?.quizQuestions?.forEachIndexed { qIndex, question ->
//                Text("Question ${qIndex + 1}", fontFamily = Poppins, color = Orange500, fontWeight = FontWeight.Bold)
//                Spacer(modifier = Modifier.height(4.dp))
//                Text(question.question, fontFamily = Poppins, color = Color.White, fontSize = 16.sp)
//                Spacer(modifier = Modifier.height(12.dp))
//
//                question.options.forEachIndexed { optIndex, option ->
//                    Row(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(vertical = 4.dp)
//                            .clip(RoundedCornerShape(12.dp))
//                            .background(if (answers[qIndex] == optIndex) Orange500.copy(alpha = 0.2f) else Zinc800)
//                            .border(1.dp, if (answers[qIndex] == optIndex) Orange500 else Zinc800, RoundedCornerShape(12.dp))
//                            .clickable { viewModel.setAnswer(qIndex, optIndex) }
//                            .padding(16.dp),
//                        verticalAlignment = Alignment.CenterVertically
//                    ) {
//                        RadioButton(
//                            selected = answers[qIndex] == optIndex,
//                            onClick = { viewModel.setAnswer(qIndex, optIndex) },
//                            colors = RadioButtonDefaults.colors(selectedColor = Orange500, unselectedColor = Zinc500)
//                        )
//                        Spacer(modifier = Modifier.width(8.dp))
//                        Text(option, fontFamily = Poppins, color = Color.White)
//                    }
//                }
//                Spacer(modifier = Modifier.height(24.dp))
//            }
//        }
//    }
//}
//
//// --- Screen 4: Result & References ---
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun QuizResultScreen(
//    passed: Boolean,
//    topicId: Int,
//    viewModel: StudyViewModel = viewModel(),
//    onNextTopic: (Int) -> Unit,
//    onRetry: () -> Unit,
//    onBackToSubjects: () -> Unit
//) {
//    val topic = viewModel.currentTopic
//
//    Scaffold(containerColor = Zinc950) { padding ->
//        Column(
//            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Spacer(modifier = Modifier.height(40.dp))
//
//            Icon(
//                imageVector = if (passed) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
//                contentDescription = null,
//                tint = if (passed) Green500 else Red500,
//                modifier = Modifier.size(100.dp)
//            )
//
//            Spacer(modifier = Modifier.height(24.dp))
//
//            Text(
//                text = if (passed) "Congratulations!" else "Keep Practicing!",
//                fontFamily = Poppins,
//                fontWeight = FontWeight.Bold,
//                fontSize = 28.sp,
//                color = Color.White
//            )
//
//            Text(
//                text = "You scored ${viewModel.quizScore}/5",
//                fontFamily = Poppins,
//                fontSize = 16.sp,
//                color = Zinc500
//            )
//
//            Spacer(modifier = Modifier.height(32.dp))
//
//            if (passed) {
//                Card(
//                    modifier = Modifier.fillMaxWidth(),
//                    shape = RoundedCornerShape(16.dp),
//                    colors = CardDefaults.cardColors(containerColor = Zinc800)
//                ) {
//                    Column(modifier = Modifier.padding(20.dp)) {
//                        Text("Further References", fontFamily = Poppins, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
//                        Spacer(modifier = Modifier.height(16.dp))
//
//                        topic?.references?.forEach { ref ->
//                            Row(
//                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
//                                verticalAlignment = Alignment.CenterVertically
//                            ) {
//                                Icon(
//                                    imageVector = if (ref.type == "Video") Icons.Filled.PlayCircleFilled else Icons.Filled.Article,
//                                    contentDescription = null,
//                                    tint = Orange500,
//                                    modifier = Modifier.size(28.dp)
//                                )
//                                Spacer(modifier = Modifier.width(12.dp))
//                                Column {
//                                    Text(ref.title, fontFamily = Poppins, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
//                                    Text(ref.type, fontFamily = Poppins, color = Zinc500, fontSize = 12.sp)
//                                }
//                            }
//                        }
//                    }
//                }
//            }
//
//            Spacer(modifier = Modifier.weight(1f))
//
//            if (passed) {
//                Button(
//                    onClick = { onNextTopic(topicId + 1) },
//                    modifier = Modifier.fillMaxWidth().height(54.dp),
//                    shape = RoundedCornerShape(14.dp),
//                    colors = ButtonDefaults.buttonColors(containerColor = Orange500)
//                ) {
//                    Text("Next Topic", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 16.sp)
//                }
//            } else {
//                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
//                    OutlinedButton(
//                        onClick = onRetry,
//                        modifier = Modifier.weight(1f).height(54.dp),
//                        shape = RoundedCornerShape(14.dp),
//                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Orange500)
//                    ) {
//                        Text("Retry Quiz", fontFamily = Poppins, fontWeight = FontWeight.Bold)
//                    }
//                    Button(
//                        onClick = onRetry, // Should ideally go back to Lesson
//                        modifier = Modifier.weight(1f).height(54.dp),
//                        shape = RoundedCornerShape(14.dp),
//                        colors = ButtonDefaults.buttonColors(containerColor = Zinc800)
//                    ) {
//                        Text("Review Lesson", fontFamily = Poppins, fontWeight = FontWeight.Bold)
//                    }
//                }
//            }
//            Spacer(modifier = Modifier.height(20.dp))
//        }
//    }
//}