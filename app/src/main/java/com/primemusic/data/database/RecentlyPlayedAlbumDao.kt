package com.primemusic.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentlyPlayedAlbumDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RecentlyPlayedAlbumEntity)

    @Query("SELECT * FROM recently_played_albums ORDER BY playedAt DESC LIMIT :limit")
    fun getAllLimit(limit: Int): Flow<List<RecentlyPlayedAlbumEntity>>
}
