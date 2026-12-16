package com.turbobrowser.app.data.repository

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.turbobrowser.app.data.model.MediaItem

class MediaRepository(private val context: Context) {
    fun listVideos(): List<MediaItem> = queryMedia(video = true)
    fun listAudio(): List<MediaItem> = queryMedia(video = false)

    private fun queryMedia(video: Boolean): List<MediaItem> {
        val collection = if (video) MediaStore.Video.Media.EXTERNAL_CONTENT_URI else MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.MIME_TYPE,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.MediaColumns.DURATION,
            MediaStore.MediaColumns.DATA
        )
        val items = mutableListOf<MediaItem>()
        val sort = "${MediaStore.MediaColumns.DATE_ADDED} DESC"
        context.contentResolver.query(collection, projection, null, null, sort)?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val nameCol = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val mimeCol = c.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE)
            val sizeCol = c.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
            val dateCol = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
            val durCol = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DURATION)
            val dataCol = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATA)
            while (c.moveToNext()) {
                val id = c.getLong(idCol)
                val uri = ContentUris.withAppendedId(collection, id)
                items.add(
                    MediaItem(
                        id = id,
                        title = c.getString(nameCol) ?: "media_$id",
                        uri = uri.toString(),
                        path = c.getString(dataCol) ?: "",
                        mimeType = c.getString(mimeCol) ?: "",
                        size = c.getLong(sizeCol),
                        durationMs = c.getLong(durCol),
                        dateAddedSec = c.getLong(dateCol)
                    )
                )
            }
        }
        return items
    }
}
