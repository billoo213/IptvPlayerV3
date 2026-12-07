package com.premiumiptv.player.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * Xtream Codes API response models.
 * Official endpoints:
 * - player_api.php?username=...&password=...
 * - player_api.php?username=...&password=...&action=get_live_categories
 * - player_api.php?username=...&password=...&action=get_live_streams
 * - etc.
 */

data class XtreamAuthResponse(
    @SerializedName("user_info") val userInfo: UserInfo? = null,
    @SerializedName("server_info") val serverInfo: ServerInfo? = null
)

data class UserInfo(
    @SerializedName("username") val username: String? = null,
    @SerializedName("password") val password: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("auth") val auth: Int? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("exp_date") val expDate: String? = null,
    @SerializedName("is_trial") val isTrial: String? = null,
    @SerializedName("active_cons") val activeCons: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("max_connections") val maxConnections: String? = null,
    @SerializedName("allowed_output_formats") val allowedOutputFormats: List<String>? = null
)

data class ServerInfo(
    @SerializedName("url") val url: String? = null,
    @SerializedName("port") val port: String? = null,
    @SerializedName("https_port") val httpsPort: String? = null,
    @SerializedName("server_protocol") val serverProtocol: String? = null,
    @SerializedName("rtmp_port") val rtmpPort: String? = null,
    @SerializedName("timezone") val timezone: String? = null,
    @SerializedName("timestamp_now") val timestampNow: Long? = null,
    @SerializedName("time_now") val timeNow: String? = null
)

data class XtreamCategory(
    @SerializedName("category_id") val categoryId: String? = null,
    @SerializedName("category_name") val categoryName: String? = null,
    @SerializedName("parent_id") val parentId: Int? = null
)

data class XtreamLiveStream(
    @SerializedName("num") val num: Int? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("stream_type") val streamType: String? = null,
    @SerializedName("stream_id") val streamId: Int? = null,
    @SerializedName("stream_icon") val streamIcon: String? = null,
    @SerializedName("epg_channel_id") val epgChannelId: String? = null,
    @SerializedName("added") val added: String? = null,
    @SerializedName("category_id") val categoryId: String? = null,
    @SerializedName("custom_sid") val customSid: String? = null,
    @SerializedName("tv_archive") val tvArchive: Int? = null,
    @SerializedName("direct_source") val directSource: String? = null,
    @SerializedName("tv_archive_duration") val tvArchiveDuration: Int? = null
)

data class XtreamVodStream(
    @SerializedName("num") val num: Int? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("stream_type") val streamType: String? = null,
    @SerializedName("stream_id") val streamId: Int? = null,
    @SerializedName("stream_icon") val streamIcon: String? = null,
    @SerializedName("rating") val rating: String? = null,
    @SerializedName("rating_5based") val rating5based: Double? = null,
    @SerializedName("added") val added: String? = null,
    @SerializedName("category_id") val categoryId: String? = null,
    @SerializedName("container_extension") val containerExtension: String? = null,
    @SerializedName("custom_sid") val customSid: String? = null,
    @SerializedName("direct_source") val directSource: String? = null
)

data class XtreamSeries(
    @SerializedName("num") val num: Int? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("series_id") val seriesId: Int? = null,
    @SerializedName("cover") val cover: String? = null,
    @SerializedName("plot") val plot: String? = null,
    @SerializedName("cast") val cast: String? = null,
    @SerializedName("director") val director: String? = null,
    @SerializedName("genre") val genre: String? = null,
    @SerializedName("releaseDate") val releaseDate: String? = null,
    @SerializedName("last_modified") val lastModified: String? = null,
    @SerializedName("rating") val rating: String? = null,
    @SerializedName("rating_5based") val rating5based: Double? = null,
    @SerializedName("backdrop_path") val backdropPath: List<String>? = null,
    @SerializedName("youtube_trailer") val youtubeTrailer: String? = null,
    @SerializedName("episode_run_time") val episodeRunTime: String? = null,
    @SerializedName("category_id") val categoryId: String? = null
)

data class XtreamSeriesInfo(
    @SerializedName("seasons") val seasons: List<XtreamSeason>? = null,
    @SerializedName("info") val info: XtreamSeries? = null,
    @SerializedName("episodes") val episodes: Map<String, List<XtreamEpisode>>? = null
)

data class XtreamSeason(
    @SerializedName("air_date") val airDate: String? = null,
    @SerializedName("episode_count") val episodeCount: Int? = null,
    @SerializedName("id") val id: Int? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("season_number") val seasonNumber: Int? = null,
    @SerializedName("cover") val cover: String? = null,
    @SerializedName("cover_big") val coverBig: String? = null
)

data class XtreamEpisode(
    @SerializedName("id") val id: String? = null,
    @SerializedName("episode_num") val episodeNum: Int? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("container_extension") val containerExtension: String? = null,
    @SerializedName("info") val info: XtreamEpisodeInfo? = null,
    @SerializedName("custom_sid") val customSid: String? = null,
    @SerializedName("added") val added: String? = null,
    @SerializedName("season") val season: Int? = null,
    @SerializedName("direct_source") val directSource: String? = null
)

data class XtreamEpisodeInfo(
    @SerializedName("movie_image") val movieImage: String? = null,
    @SerializedName("plot") val plot: String? = null,
    @SerializedName("releasedate") val releaseDate: String? = null,
    @SerializedName("rating") val rating: Double? = null,
    @SerializedName("duration_secs") val durationSecs: Int? = null,
    @SerializedName("duration") val duration: String? = null
)

data class XtreamVodInfo(
    @SerializedName("info") val info: XtreamVodInfoDetails? = null,
    @SerializedName("movie_data") val movieData: XtreamVodStream? = null
)

data class XtreamVodInfoDetails(
    @SerializedName("kinopoisk_url") val kinopoiskUrl: String? = null,
    @SerializedName("tmdb_id") val tmdbId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("o_name") val oName: String? = null,
    @SerializedName("cover_big") val coverBig: String? = null,
    @SerializedName("movie_image") val movieImage: String? = null,
    @SerializedName("releasedate") val releaseDate: String? = null,
    @SerializedName("episode_run_time") val episodeRunTime: String? = null,
    @SerializedName("youtube_trailer") val youtubeTrailer: String? = null,
    @SerializedName("director") val director: String? = null,
    @SerializedName("actors") val actors: String? = null,
    @SerializedName("cast") val cast: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("plot") val plot: String? = null,
    @SerializedName("age") val age: String? = null,
    @SerializedName("rating") val rating: String? = null,
    @SerializedName("country") val country: String? = null,
    @SerializedName("genre") val genre: String? = null,
    @SerializedName("backdrop_path") val backdropPath: List<String>? = null,
    @SerializedName("duration_secs") val durationSecs: Int? = null,
    @SerializedName("duration") val duration: String? = null,
    @SerializedName("bitrate") val bitrate: Int? = null,
    @SerializedName("video") val video: Map<String, Any>? = null,
    @SerializedName("audio") val audio: Map<String, Any>? = null
)
