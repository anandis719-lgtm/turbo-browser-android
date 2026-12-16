package com.turbobrowser.app.data.db

import androidx.room.TypeConverter
import com.turbobrowser.app.data.model.DownloadStatus
import com.turbobrowser.app.data.model.DownloadType

class Converters {
    @TypeConverter fun fromStatus(v: DownloadStatus): String = v.name
    @TypeConverter fun toStatus(v: String): DownloadStatus = runCatching { DownloadStatus.valueOf(v) }.getOrDefault(DownloadStatus.QUEUED)
    @TypeConverter fun fromType(v: DownloadType): String = v.name
    @TypeConverter fun toType(v: String): DownloadType = runCatching { DownloadType.valueOf(v) }.getOrDefault(DownloadType.OTHER)
}
