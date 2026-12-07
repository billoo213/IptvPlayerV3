package com.premiumiptv.player.domain.model

/**
 * Represents a user playlist (Xtream or M3U).
 */
data class Playlist(
    val id: Long = 0,
    val name: String,
    val type: PlaylistType,
    val serverUrl: String? = null,          // Xtream host or M3U URL
    val username: String? = null,           // Xtream only
    val password: String? = null,           // Xtream only (stored encrypted)
    val isActive: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis(),
    val accountStatus: String? = null,
    val expirationDate: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

enum class PlaylistType {
    XTREAM,
    M3U
}
