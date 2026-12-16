package com.turbobrowser.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.turbobrowser.app.ui.TurboViewModel
import com.turbobrowser.app.ui.navigation.Route
import com.turbobrowser.app.ui.theme.*

@Composable
fun TabsScreen(vm: TurboViewModel, nav: NavController, incognito: Boolean) {
    val tabs by if (incognito) vm.incognitoTabs.collectAsState() else vm.tabs.collectAsState()
    val currentId by if (incognito) vm.currentIncognitoTabId.collectAsState() else vm.currentTabId.collectAsState()
    Scaffold(containerColor = Bg, topBar = {
        TurboTopBar(title = if (incognito) "Incognito Tabs" else "Tabs (${tabs.size})", onBack = { nav.popBackStack() }, actions = {
            IconButton(onClick = { vm.newTab("turbo:home", incognito); nav.popBackStack(); nav.navigate(if (incognito) Route.Incognito.path else Route.Browser.path) }) { Icon(Icons.Filled.Add, "New tab") }
        })
    }) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(tabs, key = { it.id }) { tab ->
                val selected = tab.id == currentId
                GlassCard(Modifier.fillMaxWidth(), onClick = {
                    vm.selectTab(tab.id, incognito)
                    nav.popBackStack()
                }) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(tab.title.ifBlank { "New Tab" }, color = if (selected) Accent else TextPrimary, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(4.dp))
                            Text(tab.url, color = TextMuted, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                        }
                        Row {
                            IconButton(onClick = { vm.duplicateTab(tab.id, incognito) }) { Icon(Icons.Filled.ContentCopy, "Duplicate", tint = TextMuted) }
                            IconButton(onClick = { vm.closeTab(tab.id, incognito) }) { Icon(Icons.Filled.Close, "Close", tint = Error) }
                        }
                    }
                    if (selected) {
                        Spacer(Modifier.height(6.dp))
                        AssistChip(onClick = {}, label = { Text("Current") })
                    }
                }
            }
        }
    }
}
