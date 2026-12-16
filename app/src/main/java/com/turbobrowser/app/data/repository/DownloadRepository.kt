package com.turbobrowser.app.data.repository

import com.turbobrowser.app.data.db.DownloadDao
import com.turbobrowser.app.data.model.DownloadItem
import com.turbobrowser.app.data.model.DownloadStatus
import com.turbobrowser.app.data.model.DownloadType
import kotlinx.coroutines.flow.Flow

class DownloadRepository(private val dao: DownloadDao) {
    fun observeAll(): Flow<List<DownloadItem>> = dao.observeAll()
    fun observeByType(type: DownloadType): Flow<List<DownloadItem>> = dao.observeByType(type)
    fun observeByStatuses(statuses: List<DownloadStatus>): Flow<List<DownloadItem>> = dao.observeByStatuses(statuses)
    suspend fun get(id: Long) = dao.getById(id)
    suspend fun add(item: DownloadItem): Long = dao.insert(item)
    suspend fun update(item: DownloadItem) = dao.update(item)
    suspend fun delete(id: Long) = dao.delete(id)
    suspend fun clear() = dao.clear()
}
