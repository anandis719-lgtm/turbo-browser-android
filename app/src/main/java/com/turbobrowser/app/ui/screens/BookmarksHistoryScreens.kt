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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.turbobrowser.app.ui.TurboViewModel
import com.turbobrowser.app.ui.navigation.Route
import com.turbobrowser.app.ui.theme.*

@Composable
fun BookmarksScreen(vm: TurboViewModel, nav: NavController) {
    val bookmarks by vm.bookmarks.collectAsState()
    Scaffold(containerColor = Bg, topBar = { TurboTopBar("Bookmarks", onBack = { nav.popBackStack() }) }) { pad ->
        if (bookmarks.isEmpty()) {
            Box(Modifier.padding(pad)) { EmptyState("No bookmarks", "Saved pages will appear here.", Icons.Filled.Bookmark) }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(pad).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(bookmarks, key = { it.id }) { b ->
                    ListItem(
                        headlineContent = { Text(b.title, maxLines = 1) },
                        supportingContent = { Text(b.url, maxLines = 1, color = TextMuted) },
                        leadingContent = { Icon(Icons.Filled.Bookmark, null, tint = Accent) },
                        trailingContent = { IconButton(onClick = { vm.removeBookmark(b) }) { Icon(Icons.Filled.Delete, null, tint = Error) } },
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                        colors = ListItemDefaults.colors(containerColor = Surface)
                    )
                    DividerRow(onOpen = { vm.navigateInput(b.url); nav.navigate(Route.Browser.path) })
                }
            }
        }
    }
}

@Composable
private fun DividerRow(onOpen: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
        TextButton(onClick = onOpen) { Text("Open") }
    }
}

@Composable
fun HistoryScreen(vm: TurboViewModel, nav: NavController) {
    val history by vm.history.collectAsState()
    Scaffold(containerColor = Bg, topBar = {
        TurboTopBar("History", onBack = { nav.popBackStack() }, actions = {
            if (history.isNotEmpty()) TextButton(onClick = { vm.clearHistory() }) { Text("Clear all", color = Error) }
        })
    }) { pad ->
        if (history.isEmpty()) {
            Box(Modifier.padding(pad)) { EmptyState("No history", "Pages you visit will appear here.", Icons.Filled.History) }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(pad).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(history, key = { it.id }) { h ->
                    ListItem(
                        headlineContent = { Text(h.title, maxLines = 1) },
                        supportingContent = { Text(h.url, maxLines = 1, color = TextMuted) },
                        leadingContent = { Icon(Icons.Filled.History, null, tint = TextMuted) },
                        trailingContent = { IconButton(onClick = { vm.deleteHistory(h.id) }) { Icon(Icons.Filled.Close, null, tint = TextMuted) } },
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                        colors = ListItemDefaults.colors(containerColor = Surface)
                    )
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                        TextButton(onClick = { vm.navigateInput(h.url); nav.navigate(Route.Browser.path) }) { Text("Open") }
                    }
                }
            }
        }
    }
}
