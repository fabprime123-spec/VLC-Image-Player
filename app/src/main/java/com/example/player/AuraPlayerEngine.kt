package com.example.player

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.example.data.MediaItem
import com.example.data.MediaType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LyricLine(val timeMs: Long, val text: String)

object AuraPlayerEngine {

    private var mediaPlayer: MediaPlayer? = null
    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private var progressTrackerJob: Job? = null

    // Player State Flows
    private val _currentTrack = MutableStateFlow<MediaItem?>(null)
    val currentTrack: StateFlow<MediaItem?> = _currentTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _queue = MutableStateFlow<List<MediaItem>>(emptyList())
    val queue: StateFlow<List<MediaItem>> = _queue.asStateFlow()

    private val _repeatMode = MutableStateFlow(false) // false: repeat off, true: repeat track
    val repeatMode: StateFlow<Boolean> = _repeatMode.asStateFlow()

    private val _shuffleMode = MutableStateFlow(false)
    val shuffleMode: StateFlow<Boolean> = _shuffleMode.asStateFlow()

    // Parsed lyrics for current song
    private val _lyricsLines = MutableStateFlow<List<LyricLine>>(emptyList())
    val lyricsLines: StateFlow<List<LyricLine>> = _lyricsLines.asStateFlow()

    private val _currentLyricIndex = MutableStateFlow(-1)
    val currentLyricIndex: StateFlow<Int> = _currentLyricIndex.asStateFlow()

    // Active Video item (since video player owns its own MediaPlayer/VideoView layout)
    private val _currentVideo = MutableStateFlow<MediaItem?>(null)
    val currentVideo: StateFlow<MediaItem?> = _currentVideo.asStateFlow()

    fun initPlayer(context: Context) {
        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer().apply {
                setOnCompletionListener {
                    handleCompletion(context)
                }
                setOnPreparedListener {
                    _durationMs.value = it.duration.toLong()
                    startTrackingProgress()
                    it.start()
                    _isPlaying.value = true
                }
            }
        }
    }

    fun playTrack(context: Context, item: MediaItem, customQueue: List<MediaItem> = emptyList()) {
        // Pause any video playback
        _currentVideo.value = null

        initPlayer(context)

        // Set queue
        if (customQueue.isNotEmpty() && !customQueue.contains(item)) {
            _queue.value = listOf(item) + customQueue
        } else if (customQueue.isNotEmpty()) {
            _queue.value = customQueue
        } else {
            _queue.value = listOf(item)
        }

        _currentTrack.value = item
        parseLyrics(item.lyricsOrSubtitles)

        try {
            mediaPlayer?.reset()
            mediaPlayer?.setDataSource(context, Uri.parse(item.pathOrUrl))
            mediaPlayer?.prepareAsync()
            _isPlaying.value = false
            _currentPositionMs.value = 0L
            setSpeed(_playbackSpeed.value)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun togglePlayPause() {
        mediaPlayer?.let { player ->
            if (player.isPlaying) {
                player.pause()
                _isPlaying.value = false
                stopTrackingProgress()
            } else {
                player.start()
                _isPlaying.value = true
                startTrackingProgress()
            }
        }
    }

    fun seekTo(positionMs: Long) {
        mediaPlayer?.let { player ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                player.seekTo(positionMs, MediaPlayer.SEEK_CLOSEST)
            } else {
                player.seekTo(positionMs.toInt())
            }
            _currentPositionMs.value = positionMs
            updateLyricIndex(positionMs)
        }
    }

    fun setSpeed(speed: Float) {
        _playbackSpeed.value = speed
        mediaPlayer?.let { player ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                try {
                    val params = player.playbackParams
                    params.speed = speed
                    player.playbackParams = params
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun nextTrack(context: Context) {
        val current = _currentTrack.value ?: return
        val currentList = _queue.value
        if (currentList.isEmpty()) return

        val currentIndex = currentList.indexOfFirst { it.id == current.id }
        if (currentIndex == -1) return

        val nextIndex = if (_shuffleMode.value) {
            (currentList.indices).random()
        } else {
            (currentIndex + 1) % currentList.size
        }

        playTrack(context, currentList[nextIndex], currentList)
    }

    fun prevTrack(context: Context) {
        val current = _currentTrack.value ?: return
        val currentList = _queue.value
        if (currentList.isEmpty()) return

        val currentIndex = currentList.indexOfFirst { it.id == current.id }
        if (currentIndex == -1) return

        val prevIndex = if (currentIndex - 1 < 0) currentList.size - 1 else currentIndex - 1
        playTrack(context, currentList[prevIndex], currentList)
    }

    fun toggleRepeat() {
        _repeatMode.value = !_repeatMode.value
    }

    fun toggleShuffle() {
        _shuffleMode.value = !_shuffleMode.value
    }

    fun playVideo(item: MediaItem) {
        // Pause audio music
        mediaPlayer?.let { player ->
            if (player.isPlaying) {
                player.pause()
                _isPlaying.value = false
                stopTrackingProgress()
            }
        }
        _currentVideo.value = item
    }

    fun stopVideo() {
        _currentVideo.value = null
    }

    private fun handleCompletion(context: Context) {
        if (_repeatMode.value) {
            // Re-play same song
            _currentTrack.value?.let {
                playTrack(context, it, _queue.value)
            }
        } else {
            nextTrack(context)
        }
    }

    private fun startTrackingProgress() {
        progressTrackerJob?.cancel()
        progressTrackerJob = scope.launch {
            while (true) {
                mediaPlayer?.let { player ->
                    if (player.isPlaying) {
                        val current = player.currentPosition.toLong()
                        _currentPositionMs.value = current
                        updateLyricIndex(current)
                    }
                }
                delay(200)
            }
        }
    }

    private fun stopTrackingProgress() {
        progressTrackerJob?.cancel()
        progressTrackerJob = null
    }

    fun setCustomLyrics(lyricText: String) {
        parseLyrics(lyricText)
    }

    private fun parseLyrics(lyricText: String) {
        if (lyricText.isEmpty()) {
            _lyricsLines.value = emptyList()
            _currentLyricIndex.value = -1
            return
        }

        val lines = mutableListOf<LyricLine>()
        val regex = Regex("\\[(\\d+):(\\d+)\\.(\\d+)\\](.*)")

        lyricText.lineSequence().forEach { rawLine ->
            val match = regex.find(rawLine)
            if (match != null) {
                val min = match.groupValues[1].toLong()
                val sec = match.groupValues[2].toLong()
                val ms = match.groupValues[3].toLong() * 10
                val text = match.groupValues[4].trim()

                val timeMs = (min * 60 * 1000) + (sec * 1000) + ms
                lines.add(LyricLine(timeMs, text))
            } else if (rawLine.isNotBlank()) {
                // If it's plain text without timestamps, put it in sequence or just ignore timestamping
                lines.add(LyricLine(0L, rawLine.trim()))
            }
        }

        _lyricsLines.value = lines.sortedBy { it.timeMs }
        _currentLyricIndex.value = -1
    }

    private fun updateLyricIndex(currentTimeMs: Long) {
        val lines = _lyricsLines.value
        if (lines.isEmpty()) return

        var activeIndex = -1
        for (i in lines.indices) {
            if (currentTimeMs >= lines[i].timeMs) {
                activeIndex = i
            } else {
                break
            }
        }
        _currentLyricIndex.value = activeIndex
    }
}
