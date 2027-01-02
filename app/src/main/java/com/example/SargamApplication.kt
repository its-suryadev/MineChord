package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.local.SargamDatabase
import com.example.data.local.SettingsStore
import com.example.data.remote.JioSaavnClient
import com.example.data.remote.LrclibClient
import com.example.data.repository.MusicRepository
import com.example.player.PlayerController

class SargamApplication : Application(), ImageLoaderFactory {

    lateinit var database: SargamDatabase
        private set

    lateinit var repository: MusicRepository
        private set

    lateinit var playerController: PlayerController
        private set

    override fun onCreate() {
        super.onCreate()
        database = SargamDatabase.getInstance(this)
        val settingsStore = SettingsStore(this)
        repository = MusicRepository(
            context = this,
            dao = database.sargamDao(),
            settingsStore = settingsStore,
            jioSaavnClient = JioSaavnClient(),
            lrclibClient = LrclibClient()
        )
        playerController = PlayerController(this, repository)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.22)
                    .strongReferencesEnabled(true)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("coil_art_cache"))
                    .maxSizeBytes(48L * 1024L * 1024L)
                    .build()
            }
            .respectCacheHeaders(false)
            .crossfade(160)
            .allowRgb565(true)
            .build()
    }
}
