package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.ui.draw.blur
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.MediaDatabase
import com.example.data.MediaItem
import com.example.data.MediaRepository
import com.example.player.AuraPlayerEngine
import com.example.ui.MainViewModel
import com.example.ui.ThemeMode
import com.example.ui.ViewModelFactory
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            
            // Core database instantiation
            val database = remember { MediaDatabase.getDatabase(context) }
            val repository = remember { MediaRepository(database.mediaDao()) }
            
            // ViewModel setup via custom factory
            val viewModel: MainViewModel = viewModel(
                factory = ViewModelFactory(context.applicationContext as Application, repository)
            )

            // Collect Theme values from ViewModel
            val themeMode by viewModel.themeMode.collectAsState()
            val activeAccent by viewModel.accentColor.collectAsState()
            
            val isDarkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            MyApplicationTheme(
                darkTheme = isDarkTheme,
                accentColor = activeAccent.primaryColor
            ) {
                AuraAppContent(viewModel = viewModel, accentColor = activeAccent.primaryColor)
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Video : Screen("video", "Video", Icons.Outlined.OndemandVideo)
    object Audio : Screen("audio", "Audio", Icons.Outlined.MusicNote)
    object Gallery : Screen("gallery", "Image", Icons.Outlined.Image)
    object Browse : Screen("browse", "Browse", Icons.Outlined.FolderCopy)
    object Settings : Screen("settings", "Setting", Icons.Outlined.Settings)
}

@Composable
fun AuraAppContent(
    viewModel: MainViewModel,
    accentColor: Color
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Video.route

    // Audio Player Sliding State
    val currentTrack by AuraPlayerEngine.currentTrack.collectAsState()
    var isPlayerExpanded by remember { mutableStateOf(false) }

    // Video Player Overlay State
    var activeVideoItem by remember { mutableStateOf<MediaItem?>(null) }

    // Navigation Items (5 tabs: video, audio, image, browse, setting)
    val navigationItems = listOf(
        Screen.Video,
        Screen.Audio,
        Screen.Gallery,
        Screen.Browse,
        Screen.Settings
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Main Application Scaffolding
        Scaffold(
            bottomBar = {
                Column {
                    // Mini music controller sits directly above bottom menu when a song is playing
                    if (currentTrack != null && !isPlayerExpanded && activeVideoItem == null) {
                        MusicPlayerSheet(
                            viewModel = viewModel,
                            isExpanded = false,
                            onCollapse = { isPlayerExpanded = false },
                            onExpand = { isPlayerExpanded = true },
                            accentColor = accentColor
                        )
                    }

                    // Standard Material 3 Navigation Bar with customizable glassmorphism and height of 75.dp
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(75.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.82f))
                    ) {
                        NavigationBar(
                            tonalElevation = 0.dp,
                            containerColor = Color.Transparent,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("bottom_nav_bar")
                        ) {
                            navigationItems.forEach { screen ->
                                val isSelected = currentRoute == screen.route
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = screen.icon,
                                            contentDescription = screen.title,
                                            tint = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = screen.title,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
                                            fontSize = 11.sp,
                                            color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_item_${screen.route}")
                                )
                            }
                        }
                    }
                }
            },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                NavHost(
                    navController = navController,
                    startDestination = Screen.Video.route,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(Screen.Video.route) {
                        VideoScreen(
                            viewModel = viewModel,
                            onPlayVideo = { video -> activeVideoItem = video },
                            accentColor = accentColor
                        )
                    }
                    composable(Screen.Audio.route) {
                        AudioScreen(
                            viewModel = viewModel,
                            onPlayVideo = { video -> activeVideoItem = video },
                            accentColor = accentColor
                        )
                    }
                    composable(Screen.Browse.route) {
                        BrowseScreen(
                            viewModel = viewModel,
                            onPlayVideo = { video -> activeVideoItem = video },
                            accentColor = accentColor
                        )
                    }
                    composable(Screen.Gallery.route) {
                        GalleryScreen(
                            viewModel = viewModel,
                            accentColor = accentColor
                        )
                    }
                    composable(Screen.Settings.route) {
                        SettingsScreen(
                            viewModel = viewModel,
                            accentColor = accentColor
                        )
                    }
                }
            }
        }

        // Full Screen Sliding Music Player Overlay (Apple Music sheet expansion)
        AnimatedVisibility(
            visible = isPlayerExpanded && activeVideoItem == null,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(400)
            ) + fadeIn(),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(400)
            ) + fadeOut()
        ) {
            MusicPlayerSheet(
                viewModel = viewModel,
                isExpanded = true,
                onCollapse = { isPlayerExpanded = false },
                onExpand = { isPlayerExpanded = true },
                accentColor = accentColor
            )
        }

        // Immersive Cinematic Netflix Video Player Overlay (Natively overlaying all system bars)
        AnimatedVisibility(
            visible = activeVideoItem != null,
            enter = fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.9f),
            exit = fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 0.9f)
        ) {
            activeVideoItem?.let { video ->
                VideoPlayerScreen(
                    videoItem = video,
                    onBack = { activeVideoItem = null },
                    accentColor = accentColor
                )
            }
        }
    }
}
