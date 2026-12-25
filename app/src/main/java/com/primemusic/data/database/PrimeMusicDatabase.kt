package com.primemusic.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FavoriteEntity::class,
        RecentlyPlayedSongEntity::class,
        RecentlyPlayedAlbumEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PrimeMusicDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun recentlyPlayedSongDao(): RecentlyPlayedSongDao
    abstract fun recentlyPlayedAlbumDao(): RecentlyPlayedAlbumDao

    companion object {
        @Volatile
        private var instance: PrimeMusicDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recently_played_songs` (
                        `songId` INTEGER NOT NULL,
                        `playedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`songId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recently_played_albums` (
                        `albumId` INTEGER NOT NULL,
                        `playedAt` INTEGER NOT NULL,
                        `lastSongTitle` TEXT NOT NULL,
                        `albumName` TEXT NOT NULL,
                        PRIMARY KEY(`albumId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): PrimeMusicDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PrimeMusicDatabase::class.java,
                    "primemusic.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
