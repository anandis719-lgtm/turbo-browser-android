package com.turbobrowser.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.turbobrowser.app.data.model.Bookmark
import com.turbobrowser.app.data.model.DownloadItem
import com.turbobrowser.app.data.model.HistoryItem

@Database(entities = [Bookmark::class, HistoryItem::class, DownloadItem::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class TurboDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun historyDao(): HistoryDao
    abstract fun downloadDao(): DownloadDao
}
