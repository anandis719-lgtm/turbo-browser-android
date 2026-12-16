package com.turbobrowser.app.data.repository

import com.turbobrowser.app.data.db.BookmarkDao
import com.turbobrowser.app.data.model.Bookmark
import kotlinx.coroutines.flow.Flow

class BookmarkRepository(private val dao: BookmarkDao) {
    fun observeAll(): Flow<List<Bookmark>> = dao.observeAll()
    suspend fun toggle(title: String, url: String) {
        val existing = dao.findByUrl(url)
        if (existing != null) dao.delete(existing) else dao.insert(Bookmark(title = title.ifBlank { url }, url = url))
    }
    suspend fun isBookmarked(url: String): Boolean = dao.findByUrl(url) != null
    suspend fun remove(bookmark: Bookmark) = dao.delete(bookmark)
}
