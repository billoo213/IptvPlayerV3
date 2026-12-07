package com.premiumiptv.player.ui.screens.live

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.premiumiptv.player.PremiumIPTVApp
import com.premiumiptv.player.domain.model.Category
import com.premiumiptv.player.domain.model.Channel
import com.premiumiptv.player.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveTvScreen(
    onBack: () -> Unit,
    onPlayChannel: (url: String, title: String) -> Unit
) {
    val playlistRepo = PremiumIPTVApp.instance.playlistRepository
    val contentRepo = PremiumIPTVApp.instance.contentRepository
    val activePlaylist by playlistRepo.observeActivePlaylist().collectAsState(initial = null)

    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    var channels by remember { mutableStateOf<List<Channel>>(emptyList()) }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(activePlaylist) {
        val playlist = activePlaylist ?: return@LaunchedEffect
        isLoading = true
        error = null
        contentRepo.getLiveCategories(playlist)
            .onSuccess { categories = it }
            .onFailure { error = it.message }
        isLoading = false
    }

    LaunchedEffect(selectedCategory, activePlaylist) {
        val playlist = activePlaylist ?: return@LaunchedEffect
        isLoading = true
        contentRepo.getLiveStreams(playlist, selectedCategory?.id)
            .onSuccess { channels = it }
            .onFailure { error = it.message }
        isLoading = false
    }

    val filteredChannels = if (searchQuery.isBlank()) channels
    else channels.filter { it.name.contains(searchQuery, ignoreCase = true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = selectedCategory?.name ?: "Télévision en direct",
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (selectedCategory != null) selectedCategory = null
                        else onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { /* search focus */ }) {
                        Icon(Icons.Default.Search, null, tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                activePlaylist == null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Aucune playlist active", color = TextSecondary)
                    }
                }
                isLoading && categories.isEmpty() && channels.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AccentRed)
                    }
                }
                error != null && categories.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(error ?: "Erreur", color = AccentRed)
                    }
                }
                selectedCategory == null -> {
                    // Categories list
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            CategoryRow(
                                name = "All",
                                count = channels.size.takeIf { it > 0 } ?: categories.sumOf { it.channelCount },
                                onClick = {
                                    selectedCategory = Category(id = "all", name = "All")
                                }
                            )
                        }
                        items(categories, key = { it.id }) { cat ->
                            CategoryRow(
                                name = cat.name,
                                count = cat.channelCount,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                }
                else -> {
                    Column {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Rechercher…", color = TextHint) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentRed,
                                unfocusedBorderColor = CardElevated,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = AccentRed
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(filteredChannels, key = { it.id }) { channel ->
                                ChannelRow(
                                    channel = channel,
                                    onClick = { onPlayChannel(channel.streamUrl, channel.name) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryRow(name: String, count: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = CardElevated)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Folder,
                contentDescription = null,
                tint = FolderYellow,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = name,
                color = TextPrimary,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = count.toString(),
                color = TextSecondary,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun ChannelRow(channel: Channel, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = channel.logoUrl,
            contentDescription = null,
            modifier = Modifier
                .size(48.dp)
                .background(CardElevated, RoundedCornerShape(6.dp)),
            contentScale = ContentScale.Fit
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = channel.name,
            color = TextPrimary,
            fontSize = 15.sp,
            maxLines = 2,
            modifier = Modifier.weight(1f)
        )
    }
}
