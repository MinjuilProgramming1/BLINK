package com.example.blink.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@Composable
fun VideoPlayerScreen(
    videoId: String,
    videoTitle: String?
) {
    // Decode the title because URLs can't have spaces, so we encoded them before navigation
    val decodedTitle = remember(videoTitle) {
        try {
            URLDecoder.decode(videoTitle, StandardCharsets.UTF_8.toString())
        } catch (e: Exception) {
            videoTitle
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc950)
    ) {
        // YouTube Player View
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            factory = { context ->
                YouTubePlayerView(context).apply {
                    addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                        override fun onReady(youTubePlayer: YouTubePlayer) {
                            // Load the video at 0 seconds
                            youTubePlayer.loadVideo(videoId, 0f)
                        }
                    })
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Video Info Section
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "Now Playing",
                fontFamily = Poppins,
                color = Zinc500,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = decodedTitle ?: "Lesson",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Additional description or controls can go here
            Text(
                text = "Pay close attention to the concepts explained in this video. They will be relevant to your quizzes.",
                fontFamily = Poppins,
                color = Zinc500,
                fontSize = 14.sp
            )
        }
    }
}