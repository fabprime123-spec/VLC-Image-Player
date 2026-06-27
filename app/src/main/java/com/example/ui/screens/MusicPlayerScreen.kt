package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.ui.MainViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.player.AuraPlayerEngine
import com.example.player.LyricLine
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MusicPlayerSheet(
    viewModel: MainViewModel,
    isExpanded: Boolean,
    onCollapse: () -> Unit,
    onExpand: () -> Unit,
    accentColor: Color
) {
    val context = LocalContext.current
    val currentTrack by AuraPlayerEngine.currentTrack.collectAsState()
    val isPlaying by AuraPlayerEngine.isPlaying.collectAsState()
    val currentPositionMs by AuraPlayerEngine.currentPositionMs.collectAsState()
    val durationMs by AuraPlayerEngine.durationMs.collectAsState()
    val lyricsLines by AuraPlayerEngine.lyricsLines.collectAsState()
    val currentLyricIndex by AuraPlayerEngine.currentLyricIndex.collectAsState()
    val playbackSpeed by AuraPlayerEngine.playbackSpeed.collectAsState()
    val repeatMode by AuraPlayerEngine.repeatMode.collectAsState()
    val shuffleMode by AuraPlayerEngine.shuffleMode.collectAsState()
    val queue by AuraPlayerEngine.queue.collectAsState()
    val favoriteItems by viewModel.favoriteItems.collectAsState()

    if (currentTrack == null) return

    val track = currentTrack!!

    // Album art scale animation based on play state (pulses on play)
    val albumScale by animateFloatAsState(
        targetValue = if (isPlaying) 1.05f else 0.95f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "scale"
    )

    // View state to toggle between Album Cover view and Lyrics view
    var showLyrics by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }

    if (!isExpanded) {
        // Collapsed Bottom Mini Player (iOS Apple Music style)
        Card(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .fillMaxWidth()
                .height(66.dp)
                .clickable { onExpand() }
                .testTag("mini_player_surface"),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1C1C1E).copy(alpha = 0.95f), // Matching Apple Music theme
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column {
                // Sleek progress bar on top edge of mini player
                val progress = if (durationMs > 0) currentPositionMs.toFloat() / durationMs else 0f
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = accentColor,
                    trackColor = accentColor.copy(alpha = 0.2f)
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = track.coverUrl,
                        contentDescription = "Cover",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { AuraPlayerEngine.togglePlayPause() },
                        modifier = Modifier.testTag("mini_play_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = accentColor
                        )
                    }
                    IconButton(onClick = { AuraPlayerEngine.nextTrack(context) }) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "Next",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    } else {
        // Dynamic track-specific gradient colors matching the cover art dominant color
        val gradientColors = remember(track) {
            val baseColor = when (track.id) {
                "audio_1" -> Color(0xFF1E0E2F) // Deep Synthwave Purple
                "audio_2" -> Color(0xFF381A0B) // Deep Sunset Amber/Brown
                "audio_3" -> Color(0xFF0F1E29) // Deep Lo-Fi Rainy Teal/Navy
                else -> {
                    val hash = track.title.hashCode()
                    val hue = (hash and 0xFFFF) % 360f
                    val hsv = floatArrayOf(hue, 0.55f, 0.16f)
                    Color(android.graphics.Color.HSVToColor(hsv))
                }
            }
            val darkerColor = Color(
                red = (baseColor.red * 0.4f).coerceIn(0f, 1f),
                green = (baseColor.green * 0.4f).coerceIn(0f, 1f),
                blue = (baseColor.blue * 0.4f).coerceIn(0f, 1f),
                alpha = 1f
            )
            listOf(baseColor, darkerColor, Color(0xFF0A0A0C))
        }

        // Full Screen Premium Apple Music Player View
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(colors = gradientColors))
                .testTag("full_player_root")
        ) {
            // Ambient Blurred Gradient Background dynamically matching Album Cover
            AsyncImage(
                model = track.coverUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(50.dp)
                    .graphicsLayer(alpha = 0.25f),
                contentScale = ContentScale.Crop
            )

            // Dynamic Radial overlay to make text pop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                            radius = 1800f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                val pagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })

                // 1. Sleek conditional header bar matching the wireframes exactly
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(56.dp)
                ) {
                    // Down Chevron (Minimize) visible only on Page 1 (Main Player)
                    if (pagerState.currentPage == 1) {
                        IconButton(
                            onClick = onCollapse,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .testTag("collapse_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Collapse",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    // 3-Dots Pager Indicator (Active dot is solid white, others are semi-translucent)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        val scope = rememberCoroutineScope()
                        repeat(3) { index ->
                            val isActive = index == pagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .size(if (isActive) 11.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(if (isActive) Color.White else Color.White.copy(alpha = 0.4f))
                                    .clickable {
                                        scope.launch {
                                            pagerState.animateScrollToPage(index)
                                        }
                                    }
                            )
                        }
                    }

                    // "+" Button visible only on Page 2 (Queue Screen)
                    if (pagerState.currentPage == 2) {
                        var showAddStreamDialog by remember { mutableStateOf(false) }
                        IconButton(
                            onClick = { showAddStreamDialog = true },
                            modifier = Modifier.align(Alignment.CenterEnd)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Add Track",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        if (showAddStreamDialog) {
                            var streamTitle by remember { mutableStateOf("") }
                            var streamUrl by remember { mutableStateOf("") }
                            var selectedType by remember { mutableStateOf(MediaType.AUDIO) }

                            AlertDialog(
                                onDismissRequest = { showAddStreamDialog = false },
                                title = { Text("Add Stream to Queue") },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = streamTitle,
                                            onValueChange = { streamTitle = it },
                                            label = { Text("Stream Title") },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = streamUrl,
                                            onValueChange = { streamUrl = it },
                                            label = { Text("HTTPS Stream URL") },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = selectedType == MediaType.AUDIO,
                                                onClick = { selectedType = MediaType.AUDIO }
                                            )
                                            Text("Audio Stream")
                                            Spacer(modifier = Modifier.width(16.dp))
                                            RadioButton(
                                                selected = selectedType == MediaType.VIDEO,
                                                onClick = { selectedType = MediaType.VIDEO }
                                            )
                                            Text("Video Stream")
                                        }
                                    }
                                },
                                confirmButton = {
                                    TextButton(
                                        onClick = {
                                            if (streamUrl.isNotBlank()) {
                                                viewModel.addNetworkStream(streamTitle, streamUrl, selectedType)
                                                Toast.makeText(context, "Added stream to library!", Toast.LENGTH_SHORT).show()
                                            }
                                            showAddStreamDialog = false
                                        }
                                    ) {
                                        Text("Add")
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showAddStreamDialog = false }) {
                                        Text("Cancel")
                                    }
                                }
                            )
                        }
                    }
                }

                // 2. Horizontal Pager holding the 3 sliding player screens
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { page ->
                    when (page) {
                        0 -> {
                            // PAGE 0: LYRICS & GOOGLE SEARCH SCREEN
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = track.subtitle,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                if (lyricsLines.isNotEmpty()) {
                                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                        LyricsPanel(
                                            lyricsLines = lyricsLines,
                                            currentIndex = currentLyricIndex,
                                            accentColor = accentColor,
                                            onLineSelected = { line ->
                                                AuraPlayerEngine.seekTo(line.timeMs)
                                            }
                                        )
                                    }
                                } else {
                                    // Custom document drawing + Search buttons
                                    Column(
                                        modifier = Modifier.weight(1f).fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Description,
                                            contentDescription = "No Lyrics",
                                            tint = Color.White.copy(alpha = 0.6f),
                                            modifier = Modifier.size(90.dp)
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "No Lyrics",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White.copy(alpha = 0.6f)
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(32.dp))

                                        // Red google search pill
                                        Button(
                                            onClick = {
                                                val query = Uri.encode("${track.title} ${track.subtitle} lyrics")
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=$query"))
                                                context.startActivity(intent)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFA243C), contentColor = Color.White),
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .fillMaxWidth(0.8f)
                                                .height(48.dp)
                                        ) {
                                            Text("Search via google", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Local lyrics input pill
                                        var showAddLyricsDialog by remember { mutableStateOf(false) }
                                        Button(
                                            onClick = { showAddLyricsDialog = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF424242), contentColor = Color.White),
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .fillMaxWidth(0.8f)
                                                .height(48.dp)
                                        ) {
                                            Text("Local lyrics", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        }

                                        if (showAddLyricsDialog) {
                                            var lyricsInput by remember { mutableStateOf("") }
                                            AlertDialog(
                                                onDismissRequest = { showAddLyricsDialog = false },
                                                title = { Text("Add Local Lyrics") },
                                                text = {
                                                    Column {
                                                        Text("Paste lyrics below:", style = MaterialTheme.typography.bodySmall)
                                                        Spacer(modifier = Modifier.height(8.dp))
                                                        OutlinedTextField(
                                                            value = lyricsInput,
                                                            onValueChange = { lyricsInput = it },
                                                            modifier = Modifier.fillMaxWidth().height(150.dp),
                                                            placeholder = { Text("e.g.\n[00:12.00] In the stars\n[00:15.50] I see you") }
                                                        )
                                                    }
                                                },
                                                confirmButton = {
                                                    TextButton(onClick = {
                                                        AuraPlayerEngine.setCustomLyrics(lyricsInput)
                                                        showAddLyricsDialog = false
                                                    }) {
                                                        Text("Save")
                                                    }
                                                },
                                                dismissButton = {
                                                    TextButton(onClick = { showAddLyricsDialog = false }) {
                                                        Text("Cancel")
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }

                                // Interactive footer actions bar (List, Edit, Play)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 24.dp, top = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { AuraPlayerEngine.setCustomLyrics("") }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.QueueMusic,
                                            contentDescription = "Clear Lyrics",
                                            tint = Color.White.copy(alpha = 0.6f),
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }

                                    var showLyricsEditorDialog by remember { mutableStateOf(false) }
                                    IconButton(onClick = { showLyricsEditorDialog = true }) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = "Edit Lyrics",
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }

                                    if (showLyricsEditorDialog) {
                                        var lyricsInput by remember { mutableStateOf("") }
                                        AlertDialog(
                                            onDismissRequest = { showLyricsEditorDialog = false },
                                            title = { Text("Edit Local Lyrics") },
                                            text = {
                                                Column {
                                                    Text("Paste lyrics below:", style = MaterialTheme.typography.bodySmall)
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    OutlinedTextField(
                                                        value = lyricsInput,
                                                        onValueChange = { lyricsInput = it },
                                                        modifier = Modifier.fillMaxWidth().height(150.dp),
                                                        placeholder = { Text("Paste lyrics here...") }
                                                    )
                                                }
                                            },
                                            confirmButton = {
                                                TextButton(onClick = {
                                                    AuraPlayerEngine.setCustomLyrics(lyricsInput)
                                                    showLyricsEditorDialog = false
                                                }) {
                                                    Text("Save")
                                                }
                                            },
                                            dismissButton = {
                                                TextButton(onClick = { showLyricsEditorDialog = false }) {
                                                    Text("Cancel")
                                                }
                                            }
                                        )
                                    }

                                    IconButton(onClick = { AuraPlayerEngine.togglePlayPause() }) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                            contentDescription = "Play/Pause",
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }
                        }

                        1 -> {
                            // PAGE 1: MAIN AUDIO PLAYER SCREEN
                            val stylesGradient = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF8B5CF6), // Violet
                                    Color(0xFF1E3A8A), // Navy Blue
                                    Color(0xFF14B8A6)  // Teal
                                ),
                                start = androidx.compose.ui.geometry.Offset(0f, 0f),
                                end = androidx.compose.ui.geometry.Offset(150f, 150f)
                            )
                            
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Spacer(modifier = Modifier.height(16.dp))

                                // Cover Art (just below three dots pager indicator, 95% width, square aspect ratio)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .aspectRatio(1f)
                                        .scale(albumScale)
                                        .shadowCustom(
                                            color = accentColor.copy(alpha = 0.4f),
                                            offsetX = 0.dp,
                                            offsetY = 12.dp,
                                            blurRadius = 32.dp
                                        )
                                ) {
                                    AsyncImage(
                                        model = track.coverUrl,
                                        contentDescription = "Album Cover",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(20.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // Interactive Sparkle/AI & Repeat State row (borderless)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(0.95f)
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(stylesGradient)
                                            .clickable {
                                                Toast.makeText(context, "Aura AI Visualizers Active", Toast.LENGTH_SHORT).show()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = "Sparkle",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (repeatMode) accentColor.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.12f))
                                            .clickable { AuraPlayerEngine.toggleRepeat() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (repeatMode) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                            contentDescription = "Repeat",
                                            tint = if (repeatMode) accentColor else Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                // Song Title + Artist + Favorite Heart Row (larger heart in circle)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(0.95f)
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track.title,
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontWeight = FontWeight.Black,
                                                color = Color.White,
                                                fontSize = 24.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = track.subtitle,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                color = Color.White.copy(alpha = 0.7f),
                                                fontWeight = FontWeight.Medium
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        val isFavorite = favoriteItems.any { it.id == track.id }
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.12f))
                                                .clickable { viewModel.toggleFavorite(track.id) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                contentDescription = "Favorite",
                                                tint = if (isFavorite) Color(0xFFFA243C) else Color.White,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }

                                        var expandedOptionsMenu by remember { mutableStateOf(false) }
                                        Box {
                                            IconButton(onClick = { expandedOptionsMenu = true }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.MoreVert,
                                                    contentDescription = "Options",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }

                                            DropdownMenu(
                                                expanded = expandedOptionsMenu,
                                                onDismissRequest = { expandedOptionsMenu = false },
                                                modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                                            ) {
                                                DropdownMenuItem(
                                                    text = { Text("Playback Speed: ${playbackSpeed}x") },
                                                    onClick = {
                                                        val speeds = listOf(1.0f, 1.25f, 1.5f, 2.0f, 0.5f, 0.75f)
                                                        val nextIndex = (speeds.indexOf(playbackSpeed) + 1) % speeds.size
                                                        AuraPlayerEngine.setSpeed(speeds[nextIndex])
                                                        expandedOptionsMenu = false
                                                    }
                                                )
                                                DropdownMenuItem(
                                                    text = { Text("Shuffle: ${if (shuffleMode) "On" else "Off"}") },
                                                    onClick = {
                                                        AuraPlayerEngine.toggleShuffle()
                                                        expandedOptionsMenu = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Custom Progress slider (with mathematically perfect CustomSeekBar)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth(0.95f)
                                        .padding(vertical = 12.dp)
                                ) {
                                    CustomSeekBar(
                                        value = if (durationMs > 0) currentPositionMs.toFloat() else 0f,
                                        onValueChange = { newValue ->
                                            AuraPlayerEngine.seekTo(newValue.toLong())
                                        },
                                        valueRange = 0f..(if (durationMs > 0) durationMs.toFloat() else 100f),
                                        activeColor = Color(0xFF00B0FF),
                                        inactiveColor = Color.White.copy(alpha = 0.25f)
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = formatTime(currentPositionMs),
                                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.6f))
                                        )
                                        Text(
                                            text = formatTime(durationMs),
                                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.6f))
                                        )
                                    }
                                }

                                // Smooth rounded control buttons (no white container for play/pause)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(0.95f)
                                        .padding(bottom = 24.dp, top = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { AuraPlayerEngine.prevTrack(context) },
                                        modifier = Modifier.size(56.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SkipPrevious,
                                            contentDescription = "Previous",
                                            tint = Color.White,
                                            modifier = Modifier.size(40.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(32.dp))

                                    IconButton(
                                        onClick = { AuraPlayerEngine.togglePlayPause() },
                                        modifier = Modifier
                                            .size(72.dp)
                                            .testTag("full_play_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Play/Pause",
                                            tint = Color.White,
                                            modifier = Modifier.size(52.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(32.dp))

                                    IconButton(
                                        onClick = { AuraPlayerEngine.nextTrack(context) },
                                        modifier = Modifier.size(56.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SkipNext,
                                            contentDescription = "Next",
                                            tint = Color.White,
                                            modifier = Modifier.size(40.dp)
                                        )
                                    }
                                }
                            }
                        }

                        2 -> {
                            // PAGE 2: QUEUE & MUSICS LIST SCREEN
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 24.dp)
                            ) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Current Player (${queue.size})",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                                )

                                // Loop, Repeat-One, Shuffle capsule row box (borderless and transparent)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp)
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    val isNormalList = !repeatMode && !shuffleMode
                                    IconButton(
                                        onClick = {
                                            if (repeatMode) AuraPlayerEngine.toggleRepeat()
                                            if (shuffleMode) AuraPlayerEngine.toggleShuffle()
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Repeat,
                                            contentDescription = "Repeat List",
                                            tint = if (isNormalList) accentColor else Color.White.copy(alpha = 0.6f)
                                        )
                                    }

                                    Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color.White.copy(alpha = 0.1f)))

                                    IconButton(
                                        onClick = { if (!repeatMode) AuraPlayerEngine.toggleRepeat() },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.RepeatOne,
                                            contentDescription = "Repeat One",
                                            tint = if (repeatMode) accentColor else Color.White.copy(alpha = 0.6f)
                                        )
                                    }

                                    Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color.White.copy(alpha = 0.1f)))

                                    IconButton(
                                        onClick = { AuraPlayerEngine.toggleShuffle() },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shuffle,
                                            contentDescription = "Shuffle",
                                            tint = if (shuffleMode) accentColor else Color.White.copy(alpha = 0.6f)
                                        )
                                    }
                                }

                                Text(
                                    text = "List of musics",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.7f)),
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )

                                if (queue.isEmpty()) {
                                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                        Text("No music in queue", color = Color.White.copy(alpha = 0.4f))
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        contentPadding = PaddingValues(bottom = 24.dp)
                                    ) {
                                        itemsIndexed(queue) { index, item ->
                                            val isCurrent = item.id == track.id
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (isCurrent) Color.White.copy(alpha = 0.12f) else Color.Transparent)
                                                    .clickable {
                                                        AuraPlayerEngine.playTrack(context, item, queue)
                                                    }
                                                    .padding(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${index + 1}",
                                                    color = if (isCurrent) accentColor else Color.White.copy(alpha = 0.4f),
                                                    modifier = Modifier.width(28.dp),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                )

                                                AsyncImage(
                                                    model = item.coverUrl,
                                                    contentDescription = null,
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(RoundedCornerShape(8.dp)),
                                                    contentScale = ContentScale.Crop
                                                )

                                                Spacer(modifier = Modifier.width(12.dp))

                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = item.title,
                                                        color = if (isCurrent) accentColor else Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 15.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = item.subtitle,
                                                        color = Color.White.copy(alpha = 0.6f),
                                                        fontSize = 12.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }

                                                if (isCurrent) {
                                                    Icon(
                                                        imageVector = Icons.Filled.VolumeUp,
                                                        contentDescription = "Playing",
                                                        tint = accentColor,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LyricsPanel(
    lyricsLines: List<LyricLine>,
    currentIndex: Int,
    accentColor: Color,
    onLineSelected: (LyricLine) -> Unit
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Smooth scroll lyrics panel to current index dynamically
    LaunchedEffect(currentIndex) {
        if (currentIndex >= 0 && lyricsLines.isNotEmpty()) {
            scope.launch {
                listState.animateScrollToItem(index = currentIndex, scrollOffset = -200)
            }
        }
    }

    if (lyricsLines.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "No lyrics found for this item.",
                color = Color.White.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 120.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            itemsIndexed(lyricsLines) { index, line ->
                val isActive = index == currentIndex
                val sizeScale by animateFloatAsState(if (isActive) 1.08f else 1.0f)
                val textAlpha by animateFloatAsState(if (isActive) 1f else 0.45f)
                val textColor = if (isActive) accentColor else Color.White

                Text(
                    text = line.text,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 22.sp,
                        fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold,
                        lineHeight = 30.sp,
                        textAlign = TextAlign.Center
                    ),
                    color = textColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = sizeScale
                            scaleY = sizeScale
                            alpha = textAlpha
                        }
                        .clickable { onLineSelected(line) }
                        .padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
fun QueuePanel(
    currentTrack: MediaItem,
    queue: List<MediaItem>,
    accentColor: Color,
    onSelectTrack: (MediaItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(16.dp)
    ) {
        Text(
            text = "Currently Playing",
            style = MaterialTheme.typography.titleSmall,
            color = accentColor,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = currentTrack.coverUrl,
                contentDescription = null,
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(currentTrack.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(currentTrack.subtitle, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
            }
            Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = accentColor)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Up Next",
            style = MaterialTheme.typography.titleSmall,
            color = Color.White.copy(alpha = 0.8f),
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (queue.size <= 1) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("Queue is empty", color = Color.White.copy(alpha = 0.4f), fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val nextItems = queue.filter { it.id != currentTrack.id }
                itemsIndexed(nextItems) { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectTrack(item) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${index + 1}",
                            color = Color.White.copy(alpha = 0.4f),
                            modifier = Modifier.width(24.dp),
                            fontWeight = FontWeight.Bold
                        )
                        AsyncImage(
                            model = item.coverUrl,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(4.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(item.subtitle, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// Custom shadow shadowCustom helper because default standard shadow cannot configure offsets
fun Modifier.shadowCustom(
    color: Color = Color.Black,
    offsetX: androidx.compose.ui.unit.Dp = 0.dp,
    offsetY: androidx.compose.ui.unit.Dp = 0.dp,
    blurRadius: androidx.compose.ui.unit.Dp = 0.dp
) = then(
    graphicsLayer {
        this.shadowElevation = blurRadius.toPx()
        this.shape = RoundedCornerShape(20.dp)
        this.clip = false
        this.translationX = offsetX.toPx()
        this.translationY = offsetY.toPx()
    }
)

fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

@Composable
fun CustomSeekBar(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    activeColor: Color = Color(0xFF00B0FF),
    inactiveColor: Color = Color.White.copy(alpha = 0.25f)
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(24.dp)
            .pointerInput(valueRange) {
                detectDragGestures(
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val width = size.width
                        val normalized = (change.position.x / width).coerceIn(0f, 1f)
                        val newValue = valueRange.start + normalized * (valueRange.endInclusive - valueRange.start)
                        onValueChange(newValue)
                    },
                    onDragStart = { offset ->
                        val width = size.width
                        val normalized = (offset.x / width).coerceIn(0f, 1f)
                        val newValue = valueRange.start + normalized * (valueRange.endInclusive - valueRange.start)
                        onValueChange(newValue)
                    }
                )
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val width = constraints.maxWidth.toFloat()
        val range = valueRange.endInclusive - valueRange.start
        val fraction = if (range > 0f) ((value - valueRange.start) / range).coerceIn(0f, 1f) else 0f
        
        // Background track (timeline height slightly less than default, slim and sleek)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(inactiveColor)
        )
        
        // Active progress track
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .height(4.dp)
                .clip(CircleShape)
                .background(activeColor)
        )
        
        // Circular thumb which fits exactly and does not overflow
        val thumbSize = 12.dp
        Box(
            modifier = Modifier
                .offset(x = (fraction * (maxWidth - thumbSize).value).dp)
                .size(thumbSize)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}
