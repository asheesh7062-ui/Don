package com.universal.aiclipmaker.core.worker

import android.content.Context
import android.net.Uri
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.universal.aiclipmaker.core.media.VideoExportManager
import com.universal.aiclipmaker.core.notification.NotificationHelper
import com.universal.aiclipmaker.core.utils.Constants
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ExportWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val videoExportManager: VideoExportManager,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val uriString = inputData.getString("video_uri") ?: return Result.failure()
        val resolution = inputData.getString("resolution") ?: "1080p"

        val exportResult = videoExportManager.exportFinalVideo(Uri.parse(uriString), resolution)
        return if (exportResult.isSuccess) {
            exportResult.getOrNull()?.let { videoExportManager.saveToPublicGallery(it) }
            notificationHelper.showNotification(
                101,
                Constants.CHANNEL_EXPORT_ID,
                "Export Complete",
                "Your video has been exported in $resolution."
            )
            Result.success()
        } else {
            Result.failure()
        }
    }
}
