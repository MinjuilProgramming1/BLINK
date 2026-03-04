package com.example.blink.screens

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.example.blink.ui.theme.Poppins
import com.example.blink.ui.theme.Zinc950
import java.net.URLDecoder

@Composable
fun VideoPlayerScreen(
    videoId: String,
    videoTitle: String?,
    navController: NavController // NavController is required for the back button
) {
    // Decode the title if it was encoded in the navigation
    val decodedTitle = try {
        URLDecoder.decode(videoTitle, "UTF-8")
    } catch (e: Exception) {
        videoTitle
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
    ) {
        // Top App Bar with Back Button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = decodedTitle ?: "Video Player",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White
            )
        }

        // WebView for YouTube Video
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    webViewClient = WebViewClient() // Keeps navigation inside WebView
                    settings.javaScriptEnabled = true // Essential for YouTube
                    settings.domStorageEnabled = true

                    // Load the YouTube video in embed mode
                    // Assuming videoId is just the ID (e.g., "dQw4w9WgXcQ")
                    val iframeUrl = "https://www.youtube.com/embed/$videoId"

                    loadUrl(iframeUrl)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f) // Standard video aspect ratio
                .weight(1f) // Fills remaining space
        )
    }
}