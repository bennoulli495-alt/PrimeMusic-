package com.primemusic.ui.library

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.primemusic.data.database.PlaylistEntity
import com.primemusic.data.model.Song
import com.primemusic.data.repository.FavoritesRepository
import com.primemusic.data.repository.MusicRepository
import com.primemusic.data.repository.PlaylistRepository
import com.primemusic.util.PermissionUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LibraryUiState(
    val songs: List<Song> = emptyList(),
    val favoriteIds: Set<Long> = emptySet(),
    val playlists: List<PlaylistEntity> = emptyList(),
    val isLoading: Boolean = false,
    val hasPermission: Boolean = false,
    val error: String? = null
)

class LibraryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MusicRepository(application)
    private val favoritesRepository = FavoritesRepository.getInstance(application)
    private val playlistRepository = PlaylistRepository.getInstance(application)

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            favoritesRepository.favoriteIds.collect { ids ->
                _uiState.value = _uiState.value.copy(favoriteIds = ids)
            }
        }
        viewModelScope.launch {
            playlistRepository.allPlaylists.collect { playlists ->
                _uiState.value = _uiState.value.copy(playlists = playlists)
            }
        }
    }

    fun checkPermissionAndLoad() {
        val hasPermission = PermissionUtils.hasAudioPermission(getApplication())
        _uiState.value = _uiState.value.copy(hasPermission = hasPermission)
        if (hasPermission) {
            loadSongs()
        }
    }

    fun loadSongs() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val songs = repository.getAllSongs()
                _uiState.value = _uiState.value.copy(
                    songs = songs,
                    isLoading = false,
                    hasPermission = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load songs"
                )
            }
        }
    }

    fun toggleFavorite(songId: Long) {
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(songId)
        }
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            try {
                playlistRepository.createPlaylist(name)
            } catch (e: Exception) {
                // Silent fail
            }
        }
    }

    fun onPermissionDenied() {
        _uiState.value = _uiState.value.copy(hasPermission = false)
    }
}
