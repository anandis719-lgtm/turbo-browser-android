package com.turbobrowser.app.util

import android.net.Uri
import java.util.Locale

object UrlUtils {
    fun normalizeOrSearch(input: String, engine: String): String {
        val raw = input.trim()
        if (raw.isBlank()) return "turbo:home"
        if (raw.startsWith("turbo:")) return raw
        val lower = raw.lowercase(Locale.ROOT)
        val looksLikeUrl = lower.startsWith("http://") || lower.startsWith("https://") ||
                (raw.contains(".") && !raw.contains(" "))
        return when {
            lower.startsWith("http://") || lower.startsWith("https://") -> raw
            looksLikeUrl -> "https://$raw"
            else -> searchUrl(engine, raw)
        }
    }

    fun searchUrl(engine: String, query: String): String {
        val q = Uri.encode(query)
        return when (engine) {
            "Bing" -> "https://www.bing.com/search?q=$q"
            "DuckDuckGo" -> "https://duckduckgo.com/?q=$q"
            "Yahoo" -> "https://search.yahoo.com/search?p=$q"
            else -> "https://www.google.com/search?q=$q"
        }
    }

    fun host(url: String): String = runCatching { Uri.parse(url).host ?: url }.getOrDefault(url)
    fun isHttp(url: String): Boolean = url.startsWith("http://") || url.startsWith("https://")
}
