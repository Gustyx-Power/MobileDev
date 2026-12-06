package com.gdgocwidyatama.sukiwalls.ui

import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper

/** Bundle-compatible fields preserve the captured image even after a catalog refresh. */
internal fun wallpaperSavedState(wallpaper: Wallpaper): ArrayList<Any> = with(wallpaper) {
    arrayListOf<Any>(id, title, author, category, imageUrl, thumbUrl, downloadUrl, drawableResId)
        .apply { addAll(tags) }
}

internal fun restoreWallpaperState(saved: List<*>): Wallpaper = Wallpaper(
    id = saved[0] as String,
    title = saved[1] as String,
    author = saved[2] as String,
    category = saved[3] as String,
    imageUrl = saved[4] as String,
    thumbUrl = saved[5] as String,
    downloadUrl = saved[6] as String,
    drawableResId = saved[7] as Int,
    tags = saved.drop(8).map { it as String },
)
