package com.universal.aiclipmaker.core.cloud

import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.universal.aiclipmaker.core.worker.CloudBackupWorker
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloudBackupManager @Inject constructor(
    private val workManager: WorkManager
) {
    fun scheduleBackup(projectId: Long, filePath: String) {
        val inputData = Data.Builder()
            .putLong(CloudBackupWorker.KEY_PROJECT_ID, projectId)
            .putString(CloudBackupWorker.KEY_FILE_PATH, filePath)
            .build()

        val request = OneTimeWorkRequestBuilder<CloudBackupWorker>()
            .setInputData(inputData)
            .build()

        workManager.enqueue(request)
    }
}
