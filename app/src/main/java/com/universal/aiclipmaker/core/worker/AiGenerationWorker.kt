package com.universal.aiclipmaker.core.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.universal.aiclipmaker.core.ai.AiVideoRepository
import com.universal.aiclipmaker.core.notification.NotificationHelper
import com.universal.aiclipmaker.core.utils.Constants
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class AiGenerationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val aiVideoRepository: AiVideoRepository,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prompt = inputData.getString("prompt") ?: "AI Clip"
        val style = inputData.getString("style") ?: "Cinematic"
        val res = aiVideoRepository.createAiVideo(prompt, style)
        return if (res.isSuccess) {
            notificationHelper.showNotification(
                104,
                Constants.CHANNEL_AI_ID,
                "AI Video Ready",
                "Generated clip for: $prompt"
            )
            Result.success()
        } else {
            Result.failure()
        }
    }
}
