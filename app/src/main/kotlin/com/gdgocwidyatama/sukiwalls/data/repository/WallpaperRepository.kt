package com.gdgocwidyatama.sukiwalls.data.repository

import android.content.Context
import com.gdgocwidyatama.sukiwalls.data.cache.FileWallpaperCatalogCache
import com.gdgocwidyatama.sukiwalls.data.catalog.BundledWallpapers
import com.gdgocwidyatama.sukiwalls.data.remote.WallpaperApi
import java.io.File

object WallpaperRepository {
    @Volatile private var instance: OfflineFirstWallpaperRepository? = null

    fun getInstance(context: Context): OfflineFirstWallpaperRepository = instance ?: synchronized(this) {
        instance ?: OfflineFirstWallpaperRepository(
            remote = WallpaperApi(),
            cache = FileWallpaperCatalogCache(File(context.applicationContext.filesDir, "wallpaper-catalog.json")),
            initialWallpapers = BundledWallpapers.items,
        ).also { instance = it }
    }
}
