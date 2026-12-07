package com.premiumiptv.player.domain.model

data class VodItem(
    val id: String,
    val name: String,
    val streamUrl: String? = null,
    val streamId: String? = null,
    val coverUrl: String? = null,
    val plot: String? = null,
    val releaseDate: String? = null,
    val genre: String? = null,
    val duration: String? = null,
    val rating: String? = null,
    val categoryId: String? = null,
    val categoryName: String? = null,
    val isFavorite: Boolean = false,
    val lastPositionMs: Long = 0L,
    val playlistId: Long
)

data class SeriesItem(
    val id: String,
    val name: String,
    val coverUrl: String? = null,
    val plot: String? = null,
    val releaseDate: String? = null,
    val genre: String? = null,
    val rating: String? = null,
    val categoryId: String? = null,
    val categoryName: String? = null,
    val isFavorite: Boolean = false,
    val playlistId: Long
)

data class Season(
    val seasonNumber: Int,
    val name: String? = null,
    val episodeCount: Int = 0,
    val coverUrl: String? = null
)

data class Episode(
    val id: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val title: String,
    val plot: String? = null,
    val duration: String? = null,
    val coverUrl: String? = null,
    val streamUrl: String? = null,
    val streamId: String? = null,
    val lastPositionMs: Long = 0L,
    val seriesId: String,
    val playlistId: Long
)
