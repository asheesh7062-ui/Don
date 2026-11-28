package com.universal.aiclipmaker.feature.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import com.universal.aiclipmaker.core.utils.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
@OptIn(UnstableApi::class)
class VideoCacheManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var simpleCache: SimpleCache? = null

    fun getCache(): SimpleCache {
        return simpleCache ?: synchronized(this) {
            simpleCache ?: run {
                val cacheDir = File(context.cacheDir, "video_cache").apply { mkdirs() }
                val evictor = LeastRecentlyUsedCacheEvictor(Constants.VIDEO_CACHE_SIZE_BYTES)
                val databaseProvider = StandaloneDatabaseProvider(context)
                SimpleCache(cacheDir, evictor, databaseProvider).also { simpleCache = it }
            }
        }
    }

    fun releaseCache() {
        simpleCache?.release()
        simpleCache = null
    }
}
