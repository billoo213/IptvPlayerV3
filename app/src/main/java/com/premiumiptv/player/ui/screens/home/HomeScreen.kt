package com.premiumiptv.player.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.premiumiptv.player.PremiumIPTVApp
import com.premiumiptv.player.domain.model.Playlist
import com.premiumiptv.player.ui.theme.*

@Composable
fun HomeScreen(
    onNavigateToPlaylists: () -> Unit,
    onNavigateToLive: () -> Unit,
    onNavigateToVod: () -> Unit,
    onNavigateToSeries: () -> Unit,
    onNavigateToAddPlaylist: () -> Unit
) {
    val playlistRepo = PremiumIPTVApp.instance.playlistRepository
    val activePlaylist by playlistRepo.observeActivePlaylist().collectAsState(initial = null)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Red decorative circle top-right
        Box(
            modifier = Modifier
                .size(180.dp)
                .offset(x = 80.dp, y = (-40).dp)
                .align(Alignment.TopEnd)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentRed.copy(alpha = 0.7f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Logo
            Text(
                text = "9Xtream",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = AccentRed
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Active playlist card
            if (activePlaylist != null) {
                ActivePlaylistCard(
                    playlist = activePlaylist!!,
                    onClick = onNavigateToPlaylists
                )
            } else {
                EmptyPlaylistCard(onAdd = onNavigateToAddPlaylist)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Main menu items
            MenuItem(
                icon = Icons.Default.Person,
                title = "Mes playlists",
                onClick = onNavigateToPlaylists
            )
            MenuItem(
                icon = Icons.Default.LiveTv,
                title = "Télévision en direct",
                onClick = onNavigateToLive,
                enabled = activePlaylist != null
            )
            MenuItem(
                icon = Icons.Default.Movie,
                title = "Films",
                onClick = onNavigateToVod,
                enabled = activePlaylist != null
            )
            MenuItem(
                icon = Icons.Default.VideoLibrary,
                title = "Séries",
                onClick = onNavigateToSeries,
                enabled = activePlaylist != null
            )
            MenuItem(
                icon = Icons.Default.History,
                title = "Historique",
                onClick = { /* TODO */ }
            )
            MenuItem(
                icon = Icons.Default.Favorite,
                title = "Favoris",
                onClick = { /* TODO */ }
            )
            MenuItem(
                icon = Icons.Default.Replay,
                title = "Catch-up",
                onClick = { /* TODO */ }
            )
            MenuItem(
                icon = Icons.Default.GridView,
                title = "Multi-écran",
                onClick = { /* TODO */ }
            )
            MenuItem(
                icon = Icons.Default.OpenInNew,
                title = "Lecteurs externes",
                onClick = { /* TODO */ },
                badge = "VIP"
            )
            MenuItem(
                icon = Icons.Default.Radio,
                title = "Radio",
                onClick = { /* TODO */ },
                badge = "VIP"
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Actions",
                color = TextSecondary,
                fontSize = 14.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            MenuItem(
                icon = Icons.Default.Refresh,
                title = "Forcer la mise à jour",
                onClick = { /* TODO */ },
                iconTint = Color(0xFF2196F3)
            )
            MenuItem(
                icon = Icons.Default.Update,
                title = "Actualiser l'EPG",
                onClick = { /* TODO */ },
                iconTint = AccentRed
            )

            Spacer(modifier = Modifier.height(40.dp))
        }

        // Bottom navigation
        BottomNavBar(
            selected = BottomNavItem.HOME,
            onHome = {},
            onMovies = onNavigateToVod,
            onSeries = onNavigateToSeries,
            onLive = onNavigateToLive,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun ActivePlaylistCard(playlist: Playlist, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardElevated)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .size(48.dp)
                    .background(CardBackground, CircleShape)
                    .padding(10.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Name: ${playlist.name}",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Nom d'utilisateur : ${playlist.username ?: "-"}",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Text(
                    text = "Actualisation automatique…",
                    color = TextHint,
                    fontSize = 12.sp
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextSecondary
            )
        }
    }
}

@Composable
private fun EmptyPlaylistCard(onAdd: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAdd),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardElevated)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Aucune playlist active",
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onAdd,
                colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
            ) {
                Text("Ajouter une playlist")
            }
        }
    }
}

@Composable
private fun MenuItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    badge: String? = null,
    iconTint: Color = Color.White
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) CardElevated else CardElevated.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) iconTint else TextHint,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                color = if (enabled) TextPrimary else TextHint,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            if (badge != null) {
                Text(
                    text = badge,
                    color = Color(0xFFFFD700),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

enum class BottomNavItem { HOME, MOVIES, SERIES, LIVE }

@Composable
fun BottomNavBar(
    selected: BottomNavItem,
    onHome: () -> Unit,
    onMovies: () -> Unit,
    onSeries: () -> Unit,
    onLive: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier.fillMaxWidth(),
        containerColor = Color(0xFF121212),
        contentColor = TextPrimary
    ) {
        NavigationBarItem(
            selected = selected == BottomNavItem.HOME,
            onClick = onHome,
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentRed,
                unselectedIconColor = TextSecondary,
                indicatorColor = Color.Transparent
            )
        )
        NavigationBarItem(
            selected = selected == BottomNavItem.MOVIES,
            onClick = onMovies,
            icon = { Icon(Icons.Default.Movie, contentDescription = "Films") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentRed,
                unselectedIconColor = TextSecondary,
                indicatorColor = Color.Transparent
            )
        )
        NavigationBarItem(
            selected = selected == BottomNavItem.SERIES,
            onClick = onSeries,
            icon = { Icon(Icons.Default.VideoLibrary, contentDescription = "Séries") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentRed,
                unselectedIconColor = TextSecondary,
                indicatorColor = Color.Transparent
            )
        )
        NavigationBarItem(
            selected = selected == BottomNavItem.LIVE,
            onClick = onLive,
            icon = { Icon(Icons.Default.LiveTv, contentDescription = "Live") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentRed,
                unselectedIconColor = TextSecondary,
                indicatorColor = Color.Transparent
            )
        )
    }
}
