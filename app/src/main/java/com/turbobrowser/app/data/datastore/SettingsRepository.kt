package com.turbobrowser.app.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("turbo_settings")

data class AppSettings(
    val darkTheme: Boolean = true,
    val searchEngine: String = "Google",
    val homepage: String = "turbo:home",
    val desktopMode: Boolean = false,
    val javascriptEnabled: Boolean = true,
    val cookiesEnabled: Boolean = true,
    val popupBlocker: Boolean = true,
    val httpsFirst: Boolean = true,
    val saveHistory: Boolean = true,
    val downloadOnWifiOnly: Boolean = false,
    val showDownloadNotifications: Boolean = true,
    val downloadLocation: String = "Downloads/TurboBrowser",
    val textSize: Int = 100,
    val defaultVideoPlayer: String = "Built-in",
    val defaultAudioPlayer: String = "Built-in",
    val language: String = "System"
)

class SettingsRepository(private val context: Context) {
    private object K {
        val darkTheme = booleanPreferencesKey("darkTheme")
        val searchEngine = stringPreferencesKey("searchEngine")
        val homepage = stringPreferencesKey("homepage")
        val desktopMode = booleanPreferencesKey("desktopMode")
        val javascriptEnabled = booleanPreferencesKey("javascriptEnabled")
        val cookiesEnabled = booleanPreferencesKey("cookiesEnabled")
        val popupBlocker = booleanPreferencesKey("popupBlocker")
        val httpsFirst = booleanPreferencesKey("httpsFirst")
        val saveHistory = booleanPreferencesKey("saveHistory")
        val downloadOnWifiOnly = booleanPreferencesKey("downloadOnWifiOnly")
        val showDownloadNotifications = booleanPreferencesKey("showDownloadNotifications")
        val downloadLocation = stringPreferencesKey("downloadLocation")
        val textSize = stringPreferencesKey("textSize")
        val defaultVideoPlayer = stringPreferencesKey("defaultVideoPlayer")
        val defaultAudioPlayer = stringPreferencesKey("defaultAudioPlayer")
        val language = stringPreferencesKey("language")
    }

    val flow: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            darkTheme = p[K.darkTheme] ?: true,
            searchEngine = p[K.searchEngine] ?: "Google",
            homepage = p[K.homepage] ?: "turbo:home",
            desktopMode = p[K.desktopMode] ?: false,
            javascriptEnabled = p[K.javascriptEnabled] ?: true,
            cookiesEnabled = p[K.cookiesEnabled] ?: true,
            popupBlocker = p[K.popupBlocker] ?: true,
            httpsFirst = p[K.httpsFirst] ?: true,
            saveHistory = p[K.saveHistory] ?: true,
            downloadOnWifiOnly = p[K.downloadOnWifiOnly] ?: false,
            showDownloadNotifications = p[K.showDownloadNotifications] ?: true,
            downloadLocation = p[K.downloadLocation] ?: "Downloads/TurboBrowser",
            textSize = (p[K.textSize] ?: "100").toIntOrNull() ?: 100,
            defaultVideoPlayer = p[K.defaultVideoPlayer] ?: "Built-in",
            defaultAudioPlayer = p[K.defaultAudioPlayer] ?: "Built-in",
            language = p[K.language] ?: "System"
        )
    }

    suspend fun setDarkTheme(v: Boolean) = context.dataStore.edit { it[K.darkTheme] = v }
    suspend fun setSearchEngine(v: String) = context.dataStore.edit { it[K.searchEngine] = v }
    suspend fun setHomepage(v: String) = context.dataStore.edit { it[K.homepage] = v }
    suspend fun setDesktopMode(v: Boolean) = context.dataStore.edit { it[K.desktopMode] = v }
    suspend fun setJavascript(v: Boolean) = context.dataStore.edit { it[K.javascriptEnabled] = v }
    suspend fun setCookies(v: Boolean) = context.dataStore.edit { it[K.cookiesEnabled] = v }
    suspend fun setPopupBlocker(v: Boolean) = context.dataStore.edit { it[K.popupBlocker] = v }
    suspend fun setHttpsFirst(v: Boolean) = context.dataStore.edit { it[K.httpsFirst] = v }
    suspend fun setSaveHistory(v: Boolean) = context.dataStore.edit { it[K.saveHistory] = v }
    suspend fun setWifiOnly(v: Boolean) = context.dataStore.edit { it[K.downloadOnWifiOnly] = v }
    suspend fun setDownloadNotifications(v: Boolean) = context.dataStore.edit { it[K.showDownloadNotifications] = v }
    suspend fun setDownloadLocation(v: String) = context.dataStore.edit { it[K.downloadLocation] = v }
    suspend fun setTextSize(v: Int) = context.dataStore.edit { it[K.textSize] = v.toString() }
    suspend fun setDefaultVideoPlayer(v: String) = context.dataStore.edit { it[K.defaultVideoPlayer] = v }
    suspend fun setDefaultAudioPlayer(v: String) = context.dataStore.edit { it[K.defaultAudioPlayer] = v }
    suspend fun setLanguage(v: String) = context.dataStore.edit { it[K.language] = v }
    suspend fun clearBrowsingData(clearHistory: suspend () -> Unit) {
        clearHistory()
    }
}
