package com.turbobrowser.app.ui.navigation

sealed class Route(val path: String) {
    data object Splash : Route("splash")
    data object Home : Route("home")
    data object Browser : Route("browser")
    data object Tabs : Route("tabs")
    data object Downloads : Route("downloads")
    data object VideoLibrary : Route("video_library")
    data object MusicLibrary : Route("music_library")
    data object VideoPlayer : Route("video_player?uri={uri}&title={title}") {
        fun create(uri: String, title: String) = "video_player?uri=${android.net.Uri.encode(uri)}&title=${android.net.Uri.encode(title)}"
    }
    data object AudioPlayer : Route("audio_player?uri={uri}&title={title}") {
        fun create(uri: String, title: String) = "audio_player?uri=${android.net.Uri.encode(uri)}&title=${android.net.Uri.encode(title)}"
    }
    data object Bookmarks : Route("bookmarks")
    data object History : Route("history")
    data object FileManager : Route("file_manager")
    data object Incognito : Route("incognito")
    data object Settings : Route("settings")
    data object About : Route("about")
}
