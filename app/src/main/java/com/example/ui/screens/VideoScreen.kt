package com.example.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.ui.MainViewModel

@Composable
fun VideoScreen(
    viewModel: MainViewModel,
    onPlayVideo: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color
) {
    val videoItems by viewModel.videoItems.collectAsState()
    val recentItems by viewModel.recentItems.collectAsState()

    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("All", "Playlists", "Folder", "Shorts", "History")

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("video_screen_root")
    ) {
        // 1. Tab Content Area (rendered FIRST, full-bleed to allow scrolling behind the header)
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            when (tabs[selectedTabIndex]) {
                "All" -> VideoAllGrid(videoItems = videoItems, onPlay = onPlayVideo, accentColor = accentColor)
                "Playlists" -> VideoPlaylistsView(videoItems = videoItems, onPlay = onPlayVideo, accentColor = accentColor)
                "Folder" -> VideoFoldersView(videoItems = videoItems, onPlay = onPlayVideo, accentColor = accentColor)
                "Shorts" -> VideoShortsView(videoItems = videoItems, onPlay = onPlayVideo, accentColor = accentColor)
                "History" -> VideoHistoryView(recentItems = recentItems.filter { it.type == MediaType.VIDEO }, onPlay = onPlayVideo, accentColor = accentColor)
            }
        }

        // 2. Floating Translucent Glassmorphic Header (rendered on TOP)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.45f))
        ) {
            // Background blur layer
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .blur(20.dp)
                    .background(accentColor.copy(alpha = 0.08f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                // Header Details
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Profile/Logo Ring
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(accentColor, Color(0xFFFA243C))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text(
                                text = "AURA CINEMA",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.8.sp
                                ),
                                color = accentColor
                            )
                            Text(
                                text = "Cinematic Streaming",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    // Count Badge
                    Surface(
                        color = accentColor.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${videoItems.size} Movies",
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Horizontal sub-tabs Row Box
                val isDark = isSystemInDarkTheme()
                val unselectedBg = if (isDark) Color(0xFF1C1C1E) else Color(0xFFE5E5EA)

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(tabs.size) { index ->
                        val title = tabs[index]
                        val isSelected = selectedTabIndex == index
                        val icon = when (title) {
                            "All" -> Icons.Filled.GridView
                            "Playlists" -> Icons.Filled.QueueMusic
                            "Folder" -> Icons.Filled.Folder
                            "Shorts" -> Icons.Filled.PlayCircle
                            "History" -> Icons.Filled.History
                            else -> Icons.Filled.VideoLibrary
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) accentColor else unselectedBg)
                                .clickable { selectedTabIndex = index }
                                .padding(horizontal = if (isSelected) 20.dp else 16.dp, vertical = 10.dp)
                                .testTag("video_subtab_$title"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = title,
                                    tint = if (isSelected) Color.White else (if (isDark) Color.White.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.6f)),
                                    modifier = Modifier.size(18.dp)
                                )
                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = title,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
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

// 1. ALL VIDEOS GRID (Netflix styled)
@Composable
fun VideoAllGrid(
    videoItems: List<MediaItem>,
    onPlay: (MediaItem) -> Unit,
    accentColor: Color,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 120.dp, start = 16.dp, end = 16.dp)
) {
    if (videoItems.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No videos found.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(videoItems) { video ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlay(video) }
                        .testTag("video_card_${video.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                ) {
                    Column {
                        Box(modifier = Modifier.height(110.dp)) {
                            AsyncImage(
                                model = video.coverUrl,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            // Play overlay circle icon
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.5f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                            }
                            // Duration tag
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(6.dp),
                                color = Color.Black.copy(alpha = 0.75f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = formatDuration(video.durationMs),
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = video.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = video.subtitle,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// 2. VIDEO PLAYLISTS VIEW
@Composable
fun VideoPlaylistsView(
    videoItems: List<MediaItem>,
    onPlay: (MediaItem) -> Unit,
    accentColor: Color,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 120.dp, start = 16.dp, end = 16.dp)
) {
    val playlists = listOf("Cinema Favourites", "Offline Downloads", "Trailers & Promos")
    val illustrations = listOf(
        "https://images.unsplash.com/photo-1574375927938-d5a98e8edd86?w=400&auto=format&fit=crop&q=60",
        "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=400&auto=format&fit=crop&q=60",
        "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=400&auto=format&fit=crop&q=60"
    )

    LazyColumn(
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(playlists.zip(illustrations).toList()) { (name, cover) ->
            val pItems = videoItems.take(2)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { if (pItems.isNotEmpty()) onPlay(pItems.first()) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = cover,
                        contentDescription = name,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${pItems.size} movies listed", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

// 3. FOLDERS VIEW
@Composable
fun VideoFoldersView(
    videoItems: List<MediaItem>,
    onPlay: (MediaItem) -> Unit,
    accentColor: Color,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 120.dp, start = 16.dp, end = 16.dp)
) {
    val folders = listOf("/Movies/Action", "/Movies/SciFi", "/Movies/Downloaded")

    LazyColumn(
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(folders) { folder ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { if (videoItems.isNotEmpty()) onPlay(videoItems.first()) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Folder, contentDescription = null, tint = accentColor, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(folder.substringAfterLast("/"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(folder, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

// 4. SHORTS TALL PREVIEWS VIEW (TikTok / Reels styled)
@Composable
fun VideoShortsView(
    videoItems: List<MediaItem>,
    onPlay: (MediaItem) -> Unit,
    accentColor: Color,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 120.dp, start = 16.dp, end = 16.dp)
) {
    if (videoItems.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No short videos indexed.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    } else {
        LazyRow(
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(videoItems) { video ->
                Card(
                    modifier = Modifier
                        .width(180.dp)
                        .height(300.dp)
                        .clickable { onPlay(video) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // High Portrait image representation
                        AsyncImage(
                            model = video.coverUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        // Gradient Overlay
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                                        startY = 150f
                                    )
                                )
                        )
                        // Action play overlay button
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.35f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play Short", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        // Portrait Info
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = video.title,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "@shorts • ${video.subtitle}",
                                color = Color.LightGray.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// 5. VIDEO HISTORY VIEW
@Composable
fun VideoHistoryView(
    recentItems: List<MediaItem>,
    onPlay: (MediaItem) -> Unit,
    accentColor: Color,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 120.dp, start = 16.dp, end = 16.dp)
) {
    if (recentItems.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No video playback history.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    } else {
        LazyColumn(
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(recentItems) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlay(item) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = item.coverUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Played recently", fontSize = 11.sp, color = accentColor, fontWeight = FontWeight.SemiBold)
                        }
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = accentColor)
                    }
                }
            }
        }
    }
}

// Helper to format milliseconds to mm:ss
private fun formatDuration(durationMs: Long): String {
    if (durationMs <= 0) return "Live"
    val totalSeconds = durationMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}
