package com.primemusic.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.primemusic.data.database.RecentlyPlayedAlbumEntity
import com.primemusic.data.model.Song
import com.primemusic.data.repository.FavoritesRepository
import com.primemusic.data.repository.MusicRepository
import com.primemusic.data.repository.RecentlyPlayedRepository
import com.primemusic.util.PermissionUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val recentlyPlayedAlbums: List<RecentlyPlayedAlbumEntity> = emptyList(),
    val recentlyAdded: List<Song> = emptyList(),
    val favoriteIds: Set<Long> = emptySet(),
    val hasPermission: Boolean = false
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val musicRepository = MusicRepository(application)
    private val favoritesRepository = FavoritesRepository.getInstance(application)
    private val recentlyPlayedRepository =
        RecentlyPlayedRepository.getInstance(application)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            favoritesRepository.favoriteIds.collect { ids ->
                _uiState.value = _uiState.value.copy(favoriteIds = ids)
            }
        }
        viewModelScope.launch {
            recentlyPlayedRepository.recentlyPlayedAlbums.collect { albums ->
                _uiState.value = _uiState.value.copy(recentlyPlayedAlbums = albums)
            }
        }
    }

    fun refresh() {
        val hasPermission = PermissionUtils.hasAudioPermission(getApplication())
        _uiState.value = _uiState.value.copy(hasPermission = hasPermission)
        if (!hasPermission) return

        viewModelScope.launch {
            try {
                val songs = musicRepository.getAllSongs()
                _uiState.value = _uiState.value.copy(
                    recentlyAdded = songs.take(5)
                )
            } catch (e: Exception) {
                // Silently fail for Home (Library shows detailed errors)
            }
        }
    }

    fun toggleFavorite(songId: Long) {
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(songId)
        }
    }
}
