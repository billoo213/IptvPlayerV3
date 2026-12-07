package com.premiumiptv.player.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: String,
    val itemType: String,           // CHANNEL, MOVIE, SERIES
    val playlistId: Long,
    val name: String,
    val coverUrl: String? = null,
    val addedAt: Long = System.currentTimeMillis()
)
