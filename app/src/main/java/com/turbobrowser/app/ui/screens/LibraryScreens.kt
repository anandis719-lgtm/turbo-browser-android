package com.turbobrowser.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.turbobrowser.app.data.model.MediaItem
import com.turbobrowser.app.ui.TurboViewModel
import com.turbobrowser.app.ui.navigation.Route
import com.turbobrowser.app.ui.theme.*
import com.turbobrowser.app.util.FileUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun VideoLibraryScreen(vm: TurboViewModel, nav: NavController) {
    val context = LocalContext.current
    var items by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { items = withContext(Dispatchers.IO) { (context.applicationContext as com.turbobrowser.app.TurboApp).container.media.listVideos() } }
    val filtered = items.filter { query.isBlank() || it.title.contains(query, true) }
    Scaffold(containerColor = Bg, topBar = { TurboTopBar("Video Library", onBack = { nav.popBackStack() }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(12.dp)) {
            OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search videos") }, singleLine = true)
            Spacer(Modifier.height(10.dp))
            if (filtered.isEmpty()) EmptyState("No videos found", "Downloaded or local videos will appear here.", Icons.Filled.VideoLibrary)
            else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.uri }) { item ->
                    ListItem(
                        headlineContent = { Text(item.title, maxLines = 1) },
                        supportingContent = { Text(FileUtils.formatBytes(item.size), color = TextMuted) },
                        leadingContent = { Icon(Icons.Filled.PlayCircle, null, tint = Accent) },
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                        colors = ListItemDefaults.colors(containerColor = Surface),
                        trailingContent = { TextButton(onClick = { nav.navigate(Route.VideoPlayer.create(item.uri, item.title)) }) { Text("Play") } }
                    )
                }
            }
        }
    }
}

@Composable
fun MusicLibraryScreen(vm: TurboViewModel, nav: NavController) {
    val context = LocalContext.current
    var items by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { items = withContext(Dispatchers.IO) { (context.applicationContext as com.turbobrowser.app.TurboApp).container.media.listAudio() } }
    val filtered = items.filter { query.isBlank() || it.title.contains(query, true) }
    Scaffold(containerColor = Bg, topBar = { TurboTopBar("Music Library", onBack = { nav.popBackStack() }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(12.dp)) {
            OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search music") }, singleLine = true)
            Spacer(Modifier.height(10.dp))
            if (filtered.isEmpty()) EmptyState("No audio found", "Downloaded or local audio files will appear here.", Icons.Filled.LibraryMusic)
            else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.uri }) { item ->
                    ListItem(
                        headlineContent = { Text(item.title, maxLines = 1) },
                        supportingContent = { Text(FileUtils.formatBytes(item.size), color = TextMuted) },
                        leadingContent = { Icon(Icons.Filled.MusicNote, null, tint = Accent) },
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                        colors = ListItemDefaults.colors(containerColor = Surface),
                        trailingContent = { TextButton(onClick = { nav.navigate(Route.AudioPlayer.create(item.uri, item.title)) }) { Text("Play") } }
                    )
                }
            }
        }
    }
}
