package com.primemusic.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.primemusic.data.database.PlaylistEntity
import com.primemusic.data.database.RecentlyPlayedAlbumEntity
import com.primemusic.data.model.Song
import com.primemusic.data.player.PlayerController
import com.primemusic.data.repository.PlaylistRepository
import com.primemusic.ui.components.AddToPlaylistDialog
import com.primemusic.ui.components.RecentlyPlayedAlbumCard
import com.primemusic.ui.components.SectionHeader
import com.primemusic.ui.components.SongListItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val playerController = remember { PlayerController.getInstance(context) }
    val playlistRepository = remember { PlaylistRepository.getInstance(context) }
    val uiState by viewModel.uiState.collectAsState()

    var songForPlaylist by remember { mutableStateOf<Song?>(null) }
    var playlists by remember { mutableStateOf<List<PlaylistEntity>>(emptyList()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.refresh()
        launch {
            playlistRepository.allPlaylists.collect { playlists = it }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item { HomeHeader() }

        if (!uiState.hasPermission) {
            item {
                Text(
                    text = "Open Library tab to grant permission and scan your music.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (uiState.recentlyPlayedAlbums.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "Recently Played")
                    RecentlyPlayedRow(albums = uiState.recentlyPlayedAlbums)
                }
            }
        }

        if (uiState.recentlyAdded.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "Recently Added")
                    uiState.recentlyAdded.forEach { song ->
                        val isFav = song.id in uiState.favoriteIds
                        SongListItem(
                            song = song,
                            isFavorite = isFav,
                            showHeartIcon = isFav,
                            onToggleFavorite = { viewModel.toggleFavorite(song.id) },
                            onAddToPlaylist = { songForPlaylist = song },
                            onClick = {
                                playerController.playSong(song, uiState.recentlyAdded)
                            }
                        )
                    }
                }
            }
        }
    }

    songForPlaylist?.let { song ->
        AddToPlaylistDialog(
            songTitle = song.title,
            playlists = playlists,
            onDismiss = { songForPlaylist = null },
            onSelectPlaylist = { playlist ->
                scope.launch {
                    playlistRepository.addSongToPlaylist(playlist.id, song.id)
                }
                songForPlaylist = null
            },
            onCreateNew = { songForPlaylist = null }
        )
    }
}

@Composable
private fun HomeHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "PrimeMusic",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Your offline music",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RecentlyPlayedRow(albums: List<RecentlyPlayedAlbumEntity>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(albums, key = { it.albumId }) { album ->
            RecentlyPlayedAlbumCard(
                albumId = album.albumId,
                songTitle = album.lastSongTitle,
                albumName = album.albumName
            )
        }
    }
}
