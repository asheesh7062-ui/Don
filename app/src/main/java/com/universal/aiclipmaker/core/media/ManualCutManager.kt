package com.universal.aiclipmaker.core.media

import android.net.Uri
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ManualCutManager @Inject constructor(
    private val videoTrimmer: VideoTrimmer
) {
    suspend fun cutCustomRange(uri: Uri, startSec: Float, endSec: Float): Result<File> {
        val startMs = (startSec * 1000).toLong()
        val endMs = (endSec * 1000).toLong()
        return videoTrimmer.trimVideo(uri, startMs, endMs)
    }
}
