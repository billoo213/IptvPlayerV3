package com.premiumiptv.player.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.premiumiptv.player.domain.model.Playlist
import com.premiumiptv.player.domain.model.PlaylistType

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,                       // XTREAM or M3U
    val serverUrl: String?,
    val username: String?,
    val passwordEncrypted: String?,         // encrypted
    val isActive: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis(),
    val accountStatus: String? = null,
    val expirationDate: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): Playlist = Playlist(
        id = id,
        name = name,
        type = PlaylistType.valueOf(type),
        serverUrl = serverUrl,
        username = username,
        password = passwordEncrypted, // decrypted at repository layer
        isActive = isActive,
        lastUpdated = lastUpdated,
        accountStatus = accountStatus,
        expirationDate = expirationDate,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(playlist: Playlist, encryptedPassword: String?): PlaylistEntity =
            PlaylistEntity(
                id = playlist.id,
                name = playlist.name,
                type = playlist.type.name,
                serverUrl = playlist.serverUrl,
                username = playlist.username,
                passwordEncrypted = encryptedPassword,
                isActive = playlist.isActive,
                lastUpdated = playlist.lastUpdated,
                accountStatus = playlist.accountStatus,
                expirationDate = playlist.expirationDate,
                createdAt = playlist.createdAt
            )
    }
}
