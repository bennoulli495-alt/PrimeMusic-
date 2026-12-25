package com.primemusic.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recently_played_songs")
data class RecentlyPlayedSongEntity(
    @PrimaryKey val songId: Long,
    val playedAt: Long
)
