package com.premiumiptv.player.ui.screens.playlists

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.premiumiptv.player.PremiumIPTVApp
import com.premiumiptv.player.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlaylistScreen(
    onBack: () -> Unit,
    onPlaylistAdded: () -> Unit
) {
    var mode by remember { mutableStateOf<AddMode?>(null) } // null = choice

    when (mode) {
        null -> AddChoiceScreen(
            onBack = onBack,
            onXtream = { mode = AddMode.XTREAM },
            onM3u = { mode = AddMode.M3U }
        )
        AddMode.XTREAM -> XtreamForm(
            onBack = { mode = null },
            onSuccess = onPlaylistAdded
        )
        AddMode.M3U -> M3uForm(
            onBack = { mode = null },
            onSuccess = onPlaylistAdded
        )
    }
}

private enum class AddMode { XTREAM, M3U }

@Composable
private fun AddChoiceScreen(
    onBack: () -> Unit,
    onXtream: () -> Unit,
    onM3u: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .offset(x = (-40).dp, y = (-40).dp)
                .align(Alignment.TopStart)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentRed.copy(alpha = 0.5f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.Start)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = TextPrimary)
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "9Xtream",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = AccentRed
            )

            Spacer(modifier = Modifier.height(48.dp))

            ChoiceButton(
                icon = Icons.Default.Person,
                title = "Add API Codes (Xtream)",
                onClick = onXtream
            )
            Spacer(modifier = Modifier.height(12.dp))
            ChoiceButton(
                icon = Icons.Default.Link,
                title = "Charger depuis l'URL M3U",
                onClick = onM3u
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { /* TODO backup */ },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = Brush.horizontalGradient(listOf(AccentRed, AccentRed))
                )
            ) {
                Icon(Icons.Default.SettingsBackupRestore, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sauvegarde/Restauration")
            }
        }
    }
}

@Composable
private fun ChoiceButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
    ) {
        Icon(icon, contentDescription = null)
        Spacer(modifier = Modifier.width(12.dp))
        Text(title, fontSize = 16.sp)
    }
}

@Composable
private fun XtreamForm(
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var host by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val repo = PremiumIPTVApp.instance.playlistRepository

    FormScaffold(
        title = "9Xtream",
        onBack = onBack
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nom (Optionnel)") },
            leadingIcon = { Icon(Icons.Default.List, null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textFieldColors()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Nom d'utilisateur") },
            leadingIcon = { Icon(Icons.Default.Person, null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textFieldColors()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Mot de passe") },
            leadingIcon = { Icon(Icons.Default.Key, null) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textFieldColors()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = host,
            onValueChange = { host = it },
            label = { Text("URL de l'hôte") },
            placeholder = { Text("e.g http://example.com:8080") },
            leadingIcon = { Icon(Icons.Default.Link, null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textFieldColors()
        )

        if (error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(error!!, color = AccentRed, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (username.isBlank() || password.isBlank() || host.isBlank()) {
                    error = "Veuillez remplir tous les champs obligatoires"
                    return@Button
                }
                isLoading = true
                error = null
                scope.launch {
                    val result = repo.addXtreamPlaylist(name, host, username, password)
                    isLoading = false
                    result.onSuccess { onSuccess() }
                        .onFailure { error = it.message ?: "Erreur de connexion" }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !isLoading,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Ajouter une playlist", fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun M3uForm(
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val repo = PremiumIPTVApp.instance.playlistRepository

    FormScaffold(
        title = "9Xtream",
        onBack = onBack
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nom (Optionnel)") },
            leadingIcon = { Icon(Icons.Default.List, null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textFieldColors()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("M3U URL") },
            leadingIcon = { Icon(Icons.Default.Link, null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textFieldColors()
        )

        if (error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(error!!, color = AccentRed, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (url.isBlank()) {
                    error = "URL M3U requise"
                    return@Button
                }
                isLoading = true
                error = null
                scope.launch {
                    val result = repo.addM3uPlaylist(name, url)
                    isLoading = false
                    result.onSuccess { onSuccess() }
                        .onFailure { error = it.message ?: "Erreur" }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !isLoading,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Add Playlist", fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun FormScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Box(
            modifier = Modifier
                .size(180.dp)
                .offset(x = 60.dp, y = (-40).dp)
                .align(Alignment.TopEnd)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentRed.copy(alpha = 0.5f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = TextPrimary)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = title,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = AccentRed,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(36.dp))

            content()
        }
    }
}

@Composable
private fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AccentRed,
    unfocusedBorderColor = CardElevated,
    focusedLabelColor = AccentRed,
    unfocusedLabelColor = TextHint,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = AccentRed,
    focusedContainerColor = CardBackground,
    unfocusedContainerColor = CardBackground
)
