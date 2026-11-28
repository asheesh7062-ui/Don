package com.universal.aiclipmaker.core.ai

import android.net.Uri
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiVideoRepository @Inject constructor(
    private val aiTextGenerator: AiTextGenerator,
    private val aiVideoGenerator: AiVideoGenerator,
    private val faceSwapManager: FaceSwapManager
) {
    suspend fun createAiVideo(prompt: String, style: String): Result<File> =
        aiVideoGenerator.generateVideoFromPrompt(prompt, style)

    suspend fun performFaceSwap(videoUri: Uri, faceUri: Uri): Result<File> =
        faceSwapManager.applyFaceSwap(videoUri, faceUri)

    fun generateCaptions(durationMs: Long): List<String> =
        aiTextGenerator.generateAutoCaptions(durationMs)
}
