package com.turbobrowser.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class Bookmark(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "history")
data class HistoryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val visitedAt: Long = System.currentTimeMillis()
)

enum class DownloadStatus { QUEUED, DOWNLOADING, PAUSED, COMPLETED, FAILED, CANCELED }
enum class DownloadType { VIDEO, AUDIO, DOCUMENT, IMAGE, OTHER }

@Entity(tableName = "downloads")
data class DownloadItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val url: String,
    val fileName: String,
    val mimeType: String = "",
    val type: DownloadType = DownloadType.OTHER,
    val status: DownloadStatus = DownloadStatus.QUEUED,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = -1L,
    val localUri: String = "",
    val localPath: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val error: String = "",
    val sourcePage: String = ""
)

data class MediaItem(
    val id: Long,
    val title: String,
    val uri: String,
    val path: String = "",
    val mimeType: String = "",
    val size: Long = 0L,
    val durationMs: Long = 0L,
    val dateAddedSec: Long = 0L
)

data class TabState(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String = "New Tab",
    val url: String = "turbo:home",
    val isDesktop: Boolean = false,
    val isIncognito: Boolean = false
)
