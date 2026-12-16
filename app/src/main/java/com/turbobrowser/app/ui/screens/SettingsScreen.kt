package com.turbobrowser.app.ui.screens

import android.webkit.CookieManager
import android.webkit.WebStorage
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.turbobrowser.app.ui.TurboViewModel
import com.turbobrowser.app.ui.navigation.Route
import com.turbobrowser.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: TurboViewModel, nav: NavController) {
    val s by vm.settings.collectAsState()
    val context = LocalContext.current
    val engines = listOf("Google", "Bing", "DuckDuckGo", "Yahoo")
    val textSizes = listOf(90, 100, 110, 125)
    val players = listOf("Built-in", "External app")

    Scaffold(containerColor = Bg, topBar = { TurboTopBar("Settings", onBack = { nav.popBackStack() }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Section("Appearance")
            SettingSwitch("Dark theme", "Premium dark UI (recommended)", s.darkTheme) { vm.setDarkTheme(it) }
            SettingRow("Text size", "${s.textSize}%") {
                val next = textSizes[(textSizes.indexOf(s.textSize).let { if (it == -1) 1 else it } + 1) % textSizes.size]
                vm.setTextSize(next)
            }

            Section("Search & Home")
            SettingRow("Default search engine", s.searchEngine) {
                val next = engines[(engines.indexOf(s.searchEngine).let { if (it == -1) 0 else it } + 1) % engines.size]
                vm.setSearchEngine(next)
            }
            SettingRow("Homepage", s.homepage) {
                val next = if (s.homepage == "turbo:home") "https://www.google.com" else "turbo:home"
                vm.setHomepage(next); Toast.makeText(context, "Homepage set to $next", Toast.LENGTH_SHORT).show()
            }

            Section("Browser")
            SettingSwitch("Desktop mode", "Request desktop sites by default", s.desktopMode) { vm.setDesktopMode(it) }
            SettingSwitch("JavaScript", "Enable JavaScript (recommended)", s.javascriptEnabled) { vm.setJavascript(it) }
            SettingSwitch("Cookies", "Allow website cookies", s.cookiesEnabled) { vm.setCookies(it) }
            SettingSwitch("Block pop-ups", "Reduce unwanted pop-up windows", s.popupBlocker) { vm.setPopupBlocker(it) }
            SettingSwitch("HTTPS-first", "Upgrade http links when possible", s.httpsFirst) { vm.setHttpsFirst(it) }
            SettingSwitch("Save history", "Remember visited pages", s.saveHistory) { vm.setSaveHistory(it) }

            Section("Downloads")
            SettingRow("Download location", s.downloadLocation) {
                Toast.makeText(context, "Default: Downloads/TurboBrowser (public Downloads folder)", Toast.LENGTH_SHORT).show()
            }
            SettingSwitch("Download notifications", "Show download progress/completion", s.showDownloadNotifications) { vm.setDownloadNotifications(it) }
            SettingSwitch("Wi-Fi only", "Preference flag (DownloadManager may still use network policy)", s.downloadOnWifiOnly) { vm.setWifiOnly(it) }

            Section("Media")
            SettingRow("Default video player", s.defaultVideoPlayer) {
                val next = players[(players.indexOf(s.defaultVideoPlayer).let { if (it == -1) 0 else it } + 1) % players.size]
                vm.setDefaultVideoPlayer(next)
            }
            SettingRow("Default audio player", s.defaultAudioPlayer) {
                val next = players[(players.indexOf(s.defaultAudioPlayer).let { if (it == -1) 0 else it } + 1) % players.size]
                vm.setDefaultAudioPlayer(next)
            }

            Section("Privacy & Data")
            Button(onClick = {
                vm.clearHistory()
                Toast.makeText(context, "Browsing history cleared", Toast.LENGTH_SHORT).show()
            }, colors = ButtonDefaults.buttonColors(containerColor = Surface2), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.History, null); Spacer(Modifier.width(8.dp)); Text("Clear browsing history", color = TextPrimary)
            }
            Button(onClick = {
                CookieManager.getInstance().removeAllCookies(null); CookieManager.getInstance().flush()
                Toast.makeText(context, "Cookies cleared", Toast.LENGTH_SHORT).show()
            }, colors = ButtonDefaults.buttonColors(containerColor = Surface2), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Cookie, null); Spacer(Modifier.width(8.dp)); Text("Clear cookies", color = TextPrimary)
            }
            Button(onClick = {
                WebStorage.getInstance().deleteAllData()
                Toast.makeText(context, "Web storage/cache cleared", Toast.LENGTH_SHORT).show()
            }, colors = ButtonDefaults.buttonColors(containerColor = Surface2), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.CleaningServices, null); Spacer(Modifier.width(8.dp)); Text("Clear cache / web storage", color = TextPrimary)
            }

            Section("About")
            SettingRow("About Turbo Browser", "Version, features, privacy") { nav.navigate(Route.About.path) }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun Section(title: String) {
    Text(title, color = Accent, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    GlassCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, color = TextPrimary, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, color = TextMuted, style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = checked, onCheckedChange = onChecked)
        }
    }
}

@Composable
private fun SettingRow(title: String, value: String, onClick: () -> Unit) {
    GlassCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Text(title, color = TextPrimary, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(2.dp))
        Text(value, color = TextMuted, style = MaterialTheme.typography.bodySmall)
    }
}
