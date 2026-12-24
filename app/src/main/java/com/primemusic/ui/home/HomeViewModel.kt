package com.primemusic.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.primemusic.data.model.Album
import com.primemusic.data.model.Song
import com.primemusic.data.repository.MusicRepository
import com.primemusic.util.PermissionUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val recentlyAdded: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
    val hasPermission: Boolean = false
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MusicRepository(application)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun refresh() {
        val hasPermission = PermissionUtils.hasAudioPermission(getApplication())
        _uiState.value = _uiState.value.copy(hasPermission = hasPermission)
        if (!hasPermission) return

        viewModelScope.launch {
            try {
                val songs = repository.getAllSongs()
                val albums = repository.getAllAlbums()
                _uiState.value = HomeUiState(
                    recentlyAdded = songs.take(5),
                    albums = albums.take(10),
                    hasPermission = true
                )
            } catch (e: Exception) {
                // Silently fail for Home (Library shows detailed errors)
            }
        }
    }
}
