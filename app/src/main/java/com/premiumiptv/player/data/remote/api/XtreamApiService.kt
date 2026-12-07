package com.premiumiptv.player.data.remote.api

import com.premiumiptv.player.data.remote.model.*
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

/**
 * Xtream Codes player_api.php endpoints.
 * Base URL is dynamic (user server).
 */
interface XtreamApiService {

    @GET
    suspend fun authenticate(
        @Url url: String
    ): XtreamAuthResponse

    @GET
    suspend fun getLiveCategories(
        @Url url: String
    ): List<XtreamCategory>

    @GET
    suspend fun getLiveStreams(
        @Url url: String
    ): List<XtreamLiveStream>

    @GET
    suspend fun getVodCategories(
        @Url url: String
    ): List<XtreamCategory>

    @GET
    suspend fun getVodStreams(
        @Url url: String
    ): List<XtreamVodStream>

    @GET
    suspend fun getSeriesCategories(
        @Url url: String
    ): List<XtreamCategory>

    @GET
    suspend fun getSeries(
        @Url url: String
    ): List<XtreamSeries>

    @GET
    suspend fun getSeriesInfo(
        @Url url: String
    ): XtreamSeriesInfo

    @GET
    suspend fun getVodInfo(
        @Url url: String
    ): XtreamVodInfo

    companion object {
        fun buildAuthUrl(baseUrl: String, username: String, password: String): String {
            val clean = baseUrl.trimEnd('/')
            return "$clean/player_api.php?username=$username&password=$password"
        }

        fun buildActionUrl(
            baseUrl: String,
            username: String,
            password: String,
            action: String,
            extra: Map<String, String> = emptyMap()
        ): String {
            val clean = baseUrl.trimEnd('/')
            val params = buildString {
                append("username=$username&password=$password&action=$action")
                extra.forEach { (k, v) -> append("&$k=$v") }
            }
            return "$clean/player_api.php?$params"
        }

        fun buildLiveStreamUrl(
            baseUrl: String,
            username: String,
            password: String,
            streamId: Int,
            extension: String = "ts"
        ): String {
            val clean = baseUrl.trimEnd('/')
            return "$clean/live/$username/$password/$streamId.$extension"
        }

        fun buildVodStreamUrl(
            baseUrl: String,
            username: String,
            password: String,
            streamId: Int,
            extension: String = "mp4"
        ): String {
            val clean = baseUrl.trimEnd('/')
            return "$clean/movie/$username/$password/$streamId.$extension"
        }

        fun buildSeriesStreamUrl(
            baseUrl: String,
            username: String,
            password: String,
            streamId: String,
            extension: String = "mp4"
        ): String {
            val clean = baseUrl.trimEnd('/')
            return "$clean/series/$username/$password/$streamId.$extension"
        }
    }
}
