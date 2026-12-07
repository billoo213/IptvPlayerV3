package com.premiumiptv.player.data.repository

import android.content.Context
import com.premiumiptv.player.data.remote.M3uParser
import com.premiumiptv.player.data.remote.api.XtreamApiService
import com.premiumiptv.player.domain.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ContentRepository(
    private val context: Context
) {

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .build()
    }

    private fun createService(): XtreamApiService {
        val retrofit = Retrofit.Builder()
            .baseUrl("http://localhost/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return retrofit.create(XtreamApiService::class.java)
    }

    // ───────────────────── LIVE ─────────────────────

    suspend fun getLiveCategories(playlist: Playlist): Result<List<Category>> = withContext(Dispatchers.IO) {
        try {
            when (playlist.type) {
                PlaylistType.XTREAM -> {
                    val service = createService()
                    val url = XtreamApiService.buildActionUrl(
                        playlist.serverUrl!!, playlist.username!!, playlist.password!!,
                        "get_live_categories"
                    )
                    val list = service.getLiveCategories(url)
                    Result.success(list.map {
                        Category(
                            id = it.categoryId ?: "",
                            name = it.categoryName ?: "Unknown",
                            type = CategoryType.LIVE
                        )
                    })
                }
                PlaylistType.M3U -> {
                    // Categories come from parsing streams
                    val parsed = loadM3u(playlist)
                    Result.success(parsed.categories)
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getLiveStreams(
        playlist: Playlist,
        categoryId: String? = null
    ): Result<List<Channel>> = withContext(Dispatchers.IO) {
        try {
            when (playlist.type) {
                PlaylistType.XTREAM -> {
                    val service = createService()
                    val extra = if (categoryId != null && categoryId != "all") {
                        mapOf("category_id" to categoryId)
                    } else emptyMap()
                    val url = XtreamApiService.buildActionUrl(
                        playlist.serverUrl!!, playlist.username!!, playlist.password!!,
                        "get_live_streams", extra
                    )
                    val list = service.getLiveStreams(url)
                    Result.success(list.map { stream ->
                        val streamUrl = XtreamApiService.buildLiveStreamUrl(
                            playlist.serverUrl!!,
                            playlist.username!!,
                            playlist.password!!,
                            stream.streamId ?: 0
                        )
                        Channel(
                            id = (stream.streamId ?: 0).toString(),
                            name = stream.name ?: "Unknown",
                            streamUrl = streamUrl,
                            logoUrl = stream.streamIcon,
                            categoryId = stream.categoryId,
                            epgChannelId = stream.epgChannelId,
                            playlistId = playlist.id
                        )
                    })
                }
                PlaylistType.M3U -> {
                    val parsed = loadM3u(playlist)
                    val filtered = if (categoryId != null && categoryId != "all") {
                        parsed.channels.filter { it.categoryId == categoryId }
                    } else parsed.channels
                    Result.success(filtered)
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ───────────────────── VOD ─────────────────────

    suspend fun getVodCategories(playlist: Playlist): Result<List<Category>> = withContext(Dispatchers.IO) {
        try {
            if (playlist.type != PlaylistType.XTREAM) return@withContext Result.success(emptyList())
            val service = createService()
            val url = XtreamApiService.buildActionUrl(
                playlist.serverUrl!!, playlist.username!!, playlist.password!!,
                "get_vod_categories"
            )
            val list = service.getVodCategories(url)
            Result.success(list.map {
                Category(
                    id = it.categoryId ?: "",
                    name = it.categoryName ?: "Unknown",
                    type = CategoryType.MOVIE
                )
            })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getVodStreams(
        playlist: Playlist,
        categoryId: String? = null
    ): Result<List<VodItem>> = withContext(Dispatchers.IO) {
        try {
            if (playlist.type != PlaylistType.XTREAM) return@withContext Result.success(emptyList())
            val service = createService()
            val extra = if (categoryId != null && categoryId != "all") {
                mapOf("category_id" to categoryId)
            } else emptyMap()
            val url = XtreamApiService.buildActionUrl(
                playlist.serverUrl!!, playlist.username!!, playlist.password!!,
                "get_vod_streams", extra
            )
            val list = service.getVodStreams(url)
            Result.success(list.map { stream ->
                val streamUrl = XtreamApiService.buildVodStreamUrl(
                    playlist.serverUrl!!,
                    playlist.username!!,
                    playlist.password!!,
                    stream.streamId ?: 0,
                    stream.containerExtension ?: "mp4"
                )
                VodItem(
                    id = (stream.streamId ?: 0).toString(),
                    name = stream.name ?: "Unknown",
                    streamUrl = streamUrl,
                    streamId = (stream.streamId ?: 0).toString(),
                    coverUrl = stream.streamIcon,
                    rating = stream.rating,
                    categoryId = stream.categoryId,
                    playlistId = playlist.id
                )
            })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ───────────────────── SERIES ─────────────────────

    suspend fun getSeriesCategories(playlist: Playlist): Result<List<Category>> = withContext(Dispatchers.IO) {
        try {
            if (playlist.type != PlaylistType.XTREAM) return@withContext Result.success(emptyList())
            val service = createService()
            val url = XtreamApiService.buildActionUrl(
                playlist.serverUrl!!, playlist.username!!, playlist.password!!,
                "get_series_categories"
            )
            val list = service.getSeriesCategories(url)
            Result.success(list.map {
                Category(
                    id = it.categoryId ?: "",
                    name = it.categoryName ?: "Unknown",
                    type = CategoryType.SERIES
                )
            })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSeries(
        playlist: Playlist,
        categoryId: String? = null
    ): Result<List<SeriesItem>> = withContext(Dispatchers.IO) {
        try {
            if (playlist.type != PlaylistType.XTREAM) return@withContext Result.success(emptyList())
            val service = createService()
            val extra = if (categoryId != null && categoryId != "all") {
                mapOf("category_id" to categoryId)
            } else emptyMap()
            val url = XtreamApiService.buildActionUrl(
                playlist.serverUrl!!, playlist.username!!, playlist.password!!,
                "get_series", extra
            )
            val list = service.getSeries(url)
            Result.success(list.map { s ->
                SeriesItem(
                    id = (s.seriesId ?: 0).toString(),
                    name = s.name ?: "Unknown",
                    coverUrl = s.cover,
                    plot = s.plot,
                    releaseDate = s.releaseDate,
                    genre = s.genre,
                    rating = s.rating,
                    categoryId = s.categoryId,
                    playlistId = playlist.id
                )
            })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSeriesInfo(
        playlist: Playlist,
        seriesId: String
    ): Result<Pair<List<Season>, Map<Int, List<Episode>>>> = withContext(Dispatchers.IO) {
        try {
            if (playlist.type != PlaylistType.XTREAM) return@withContext Result.failure(Exception("Not Xtream"))
            val service = createService()
            val url = XtreamApiService.buildActionUrl(
                playlist.serverUrl!!, playlist.username!!, playlist.password!!,
                "get_series_info", mapOf("series_id" to seriesId)
            )
            val info = service.getSeriesInfo(url)

            val seasons = info.seasons?.map {
                Season(
                    seasonNumber = it.seasonNumber ?: 0,
                    name = it.name,
                    episodeCount = it.episodeCount ?: 0,
                    coverUrl = it.cover
                )
            } ?: emptyList()

            val episodesMap = mutableMapOf<Int, List<Episode>>()
            info.episodes?.forEach { (seasonKey, eps) ->
                val seasonNum = seasonKey.toIntOrNull() ?: 0
                episodesMap[seasonNum] = eps.map { ep ->
                    val streamUrl = XtreamApiService.buildSeriesStreamUrl(
                        playlist.serverUrl!!,
                        playlist.username!!,
                        playlist.password!!,
                        ep.id ?: "",
                        ep.containerExtension ?: "mp4"
                    )
                    Episode(
                        id = ep.id ?: "",
                        seasonNumber = seasonNum,
                        episodeNumber = ep.episodeNum ?: 0,
                        title = ep.title ?: "Episode ${ep.episodeNum}",
                        plot = ep.info?.plot,
                        duration = ep.info?.duration,
                        coverUrl = ep.info?.movieImage,
                        streamUrl = streamUrl,
                        streamId = ep.id,
                        seriesId = seriesId,
                        playlistId = playlist.id
                    )
                }
            }

            Result.success(seasons to episodesMap)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ───────────────────── M3U helper ─────────────────────

    private suspend fun loadM3u(playlist: Playlist): M3uParser.ParsedPlaylist {
        val url = playlist.serverUrl ?: throw Exception("No M3U URL")
        val request = Request.Builder().url(url).get().build()
        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw Exception("M3U download failed: ${response.code}")
            val body = response.body ?: throw Exception("Empty body")
            return M3uParser.parse(body.byteStream(), playlist.id)
        }
    }
}
