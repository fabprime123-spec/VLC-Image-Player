package com.example.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MediaRepository(private val mediaDao: MediaDao) {

    init {
        // Seed the database with high-fidelity preloaded sample content if empty
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val existing = mediaDao.getAllItems().first()
                if (existing.isEmpty()) {
                    mediaDao.insertAll(MediaItem.ALL_PRELOADED)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getAllItems(): Flow<List<MediaItem>> = mediaDao.getAllItems()

    fun getItemsByType(type: MediaType): Flow<List<MediaItem>> = mediaDao.getItemsByType(type)

    fun getFavorites(): Flow<List<MediaItem>> = mediaDao.getFavorites()

    fun getRecentItems(): Flow<List<MediaItem>> = mediaDao.getRecentItems()

    suspend fun getItemById(id: String): MediaItem? = withContext(Dispatchers.IO) {
        mediaDao.getItemById(id)
    }

    suspend fun insertItem(item: MediaItem) = withContext(Dispatchers.IO) {
        mediaDao.insertItem(item)
    }

    suspend fun updateItem(item: MediaItem) = withContext(Dispatchers.IO) {
        mediaDao.updateItem(item)
    }

    suspend fun toggleFavorite(id: String) = withContext(Dispatchers.IO) {
        val item = mediaDao.getItemById(id)
        if (item != null) {
            mediaDao.updateFavorite(id, !item.isFavorite)
        }
    }

    suspend fun registerPlayback(id: String) = withContext(Dispatchers.IO) {
        val item = mediaDao.getItemById(id)
        if (item != null) {
            mediaDao.updateItem(item.copy(
                lastPlayedTime = System.currentTimeMillis(),
                playCount = item.playCount + 1
            ))
        }
    }

    suspend fun deleteItemById(id: String) = withContext(Dispatchers.IO) {
        mediaDao.deleteItemById(id)
    }
}
