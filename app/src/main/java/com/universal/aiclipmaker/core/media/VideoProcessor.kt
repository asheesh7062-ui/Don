package com.universal.aiclipmaker.core.media

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import com.universal.aiclipmaker.core.utils.FileUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class VideoProcessor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    @OptIn(UnstableApi::class)
    suspend fun processVideoResolution(
        inputUri: Uri,
        targetHeight: Int = 1080,
        removeAudio: Boolean = false
    ): Result<File> = suspendCancellableCoroutine { continuation ->
        val outputFile = FileUtils.createOutputVideoFile(context, "PROC")
        val mediaItem = MediaItem.fromUri(inputUri)

        val videoEffects = listOf(Presentation.createForHeight(targetHeight))
        val editedMediaItem = EditedMediaItem.Builder(mediaItem)
            .setRemoveAudio(removeAudio)
            .setEffects(Effects(emptyList(), videoEffects))
            .build()

        val transformer = Transformer.Builder(context)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    if (continuation.isActive) continuation.resume(Result.success(outputFile))
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    if (continuation.isActive) continuation.resume(Result.failure(exportException))
                }
            })
            .build()

        transformer.start(editedMediaItem, outputFile.absolutePath)
        continuation.invokeOnCancellation { transformer.cancel() }
    }
}
