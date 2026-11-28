package com.universal.aiclipmaker.core.media

import android.net.Uri
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

data class HighlightSegment(
    val startMs: Long,
    val endMs: Long,
    val viralScore: Int,
    val title: String
)

@Singleton
class AutoCutManager @Inject constructor(
    private val metadataManager: VideoMetadataManager,
    private val videoTrimmer: VideoTrimmer
) {
    fun detectHighlights(uri: Uri, targetClipLengthMs: Long = 30_000L): List<HighlightSegment> {
        val totalDuration = metadataManager.extractMetadata(uri).durationMs
        if (totalDuration <= 0L) return emptyList()

        val segments = mutableListOf<HighlightSegment>()
        val step = (totalDuration / 4).coerceAtLeast(targetClipLengthMs)
        var cursor = 0L
        var index = 1

        while (cursor < totalDuration && segments.size < 4) {
            val end = (cursor + targetClipLengthMs).coerceAtMost(totalDuration)
            if (end - cursor >= 2000L) {
                segments.add(
                    HighlightSegment(
                        startMs = cursor,
                        endMs = end,
                        viralScore = (82 + (index * 4)).coerceAtMost(98),
                        title = "AI Viral Hook #$index"
                    )
                )
            }
            cursor += step
            index++
        }
        return segments
    }

    suspend fun generateAutoClip(uri: Uri, segment: HighlightSegment): Result<File> {
        return videoTrimmer.trimVideo(uri, segment.startMs, segment.endMs)
    }
}
