package com.gdgocwidyatama.sukiwalls.data.remote

import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper

fun interface WallpaperRemoteSource {
    suspend fun fetch(): List<Wallpaper>
}
