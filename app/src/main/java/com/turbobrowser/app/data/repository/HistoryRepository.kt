package com.turbobrowser.app.data.repository

import com.turbobrowser.app.data.db.HistoryDao
import com.turbobrowser.app.data.model.HistoryItem
import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val dao: HistoryDao) {
    fun observeAll(): Flow<List<HistoryItem>> = dao.observeAll()
    fun observeRecent(): Flow<List<HistoryItem>> = dao.observeRecent()
    suspend fun add(title: String, url: String) {
        if (url.isBlank() || url == "turbo:home") return
        dao.insert(HistoryItem(title = title.ifBlank { url }, url = url))
    }
    suspend fun clear() = dao.clear()
    suspend fun delete(id: Long) = dao.delete(id)
}
