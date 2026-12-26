package com.primemusic.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.primemusic.ui.home.HomeScreen
import com.primemusic.ui.library.FavoritesScreen
import com.primemusic.ui.library.LibraryScreen
import com.primemusic.ui.playlists.PlaylistDetailScreen
import com.primemusic.ui.playlists.PlaylistsScreen
import com.primemusic.ui.settings.SettingsScreen
import androidx.navigation.NavHostController

@Composable
fun PrimeNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) { HomeScreen() }
        composable(Screen.Library.route) {
            LibraryScreen(
                onFavoritesClick = { navController.navigate(Screen.Favorites.route) },
                onPlaylistClick = { playlistId ->
                    navController.navigate(Screen.PlaylistDetail.createRoute(playlistId))
                }
            )
        }
        composable(Screen.Favorites.route) {
            FavoritesScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.PlaylistDetail.route,
            arguments = listOf(
                navArgument(Screen.PlaylistDetail.ARG_PLAYLIST_ID) {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments
                ?.getLong(Screen.PlaylistDetail.ARG_PLAYLIST_ID) ?: 0L
            PlaylistDetailScreen(
                playlistId = playlistId,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.Playlists.route) { PlaylistsScreen() }
        composable(Screen.Settings.route) { SettingsScreen() }
    }
}
