package com.example.blink.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blink.data.Subject
import com.example.blink.ui.theme.*
import kotlinx.coroutines.delay

private val SelectionOrange = Color(0xFFFF6B00)
private val SelectionGlow = Color(0xFFFF8C42)

// UPDATED: Added FLASHCARDS
enum class SubjectDisplayMode {
    TOPICS, EXAMS, FLASHCARDS, DEFAULT
}

@Composable
fun SubjectSelectionScreen(
    title: String,
    subtitle: String,
    displayMode: SubjectDisplayMode,
    subjects: List<Subject>,
    modifier: Modifier = Modifier,
    isMultiSelectEnabled: Boolean = false,
    minSelection: Int = 1,
    maxSelection: Int = 1,
    onSubjectSelected: ((String) -> Unit)? = null,
    onSubjectsSelected: ((List<String>) -> Unit)? = null,
    onBackClick: () -> Unit
) {
    var selectedSubjects by remember { mutableStateOf(setOf<Subject>()) }
    val isSelectionValid = selectedSubjects.size in minSelection..maxSelection

    var isHeaderVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(100)
        isHeaderVisible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
            .padding(24.dp)
    ) {
        AnimatedVisibility(visible = isHeaderVisible, enter = fadeIn(tween(600))) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier
                        .clickable { onBackClick() }
                        .size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = title,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = Color.White
                    )
                    Text(
                        text = if (isMultiSelectEnabled) "Select $minSelection to $maxSelection subjects" else subtitle,
                        fontFamily = Poppins,
                        fontSize = 14.sp,
                        color = Zinc400
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(subjects) { subject ->
                val isSelected = selectedSubjects.contains(subject)

                SubjectSelectionCard(
                    subject = subject,
                    isSelected = isSelected,
                    isMultiSelectMode = isMultiSelectEnabled,
                    displayMode = displayMode,
                    onClick = {
                        if (isMultiSelectEnabled) {
                            val newSet = selectedSubjects.toMutableSet()
                            if (isSelected) {
                                newSet.remove(subject)
                            } else {
                                if (newSet.size < maxSelection) {
                                    newSet.add(subject)
                                }
                            }
                            selectedSubjects = newSet.toSet()
                        } else {
                            onSubjectSelected?.invoke(subject.name)
                        }
                    }
                )
            }
        }

        if (isMultiSelectEnabled) {
            AnimatedVisibility(
                visible = isSelectionValid,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                Button(
                    onClick = {
                        onSubjectsSelected?.invoke(selectedSubjects.map { it.name })
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SelectionOrange),
                    enabled = isSelectionValid
                ) {
                    Text(
                        text = "Proceed with ${selectedSubjects.size} Subjects",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SubjectSelectionCard(
    subject: Subject,
    isSelected: Boolean,
    isMultiSelectMode: Boolean,
    displayMode: SubjectDisplayMode,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) SelectionOrange else Zinc800
    val bgColor = if (isSelected) SelectionGlow.copy(alpha = 0.15f) else Zinc900

    // UPDATED: Added FLASHCARDS logic
    val subtitleText = when (displayMode) {
        SubjectDisplayMode.TOPICS -> "${subject.topicCount} Topics"
        SubjectDisplayMode.EXAMS -> "${subject.examCount} Exams"
        SubjectDisplayMode.FLASHCARDS -> "${subject.flashcardCount} Cards"
        SubjectDisplayMode.DEFAULT -> "Available"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clickable { onClick() }
            .border(1.5.dp, borderColor, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Icon(
                imageVector = subject.icon,
                contentDescription = subject.name,
                tint = if (isSelected) SelectionOrange else Zinc500,
                modifier = Modifier.size(32.dp)
            )

            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(
                    text = subject.name,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = if (isSelected) Color.White else Zinc200
                )
                Text(
                    text = subtitleText,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = if (isSelected) Color.White.copy(alpha = 0.8f) else Zinc500
                )
            }

            if (isSelected && isMultiSelectMode) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = SelectionOrange,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
    }
}