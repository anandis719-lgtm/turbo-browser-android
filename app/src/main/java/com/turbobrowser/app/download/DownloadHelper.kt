package com.turbobrowser.app.download

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.CookieManager
import com.turbobrowser.app.data.model.DownloadItem
import com.turbobrowser.app.data.model.DownloadStatus
import com.turbobrowser.app.data.model.DownloadType
import com.turbobrowser.app.util.FileUtils
import java.io.File
import java.util.Locale

object DownloadHelper {
    fun guessType(fileName: String, mime: String?): DownloadType {
        val m = (mime ?: "").lowercase(Locale.ROOT)
        val n = fileName.lowercase(Locale.ROOT)
        return when {
            m.startsWith("video/") || n.endsWith(".mp4") || n.endsWith(".mkv") || n.endsWith(".webm") || n.endsWith(".3gp") -> DownloadType.VIDEO
            m.startsWith("audio/") || n.endsWith(".mp3") || n.endsWith(".m4a") || n.endsWith(".wav") || n.endsWith(".aac") || n.endsWith(".ogg") -> DownloadType.AUDIO
            m.startsWith("image/") || n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp") -> DownloadType.IMAGE
            m == "application/pdf" || n.endsWith(".pdf") || n.endsWith(".doc") || n.endsWith(".docx") || n.endsWith(".xls") || n.endsWith(".xlsx") || n.endsWith(".ppt") || n.endsWith(".pptx") || n.endsWith(".txt") -> DownloadType.DOCUMENT
            else -> DownloadType.OTHER
        }
    }

    fun enqueue(
        context: Context,
        url: String,
        userAgent: String?,
        contentDisposition: String?,
        mimeType: String?,
        pageUrl: String?,
        downloadSubdir: String = "TurboBrowser"
    ): DownloadItem {
        val name = FileUtils.guessFileName(url, contentDisposition, mimeType)
        val type = guessType(name, mimeType)
        val targetDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), downloadSubdir)
        if (!targetDir.exists()) targetDir.mkdirs()
        val target = FileUtils.uniqueFile(targetDir, name)
        val request = DownloadManager.Request(Uri.parse(url)).apply {
            setTitle(target.name)
            setDescription("Downloading in Turbo Browser")
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationUri(Uri.fromFile(target))
            setAllowedOverMetered(true)
            setAllowedOverRoaming(true)
            mimeType?.let { setMimeType(it) }
            userAgent?.let { addRequestHeader("User-Agent", it) }
            CookieManager.getInstance().getCookie(url)?.let { addRequestHeader("Cookie", it) }
            pageUrl?.let { addRequestHeader("Referer", it) }
        }
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val systemId = dm.enqueue(request)
        return DownloadItem(
            id = systemId, // use system DM id for simplicity
            url = url,
            fileName = target.name,
            mimeType = mimeType ?: "",
            type = type,
            status = DownloadStatus.DOWNLOADING,
            localUri = Uri.fromFile(target).toString(),
            localPath = target.absolutePath,
            sourcePage = pageUrl ?: ""
        )
    }

    fun query(context: Context, systemId: Long): Pair<DownloadStatus, Pair<Long, Long>>? {
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val cursor = dm.query(DownloadManager.Query().setFilterById(systemId)) ?: return null
        cursor.use {
            if (!it.moveToFirst()) return null
            val statusIdx = it.getColumnIndex(DownloadManager.COLUMN_STATUS)
            val soFarIdx = it.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
            val totalIdx = it.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
            val status = when (it.getInt(statusIdx)) {
                DownloadManager.STATUS_SUCCESSFUL -> DownloadStatus.COMPLETED
                DownloadManager.STATUS_FAILED -> DownloadStatus.FAILED
                DownloadManager.STATUS_PAUSED -> DownloadStatus.PAUSED
                DownloadManager.STATUS_RUNNING, DownloadManager.STATUS_PENDING -> DownloadStatus.DOWNLOADING
                else -> DownloadStatus.QUEUED
            }
            val soFar = if (soFarIdx >= 0) it.getLong(soFarIdx) else 0L
            val total = if (totalIdx >= 0) it.getLong(totalIdx) else -1L
            return status to (soFar to total)
        }
    }

    fun cancel(context: Context, systemId: Long) {
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        runCatching { dm.remove(systemId) }
    }
}
