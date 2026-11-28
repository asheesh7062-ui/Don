package com.universal.aiclipmaker.core.media

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

data class VideoMetadata(
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val bitrate: Int,
    val mimeType: String
)

@Singleton
class VideoMetadataManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun extractMetadata(uri: Uri): VideoMetadata {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 1080
            val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 1920
            val bitrate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toIntOrNull() ?: 0
            val mime = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE) ?: "video/mp4"
            VideoMetadata(duration, width, height, bitrate, mime)
        } catch (e: Exception) {
            VideoMetadata(0L, 1080, 1920, 0, "video/mp4")
        } finally {
            retriever.release()
        }
    }
}
