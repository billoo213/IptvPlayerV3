package com.premiumiptv.player.data.local.dao

import androidx.room.*
import com.premiumiptv.player.data.local.entity.HistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {

    @Query("SELECT * FROM history WHERE playlistId = :playlistId ORDER BY watchedAt DESC LIMIT :limit")
    fun getHistory(playlistId: Long, limit: Int = 50): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM history WHERE itemType = :itemType AND playlistId = :playlistId ORDER BY watchedAt DESC LIMIT :limit")
    fun getHistoryByType(itemType: String, playlistId: Long, limit: Int = 30): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM history WHERE itemId = :itemId AND itemType = :itemType AND playlistId = :playlistId LIMIT 1")
    suspend fun getLastPosition(itemId: String, itemType: String, playlistId: Long): HistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: HistoryEntity): Long

    @Query("DELETE FROM history WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM history WHERE playlistId = :playlistId")
    suspend fun clearPlaylistHistory(playlistId: Long)
}
