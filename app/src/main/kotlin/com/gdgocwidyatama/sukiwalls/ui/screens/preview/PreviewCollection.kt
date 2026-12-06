package com.gdgocwidyatama.sukiwalls.ui.screens.preview

import androidx.compose.runtime.saveable.listSaver
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.ui.restoreWallpaperState
import com.gdgocwidyatama.sukiwalls.ui.wallpaperSavedState

/** Keep the tapped object even when a refresh has replaced or removed its ID. */
fun previewWallpapers(selected: Wallpaper, catalog: List<Wallpaper>): List<Wallpaper> =
    (listOf(selected) + catalog).distinctBy { it.id }

internal val PreviewCollectionSaver = listSaver<List<Wallpaper>, ArrayList<Any>>(
    save = { collection -> collection.map(::wallpaperSavedState) },
    restore = { saved -> saved.map(::restoreWallpaperState) },
)
