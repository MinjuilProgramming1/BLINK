package com.example.blink.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.blink.ui.theme.*
import com.example.blink.viewmodel.SubjectSelectionViewModel

data class SubjectItem(
    val name: String,
    val icon: ImageVector,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectSelectionScreen(
    title: String = "Select Subject",
    subtitle: String = "Choose a subject",
    cardSubtitle: String = "10 Questions", // Fallback text
    isMultiSelectEnabled: Boolean = false,
    minSelection: Int = 1,
    maxSelection: Int = 1,
    viewModel: SubjectSelectionViewModel = viewModel(),
    onSubjectSelected: (String) -> Unit = {},
    onSubjectsSelected: (List<String>) -> Unit = {},
    onBackClick: () -> Unit
) {
    val subjects = listOf(
        SubjectItem("Mathematics", Icons.Filled.Calculate, Red500),
        SubjectItem("English", Icons.Filled.MenuBook, Orange500),
        SubjectItem("Physics", Icons.Filled.Science, Yellow500),
        SubjectItem("Chemistry", Icons.Filled.Biotech, Green500),
        SubjectItem("Biology", Icons.Filled.Grass, Color(0xFF009688)),
        SubjectItem("Economics", Icons.Filled.TrendingUp, Color(0xFF2196F3)),
        SubjectItem("Geography", Icons.Filled.Public, Color(0xFF673AB7)),
        SubjectItem("Literature", Icons.Filled.AutoStories, Color(0xFFE91E63)),
        SubjectItem("Government", Icons.Filled.AccountBalance, Color(0xFF795548)),
        SubjectItem("Commerce", Icons.Filled.Store, Color(0xFF607D8B)),
        SubjectItem("Accounting", Icons.Filled.AttachMoney, Color(0xFF4CAF50)),
        SubjectItem("Civic Ed", Icons.Filled.School, Color(0xFFFF5722)),
        SubjectItem("Computer", Icons.Filled.Computer, Color(0xFF00BCD4)),
        SubjectItem("Agric Sci", Icons.Filled.Agriculture, Color(0xFF8BC34A)),
        SubjectItem("History", Icons.Filled.HistoryEdu, Color(0xFF9C27B0)),
        SubjectItem("CRS", Icons.Filled.Church, Color(0xFFFFEB3B)),
        SubjectItem("IRS", Icons.Filled.Mosque, Color(0xFFF44336)),
        SubjectItem("French", Icons.Filled.Language, Color(0xFF3F51B5)),
        SubjectItem("Further Math", Icons.Filled.Functions, Color(0xFFFF9800)),
        SubjectItem("Yoruba", Icons.Filled.RecordVoiceOver, Color(0xFF009688))
    )

    var selectedSubjects by remember { mutableStateOf(setOf<String>()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun toggleSelection(subjectName: String) {
        val currentSelection = selectedSubjects.toMutableSet()
        if (currentSelection.contains(subjectName)) {
            currentSelection.remove(subjectName)
            errorMessage = null
        } else {
            if (currentSelection.size < maxSelection) {
                currentSelection.add(subjectName)
                errorMessage = null
            } else {
                errorMessage = "You can select up to $maxSelection subjects only."
                return
            }
        }
        selectedSubjects = currentSelection
    }

    val isButtonVisible = isMultiSelectEnabled && selectedSubjects.size >= minSelection

    Scaffold(
        containerColor = Zinc950,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Zinc950)
            )
        },
        bottomBar = {
            if (isMultiSelectEnabled) {
                Column(
                    modifier = Modifier
                        .background(Zinc950)
                        .padding(16.dp)
                ) {
                    errorMessage?.let { error ->
                        Text(
                            text = error,
                            color = Red500,
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )
                    }

                    AnimatedVisibility(
                        visible = isButtonVisible,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
                    ) {
                        Button(
                            onClick = {
                                if (selectedSubjects.size >= minSelection) {
                                    onSubjectsSelected(selectedSubjects.toList())
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Orange500)
                        ) {
                            Text(
                                text = "Start Mock",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = if (isMultiSelectEnabled) "$subtitle (Min: $minSelection, Max: $maxSelection)" else subtitle,
                fontFamily = Poppins,
                fontSize = 14.sp,
                color = Zinc500
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(subjects) { subject ->
                    val isSelected = selectedSubjects.contains(subject.name)

                    // Logic to determine subtitle
                    val dynamicCount = viewModel.subjectCounts[subject.name]
                    val displaySubtitle = if (dynamicCount != null) {
                        "$dynamicCount Questions"
                    } else {
                        cardSubtitle
                    }

                    SubjectCard(
                        subject = subject,
                        isSelected = isSelected,
                        isMultiSelectMode = isMultiSelectEnabled,
                        subtitle = displaySubtitle,
                        onClick = {
                            if (isMultiSelectEnabled) {
                                toggleSelection(subject.name)
                            } else {
                                onSubjectSelected(subject.name)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SubjectCard(
    subject: SubjectItem,
    isSelected: Boolean = false,
    isMultiSelectMode: Boolean = false,
    subtitle: String = "10 Questions",
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) Orange500 else Zinc800
    val borderWidth = if (isSelected) 2.dp else 1.dp

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(borderWidth, borderColor, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Zinc800),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            Column(horizontalAlignment = Alignment.Start) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(subject.color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        subject.icon,
                        "${subject.name} icon",
                        tint = subject.color,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(subject.name, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.White)
                Text(subtitle, fontFamily = Poppins, fontSize = 11.sp, color = Zinc500)
            }

            if (isMultiSelectMode && isSelected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Selected",
                    tint = Orange500,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
    }
}