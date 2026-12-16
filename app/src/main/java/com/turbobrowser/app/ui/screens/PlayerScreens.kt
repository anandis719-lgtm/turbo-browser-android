package com.turbobrowser.app.ui.screens

import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
import com.turbobrowser.app.ui.theme.*

@Composable
fun VideoPlayerScreen(nav: NavController, uri: String, title: String) {
    val context = LocalContext.current
    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            if (uri.isNotBlank()) {
                setMediaItem(MediaItem.fromUri(Uri.parse(uri)))
                prepare()
                playWhenReady = true
            }
        }
    }
    DisposableEffect(Unit) { onDispose { player.release() } }

    Scaffold(containerColor = Bg, topBar = { TurboTopBar(title.ifBlank { "Video Player" }, onBack = { nav.popBackStack() }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            AndroidView(factory = { ctx ->
                PlayerView(ctx).apply {
                    this.player = player
                    layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                    useController = true
                }
            }, modifier = Modifier.fillMaxWidth().weight(1f).background(Color.Black))
            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                IconButton(onClick = { player.seekBack() }) { Icon(Icons.Filled.Replay10, "Back 10s", tint = TextPrimary) }
                IconButton(onClick = { if (player.isPlaying) player.pause() else player.play() }) { Icon(if (player.isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle, "Play/Pause", tint = Accent, modifier = Modifier.size(40.dp)) }
                IconButton(onClick = { player.seekForward() }) { Icon(Icons.Filled.Forward10, "Forward 10s", tint = TextPrimary) }
            }
        }
    }
}

@Composable
fun AudioPlayerScreen(nav: NavController, uri: String, title: String) {
    val context = LocalContext.current
    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            if (uri.isNotBlank()) {
                setMediaItem(MediaItem.fromUri(Uri.parse(uri)))
                prepare()
                playWhenReady = true
            }
        }
    }
    var isPlaying by remember { mutableStateOf(true) }
    var speed by remember { mutableFloatStateOf(1f) }
    DisposableEffect(Unit) { onDispose { player.release() } }

    Scaffold(containerColor = Bg, topBar = { TurboTopBar("Audio Player", onBack = { nav.popBackStack() }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Filled.MusicNote, null, tint = Accent, modifier = Modifier.size(96.dp))
            Spacer(Modifier.height(20.dp))
            Text(title.ifBlank { "Now Playing" }, color = TextPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { player.seekTo((player.currentPosition - 10000).coerceAtLeast(0)) }) { Icon(Icons.Filled.Replay10, null, tint = TextPrimary) }
                FilledIconButton(onClick = { if (player.isPlaying) { player.pause(); isPlaying = false } else { player.play(); isPlaying = true } }, modifier = Modifier.size(64.dp)) {
                    Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, null)
                }
                IconButton(onClick = { player.seekTo(player.currentPosition + 10000) }) { Icon(Icons.Filled.Forward10, null, tint = TextPrimary) }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0.75f, 1f, 1.25f, 1.5f).forEach { s ->
                    FilterChip(selected = speed == s, onClick = { speed = s; player.setPlaybackSpeed(s) }, label = { Text("${s}x") })
                }
            }
        }
    }
}
