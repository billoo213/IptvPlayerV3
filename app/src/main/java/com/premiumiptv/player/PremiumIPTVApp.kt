package com.premiumiptv.player

import android.app.Application
import com.premiumiptv.player.data.local.db.AppDatabase
import com.premiumiptv.player.data.repository.ContentRepository
import com.premiumiptv.player.data.repository.PlaylistRepository

class PremiumIPTVApp : Application() {

    val database by lazy { AppDatabase.getInstance(this) }
    val playlistRepository by lazy {
        PlaylistRepository(this, database.playlistDao())
    }
    val contentRepository by lazy {
        ContentRepository(this)
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: PremiumIPTVApp
            private set
    }
}
