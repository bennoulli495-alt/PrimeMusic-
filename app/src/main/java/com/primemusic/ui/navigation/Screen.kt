package com.primemusic.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Home : Screen("home", "Home", Icons.Default.Home)
    data object Library : Screen("library", "Library", Icons.Default.LibraryMusic)
    data object Playlists : Screen("playlists", "Playlists", Icons.Default.QueueMusic)
    data object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    data object Favorites : Screen("favorites", "Favorites", Icons.Default.Favorite)

    data object PlaylistDetail : Screen(
        route = "playlist/{playlistId}",
        label = "Playlist",
        icon = Icons.Default.QueueMusic
    ) {
        const val ARG_PLAYLIST_ID = "playlistId"
        fun createRoute(playlistId: Long): String = "playlist/$playlistId"
    }
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Library,
    Screen.Settings
)
