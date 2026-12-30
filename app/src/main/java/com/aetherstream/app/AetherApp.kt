package com.aetherstream.app
import com.aetherstream.app.tdlib.AetherDownloadManager

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.memory.MemoryCache
import coil3.request.crossfade
import com.aetherstream.app.data.AetherPrefs
import com.aetherstream.app.tdlib.AetherCacheManager
import com.aetherstream.app.tdlib.TdlibClient
import com.aetherstream.app.tdlib.TdlibStreamProxy
import com.aetherstream.app.tmdb.TmdbService
import com.aetherstream.app.ui.isTvDevice
import com.aetherstream.app.ui.isTvRuntime

class AetherApp : Application(), SingletonImageLoader.Factory {
    lateinit var prefs: AetherPrefs
        private set
    lateinit var tdlib: TdlibClient
        private set
    lateinit var streamProxy: TdlibStreamProxy
        private set
    lateinit var cacheManager: AetherCacheManager
        private set
    lateinit var downloadManager: AetherDownloadManager
        private set
    lateinit var tmdb: TmdbService
        private set

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        val builder = ImageLoader.Builder(context)
        if (isTvRuntime) {
            builder
                .memoryCache {
                    MemoryCache.Builder()
                        .maxSizeBytes(28L * 1024L * 1024L)
                        .build()
                }
                .crossfade(false)
        }
        return builder.build()
    }

    override fun onCreate() {
        super.onCreate()
        isTvRuntime = isTvDevice()
        instance = this
        prefs = AetherPrefs(this)
        tdlib = TdlibClient(this)
        streamProxy = TdlibStreamProxy(tdlib)
        cacheManager = AetherCacheManager(this, tdlib)
        downloadManager = AetherDownloadManager(this, tdlib)
        tmdb = TmdbService()

        if (BuildConfig.TMDB_API_KEY.isNotBlank()) {
            prefs.tmdbApiKey = BuildConfig.TMDB_API_KEY
        }
        tdlib.start(com.aetherstream.app.security.TgCreds.apiId(), com.aetherstream.app.security.TgCreds.apiHash())
    }

    companion object {
        lateinit var instance: AetherApp
            private set
    }
}
