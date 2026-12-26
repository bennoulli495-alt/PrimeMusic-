package com.primemusic.data.repository

import android.content.Context
import com.primemusic.data.database.PlaylistEntity
import com.primemusic.data.database.PlaylistSongEntity
import com.primemusic.data.database.PrimeMusicDatabase
import kotlinx.coroutines.flow.Flow

class PlaylistRepository private constructor(context: Context) {

    private val db = PrimeMusicDatabase.getInstance(context)
    private val playlistDao = db.playlistDao()
    private val playlistSongDao = db.playlistSongDao()

    val allPlaylists: Flow<List<PlaylistEntity>> = playlistDao.getAll()

    fun getPlaylistById(id: Long): Flow<PlaylistEntity?> = playlistDao.getById(id)

    fun getSongIds(playlistId: Long): Flow<List<Long>> =
        playlistSongDao.getSongIds(playlistId)

    fun getSongCount(playlistId: Long): Flow<Int> =
        playlistSongDao.getCount(playlistId)

    suspend fun createPlaylist(name: String): Long {
        return playlistDao.insert(
            PlaylistEntity(
                name = name.trim(),
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun renamePlaylist(id: Long, newName: String) {
        playlistDao.rename(id, newName.trim())
    }

    suspend fun deletePlaylist(id: Long) {
        playlistSongDao.clearPlaylist(id)
        playlistDao.delete(id)
    }

    suspend fun addSongToPlaylist(playlistId: Long, songId: Long) {
        playlistSongDao.insert(
            PlaylistSongEntity(
                playlistId = playlistId,
                songId = songId,
                addedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        playlistSongDao.removeSong(playlistId, songId)
    }

    companion object {
        @Volatile
        private var instance: PlaylistRepository? = null

        fun getInstance(context: Context): PlaylistRepository {
            return instance ?: synchronized(this) {
                instance ?: PlaylistRepository(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }
}
