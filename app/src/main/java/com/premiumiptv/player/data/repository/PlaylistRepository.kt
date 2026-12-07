package com.premiumiptv.player.data.repository

import android.content.Context
import com.premiumiptv.player.data.local.dao.PlaylistDao
import com.premiumiptv.player.data.local.entity.PlaylistEntity
import com.premiumiptv.player.data.remote.api.XtreamApiService
import com.premiumiptv.player.domain.model.Playlist
import com.premiumiptv.player.domain.model.PlaylistType
import com.premiumiptv.player.util.SecurityUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class PlaylistRepository(
    private val context: Context,
    private val playlistDao: PlaylistDao
) {

    private val seed: String by lazy {
        // Simple device-bound seed (can be improved with Android ID)
        context.packageName + android.os.Build.FINGERPRINT
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    private fun createXtreamService(): XtreamApiService {
        // Base URL is overridden via @Url on each call
        val retrofit = Retrofit.Builder()
            .baseUrl("http://localhost/") // placeholder
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return retrofit.create(XtreamApiService::class.java)
    }

    fun observePlaylists(): Flow<List<Playlist>> =
        playlistDao.getAllPlaylists().map { list ->
            list.map { entity ->
                entity.toDomain().copy(
                    password = entity.passwordEncrypted?.let {
                        try {
                            SecurityUtils.decryptPassword(it, seed)
                        } catch (e: Exception) {
                            null
                        }
                    }
                )
            }
        }

    fun observeActivePlaylist(): Flow<Playlist?> =
        playlistDao.observeActivePlaylist().map { entity ->
            entity?.toDomain()?.copy(
                password = entity.passwordEncrypted?.let {
                    try {
                        SecurityUtils.decryptPassword(it, seed)
                    } catch (e: Exception) {
                        null
                    }
                }
            )
        }

    suspend fun getActivePlaylist(): Playlist? {
        val entity = playlistDao.getActivePlaylist() ?: return null
        return entity.toDomain().copy(
            password = entity.passwordEncrypted?.let {
                try {
                    SecurityUtils.decryptPassword(it, seed)
                } catch (e: Exception) {
                    null
                }
            }
        )
    }

    suspend fun addXtreamPlaylist(
        name: String,
        serverUrl: String,
        username: String,
        password: String
    ): Result<Playlist> {
        return try {
            val service = createXtreamService()
            val authUrl = XtreamApiService.buildAuthUrl(serverUrl, username, password)
            val response = service.authenticate(authUrl)

            if (response.userInfo?.auth != 1 && response.userInfo?.status?.equals("Active", true) != true) {
                return Result.failure(Exception("Authentification échouée. Vérifiez vos identifiants."))
            }

            val encrypted = SecurityUtils.encryptPassword(password, seed)
            val entity = PlaylistEntity(
                name = name.ifBlank { username },
                type = PlaylistType.XTREAM.name,
                serverUrl = serverUrl.trimEnd('/'),
                username = username,
                passwordEncrypted = encrypted,
                isActive = false,
                accountStatus = response.userInfo?.status,
                expirationDate = response.userInfo?.expDate,
                createdAt = System.currentTimeMillis()
            )

            // If first playlist, set as active
            val existing = playlistDao.getAllPlaylists()
            // We can't collect Flow easily here; simple approach:
            val id = playlistDao.insert(entity)
            val count = playlistDao.getPlaylistById(id) // just to force
            // Set as active if no other active
            if (playlistDao.getActivePlaylist() == null) {
                playlistDao.setActive(id)
            }

            Result.success(
                entity.copy(id = id).toDomain().copy(password = password)
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addM3uPlaylist(
        name: String,
        m3uUrl: String
    ): Result<Playlist> {
        return try {
            // Validate URL is reachable
            val request = Request.Builder().url(m3uUrl).head().build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful && response.code != 405) {
                    // Some servers don't support HEAD
                    val getReq = Request.Builder().url(m3uUrl).get().build()
                    okHttpClient.newCall(getReq).execute().use { getResponse ->
                        if (!getResponse.isSuccessful) {
                            return Result.failure(Exception("Impossible d'accéder à l'URL M3U (${getResponse.code})"))
                        }
                    }
                }
            }

            val entity = PlaylistEntity(
                name = name.ifBlank { "M3U Playlist" },
                type = PlaylistType.M3U.name,
                serverUrl = m3uUrl,
                username = null,
                passwordEncrypted = null,
                isActive = false,
                createdAt = System.currentTimeMillis()
            )

            val id = playlistDao.insert(entity)
            if (playlistDao.getActivePlaylist() == null) {
                playlistDao.setActive(id)
            }

            Result.success(entity.copy(id = id).toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setActive(id: Long) {
        playlistDao.clearActive()
        playlistDao.setActive(id)
    }

    suspend fun deletePlaylist(id: Long) {
        playlistDao.deleteById(id)
    }

    suspend fun updateAccountInfo(playlist: Playlist) {
        if (playlist.type != PlaylistType.XTREAM) return
        val username = playlist.username ?: return
        val password = playlist.password ?: return
        val serverUrl = playlist.serverUrl ?: return

        try {
            val service = createXtreamService()
            val authUrl = XtreamApiService.buildAuthUrl(serverUrl, username, password)
            val response = service.authenticate(authUrl)

            val entity = playlistDao.getPlaylistById(playlist.id) ?: return
            playlistDao.update(
                entity.copy(
                    accountStatus = response.userInfo?.status,
                    expirationDate = response.userInfo?.expDate,
                    lastUpdated = System.currentTimeMillis()
                )
            )
        } catch (_: Exception) {
            // ignore network errors on refresh
        }
    }
}
