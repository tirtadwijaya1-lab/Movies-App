package com.example.movieapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import io.github.ilyapavlovskii.multiplatform.youtubeplayer.SimpleYouTubePlayerOptionsBuilder
import io.github.ilyapavlovskii.multiplatform.youtubeplayer.YouTubePlayer
import io.github.ilyapavlovskii.multiplatform.youtubeplayer.YouTubePlayerHostState
import io.github.ilyapavlovskii.multiplatform.youtubeplayer.YouTubePlayerState
import io.github.ilyapavlovskii.multiplatform.youtubeplayer.YouTubeVideoId
import io.github.ilyapavlovskii.multiplatform.youtubeplayer.model.YouTubeExecCommand
import kotlin.time.Duration.Companion.seconds

@Composable
fun YoutubeVideoPlayer(
    youtubeVideoId: String,
    backdropPath: String,
    isStarted: Boolean,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hostState = remember { YouTubePlayerHostState() }

    if (!isStarted) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clickable(onClick = onStart),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("https://tmdb.org/t/p/w500$backdropPath")
                    .crossfade(true).build(),
                contentDescription = "Play trailer",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play trailer",
                tint = Color.White,
                modifier = Modifier.size(56.dp)
            )
        }
        return
    }

    LaunchedEffect(hostState.currentState, youtubeVideoId) {
        if (hostState.currentState is YouTubePlayerState.Ready && youtubeVideoId.isNotBlank()) {
            hostState.executeCommand(
                YouTubeExecCommand.LoadVideo(
                    videoId = YouTubeVideoId(youtubeVideoId),
                    startSeconds = 0.seconds
                )
            )
        }
    }

    YouTubePlayer(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f),
        hostState = hostState,
        options = SimpleYouTubePlayerOptionsBuilder.builder {
            autoplay(false)
            controls(true)
            fullscreen(true)
            rel(false)
        }
    )
}
