package com.universal.aiclipmaker.core.utils

import android.content.Context
import android.os.Environment
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FileUtils {
    fun createOutputVideoFile(context: Context, prefix: String = "CLIP"): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val moviesDir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: context.filesDir
        val appDir = File(moviesDir, Constants.EXPORT_DIR_NAME)
        if (!appDir.exists()) appDir.mkdirs()
        return File(appDir, "${prefix}_$timeStamp.mp4")
    }

    fun createAudioOutputFile(context: Context, prefix: String = "VOICE"): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val musicDir = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: context.filesDir
        val appDir = File(musicDir, Constants.EXPORT_DIR_NAME)
        if (!appDir.exists()) appDir.mkdirs()
        return File(appDir, "${prefix}_$timeStamp.m4a")
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB")
        val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
        return String.format(Locale.US, "%.1f %s", bytes / Math.pow(1024.0, digitGroups.toDouble()), units[digitGroups])
    }
}
