package com.turbobrowser.app.ui

import android.app.Application
import android.webkit.URLUtil
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.turbobrowser.app.TurboApp
import com.turbobrowser.app.data.model.Bookmark
import com.turbobrowser.app.data.model.DownloadItem
import com.turbobrowser.app.data.model.DownloadStatus
import com.turbobrowser.app.data.model.HistoryItem
import com.turbobrowser.app.data.model.TabState
import com.turbobrowser.app.download.DownloadHelper
import com.turbobrowser.app.util.UrlUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class TurboViewModel(application: Application) : AndroidViewModel(application) {
    // Keep WebView instances so tab state survives navigation (Downloads/Settings etc.)
    val webViewStore = mutableMapOf<String, android.webkit.WebView>()
    val incognitoWebViewStore = mutableMapOf<String, android.webkit.WebView>()
    private val app = application as TurboApp
    private val container = app.container

    val settings = container.settings.flow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.turbobrowser.app.data.datastore.AppSettings())
    val bookmarks = container.bookmarks.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val history = container.history.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val recentHistory = container.history.observeRecent().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val downloads = container.downloads.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _tabs = MutableStateFlow(listOf(TabState(title = "Home", url = "turbo:home")))
    val tabs: StateFlow<List<TabState>> = _tabs.asStateFlow()
    private val _currentTabId = MutableStateFlow(_tabs.value.first().id)
    val currentTabId: StateFlow<String> = _currentTabId.asStateFlow()

    private val _incognitoTabs = MutableStateFlow(listOf(TabState(title = "Incognito", url = "turbo:home", isIncognito = true)))
    val incognitoTabs: StateFlow<List<TabState>> = _incognitoTabs.asStateFlow()
    private val _currentIncognitoTabId = MutableStateFlow(_incognitoTabs.value.first().id)
    val currentIncognitoTabId: StateFlow<String> = _currentIncognitoTabId.asStateFlow()

    val currentTab: TabState get() = _tabs.value.firstOrNull { it.id == _currentTabId.value } ?: _tabs.value.first()
    val currentIncognitoTab: TabState get() = _incognitoTabs.value.firstOrNull { it.id == _currentIncognitoTabId.value } ?: _incognitoTabs.value.first()

    fun selectTab(id: String, incognito: Boolean = false) {
        if (incognito) _currentIncognitoTabId.value = id else _currentTabId.value = id
    }
    fun newTab(url: String = "turbo:home", incognito: Boolean = false) {
        val tab = TabState(title = if (url == "turbo:home") "Home" else UrlUtils.host(url), url = url, isIncognito = incognito)
        if (incognito) { _incognitoTabs.value = _incognitoTabs.value + tab; _currentIncognitoTabId.value = tab.id }
        else { _tabs.value = _tabs.value + tab; _currentTabId.value = tab.id }
    }
    fun closeTab(id: String, incognito: Boolean = false) {
        val list = if (incognito) _incognitoTabs.value else _tabs.value
        val store = if (incognito) incognitoWebViewStore else webViewStore
        store.remove(id)?.let { runCatching { it.stopLoading(); it.destroy() } }
        if (list.size <= 1) {
            val replacement = TabState(title = "Home", url = "turbo:home", isIncognito = incognito)
            if (incognito) { _incognitoTabs.value = listOf(replacement); _currentIncognitoTabId.value = replacement.id }
            else { _tabs.value = listOf(replacement); _currentTabId.value = replacement.id }
            return
        }
        val newList = list.filterNot { it.id == id }
        if (incognito) {
            _incognitoTabs.value = newList
            if (_currentIncognitoTabId.value == id) _currentIncognitoTabId.value = newList.last().id
        } else {
            _tabs.value = newList
            if (_currentTabId.value == id) _currentTabId.value = newList.last().id
        }
    }
    fun updateTab(id: String, title: String? = null, url: String? = null, incognito: Boolean = false) {
        fun mutate(list: List<TabState>) = list.map { t -> if (t.id == id) t.copy(title = title ?: t.title, url = url ?: t.url) else t }
        if (incognito) _incognitoTabs.value = mutate(_incognitoTabs.value) else _tabs.value = mutate(_tabs.value)
    }
    fun duplicateTab(id: String, incognito: Boolean = false) {
        val src = (if (incognito) _incognitoTabs.value else _tabs.value).firstOrNull { it.id == id } ?: return
        newTab(src.url, incognito)
    }
    fun closeAllIncognito() {
        _incognitoTabs.value = listOf(TabState(title = "Incognito", url = "turbo:home", isIncognito = true))
        _currentIncognitoTabId.value = _incognitoTabs.value.first().id
    }

    fun navigateInput(input: String, incognito: Boolean = false) {
        val url = UrlUtils.normalizeOrSearch(input, settings.value.searchEngine)
        val tabId = if (incognito) _currentIncognitoTabId.value else _currentTabId.value
        updateTab(tabId, url = url, title = UrlUtils.host(url), incognito = incognito)
    }

    fun onPageVisited(title: String, url: String, incognito: Boolean) {
        if (incognito || !settings.value.saveHistory) return
        if (!UrlUtils.isHttp(url)) return
        viewModelScope.launch(Dispatchers.IO) { container.history.add(title, url) }
    }

    fun toggleBookmark(title: String, url: String) {
        viewModelScope.launch(Dispatchers.IO) { container.bookmarks.toggle(title, url) }
    }
    fun removeBookmark(b: Bookmark) { viewModelScope.launch(Dispatchers.IO) { container.bookmarks.remove(b) } }
    fun clearHistory() { viewModelScope.launch(Dispatchers.IO) { container.history.clear() } }
    fun deleteHistory(id: Long) { viewModelScope.launch(Dispatchers.IO) { container.history.delete(id) } }

    fun enqueueDownload(url: String, userAgent: String?, contentDisposition: String?, mimeType: String?, pageUrl: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val item = DownloadHelper.enqueue(getApplication(), url, userAgent, contentDisposition, mimeType, pageUrl, settings.value.downloadLocation.substringAfterLast('/').ifBlank { "TurboBrowser" })
            container.downloads.add(item)
        }
    }

    fun enqueueDownload(url: String, pageUrl: String?) {
        enqueueDownload(url, null, null, null, pageUrl)
    }

    fun refreshDownloadStatus(item: DownloadItem) {
        viewModelScope.launch(Dispatchers.IO) {
            val q = DownloadHelper.query(getApplication(), item.id) ?: return@launch
            val (status, pair) = q
            container.downloads.update(item.copy(status = status, bytesDownloaded = pair.first, totalBytes = pair.second))
        }
    }

    fun cancelDownload(item: DownloadItem) {
        viewModelScope.launch(Dispatchers.IO) {
            DownloadHelper.cancel(getApplication(), item.id)
            container.downloads.update(item.copy(status = DownloadStatus.CANCELED))
        }
    }
    fun retryDownload(item: DownloadItem) {
        enqueueDownload(item.url, null, null, item.mimeType, item.sourcePage)
    }
    fun deleteDownload(item: DownloadItem, deleteFile: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            if (deleteFile && item.localPath.isNotBlank()) runCatching { java.io.File(item.localPath).delete() }
            container.downloads.delete(item.id)
        }
    }
    fun markDownloadOpened(item: DownloadItem) {}

    // settings passthrough
    fun setDarkTheme(v: Boolean) = viewModelScope.launch { container.settings.setDarkTheme(v) }
    fun setSearchEngine(v: String) = viewModelScope.launch { container.settings.setSearchEngine(v) }
    fun setHomepage(v: String) = viewModelScope.launch { container.settings.setHomepage(v) }
    fun setDesktopMode(v: Boolean) = viewModelScope.launch { container.settings.setDesktopMode(v) }
    fun setJavascript(v: Boolean) = viewModelScope.launch { container.settings.setJavascript(v) }
    fun setCookies(v: Boolean) = viewModelScope.launch { container.settings.setCookies(v) }
    fun setPopupBlocker(v: Boolean) = viewModelScope.launch { container.settings.setPopupBlocker(v) }
    fun setHttpsFirst(v: Boolean) = viewModelScope.launch { container.settings.setHttpsFirst(v) }
    fun setSaveHistory(v: Boolean) = viewModelScope.launch { container.settings.setSaveHistory(v) }
    fun setWifiOnly(v: Boolean) = viewModelScope.launch { container.settings.setWifiOnly(v) }
    fun setDownloadNotifications(v: Boolean) = viewModelScope.launch { container.settings.setDownloadNotifications(v) }
    fun setDownloadLocation(v: String) = viewModelScope.launch { container.settings.setDownloadLocation(v) }
    fun setTextSize(v: Int) = viewModelScope.launch { container.settings.setTextSize(v) }
    fun setDefaultVideoPlayer(v: String) = viewModelScope.launch { container.settings.setDefaultVideoPlayer(v) }
    fun setDefaultAudioPlayer(v: String) = viewModelScope.launch { container.settings.setDefaultAudioPlayer(v) }
    fun setLanguage(v: String) = viewModelScope.launch { container.settings.setLanguage(v) }
}
