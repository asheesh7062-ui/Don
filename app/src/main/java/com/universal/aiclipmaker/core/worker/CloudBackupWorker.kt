package com.universal.aiclipmaker.core.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.universal.aiclipmaker.core.cloud.CloudStorageRepository
import com.universal.aiclipmaker.core.notification.NotificationHelper
import com.universal.aiclipmaker.core.utils.Constants
import com.universal.aiclipmaker.data.repository.ProjectRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.File

@HiltWorker
class CloudBackupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val cloudStorageRepository: CloudStorageRepository,
    private val projectRepository: ProjectRepository,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, params) {

    companion object {
        const val KEY_PROJECT_ID = "project_id"
        const val KEY_FILE_PATH = "file_path"
    }

    override suspend fun doWork(): Result {
        val projectId = inputData.getLong(KEY_PROJECT_ID, -1L)
        val filePath = inputData.getString(KEY_FILE_PATH) ?: return Result.failure()

        val result = cloudStorageRepository.uploadFileToCloud(File(filePath))
        return if (result.isSuccess) {
            if (projectId > 0) projectRepository.markCloudSynced(projectId, true)
            notificationHelper.showNotification(
                103,
                Constants.CHANNEL_AI_ID,
                "Cloud Backup Done",
                "Project safely backed up."
            )
            Result.success()
        } else {
            Result.retry()
        }
    }
}
