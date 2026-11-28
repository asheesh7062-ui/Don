package com.universal.aiclipmaker.core.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.universal.aiclipmaker.core.notification.NotificationHelper
import com.universal.aiclipmaker.core.utils.Constants
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.delay

@HiltWorker
class UploadWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val platform = inputData.getString("platform") ?: "YouTube"
        delay(1000)
        notificationHelper.showNotification(
            102,
            Constants.CHANNEL_UPLOAD_ID,
            "$platform Upload Ready",
            "Video prepared for $platform publishing."
        )
        return Result.success()
    }
}
