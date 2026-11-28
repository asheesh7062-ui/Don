package com.universal.aiclipmaker.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "clipmaker_settings")

@Singleton
class SettingsManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        val KEY_LANGUAGE = stringPreferencesKey("app_language")
        val KEY_EXPORT_RESOLUTION = stringPreferencesKey("export_resolution")
        val KEY_EXPORT_FPS = stringPreferencesKey("export_fps")
        val KEY_AUTO_CLOUD_BACKUP = booleanPreferencesKey("auto_cloud_backup")
    }

    val isDarkModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_DARK_MODE] ?: true
    }

    val languageFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_LANGUAGE] ?: "hi"
    }

    val exportResolutionFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_EXPORT_RESOLUTION] ?: "1080p"
    }

    val exportFpsFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_EXPORT_FPS] ?: "60"
    }

    val autoCloudBackupFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_AUTO_CLOUD_BACKUP] ?: false
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[KEY_DARK_MODE] = enabled }
    }

    suspend fun setLanguage(langCode: String) {
        context.dataStore.edit { it[KEY_LANGUAGE] = langCode }
    }

    suspend fun setExportResolution(resolution: String) {
        context.dataStore.edit { it[KEY_EXPORT_RESOLUTION] = resolution }
    }

    suspend fun setExportFps(fps: String) {
        context.dataStore.edit { it[KEY_EXPORT_FPS] = fps }
    }

    suspend fun setAutoCloudBackup(enabled: Boolean) {
        context.dataStore.edit { it[KEY_AUTO_CLOUD_BACKUP] = enabled }
    }

    fun clearAppCache(): Long {
        var clearedBytes = 0L
        context.cacheDir?.listFiles()?.forEach { file ->
            if (file.name != "video_cache") {
                clearedBytes += getFolderSize(file)
                file.deleteRecursively()
            }
        }
        return clearedBytes
    }

    private fun getFolderSize(file: File): Long {
        if (!file.exists()) return 0L
        if (file.isFile) return file.length()
        return file.listFiles()?.sumOf { getFolderSize(it) } ?: 0L
    }
}
