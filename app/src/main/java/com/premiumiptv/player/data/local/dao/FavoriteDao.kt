package com.premiumiptv.player.data.local.dao

import androidx.room.*
import com.premiumiptv.player.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites WHERE playlistId = :playlistId ORDER BY addedAt DESC")
    fun getFavorites(playlistId: Long): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites WHERE itemId = :itemId AND itemType = :itemType AND playlistId = :playlistId LIMIT 1")
    suspend fun getFavorite(itemId: String, itemType: String, playlistId: Long): FavoriteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity): Long

    @Query("DELETE FROM favorites WHERE itemId = :itemId AND itemType = :itemType AND playlistId = :playlistId")
    suspend fun delete(itemId: String, itemType: String, playlistId: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE itemId = :itemId AND itemType = :itemType AND playlistId = :playlistId)")
    suspend fun isFavorite(itemId: String, itemType: String, playlistId: Long): Boolean
}
