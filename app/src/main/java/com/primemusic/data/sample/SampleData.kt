package com.primemusic.data.sample

import com.primemusic.data.model.Album
import com.primemusic.data.model.Song

object SampleData {

    private val allSongs = listOf(
        Song(1, "Midnight Dreams", "Luna Waves", "Night Album", 234000, 0xFF1E90FF),
        Song(2, "Electric Pulse", "Neon Echo", "Night Album", 198000, 0xFF4DA6FF),
        Song(3, "Ocean Breeze", "Coastal", "Seaside", 256000, 0xFF00B4D8),
        Song(4, "Silent Night", "Luna Waves", "Night Album", 187000, 0xFF3A7BD5),
        Song(5, "Golden Hour", "Sunset Trio", "Golden", 213000, 0xFFF39C12),
        Song(6, "Velvet Sky", "Coastal", "Seaside", 241000, 0xFF6B5CE7),
        Song(7, "Paper Planes", "Skyward", "Horizons", 205000, 0xFF2E86DE),
        Song(8, "Frozen Time", "Neon Echo", "Winter", 267000, 0xFF48CAE4)
    )

    val recentlyPlayed: List<Song> = allSongs.take(5)
    val recentlyAdded: List<Song> = allSongs.reversed().take(5)
    val favorites: List<Song> = listOf(
        allSongs[0], allSongs[2], allSongs[4], allSongs[6]
    )

    val albums: List<Album> = listOf(
        Album(1, "Night Album", "Luna Waves", 8, 0xFF1E90FF),
        Album(2, "Seaside", "Coastal", 12, 0xFF00B4D8),
        Album(3, "Golden", "Sunset Trio", 6, 0xFFF39C12),
        Album(4, "Horizons", "Skyward", 10, 0xFF6B5CE7),
        Album(5, "Winter", "Neon Echo", 7, 0xFF48CAE4)
    )

    val currentlyPlaying: Song = allSongs[0]
}
