package com.turbobrowser.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Environment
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.turbobrowser.app.ui.TurboViewModel
import com.turbobrowser.app.ui.theme.*
import com.turbobrowser.app.util.FileUtils
import java.io.File

@Composable
fun FileManagerScreen(vm: TurboViewModel, nav: NavController) {
    val context = LocalContext.current
    var files by remember { mutableStateOf<List<File>>(emptyList()) }
    fun refresh() {
        val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "TurboBrowser")
        files = dir.listFiles()?.filter { it.isFile }?.sortedByDescending { it.lastModified() } ?: emptyList()
    }
    LaunchedEffect(Unit) { refresh() }
    Scaffold(containerColor = Bg, topBar = { TurboTopBar("File Manager", onBack = { nav.popBackStack() }, actions = { IconButton(onClick = { refresh() }) { Icon(Icons.Filled.Refresh, "Refresh") } }) }) { pad ->
        if (files.isEmpty()) {
            Box(Modifier.padding(pad)) { EmptyState("No files in TurboBrowser folder", "Downloads saved by Turbo Browser will appear here.", Icons.Filled.Folder) }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(pad).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(files, key = { it.absolutePath }) { f ->
                    ListItem(
                        headlineContent = { Text(f.name, maxLines = 1) },
                        supportingContent = { Text(FileUtils.formatBytes(f.length()), color = TextMuted) },
                        leadingContent = { Icon(Icons.Filled.InsertDriveFile, null, tint = Accent) },
                        trailingContent = {
                            Row {
                                IconButton(onClick = {
                                    val uri = androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".fileprovider", f)
                                    val mime = android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(f.extension) ?: "*/*"
                                    val intent = Intent(Intent.ACTION_VIEW).apply { setDataAndType(uri, mime); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                                    runCatching { context.startActivity(intent) }
                                }) { Icon(Icons.Filled.OpenInNew, "Open", tint = TextPrimary) }
                                IconButton(onClick = { runCatching { f.delete() }; refresh() }) { Icon(Icons.Filled.Delete, "Delete", tint = Error) }
                            }
                        },
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                        colors = ListItemDefaults.colors(containerColor = Surface)
                    )
                }
            }
        }
    }
}

@Composable
fun AboutScreen(nav: NavController) {
    Scaffold(containerColor = Bg, topBar = { TurboTopBar("About", onBack = { nav.popBackStack() }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Turbo Browser", color = TextPrimary, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(6.dp))
                Text("Version 1.0.0 (1)", color = Accent)
                Spacer(Modifier.height(10.dp))
                Text("A fast, premium Android browser with authorized downloads, download manager, and built-in media playback.", color = TextMuted)
            }
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Features", color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                listOf(
                    "WebView browser with tabs, bookmarks, history",
                    "Authorized file/video/audio downloads",
                    "Download manager with status tracking",
                    "Built-in video and audio player (Media3)",
                    "Incognito mode and privacy controls",
                    "Material 3 premium dark UI"
                ).forEach { Text("• $it", color = TextMuted) }
            }
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Privacy & Legal", color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                Text("Turbo Browser does not collect unnecessary personal data. Downloads are user-initiated and intended for authorized/direct media URLs only. It does not bypass DRM, login restrictions, or website protection.", color = TextMuted)
            }
        }
    }
}
