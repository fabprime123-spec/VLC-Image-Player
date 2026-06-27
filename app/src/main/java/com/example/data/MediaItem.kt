package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MediaType {
    AUDIO,
    VIDEO,
    IMAGE
}

@Entity(tableName = "media_items")
data class MediaItem(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String, // Artist for audio, category/creator for video/images
    val pathOrUrl: String, // Local mock path or HTTP(S) network streaming URL
    val type: MediaType,
    val durationMs: Long = 0, // 0 for images
    val coverUrl: String = "", // Thumbnail / album cover URL
    val lyricsOrSubtitles: String = "", // Synced lyrics for songs or subtitle placeholders
    val isFavorite: Boolean = false,
    val lastPlayedTime: Long = 0,
    val playCount: Int = 0,
    val isUserAdded: Boolean = false
) {
    // Companion list of high-quality sample content (audio, video, image)
    companion object {
        val SAMPLE_AUDIO_ITEMS = listOf(
            MediaItem(
                id = "audio_1",
                title = "Aetherial Echoes",
                subtitle = "Lumina Synthwave",
                pathOrUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                type = MediaType.AUDIO,
                durationMs = 372000,
                coverUrl = "https://images.unsplash.com/photo-1614613535308-eb5fbd3d2c17?w=500&auto=format&fit=crop&q=60",
                lyricsOrSubtitles = """
                    [00:00.00] (Synthwave Intro)
                    [00:15.00] Floating through the neon sky,
                    [00:22.00] Watch the echoes passing by.
                    [00:30.00] Electric pulses in the dark,
                    [00:38.00] Aura players find their spark.
                    [00:46.00] We ride the cosmic soundscape,
                    [00:54.00] There is no wall we cannot break.
                    [01:02.00] (Instrumental Bridge)
                    [01:15.00] Aetherial waves are taking hold,
                    [01:23.00] A story in the night untold.
                """.trimIndent(),
                isFavorite = true
            ),
            MediaItem(
                id = "audio_2",
                title = "Neon Horizon",
                subtitle = "Coastal Vibe",
                pathOrUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                type = MediaType.AUDIO,
                durationMs = 425000,
                coverUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500&auto=format&fit=crop&q=60",
                lyricsOrSubtitles = """
                    [00:00.00] (Upbeat Synth Intro)
                    [00:10.00] Golden sun sets on the beach,
                    [00:18.00] Everything is out of reach,
                    [00:25.00] Except the rhythm in your mind,
                    [00:32.00] Leave the heavy days behind!
                    [00:40.00] Under neon lights we shine,
                    [00:48.00] Music flows like vintage wine.
                """.trimIndent()
            ),
            MediaItem(
                id = "audio_3",
                title = "Lo-Fi Rainfall",
                subtitle = "Study Beats Co.",
                pathOrUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
                type = MediaType.AUDIO,
                durationMs = 302000,
                coverUrl = "https://images.unsplash.com/photo-1518609878373-06d740f60d8b?w=500&auto=format&fit=crop&q=60",
                lyricsOrSubtitles = """
                    [00:00.00] (Rain sounds falling gently)
                    [00:12.00] Raindrops tap the window pane,
                    [00:22.00] Lo-Fi chords erase the pain.
                    [00:32.00] Sip your tea and turn the page,
                    [00:42.00] Finding peace inside this cage.
                """.trimIndent()
            )
        )

        val SAMPLE_VIDEO_ITEMS = listOf(
            MediaItem(
                id = "video_1",
                title = "Big Buck Bunny",
                subtitle = "Blender Open Movie",
                pathOrUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                type = MediaType.VIDEO,
                durationMs = 596000,
                coverUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=500&auto=format&fit=crop&q=60",
                lyricsOrSubtitles = "Funny rabbit animated adventure."
            ),
            MediaItem(
                id = "video_2",
                title = "Sintel Movie Trailer",
                subtitle = "Blender Studio",
                pathOrUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                type = MediaType.VIDEO,
                durationMs = 52000,
                coverUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=500&auto=format&fit=crop&q=60",
                lyricsOrSubtitles = "A beautiful anime trailer from Blender."
            ),
            MediaItem(
                id = "video_3",
                title = "Tears of Steel",
                subtitle = "CGI Sci-Fi",
                pathOrUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                type = MediaType.VIDEO,
                durationMs = 734000,
                coverUrl = "https://images.unsplash.com/photo-1478760329108-5c3ed9d495a0?w=500&auto=format&fit=crop&q=60",
                lyricsOrSubtitles = "VFX Sci-Fi showcase."
            )
        )

        val SAMPLE_IMAGE_ITEMS = listOf(
            MediaItem(
                id = "image_1",
                title = "Neon Cyberpunk Alley",
                subtitle = "Futuristic Street",
                pathOrUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=1080&auto=format&fit=crop&q=80",
                type = MediaType.IMAGE,
                coverUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=500&auto=format&fit=crop&q=60"
            ),
            MediaItem(
                id = "image_2",
                title = "Calming Mountain Lake",
                subtitle = "Alps Wilderness",
                pathOrUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?w=1080&auto=format&fit=crop&q=80",
                type = MediaType.IMAGE,
                coverUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?w=500&auto=format&fit=crop&q=60"
            ),
            MediaItem(
                id = "image_3",
                title = "Abstract Sound Waves",
                subtitle = "Visual Fluid",
                pathOrUrl = "https://images.unsplash.com/photo-1508700115892-45ecd05ae2ad?w=1080&auto=format&fit=crop&q=80",
                type = MediaType.IMAGE,
                coverUrl = "https://images.unsplash.com/photo-1508700115892-45ecd05ae2ad?w=500&auto=format&fit=crop&q=60"
            ),
            MediaItem(
                id = "image_4",
                title = "Sleek Vinyl Records",
                subtitle = "Vintage Turntable",
                pathOrUrl = "https://images.unsplash.com/photo-1484755560693-a4074577af3a?w=1080&auto=format&fit=crop&q=80",
                type = MediaType.IMAGE,
                coverUrl = "https://images.unsplash.com/photo-1484755560693-a4074577af3a?w=500&auto=format&fit=crop&q=60"
            ),
            MediaItem(
                id = "image_5",
                title = "Cosmic Aurora Borealis",
                subtitle = "Night Sky Glow",
                pathOrUrl = "https://images.unsplash.com/photo-1483168527879-c66136b56105?w=1080&auto=format&fit=crop&q=80",
                type = MediaType.IMAGE,
                coverUrl = "https://images.unsplash.com/photo-1483168527879-c66136b56105?w=500&auto=format&fit=crop&q=60"
            ),
            MediaItem(
                id = "image_6",
                title = "Cinematic Movie Theater",
                subtitle = "Retro Projection",
                pathOrUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=1080&auto=format&fit=crop&q=80",
                type = MediaType.IMAGE,
                coverUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=500&auto=format&fit=crop&q=60"
            )
        )

        val ALL_PRELOADED = SAMPLE_AUDIO_ITEMS + SAMPLE_VIDEO_ITEMS + SAMPLE_IMAGE_ITEMS
    }
}
