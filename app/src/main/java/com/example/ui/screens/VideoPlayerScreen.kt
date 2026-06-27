package com.example.ui.screens

import android.widget.VideoView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.MediaItem
import com.example.player.AuraPlayerEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun VideoPlayerScreen(
    videoItem: MediaItem,
    onBack: () -> Unit,
    accentColor: Color
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }
    var currentPositionMs by remember { mutableStateOf(0L) }
    var durationMs by remember { mutableStateOf(1L) }
    var showControls by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var speed by remember { mutableStateOf(1.0f) }

    // Double tap ripple indicators
    var showLeftRewindAnim by remember { mutableStateOf(false) }
    var showRightFastForwardAnim by remember { mutableStateOf(false) }

    // Reference to underlying VideoView and MediaPlayer
    var videoViewInstance by remember { mutableStateOf<VideoView?>(null) }
    var mediaPlayerInstance by remember { mutableStateOf<android.media.MediaPlayer?>(null) }

    // Timer to hide controls automatically after 4 seconds of inactivity
    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying) {
            delay(4000)
            showControls = false
        }
    }

    // Periodic progress checker
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            videoViewInstance?.let { view ->
                currentPositionMs = view.currentPosition.toLong()
                durationMs = view.duration.toLong().coerceAtLeast(1L)
            }
            delay(250)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("video_player_root")
    ) {
        // Underlay Video Rendering View
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    setVideoPath(videoItem.pathOrUrl)
                    setOnPreparedListener { mp ->
                        durationMs = mp.duration.toLong()
                        mediaPlayerInstance = mp
                        try {
                            mp.setPlaybackParams(mp.playbackParams.setSpeed(speed))
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        start()
                        isPlaying = true
                    }
                    setOnCompletionListener {
                        isPlaying = false
                        currentPositionMs = durationMs
                    }
                }
            },
            update = { view ->
                videoViewInstance = view
            },
            modifier = Modifier.fillMaxSize()
        )

        // Custom Double-Tap Gestures Detector Panel (Netflix Skipping + Controls Toggle)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isLocked) {
                    detectTapGestures(
                        onDoubleTap = { offset ->
                            if (!isLocked) {
                                val width = size.width
                                if (offset.x < width / 2) {
                                    // Rewind 10s
                                    showLeftRewindAnim = true
                                    videoViewInstance?.let { view ->
                                        val newPos = (view.currentPosition - 10000).coerceAtLeast(0)
                                        view.seekTo(newPos)
                                        currentPositionMs = newPos.toLong()
                                    }
                                } else {
                                    // Fast Forward 10s
                                    showRightFastForwardAnim = true
                                    videoViewInstance?.let { view ->
                                        val newPos = (view.currentPosition + 10000).coerceAtMost(view.duration)
                                        view.seekTo(newPos)
                                        currentPositionMs = newPos.toLong()
                                    }
                                }
                            }
                        },
                        onTap = {
                            showControls = !showControls
                        }
                    )
                }
        )

        // Subtitles Overlay Layer (Extract subtitle from lyrics parameter)
        val activeSubtitle = remember(currentPositionMs, videoItem.lyricsOrSubtitles) {
            val lines = videoItem.lyricsOrSubtitles.lineSequence().toList()
            if (lines.size > 1) {
                // If there are timestamps, display the active matching line
                val regex = Regex("\\[(\\d+):(\\d+)\\.(\\d+)\\](.*)")
                var matchedText = ""
                for (line in lines) {
                    val match = regex.find(line)
                    if (match != null) {
                        val min = match.groupValues[1].toLong()
                        val sec = match.groupValues[2].toLong()
                        val ms = match.groupValues[3].toLong() * 10
                        val timeMs = (min * 60 * 1000) + (sec * 1000) + ms
                        if (currentPositionMs >= timeMs) {
                            matchedText = match.groupValues[4].trim()
                        } else {
                            break
                        }
                    }
                }
                matchedText.ifBlank { videoItem.title }
            } else {
                videoItem.lyricsOrSubtitles.ifBlank { videoItem.subtitle }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = if (showControls) 120.dp else 40.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = activeSubtitle,
                color = Color.Yellow,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        // Left/Right Rewind Skip overlay animations
        AnimatedVisibility(
            visible = showLeftRewindAnim,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 60.dp)
        ) {
            LaunchedEffect(showLeftRewindAnim) {
                delay(850)
                showLeftRewindAnim = false
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Replay10, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                }
                Text("Double tap left to rewind 10s", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        AnimatedVisibility(
            visible = showRightFastForwardAnim,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 60.dp)
        ) {
            LaunchedEffect(showRightFastForwardAnim) {
                delay(850)
                showRightFastForwardAnim = false
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Forward10, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                }
                Text("Double tap right to forward 10s", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Netflix Immersive Overlay Screen Controls
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(300))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.8f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.9f)
                            )
                        )
                    )
            ) {
                // Top Menu Options (Back, Title, Screen Lock)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = videoItem.title,
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                            Text(
                                text = videoItem.subtitle,
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 13.sp
                            )
                        }
                    }

                    Row {
                        // Screen Lock Button (Prevent accidental clicks)
                        IconButton(onClick = { isLocked = !isLocked }) {
                            Icon(
                                imageVector = if (isLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                contentDescription = "Lock",
                                tint = if (isLocked) accentColor else Color.White
                            )
                        }
                    }
                }

                // Center Cinematic Control Deck
                if (!isLocked) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(48.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Skip Backward 10s
                        IconButton(
                            onClick = {
                                videoViewInstance?.let { view ->
                                    val newPos = (view.currentPosition - 10000).coerceAtLeast(0)
                                    view.seekTo(newPos)
                                    currentPositionMs = newPos.toLong()
                                }
                            },
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Replay10,
                                contentDescription = "Rewind",
                                tint = Color.White,
                                modifier = Modifier.size(48.dp)
                            )
                        }

                        // Huge Play/Pause Action Button
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                                .clickable {
                                    videoViewInstance?.let { view ->
                                        if (view.isPlaying) {
                                            view.pause()
                                            isPlaying = false
                                        } else {
                                            view.start()
                                            isPlaying = true
                                        }
                                    }
                                }
                                .testTag("video_play_pause"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = "Play",
                                tint = Color.White,
                                modifier = Modifier.size(44.dp)
                            )
                        }

                        // Skip Forward 10s
                        IconButton(
                            onClick = {
                                videoViewInstance?.let { view ->
                                    val newPos = (view.currentPosition + 10000).coerceAtMost(view.duration)
                                    view.seekTo(newPos)
                                    currentPositionMs = newPos.toLong()
                                }
                            },
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Forward10,
                                contentDescription = "Skip Forward",
                                tint = Color.White,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                } else {
                    // Locked warning overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.Black.copy(alpha = 0.7f))
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "Screen Taps Locked 🔒",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                // Bottom Seek Slider Panel
                if (!isLocked) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 24.dp, start = 24.dp, end = 24.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Timer, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${formatTime(currentPositionMs)} / ${formatTime(durationMs)}",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Dynamic Speed Control Menu
                            Box {
                                var expandedVideoSpeed by remember { mutableStateOf(false) }
                                Button(
                                    onClick = { expandedVideoSpeed = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White.copy(alpha = 0.15f),
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Filled.Speed, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${speed}x", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                DropdownMenu(
                                    expanded = expandedVideoSpeed,
                                    onDismissRequest = { expandedVideoSpeed = false },
                                    modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                                ) {
                                    listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { videoSpeed ->
                                        DropdownMenuItem(
                                            text = { Text("${videoSpeed}x", fontWeight = if (speed == videoSpeed) FontWeight.Bold else FontWeight.Normal) },
                                            onClick = {
                                                speed = videoSpeed
                                                mediaPlayerInstance?.let { mp ->
                                                    try {
                                                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                                                            mp.playbackParams = mp.playbackParams.setSpeed(videoSpeed)
                                                        }
                                                    } catch (e: Exception) {
                                                        e.printStackTrace()
                                                    }
                                                }
                                                expandedVideoSpeed = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Slider(
                            value = currentPositionMs.toFloat(),
                            onValueChange = { newValue ->
                                videoViewInstance?.seekTo(newValue.toInt())
                                currentPositionMs = newValue.toLong()
                            },
                            valueRange = 0f..durationMs.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = accentColor,
                                activeTrackColor = accentColor,
                                inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.testTag("video_seek_slider")
                        )
                    }
                }
            }
        }
    }
}
