package com.example.blink.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

object SubjectIconMapper {
    fun getIconForSubject(name: String): ImageVector {
        return when (name.lowercase()) {
            "mathematics", "further math" -> Icons.Filled.Calculate
            "english" -> Icons.Filled.MenuBook
            "physics" -> Icons.Filled.Science
            "chemistry" -> Icons.Filled.Biotech
            "biology", "agric sci" -> Icons.Filled.Grass
            "economics", "commerce", "accounting" -> Icons.Filled.AttachMoney
            "geography" -> Icons.Filled.Public
            "literature" -> Icons.Filled.AutoStories
            "government", "civic ed", "history" -> Icons.Filled.AccountBalance
            "computer" -> Icons.Filled.Computer
            "crs", "irs" -> Icons.Filled.Church
            "french", "yoruba" -> Icons.Filled.Translate
            else -> Icons.Filled.School
        }
    }
}