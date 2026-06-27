package com.example.ui

import android.app.Application
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.MediaDatabase
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.data.MediaRepository
import com.example.player.AuraPlayerEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppAccent(val displayName: String, val primaryColor: Color) {
    APPLE_RED("Apple Red", Color(0xFFFA243C)),
    MIDNIGHT_BLUE("Midnight Blue", Color(0xFF007AFF)),
    NETFLIX_RED("Netflix Crimson", Color(0xFFE50914)),
    VELVET_PURPLE("Velvet Purple", Color(0xFFAF52DE)),
    CYBERPUNK_TEAL("Cyberpunk Teal", Color(0xFF00C7BE)),
    SUNSET_ORANGE("Sunset Orange", Color(0xFFFF9500))
}

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

data class BrowseNode(
    val name: String,
    val path: String,
    val isFolder: Boolean,
    val mediaItem: MediaItem? = null
)

class MainViewModel(
    application: Application,
    private val repository: MediaRepository
) : AndroidViewModel(application) {

    // Theme Configs
    private val _themeMode = MutableStateFlow(ThemeMode.DARK) // Premium dark by default
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _accentColor = MutableStateFlow(AppAccent.APPLE_RED)
    val accentColor: StateFlow<AppAccent> = _accentColor.asStateFlow()

    // VLC-style player settings StateFlows
    private val _audioBoostEnabled = MutableStateFlow(false)
    val audioBoostEnabled: StateFlow<Boolean> = _audioBoostEnabled.asStateFlow()

    private val _backgroundPlaybackEnabled = MutableStateFlow(true)
    val backgroundPlaybackEnabled: StateFlow<Boolean> = _backgroundPlaybackEnabled.asStateFlow()

    private val _hardwareAcceleration = MutableStateFlow("Automatic")
    val hardwareAcceleration: StateFlow<String> = _hardwareAcceleration.asStateFlow()

    private val _autoResumePlayback = MutableStateFlow(true)
    val autoResumePlayback: StateFlow<Boolean> = _autoResumePlayback.asStateFlow()

    private val _subtitleFontSize = MutableStateFlow(16)
    val subtitleFontSize: StateFlow<Int> = _subtitleFontSize.asStateFlow()

    private val _subtitleFontColor = MutableStateFlow("White")
    val subtitleFontColor: StateFlow<String> = _subtitleFontColor.asStateFlow()

    private val _subtitleEncoding = MutableStateFlow("UTF-8")
    val subtitleEncoding: StateFlow<String> = _subtitleEncoding.asStateFlow()

    private val _equalizerEnabled = MutableStateFlow(false)
    val equalizerEnabled: StateFlow<Boolean> = _equalizerEnabled.asStateFlow()

    private val _equalizerPreset = MutableStateFlow("Flat")
    val equalizerPreset: StateFlow<String> = _equalizerPreset.asStateFlow()

    private val _networkCachingMs = MutableStateFlow(1000)
    val networkCachingMs: StateFlow<Int> = _networkCachingMs.asStateFlow()

    private val _diagnosticLogging = MutableStateFlow(false)
    val diagnosticLogging: StateFlow<Boolean> = _diagnosticLogging.asStateFlow()

    // Browse Folder State (VLC mock browsing system)
    private val _currentFolderPath = MutableStateFlow("/")
    val currentFolderPath: StateFlow<String> = _currentFolderPath.asStateFlow()

    // Search Query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Selected image inside Gallery full-screen view
    private val _selectedImageIndex = MutableStateFlow<Int?>(null)
    val selectedImageIndex: StateFlow<Int?> = _selectedImageIndex.asStateFlow()

    // Core list flows from DB
    val allMediaItems: StateFlow<List<MediaItem>> = repository.getAllItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioItems: StateFlow<List<MediaItem>> = repository.getItemsByType(MediaType.AUDIO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val videoItems: StateFlow<List<MediaItem>> = repository.getItemsByType(MediaType.VIDEO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val imageItems: StateFlow<List<MediaItem>> = repository.getItemsByType(MediaType.IMAGE)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteItems: StateFlow<List<MediaItem>> = repository.getFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentItems: StateFlow<List<MediaItem>> = repository.getRecentItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Browser Directory Flow: calculates folder elements or list of nested files
    val browseNodes: StateFlow<List<BrowseNode>> = combine(
        _currentFolderPath,
        allMediaItems
    ) { path, items ->
        calculateBrowseNodes(path, items)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }

    fun setAccentColor(accent: AppAccent) {
        _accentColor.value = accent
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedImageIndex(index: Int?) {
        _selectedImageIndex.value = index
    }

    fun setAudioBoostEnabled(enabled: Boolean) {
        _audioBoostEnabled.value = enabled
    }

    fun setBackgroundPlaybackEnabled(enabled: Boolean) {
        _backgroundPlaybackEnabled.value = enabled
    }

    fun setHardwareAcceleration(value: String) {
        _hardwareAcceleration.value = value
    }

    fun setAutoResumePlayback(enabled: Boolean) {
        _autoResumePlayback.value = enabled
    }

    fun setSubtitleFontSize(size: Int) {
        _subtitleFontSize.value = size
    }

    fun setSubtitleFontColor(color: String) {
        _subtitleFontColor.value = color
    }

    fun setSubtitleEncoding(encoding: String) {
        _subtitleEncoding.value = encoding
    }

    fun setEqualizerEnabled(enabled: Boolean) {
        _equalizerEnabled.value = enabled
    }

    fun setEqualizerPreset(preset: String) {
        _equalizerPreset.value = preset
    }

    fun setNetworkCachingMs(ms: Int) {
        _networkCachingMs.value = ms
    }

    fun setDiagnosticLogging(enabled: Boolean) {
        _diagnosticLogging.value = enabled
    }

    // Toggle favorite
    fun toggleFavorite(id: String) {
        viewModelScope.launch {
            repository.toggleFavorite(id)
        }
    }

    // Register playback history
    fun registerPlayback(item: MediaItem) {
        viewModelScope.launch {
            repository.registerPlayback(item.id)
        }
    }

    // VLC-style add network stream URL (HTTP / HTTPS stream player)
    fun addNetworkStream(title: String, url: String, type: MediaType) {
        val finalTitle = title.ifBlank { "Stream ${url.takeLast(10)}" }
        val finalUrl = url.trim()
        
        val parsedType = if (type == MediaType.IMAGE) MediaType.AUDIO else type // Streams are typically Audio/Video
        val thumbnail = if (parsedType == MediaType.VIDEO) {
            "https://images.unsplash.com/photo-1574375927938-d5a98e8edd86?w=500&auto=format&fit=crop&q=60" // Red carpet feel
        } else {
            "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=500&auto=format&fit=crop&q=60" // Music synth visual
        }

        val newItem = MediaItem(
            id = "stream_${UUID.randomUUID()}",
            title = finalTitle,
            subtitle = "Network URL Stream",
            pathOrUrl = finalUrl,
            type = parsedType,
            coverUrl = thumbnail,
            lyricsOrSubtitles = "[00:00.00] Streaming live feed from source.",
            isUserAdded = true
        )

        viewModelScope.launch {
            repository.insertItem(newItem)
        }
    }

    fun deleteItem(id: String) {
        viewModelScope.launch {
            repository.deleteItemById(id)
        }
    }

    // VLC navigation functions
    fun navigateToFolder(path: String) {
        _currentFolderPath.value = path
    }

    fun navigateUpFolder() {
        val current = _currentFolderPath.value
        if (current == "/") return
        val index = current.lastIndexOf("/")
        val parent = if (index <= 0) "/" else current.substring(0, index)
        _currentFolderPath.value = parent
    }

    // Calculate directory structure
    private fun calculateBrowseNodes(currentPath: String, allItems: List<MediaItem>): List<BrowseNode> {
        val nodes = mutableListOf<BrowseNode>()

        if (currentPath == "/") {
            // Root contains major system directory cards
            nodes.add(BrowseNode("Music", "/Music", isFolder = true))
            nodes.add(BrowseNode("Movies", "/Movies", isFolder = true))
            nodes.add(BrowseNode("Gallery", "/Gallery", isFolder = true))
            nodes.add(BrowseNode("Network Streams", "/Streams", isFolder = true))
        } else {
            // Nested folder logic
            when (currentPath) {
                "/Music" -> {
                    val music = allItems.filter { it.type == MediaType.AUDIO }
                    music.forEach { item ->
                        nodes.add(BrowseNode(item.title, "/Music/${item.id}", isFolder = false, mediaItem = item))
                    }
                }
                "/Movies" -> {
                    val video = allItems.filter { it.type == MediaType.VIDEO }
                    video.forEach { item ->
                        nodes.add(BrowseNode(item.title, "/Movies/${item.id}", isFolder = false, mediaItem = item))
                    }
                }
                "/Gallery" -> {
                    val image = allItems.filter { it.type == MediaType.IMAGE }
                    image.forEach { item ->
                        nodes.add(BrowseNode(item.title, "/Gallery/${item.id}", isFolder = false, mediaItem = item))
                    }
                }
                "/Streams" -> {
                    val streams = allItems.filter { it.isUserAdded }
                    streams.forEach { item ->
                        nodes.add(BrowseNode(item.title, "/Streams/${item.id}", isFolder = false, mediaItem = item))
                    }
                }
            }
        }
        return nodes
    }
}

class ViewModelFactory(
    private val application: Application,
    private val repository: MediaRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
