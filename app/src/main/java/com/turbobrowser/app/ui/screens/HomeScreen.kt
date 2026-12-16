package com.turbobrowser.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.turbobrowser.app.ui.TurboViewModel
import com.turbobrowser.app.ui.navigation.Route
import com.turbobrowser.app.ui.theme.*
import com.turbobrowser.app.util.UrlUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: TurboViewModel, nav: NavController) {
    val settings by vm.settings.collectAsState()
    val recent by vm.recentHistory.collectAsState()
    val bookmarks by vm.bookmarks.collectAsState()
    val downloads by vm.downloads.collectAsState()
    var query by remember { mutableStateOf("") }
    var engineMenu by remember { mutableStateOf(false) }
    val engines = listOf("Google", "Bing", "DuckDuckGo", "Yahoo")

    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val text = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!text.isNullOrBlank()) { query = text; vm.navigateInput(text); nav.navigate(Route.Browser.path) }
        }
    }

    Scaffold(containerColor = Bg, topBar = {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = Accent)
                    Spacer(Modifier.width(8.dp))
                    Text("Turbo Browser", fontWeight = FontWeight.Bold)
                }
            },
            actions = {
                IconButton(onClick = { nav.navigate(Route.Incognito.path) }) { Icon(Icons.Filled.VisibilityOff, contentDescription = "Incognito") }
                IconButton(onClick = { nav.navigate(Route.Settings.path) }) { Icon(Icons.Filled.Settings, contentDescription = "Settings") }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Bg, titleContentColor = TextPrimary, actionIconContentColor = TextPrimary)
        )
    }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp)) {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Search the web", color = TextMuted, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface).padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = Accent)
                    TextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Search or enter URL", color = TextMuted) },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = Accent, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary
                        )
                    )
                    IconButton(onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to search")
                        }
                        voiceLauncher.launch(intent)
                    }) { Icon(Icons.Filled.Mic, contentDescription = "Voice search", tint = Accent) }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        AssistChip(onClick = { engineMenu = true }, label = { Text(settings.searchEngine) }, leadingIcon = { Icon(Icons.Filled.Tune, null) })
                        DropdownMenu(expanded = engineMenu, onDismissRequest = { engineMenu = false }) {
                            engines.forEach { e -> DropdownMenuItem(text = { Text(e) }, onClick = { vm.setSearchEngine(e); engineMenu = false }) }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = {
                        val q = query.ifBlank { settings.homepage }
                        vm.navigateInput(q); nav.navigate(Route.Browser.path)
                    }, colors = ButtonDefaults.buttonColors(containerColor = Primary)) { Text("Go") }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("Quick Access", color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                QuickAction(Icons.Filled.Language, "Browser") { nav.navigate(Route.Browser.path) }
                QuickAction(Icons.Filled.Download, "Downloads", tint = Success) { nav.navigate(Route.Downloads.path) }
                QuickAction(Icons.Filled.PlayCircle, "Videos") { nav.navigate(Route.VideoLibrary.path) }
                QuickAction(Icons.Filled.MusicNote, "Music") { nav.navigate(Route.MusicLibrary.path) }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                QuickAction(Icons.Filled.Bookmark, "Bookmarks") { nav.navigate(Route.Bookmarks.path) }
                QuickAction(Icons.Filled.History, "History") { nav.navigate(Route.History.path) }
                QuickAction(Icons.Filled.Folder, "Files") { nav.navigate(Route.FileManager.path) }
                QuickAction(Icons.Filled.Info, "About") { nav.navigate(Route.About.path) }
            }

            Spacer(Modifier.height(20.dp))
            Text("Quick Sites", color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            val sites = listOf("https://www.google.com" to "Google", "https://www.youtube.com" to "YouTube", "https://www.facebook.com" to "Facebook", "https://www.instagram.com" to "Instagram", "https://en.wikipedia.org" to "Wikipedia")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(sites) { (url, name) ->
                    AssistChip(onClick = { vm.navigateInput(url); nav.navigate(Route.Browser.path) }, label = { Text(name) }, leadingIcon = { Icon(Icons.Filled.Public, null, tint = Accent) })
                }
            }

            if (bookmarks.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Bookmarks", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text("See all", color = Accent, modifier = Modifier.clickable { nav.navigate(Route.Bookmarks.path) })
                }
                Spacer(Modifier.height(10.dp))
                bookmarks.take(4).forEach { b ->
                    ListItem(
                        headlineContent = { Text(b.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingContent = { Text(b.url, maxLines = 1, overflow = TextOverflow.Ellipsis, color = TextMuted) },
                        leadingContent = { Icon(Icons.Filled.Bookmark, null, tint = Accent) },
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable { vm.navigateInput(b.url); nav.navigate(Route.Browser.path) },
                        colors = ListItemDefaults.colors(containerColor = Surface)
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }

            if (recent.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("Recently Visited", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                recent.take(5).forEach { h ->
                    ListItem(
                        headlineContent = { Text(h.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingContent = { Text(h.url, maxLines = 1, overflow = TextOverflow.Ellipsis, color = TextMuted) },
                        leadingContent = { Icon(Icons.Filled.History, null, tint = TextMuted) },
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable { vm.navigateInput(h.url); nav.navigate(Route.Browser.path) },
                        colors = ListItemDefaults.colors(containerColor = Surface)
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }

            val recentDownloads = downloads.filter { it.status.name == "COMPLETED" }.take(3)
            if (recentDownloads.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("Recent Downloads", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                recentDownloads.forEach { d ->
                    ListItem(
                        headlineContent = { Text(d.fileName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingContent = { Text(d.type.name, color = TextMuted) },
                        leadingContent = { Icon(Icons.Filled.DownloadDone, null, tint = Success) },
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable { nav.navigate(Route.Downloads.path) },
                        colors = ListItemDefaults.colors(containerColor = Surface)
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
