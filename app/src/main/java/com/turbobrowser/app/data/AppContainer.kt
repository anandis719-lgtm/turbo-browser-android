package com.turbobrowser.app.data

import android.content.Context
import androidx.room.Room
import com.turbobrowser.app.data.datastore.SettingsRepository
import com.turbobrowser.app.data.db.TurboDatabase
import com.turbobrowser.app.data.repository.BookmarkRepository
import com.turbobrowser.app.data.repository.DownloadRepository
import com.turbobrowser.app.data.repository.HistoryRepository
import com.turbobrowser.app.data.repository.MediaRepository

class AppContainer(context: Context) {
    private val db = Room.databaseBuilder(context, TurboDatabase::class.java, "turbo_browser.db")
        .fallbackToDestructiveMigration()
        .build()

    val settings = SettingsRepository(context)
    val bookmarks = BookmarkRepository(db.bookmarkDao())
    val history = HistoryRepository(db.historyDao())
    val downloads = DownloadRepository(db.downloadDao())
    val media = MediaRepository(context)
}
