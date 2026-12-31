package com.example

import android.app.Application
import com.example.data.local.SargamDatabase
import com.example.data.local.SettingsStore
import com.example.data.remote.JioSaavnClient
import com.example.data.remote.LrclibClient
import com.example.data.repository.MusicRepository
import com.example.player.PlayerController

class SargamApplication : Application() {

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
}
