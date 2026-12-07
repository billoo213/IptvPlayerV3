package com.premiumiptv.player.domain.model

data class Channel(
    val id: String,
    val name: String,
    val streamUrl: String,
    val logoUrl: String? = null,
    val categoryId: String? = null,
    val categoryName: String? = null,
    val epgChannelId: String? = null,
    val isFavorite: Boolean = false,
    val playlistId: Long
)

data class Category(
    val id: String,
    val name: String,
    val parentId: String? = null,
    val channelCount: Int = 0,
    val type: CategoryType = CategoryType.LIVE
)

enum class CategoryType {
    LIVE, MOVIE, SERIES
}
