package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.player.AuraPlayerEngine
import com.example.ui.MainViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AudioScreen(
    viewModel: MainViewModel,
    onPlayVideo: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color
) {
    val context = LocalContext.current
    val audioItems by viewModel.audioItems.collectAsState()
    val videoItems by viewModel.videoItems.collectAsState()
    val favoriteItems by viewModel.favoriteItems.collectAsState()
    val recentItems by viewModel.recentItems.collectAsState()

    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("All", "Playlist", "Folders", "MVs", "Albums", "Artists", "Often", "History", "Genre")

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("audio_screen_root")
    ) {
        // 1. Tab Content Area (rendered FIRST, full-bleed to allow scrolling behind the header)
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            when (tabs[selectedTabIndex]) {
                "All" -> AudioAllList(
                    audioItems = audioItems,
                    favoriteItems = favoriteItems,
                    accentColor = accentColor,
                    onPlay = { item ->
                        viewModel.registerPlayback(item)
                        AuraPlayerEngine.playTrack(context, item, audioItems)
                    },
                    onToggleFav = { viewModel.toggleFavorite(it) }
                )
                "Playlist" -> AudioPlaylistView(audioItems = audioItems, accentColor = accentColor, onPlayAll = { playlistItems ->
                    if (playlistItems.isNotEmpty()) {
                        viewModel.registerPlayback(playlistItems.first())
                        AuraPlayerEngine.playTrack(context, playlistItems.first(), playlistItems)
                    }
                })
                "Folders" -> AudioFoldersView(audioItems = audioItems, accentColor = accentColor, onPlay = { item ->
                    viewModel.registerPlayback(item)
                    AuraPlayerEngine.playTrack(context, item, audioItems)
                })
                "MVs" -> AudioMVsView(videoItems = videoItems, accentColor = accentColor, onPlayVideo = onPlayVideo)
                "Albums" -> AudioAlbumsView(audioItems = audioItems, accentColor = accentColor, onPlayAll = { albumItems ->
                    if (albumItems.isNotEmpty()) {
                        viewModel.registerPlayback(albumItems.first())
                        AuraPlayerEngine.playTrack(context, albumItems.first(), albumItems)
                    }
                })
                "Artists" -> AudioArtistsView(audioItems = audioItems, accentColor = accentColor, onPlayAll = { artistItems ->
                    if (artistItems.isNotEmpty()) {
                        viewModel.registerPlayback(artistItems.first())
                        AuraPlayerEngine.playTrack(context, artistItems.first(), artistItems)
                    }
                })
                "Often" -> AudioOftenView(audioItems = audioItems, favoriteItems = favoriteItems, accentColor = accentColor, onPlay = { item ->
                    viewModel.registerPlayback(item)
                    AuraPlayerEngine.playTrack(context, item, audioItems)
                }, onToggleFav = { viewModel.toggleFavorite(it) })
                "History" -> AudioHistoryView(recentItems = recentItems.filter { it.type == MediaType.AUDIO }, favoriteItems = favoriteItems, accentColor = accentColor, onPlay = { item ->
                    viewModel.registerPlayback(item)
                    AuraPlayerEngine.playTrack(context, item, audioItems)
                }, onToggleFav = { viewModel.toggleFavorite(it) })
                "Genre" -> AudioGenreView(audioItems = audioItems, accentColor = accentColor, onPlayAll = { genreItems ->
                    if (genreItems.isNotEmpty()) {
                        viewModel.registerPlayback(genreItems.first())
                        AuraPlayerEngine.playTrack(context, genreItems.first(), genreItems)
                    }
                })
            }
        }

        // 2. Floating Translucent Glassmorphic Header (rendered on TOP)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.45f))
        ) {
            // Background blur layer underneath header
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
                // Header Profile & Title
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
                        // Profile Avatar Ring
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(accentColor, Color(0xFFFD5D93))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Audiotrack, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text(
                                text = "AURA MUSIC",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.8.sp
                                ),
                                color = accentColor
                            )
                            Text(
                                text = "High-Fidelity Audio",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    // Stats indicators
                    Surface(
                        color = accentColor.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${audioItems.size} Tracks",
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Horizontal sub-tabs Row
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
                            "Playlist" -> Icons.Filled.QueueMusic
                            "Folders" -> Icons.Filled.Folder
                            "MVs" -> Icons.Filled.Movie
                            "Albums" -> Icons.Filled.Album
                            "Artists" -> Icons.Filled.Person
                            "Often" -> Icons.Filled.Favorite
                            "History" -> Icons.Filled.History
                            "Genre" -> Icons.Filled.Style
                            else -> Icons.Filled.MusicNote
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) accentColor else unselectedBg)
                                .clickable { selectedTabIndex = index }
                                .padding(horizontal = if (isSelected) 20.dp else 16.dp, vertical = 10.dp)
                                .testTag("audio_subtab_$title"),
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

