package com.primemusic.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.primemusic.ui.home.HomeScreen
import com.primemusic.ui.library.FavoritesScreen
import com.primemusic.ui.library.LibraryScreen
import com.primemusic.ui.playlists.PlaylistsScreen
import com.primemusic.ui.settings.SettingsScreen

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
                onFavoritesClick = { navController.navigate(Screen.Favorites.route) }
            )
        }
        composable(Screen.Favorites.route) {
            FavoritesScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.Playlists.route) { PlaylistsScreen() }
        composable(Screen.Settings.route) { SettingsScreen() }
    }
}
