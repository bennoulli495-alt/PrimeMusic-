package com.primemusic.ui.library

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.primemusic.data.model.Song
import com.primemusic.data.repository.FavoritesRepository
import com.primemusic.data.repository.MusicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {
    private val musicRepository = MusicRepository(application)
    private val favoritesRepository = FavoritesRepository.getInstance(application)

    private val allSongs = MutableStateFlow<List<Song>>(emptyList())
    private val favoriteIds = MutableStateFlow<Set<Long>>(emptySet())

    val favoriteSongs: StateFlow<List<Song>> =
        combine(allSongs, favoriteIds) { songs, ids ->
            songs.filter { it.id in ids }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            try {
                allSongs.value = musicRepository.getAllSongs()
            } catch (e: Exception) {
                // Silently fail — empty list
            }
        }
        viewModelScope.launch {
            favoritesRepository.favoriteIds.collect { ids ->
                favoriteIds.value = ids
            }
        }
    }

    fun toggleFavorite(songId: Long) {
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(songId)
        }
    }
}