// 1. ALL TRACKS LIST
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AudioAllList(
    audioItems: List<MediaItem>,
    favoriteItems: List<MediaItem>,
    accentColor: Color,
    onPlay: (MediaItem) -> Unit,
    onToggleFav: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 120.dp, start = 16.dp, end = 16.dp)
) {
    if (audioItems.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.MusicNote, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(12.dp))
                Text("Your audio library is empty.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            }
        }
    } else {
        LazyColumn(
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(audioItems) { item ->
                val isFav = favoriteItems.any { it.id == item.id }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = { onPlay(item) },
                            onDoubleClick = { onToggleFav(item.id) }
                        )
                        .testTag("audio_track_${item.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = item.coverUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { onToggleFav(item.id) }) {
                            Icon(
                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFav) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// 2. PLAYLIST VIEW
@Composable
fun AudioPlaylistView(
    audioItems: List<MediaItem>,
    accentColor: Color,
    onPlayAll: (List<MediaItem>) -> Unit,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 120.dp, start = 16.dp, end = 16.dp)
) {
    val playlistNames = listOf("My Chill Vibes", "Night Synth Drive", "Retro Hits", "Aura Heavy Rotation")
    val illustrations = listOf(
        "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=400&auto=format&fit=crop&q=60",
        "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=400&auto=format&fit=crop&q=60",
        "https://images.unsplash.com/photo-1498038432885-c6f3f1b912ee?w=400&auto=format&fit=crop&q=60",
        "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=400&auto=format&fit=crop&q=60"
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(playlistNames.zip(illustrations).toList()) { (name, cover) ->
            // Distribute items mockingly across playlists
            val pItems = when (name) {
                "My Chill Vibes" -> audioItems.take(2)
                "Night Synth Drive" -> audioItems.drop(2).take(2)
                "Retro Hits" -> audioItems.takeLast(1)
                else -> audioItems
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPlayAll(pItems) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    AsyncImage(
                        model = cover,
                        contentDescription = name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                        Text("${pItems.size} tracks", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

// 3. FOLDERS VIEW
@Composable
fun AudioFoldersView(
    audioItems: List<MediaItem>,
    accentColor: Color,
    onPlay: (MediaItem) -> Unit,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 120.dp, start = 16.dp, end = 16.dp)
) {
    val folders = listOf("/Music/LocalSynth", "/Music/Downloads", "/Music/Podcasts")
    var selectedFolder by remember { mutableStateOf<String?>(null) }

    if (selectedFolder == null) {
        LazyColumn(
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(folders) { folder ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedFolder = folder },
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
    } else {
        LazyColumn(
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedFolder = null }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = accentColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Go Back to Folders", color = accentColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            items(audioItems) { item ->
                ListItem(
                    headlineContent = { Text(item.title, fontWeight = FontWeight.Bold) },
                    supportingContent = { Text(item.subtitle) },
                    leadingContent = {
                        AsyncImage(
                            model = item.coverUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop
                        )
                    },
                    modifier = Modifier
                        .clickable { onPlay(item) }
                        .clip(RoundedCornerShape(8.dp))
                )
            }
        }
    }
}

// 4. MUSIC VIDEOS VIEW
@Composable
fun AudioMVsView(
    videoItems: List<MediaItem>,
    accentColor: Color,
    onPlayVideo: (MediaItem) -> Unit,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 120.dp, start = 16.dp, end = 16.dp)
) {
    if (videoItems.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No Music Videos found in index.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(videoItems) { video ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlayVideo(video) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        Box(modifier = Modifier.height(100.dp)) {
                            AsyncImage(
                                model = video.coverUrl,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                            }
                        }
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(video.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Music Video", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}

// 5. ALBUMS VIEW
@Composable
fun AudioAlbumsView(
    audioItems: List<MediaItem>,
    accentColor: Color,
    onPlayAll: (List<MediaItem>) -> Unit,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 120.dp, start = 16.dp, end = 16.dp)
) {
    val albums = listOf("Aura Essentials Vol 1", "Synthwave Chill", "Midnight Odyssey", "Neon Reverie")
    val covers = listOf(
        "https://images.unsplash.com/photo-1614613535308-eb5fbd3d2c17?w=400&auto=format&fit=crop&q=60",
        "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=400&auto=format&fit=crop&q=60",
        "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=400&auto=format&fit=crop&q=60",
        "https://images.unsplash.com/photo-1498038432885-c6f3f1b912ee?w=400&auto=format&fit=crop&q=60"
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(albums.zip(covers).toList()) { (album, cover) ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPlayAll(audioItems) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    AsyncImage(
                        model = cover,
                        contentDescription = album,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(album, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                        Text("Aura Records", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

// 6. ARTISTS VIEW
@Composable
fun AudioArtistsView(
    audioItems: List<MediaItem>,
    accentColor: Color,
    onPlayAll: (List<MediaItem>) -> Unit,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 120.dp, start = 16.dp, end = 16.dp)
) {
    val artists = audioItems.map { it.subtitle }.distinct().ifEmpty { listOf("Lumina Synthwave", "VLC Synth Ensemble") }
    val avatars = listOf(
        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&auto=format&fit=crop&q=60",
        "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=200&auto=format&fit=crop&q=60"
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(artists.zip(avatars).toList()) { (artist, avatar) ->
            val filterItems = audioItems.filter { it.subtitle == artist }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPlayAll(filterItems) }
            ) {
                AsyncImage(
                    model = avatar,
                    contentDescription = artist,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, accentColor, CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(artist, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Artist", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            }
        }
    }
}

// 7. OFTEN PLAYED VIEW
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AudioOftenView(
    audioItems: List<MediaItem>,
    favoriteItems: List<MediaItem>,
    accentColor: Color,
    onPlay: (MediaItem) -> Unit,
    onToggleFav: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 120.dp, start = 16.dp, end = 16.dp)
) {
    // Sort by play count, if all are zero, sort by ID to display something
    val oftenPlayed = audioItems.sortedByDescending { it.playCount }.take(5)

    LazyColumn(
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(oftenPlayed) { item ->
            val isFav = favoriteItems.any { it.id == item.id }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = { onPlay(item) },
                        onDoubleClick = { onToggleFav(item.id) }
                    ),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = item.coverUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Played: ${item.playCount} times", fontSize = 11.sp, color = accentColor, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { onToggleFav(item.id) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFav) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    }
                }
            }
        }
    }
}

// 8. HISTORY VIEW
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AudioHistoryView(
    recentItems: List<MediaItem>,
    favoriteItems: List<MediaItem>,
    accentColor: Color,
    onPlay: (MediaItem) -> Unit,
    onToggleFav: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 120.dp, start = 16.dp, end = 16.dp)
) {
    if (recentItems.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No audio tracks played recently.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    } else {
        LazyColumn(
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(recentItems) { item ->
                val isFav = favoriteItems.any { it.id == item.id }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = { onPlay(item) },
                            onDoubleClick = { onToggleFav(item.id) }
                        ),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = item.coverUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(item.subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                        IconButton(onClick = { onToggleFav(item.id) }) {
                            Icon(
                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFav) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// 9. GENRES VIEW
@Composable
fun AudioGenreView(
    audioItems: List<MediaItem>,
    accentColor: Color,
    onPlayAll: (List<MediaItem>) -> Unit,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 120.dp, start = 16.dp, end = 16.dp)
) {
    val genres = listOf("Synthwave", "Ambient / Lo-Fi", "Dance / Club", "Cinematic / Score")
    val gradientBrushes = listOf(
        Brush.linearGradient(colors = listOf(Color(0xFFFF2D55), Color(0xFFFF9500))),
        Brush.linearGradient(colors = listOf(Color(0xFF5856D6), Color(0xFF007AFF))),
        Brush.linearGradient(colors = listOf(Color(0xFF4CD964), Color(0xFF5AC8FA))),
        Brush.linearGradient(colors = listOf(Color(0xFFFFCC00), Color(0xFFFF3B30)))
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(genres.zip(gradientBrushes).toList()) { (genre, brush) ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(brush)
                    .clickable { onPlayAll(audioItems) }
                    .padding(12.dp)
            ) {
                Text(
                    text = genre,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    modifier = Modifier.align(Alignment.BottomStart)
                )
            }
        }
    }
}
