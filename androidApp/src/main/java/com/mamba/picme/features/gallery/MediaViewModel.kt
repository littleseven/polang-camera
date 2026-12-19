package com.mamba.picme.features.gallery

import android.content.Context
import android.provider.MediaStore
import com.mamba.picme.agent.core.model.context.MediaAsset
import com.mamba.picme.agent.core.model.context.MediaType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MediaViewModel(private val context: Context) {
    private val _allMedia = MutableStateFlow<List<MediaAsset>>(emptyList())
    val allMedia: StateFlow<List<MediaAsset>> = _allMedia.asStateFlow()

    init { refreshLatest() }

    fun insertMedia(asset: MediaAsset) {
        _allMedia.value = listOf(asset) + _allMedia.value.filterNot { it.uri == asset.uri }
    }

    fun refreshLatest() {
        val latest = queryLatest(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, MediaType.PHOTO)
            ?: queryLatest(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, MediaType.VIDEO)
        if (latest != null) insertMedia(latest)
    }

    private fun queryLatest(uri: android.net.Uri, type: MediaType): MediaAsset? = runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DATE_ADDED, MediaStore.MediaColumns.DISPLAY_NAME),
            null,
            null,
            "${MediaStore.MediaColumns.DATE_ADDED} DESC LIMIT 1",
        )?.use { cursor ->
            if (!cursor.moveToFirst()) return@use null
            val id = cursor.getLong(0)
            MediaAsset(
                id = id,
                uri = android.content.ContentUris.withAppendedId(uri, id).toString(),
                type = type,
                captureDate = cursor.getLong(1) * 1000,
                fileName = cursor.getString(2) ?: id.toString(),
            )
        }
    }.getOrNull()
}
