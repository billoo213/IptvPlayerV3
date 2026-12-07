package com.premiumiptv.player.ui.screens.vod

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.premiumiptv.player.PremiumIPTVApp
import com.premiumiptv.player.domain.model.Category
import com.premiumiptv.player.domain.model.VodItem
import com.premiumiptv.player.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VodScreen(
    onBack: () -> Unit,
    onPlay: (url: String, title: String) -> Unit
) {
    val playlistRepo = PremiumIPTVApp.instance.playlistRepository
    val contentRepo = PremiumIPTVApp.instance.contentRepository
    val activePlaylist by playlistRepo.observeActivePlaylist().collectAsState(initial = null)

    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    var items by remember { mutableStateOf<List<VodItem>>(emptyList()) }
    var selectedCategory by remember { mutableStateOf<String?>("all") }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(activePlaylist) {
        val playlist = activePlaylist ?: return@LaunchedEffect
        isLoading = true
        contentRepo.getVodCategories(playlist).onSuccess { categories = it }
        contentRepo.getVodStreams(playlist).onSuccess { items = it }
        isLoading = false
    }

    LaunchedEffect(selectedCategory, activePlaylist) {
        val playlist = activePlaylist ?: return@LaunchedEffect
        if (selectedCategory == null) return@LaunchedEffect
        isLoading = true
        contentRepo.getVodStreams(playlist, selectedCategory)
            .onSuccess { items = it }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Films", color = TextPrimary, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Search, null, tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Categories chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == "all",
                        onClick = { selectedCategory = "all" },
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentRed,
                            selectedLabelColor = TextPrimary
                        )
                    )
                }
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat.id,
                        onClick = { selectedCategory = cat.id },
                        label = { Text(cat.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentRed,
                            selectedLabelColor = TextPrimary
                        )
                    )
                }
            }

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AccentRed)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(120.dp),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items, key = { it.id }) { item ->
                        VodCard(item = item) {
                            item.streamUrl?.let { onPlay(it, item.name) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VodCard(item: VodItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = item.coverUrl,
            contentDescription = item.name,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(8.dp))
                .background(CardElevated),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = item.name,
            color = TextPrimary,
            fontSize = 13.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
