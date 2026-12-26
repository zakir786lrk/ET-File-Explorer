package com.zakir786lrk.etfileexplorer

import android.app.Application
import com.zakir786lrk.etfileexplorer.core.prefs.AppPreferences
import com.zakir786lrk.etfileexplorer.core.storage.StorageEngine
import com.zakir786lrk.etfileexplorer.core.storage.ThumbnailCache
import com.zakir786lrk.etfileexplorer.core.storage.TrashManager

class ETApplication : Application() {
    lateinit var preferences: AppPreferences
        private set
    lateinit var storageEngine: StorageEngine
        private set
    lateinit var trashManager: TrashManager
        private set
    lateinit var thumbnailCache: ThumbnailCache
        private set

    override fun onCreate() {
        super.onCreate()
        preferences = AppPreferences(this)
        storageEngine = StorageEngine(this)
        trashManager = TrashManager(this)
        thumbnailCache = ThumbnailCache(this)
    }
}
