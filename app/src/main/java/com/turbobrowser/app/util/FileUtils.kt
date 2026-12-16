package com.turbobrowser.app.util

import android.content.Context
import android.webkit.MimeTypeMap
import java.io.File
import java.util.Locale

object FileUtils {
    fun guessFileName(url: String, contentDisposition: String?, mimeType: String?): String {
        val cd = contentDisposition.orEmpty()
        val cdMatch = Regex("filename\\*?=(?:UTF-8''|\"?)([^\";]+)").find(cd)
        val fromCd = cdMatch?.groupValues?.getOrNull(1)?.let { android.net.Uri.decode(it) }
        val fromUrl = android.net.Uri.parse(url).lastPathSegment?.takeIf { it.isNotBlank() }
        val base = (fromCd ?: fromUrl ?: "download_${System.currentTimeMillis()}").substringAfterLast('/')
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
        return if (ext != null && !base.lowercase(Locale.ROOT).endsWith(".$ext")) "$base.$ext" else base
    }

    fun uniqueFile(dir: File, name: String): File {
        var candidate = File(dir, name)
        if (!candidate.exists()) return candidate
        val dot = name.lastIndexOf('.')
        val base = if (dot > 0) name.substring(0, dot) else name
        val ext = if (dot > 0) name.substring(dot) else ""
        var i = 1
        while (candidate.exists()) {
            candidate = File(dir, "$base($i)$ext")
            i++
        }
        return candidate
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024) return String.format(Locale.US, "%.1f MB", mb)
        val gb = mb / 1024.0
        return String.format(Locale.US, "%.2f GB", gb)
    }
}
