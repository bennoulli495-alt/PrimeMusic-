package com.primemusic.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PrimeMusicDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile
        private var instance: PrimeMusicDatabase? = null

        fun getInstance(context: Context): PrimeMusicDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PrimeMusicDatabase::class.java,
                    "primemusic.db"
                ).build().also { instance = it }
            }
        }
    }
}
