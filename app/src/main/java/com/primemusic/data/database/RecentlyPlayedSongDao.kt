package com.primemusic.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentlyPlayedSongDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RecentlyPlayedSongEntity)

    @Query("SELECT * FROM recently_played_songs ORDER BY playedAt DESC LIMIT :limit")
    fun getAllLimit(limit: Int): Flow<List<RecentlyPlayedSongEntity>>
}
