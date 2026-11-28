package com.universal.aiclipmaker.core.media

import android.net.Uri
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VideoSplitter @Inject constructor(
    private val videoTrimmer: VideoTrimmer,
    private val metadataManager: VideoMetadataManager
) {
    suspend fun splitIntoEqualClips(
        inputUri: Uri,
        clipDurationMs: Long = 30_000L,
        maxClips: Int = 5
    ): List<File> {
        val metadata = metadataManager.extractMetadata(inputUri)
        val totalDuration = metadata.durationMs
        if (totalDuration <= 0L) return emptyList()

        val generatedFiles = mutableListOf<File>()
        var currentStart = 0L
        var count = 0

        while (currentStart < totalDuration && count < maxClips) {
            val currentEnd = (currentStart + clipDurationMs).coerceAtMost(totalDuration)
            if (currentEnd - currentStart >= 1000L) {
                val result = videoTrimmer.trimVideo(inputUri, currentStart, currentEnd)
                result.getOrNull()?.let { generatedFiles.add(it) }
            }
            currentStart = currentEnd
            count++
        }
        return generatedFiles
    }
}
