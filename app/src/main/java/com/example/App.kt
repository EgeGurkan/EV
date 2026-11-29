package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.SvgDecoder
import com.example.data.AppDatabase
import com.example.data.SettingsRepository
import com.example.data.StationRepository
import com.example.data.dataStore

class App : Application(), ImageLoaderFactory {
    lateinit var database: AppDatabase
    lateinit var stationRepository: StationRepository
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getDatabase(this)
        stationRepository = StationRepository(database.appDao())
        settingsRepository = SettingsRepository(dataStore)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                add(SvgDecoder.Factory())
            }
            .build()
    }
}
