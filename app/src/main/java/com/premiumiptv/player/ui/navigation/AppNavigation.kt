package com.premiumiptv.player.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.premiumiptv.player.ui.screens.home.HomeScreen
import com.premiumiptv.player.ui.screens.live.LiveTvScreen
import com.premiumiptv.player.ui.screens.player.PlayerScreen
import com.premiumiptv.player.ui.screens.playlists.AddPlaylistScreen
import com.premiumiptv.player.ui.screens.playlists.PlaylistsScreen
import com.premiumiptv.player.ui.screens.series.SeriesScreen
import com.premiumiptv.player.ui.screens.vod.VodScreen

object Routes {
    const val HOME = "home"
    const val PLAYLISTS = "playlists"
    const val ADD_PLAYLIST = "add_playlist"
    const val LIVE = "live"
    const val VOD = "vod"
    const val SERIES = "series"
    const val PLAYER = "player/{url}/{title}"
    const val PLAYER_BASE = "player"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToPlaylists = { navController.navigate(Routes.PLAYLISTS) },
                onNavigateToLive = { navController.navigate(Routes.LIVE) },
                onNavigateToVod = { navController.navigate(Routes.VOD) },
                onNavigateToSeries = { navController.navigate(Routes.SERIES) },
                onNavigateToAddPlaylist = { navController.navigate(Routes.ADD_PLAYLIST) }
            )
        }

        composable(Routes.PLAYLISTS) {
            PlaylistsScreen(
                onBack = { navController.popBackStack() },
                onAddPlaylist = { navController.navigate(Routes.ADD_PLAYLIST) }
            )
        }

        composable(Routes.ADD_PLAYLIST) {
            AddPlaylistScreen(
                onBack = { navController.popBackStack() },
                onPlaylistAdded = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }

        composable(Routes.LIVE) {
            LiveTvScreen(
                onBack = { navController.popBackStack() },
                onPlayChannel = { url, title ->
                    navController.navigate("${Routes.PLAYER_BASE}/${java.net.URLEncoder.encode(url, "UTF-8")}/${java.net.URLEncoder.encode(title, "UTF-8")}")
                }
            )
        }

        composable(Routes.VOD) {
            VodScreen(
                onBack = { navController.popBackStack() },
                onPlay = { url, title ->
                    navController.navigate("${Routes.PLAYER_BASE}/${java.net.URLEncoder.encode(url, "UTF-8")}/${java.net.URLEncoder.encode(title, "UTF-8")}")
                }
            )
        }

        composable(Routes.SERIES) {
            SeriesScreen(
                onBack = { navController.popBackStack() },
                onPlay = { url, title ->
                    navController.navigate("${Routes.PLAYER_BASE}/${java.net.URLEncoder.encode(url, "UTF-8")}/${java.net.URLEncoder.encode(title, "UTF-8")}")
                }
            )
        }

        composable(
            route = Routes.PLAYER,
            arguments = listOf(
                navArgument("url") { type = NavType.StringType },
                navArgument("title") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val url = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("url") ?: "", "UTF-8")
            val title = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("title") ?: "", "UTF-8")
            PlayerScreen(
                streamUrl = url,
                title = title,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
