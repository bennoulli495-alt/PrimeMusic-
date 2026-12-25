package com.primemusic.data.repository

import android.content.Context
import com.primemusic.data.database.PrimeMusicDatabase
import com.primemusic.data.database.RecentlyPlayedAlbumEntity
import com.primemusic.data.database.RecentlyPlayedSongEntity
import com.primemusic.data.model.Song
import kotlinx.coroutines.flow.Flow

class RecentlyPlayedRepository private constructor(context: Context) {

    private val db = PrimeMusicDatabase.getInstance(context)
    private val songDao = db.recentlyPlayedSongDao()
    private val albumDao = db.recentlyPlayedAlbumDao()

    val recentlyPlayedAlbums: Flow<List<RecentlyPlayedAlbumEntity>> =
        albumDao.getAllLimit(10)

    suspend fun recordPlay(song: Song) {
        val now = System.currentTimeMillis()
        songDao.upsert(RecentlyPlayedSongEntity(songId = song.id, playedAt = now))
        if (song.albumId > 0) {
            albumDao.upsert(
                RecentlyPlayedAlbumEntity(
                    albumId = song.albumId,
                    playedAt = now,
                    lastSongTitle = song.title,
                    albumName = song.album
                )
            )
        }
    }

    companion object {
        @Volatile
        private var instance: RecentlyPlayedRepository? = null

        fun getInstance(context: Context): RecentlyPlayedRepository {
            return instance ?: synchronized(this) {
                instance ?: RecentlyPlayedRepository(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }
}
