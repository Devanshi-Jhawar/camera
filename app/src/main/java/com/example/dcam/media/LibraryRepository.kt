package com.example.dcam.media

import android.content.Context
import android.net.Uri
import android.provider.MediaStore

/** One captured photo or video that lives in Pictures/DCAM or Movies/DCAM. */
data class LibraryItem(
    val uri: Uri,
    val name: String,
    val isVideo: Boolean,
    val dateAdded: Long,
    val folder: String,
)

/** Reads what this app saved, using MediaStore (no broad storage permission needed on API 29+). */
object LibraryRepository {
    fun query(context: Context): List<LibraryItem> {
        val resolver = context.contentResolver
        val items = mutableListOf<LibraryItem>()
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.MediaColumns.RELATIVE_PATH,
        )
        fun collect(collection: Uri, isVideo: Boolean, pathLike: String) {
            resolver.query(
                collection, projection,
                "${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?", arrayOf("$pathLike%"),
                "${MediaStore.MediaColumns.DATE_ADDED} DESC",
            )?.use { c ->
                val idCol = c.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                val nameCol = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                val dateCol = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
                val pathCol = c.getColumnIndexOrThrow(MediaStore.MediaColumns.RELATIVE_PATH)
                while (c.moveToNext()) {
                    val id = c.getLong(idCol)
                    items += LibraryItem(
                        uri = android.content.ContentUris.withAppendedId(collection, id),
                        name = c.getString(nameCol) ?: "",
                        isVideo = isVideo,
                        dateAdded = c.getLong(dateCol),
                        folder = c.getString(pathCol) ?: "",
                    )
                }
            }
        }
        collect(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, false, "Pictures/DCAM")
        collect(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, true, "Movies/DCAM")
        return items.sortedByDescending { it.dateAdded }
    }
}
