package com.universal.aiclipmaker.core.ai

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import com.universal.aiclipmaker.core.utils.FileUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiVideoGenerator @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun generateVideoFromPrompt(prompt: String, style: String): Result<File> =
        withContext(Dispatchers.IO) {
            try {
                val outputFile = FileUtils.createOutputVideoFile(context, "AI_GEN")
                val width = 720
                val height = 1280
                val fps = 24
                val totalFrames = fps * 3 // 3 seconds valid MP4 clip

                val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                    setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                    setInteger(MediaFormat.KEY_BIT_RATE, 2_000_000)
                    setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                    setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
                }

                val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
                encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                val inputSurface = encoder.createInputSurface()
                encoder.start()

                val muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                var trackIndex = -1
                var muxerStarted = false
                val bufferInfo = MediaCodec.BufferInfo()
                val paint = Paint().apply {
                    color = Color.WHITE
                    textSize = 44f
                    isAntiAlias = true
                }

                for (i in 0 until totalFrames) {
                    val canvas: Canvas = inputSurface.lockCanvas(null)
                    canvas.drawColor(Color.rgb(20 + (i * 2) % 120, 30, 85 + (i * 3) % 140))
                    canvas.drawText("AI Style: $style", 50f, 520f, paint)
                    canvas.drawText(prompt.take(28), 50f, 600f, paint)
                    inputSurface.unlockCanvasAndPost(canvas)

                    drainEncoder(encoder, muxer, bufferInfo, false, { trackIndex }, { trackIndex = it }, { muxerStarted }, { muxerStarted = it })
                }

                encoder.signalEndOfInputStream()
                drainEncoder(encoder, muxer, bufferInfo, true, { trackIndex }, { trackIndex = it }, { muxerStarted }, { muxerStarted = it })

                encoder.stop()
                encoder.release()
                if (muxerStarted) {
                    muxer.stop()
                }
                muxer.release()
                Result.success(outputFile)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun drainEncoder(
        encoder: MediaCodec,
        muxer: MediaMuxer,
        bufferInfo: MediaCodec.BufferInfo,
        endOfStream: Boolean,
        getTrack: () -> Int,
        setTrack: (Int) -> Unit,
        isStarted: () -> Boolean,
        setStarted: (Boolean) -> Unit
    ) {
        while (true) {
            val status = encoder.dequeueOutputBuffer(bufferInfo, 10_000L)
            if (status == MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (!endOfStream) break
            } else if (status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                if (!isStarted()) {
                    setTrack(muxer.addTrack(encoder.outputFormat))
                    muxer.start()
                    setStarted(true)
                }
            } else if (status >= 0) {
                val encodedData = encoder.getOutputBuffer(status) ?: continue
                if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                    bufferInfo.size = 0
                }
                if (bufferInfo.size != 0 && isStarted()) {
                    encodedData.position(bufferInfo.offset)
                    encodedData.limit(bufferInfo.offset + bufferInfo.size)
                    muxer.writeSampleData(getTrack(), encodedData, bufferInfo)
                }
                encoder.releaseOutputBuffer(status, false)
                if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break
            }
        }
    }
}
