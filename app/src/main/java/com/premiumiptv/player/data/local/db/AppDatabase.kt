package com.premiumiptv.player.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.premiumiptv.player.data.local.dao.FavoriteDao
import com.premiumiptv.player.data.local.dao.HistoryDao
import com.premiumiptv.player.data.local.dao.PlaylistDao
import com.premiumiptv.player.data.local.entity.FavoriteEntity
import com.premiumiptv.player.data.local.entity.HistoryEntity
import com.premiumiptv.player.data.local.entity.PlaylistEntity

@Database(
    entities = [
        PlaylistEntity::class,
        FavoriteEntity::class,
        HistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun playlistDao(): PlaylistDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "premium_iptv.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
