package com.primemusic.ui.playlists

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.primemusic.data.database.PlaylistEntity
import com.primemusic.data.model.Song
import com.primemusic.data.repository.MusicRepository
import com.primemusic.data.repository.PlaylistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlaylistDetailUiState(
    val playlist: PlaylistEntity? = null,
    val songs: List<Song> = emptyList(),
    val allSongs: List<Song> = emptyList()
)

class PlaylistDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val musicRepository = MusicRepository(application)
    private val playlistRepository = PlaylistRepository.getInstance(application)

    private val _uiState = MutableStateFlow(PlaylistDetailUiState())
    val uiState: StateFlow<PlaylistDetailUiState> = _uiState.asStateFlow()

    private var playlistId: Long = 0L

    fun load(playlistId: Long) {
        if (this.playlistId == playlistId && _uiState.value.playlist != null) return
        this.playlistId = playlistId

        viewModelScope.launch {
            try {
                val all = musicRepository.getAllSongs()
                _uiState.value = _uiState.value.copy(allSongs = all)
            } catch (e: Exception) {
                // Silent
            }
        }

        viewModelScope.launch {
            playlistRepository.getPlaylistById(playlistId).collect { playlist ->
                _uiState.value = _uiState.value.copy(playlist = playlist)
            }
        }

        viewModelScope.launch {
            playlistRepository.getSongIds(playlistId).collect { ids ->
                val allSongs = _uiState.value.allSongs
                val songsInPlaylist = if (allSongs.isEmpty()) emptyList()
                else ids.mapNotNull { id -> allSongs.firstOrNull { it.id == id } }
                _uiState.value = _uiState.value.copy(songs = songsInPlaylist)
            }
        }
    }

    fun removeSong(songId: Long) {
        viewModelScope.launch {
            playlistRepository.removeSongFromPlaylist(playlistId, songId)
        }
    }

    fun addSongs(songIds: List<Long>) {
        if (songIds.isEmpty()) return
        viewModelScope.launch {
            songIds.forEach { songId ->
                playlistRepository.addSongToPlaylist(playlistId, songId)
            }
        }
    }

    fun rename(newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            playlistRepository.renamePlaylist(playlistId, trimmed)
        }
    }

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            playlistRepository.deletePlaylist(playlistId)
            onDeleted()
        }
    }
}
