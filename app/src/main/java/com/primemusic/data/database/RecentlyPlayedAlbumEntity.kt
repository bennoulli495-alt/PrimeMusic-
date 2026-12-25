package com.primemusic.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recently_played_albums")
data class RecentlyPlayedAlbumEntity(
    @PrimaryKey val albumId: Long,
    val playedAt: Long,
    val lastSongTitle: String,
    val albumName: String
)
