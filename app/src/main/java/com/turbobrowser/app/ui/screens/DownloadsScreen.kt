package com.turbobrowser.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.turbobrowser.app.data.model.DownloadStatus
import com.turbobrowser.app.data.model.DownloadType
import com.turbobrowser.app.ui.TurboViewModel
import com.turbobrowser.app.ui.theme.*
import com.turbobrowser.app.util.FileUtils
import java.util.Locale

@Composable
fun DownloadsScreen(vm: TurboViewModel, nav: NavController) {
    val downloads by vm.downloads.collectAsState()
    val context = LocalContext.current
    var filter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Videos", "Music", "Documents", "Images", "Other", "Completed", "In Progress", "Failed")
    val filtered = downloads.filter { d ->
        when (filter) {
            "Videos" -> d.type == DownloadType.VIDEO
            "Music" -> d.type == DownloadType.AUDIO
            "Documents" -> d.type == DownloadType.DOCUMENT
            "Images" -> d.type == DownloadType.IMAGE
            "Other" -> d.type == DownloadType.OTHER
            "Completed" -> d.status == DownloadStatus.COMPLETED
            "In Progress" -> d.status == DownloadStatus.DOWNLOADING || d.status == DownloadStatus.QUEUED || d.status == DownloadStatus.PAUSED
            "Failed" -> d.status == DownloadStatus.FAILED || d.status == DownloadStatus.CANCELED
            else -> true
        }
    }

    Scaffold(containerColor = Bg, topBar = { TurboTopBar("Downloads", onBack = { nav.popBackStack() }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.forEach { f ->
                    FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f) })
                }
            }
            if (filtered.isEmpty()) {
                EmptyState("No downloads", "Files you download will appear here.", Icons.Filled.Download)
            } else {
                LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered, key = { it.id }) { item ->
                        // refresh status on display for active items
                        LaunchedEffect(item.id, item.status) {
                            if (item.status == DownloadStatus.DOWNLOADING || item.status == DownloadStatus.QUEUED || item.status == DownloadStatus.PAUSED) {
                                vm.refreshDownloadStatus(item)
                            }
                        }
                        GlassCard(Modifier.fillMaxWidth()) {
                            Text(item.fileName, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(4.dp))
                            Text("${item.type.name.lowercase().replaceFirstChar { it.titlecase(Locale.US) }} • ${item.status.name} • ${FileUtils.formatBytes(item.bytesDownloaded)}${if (item.totalBytes > 0) " / ${FileUtils.formatBytes(item.totalBytes)}" else ""}", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                            if (item.totalBytes > 0) {
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(progress = { (item.bytesDownloaded.toFloat() / item.totalBytes.toFloat()).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp)), color = Accent, trackColor = Surface)
                            }
                            if (item.error.isNotBlank()) { Spacer(Modifier.height(6.dp)); Text(item.error, color = Error, style = MaterialTheme.typography.bodySmall) }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (item.status == DownloadStatus.COMPLETED) {
                                    Button(onClick = {
                                        val intent = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(Uri.parse(item.localUri), item.mimeType.ifBlank { "*/*" })
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        runCatching { context.startActivity(intent) }
                                    }) { Text("Open") }
                                    OutlinedButton(onClick = {
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = item.mimeType.ifBlank { "*/*" }
                                            putExtra(Intent.EXTRA_STREAM, Uri.parse(item.localUri))
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        runCatching { context.startActivity(Intent.createChooser(share, "Share file")) }
                                    }) { Text("Share") }
                                } else if (item.status == DownloadStatus.FAILED || item.status == DownloadStatus.CANCELED) {
                                    Button(onClick = { vm.retryDownload(item) }) { Text("Retry") }
                                } else {
                                    OutlinedButton(onClick = { vm.cancelDownload(item) }) { Text("Cancel") }
                                    OutlinedButton(onClick = { vm.refreshDownloadStatus(item) }) { Text("Refresh") }
                                }
                                TextButton(onClick = { vm.deleteDownload(item, deleteFile = false) }) { Text("Remove", color = Error) }
                            }
                        }
                    }
                }
            }
        }
    }
}
