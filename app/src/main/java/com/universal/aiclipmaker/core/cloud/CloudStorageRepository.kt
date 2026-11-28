package com.universal.aiclipmaker.core.cloud

import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay

@Singleton
class CloudStorageRepository @Inject constructor() {
    suspend fun uploadFileToCloud(file: File): Result<String> {
        delay(800)
        return if (file.exists()) {
            Result.success("cloud://universal-clipmaker/backups/${file.name}")
        } else {
            Result.failure(IllegalArgumentException("File does not exist"))
        }
    }
}
