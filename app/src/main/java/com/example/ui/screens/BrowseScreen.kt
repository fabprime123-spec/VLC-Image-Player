package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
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
import com.example.ui.BrowseNode
import com.example.ui.MainViewModel

@Composable
fun BrowseScreen(
    viewModel: MainViewModel,
    onPlayVideo: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color
) {
    val context = LocalContext.current
    val currentFolderPath by viewModel.currentFolderPath.collectAsState()
    val browseNodes by viewModel.browseNodes.collectAsState()
    val allMediaItems by viewModel.allMediaItems.collectAsState()

    var showAddStreamSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("browse_screen_root")
    ) {
        // 1. Directory Nodes Listing (rendered FIRST, full-screen)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("browse_list"),
            contentPadding = PaddingValues(top = 130.dp, bottom = 120.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // First item: Subtitle indicator of current browser path
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Aura Browser Paths",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = currentFolderPath,
                            fontSize = 11.sp,
                            color = accentColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Second item: Folder back navigator row if not root
            if (currentFolderPath != "/") {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(accentColor.copy(alpha = 0.12f))
                            .clickable { viewModel.navigateUpFolder() }
                            .padding(12.dp)
                            .testTag("browse_back_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = accentColor)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Parent Directory (Go Back Up)",
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // Node list items
            items(browseNodes) { node ->
                BrowseItemCard(
                    node = node,
                    onClick = {
                        if (node.isFolder) {
                            viewModel.navigateToFolder(node.path)
                        } else if (node.mediaItem != null) {
                            val item = node.mediaItem
                            viewModel.registerPlayback(item)
                            when (item.type) {
                                MediaType.AUDIO -> {
                                    // Start Audio playing & open sliding bar
                                    val currentQueue = allMediaItems.filter { it.type == MediaType.AUDIO }
                                    AuraPlayerEngine.playTrack(context, item, currentQueue)
                                }
                                MediaType.VIDEO -> {
                                    // Open Netflix cinematic overlay
                                    onPlayVideo(item)
                                }
                                MediaType.IMAGE -> {
                                    // Show fullscreen gallery focus
                                    val index = allMediaItems.filter { it.type == MediaType.IMAGE }.indexOfFirst { it.id == item.id }
                                    if (index != -1) {
                                        viewModel.setSelectedImageIndex(index)
                                    }
                                }
                            }
                        }
                    },
                    accentColor = accentColor
                )
            }
        }

        // 2. Glassmorphic Header Section (rendered SECOND on TOP)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.45f))
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .blur(20.dp)
                    .background(accentColor.copy(alpha = 0.08f))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Gradient Profile Circle
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFFA243C), Color(0xFFFD5D93))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "AU", // Aura User
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column {
                        Text(
                            text = "GOOD EVENING",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.5.sp
                            ),
                            color = Color.Gray
                        )
                        Text(
                            text = "Aura Listener",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.5).sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                // Quick Floating stream trigger
                Button(
                    onClick = { showAddStreamSheet = true },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("open_add_stream_button")
                ) {
                    Icon(Icons.Filled.AddLink, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("HTTPS Stream", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Modal Sheet Overlay for adding Custom HTTP/HTTPS network streams
    if (showAddStreamSheet) {
        AddStreamDialog(
            onDismiss = { showAddStreamSheet = false },
            onSave = { title, url, type ->
                viewModel.addNetworkStream(title, url, type)
                showAddStreamSheet = false
            },
            accentColor = accentColor
        )
    }
}

@Composable
fun BrowseItemCard(
    node: BrowseNode,
    onClick: () -> Unit,
    accentColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("browse_item_${node.name}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Distinct VLC folder vs file visual cues
            if (node.isFolder) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Folder,
                        contentDescription = "Folder",
                        tint = accentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(node.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                    Text("System Folder Node", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
            } else if (node.mediaItem != null) {
                val item = node.mediaItem
                Box(
                    modifier = Modifier.size(44.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Load thumbnail or system fallback
                    if (item.coverUrl.isNotEmpty()) {
                        AsyncImage(
                            model = item.coverUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        val icon = when (item.type) {
                            MediaType.AUDIO -> Icons.Filled.Audiotrack
                            MediaType.VIDEO -> Icons.Filled.Movie
                            MediaType.IMAGE -> Icons.Filled.Image
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Gray.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = accentColor)
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.subtitle} • ${item.type.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }

                val actionIcon = when (item.type) {
                    MediaType.AUDIO -> Icons.Filled.PlayArrow
                    MediaType.VIDEO -> Icons.Filled.Tv
                    MediaType.IMAGE -> Icons.Filled.OpenInNew
                }
                Icon(actionIcon, contentDescription = null, tint = accentColor.copy(alpha = 0.8f))
            }
        }
    }
}

@Composable
fun AddStreamDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, MediaType) -> Unit,
    accentColor: Color
) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var streamType by remember { mutableStateOf(MediaType.VIDEO) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Network Stream URL", fontWeight = FontWeight.Black) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Input any HTTP / HTTPS online stream source or file URL to play directly inside Aura Player.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Stream Title") },
                    placeholder = { Text("e.g. Cinematic Showreel Feed") },
                    modifier = Modifier.fillMaxWidth().testTag("stream_title_input"),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("HTTP(S) Media URL") },
                    placeholder = { Text("https://example.com/live.mp4") },
                    modifier = Modifier.fillMaxWidth().testTag("stream_url_input"),
                    shape = RoundedCornerShape(8.dp)
                )

                Text("Select Media Format", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { streamType = MediaType.VIDEO }
                    ) {
                        RadioButton(selected = streamType == MediaType.VIDEO, onClick = { streamType = MediaType.VIDEO })
                        Text("Video (Netflix player)", fontSize = 13.sp)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { streamType = MediaType.AUDIO }
                    ) {
                        RadioButton(selected = streamType == MediaType.AUDIO, onClick = { streamType = MediaType.AUDIO })
                        Text("Audio (Apple player)", fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (url.isNotBlank()) {
                        onSave(title, url, streamType)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.White),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("stream_save_button")
            ) {
                Text("Add Link")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.testTag("add_stream_dialog")
    )
}
