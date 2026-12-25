package com.primemusic.data.repository

import android.content.Context
import com.primemusic.data.database.FavoriteEntity
import com.primemusic.data.database.PrimeMusicDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritesRepository private constructor(context: Context) {

    private val dao = PrimeMusicDatabase.getInstance(context).favoriteDao()

    val favoriteIds: Flow<Set<Long>> = dao.getAllIds().map { it.toSet() }

    suspend fun toggleFavorite(songId: Long) {
        if (dao.isFavorite(songId)) {
            dao.delete(songId)
        } else {
            dao.insert(FavoriteEntity(songId, System.currentTimeMillis()))
        }
    }

    companion object {
        @Volatile
        private var instance: FavoritesRepository? = null

        fun getInstance(context: Context): FavoritesRepository {
            return instance ?: synchronized(this) {
                instance ?: FavoritesRepository(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }
}
