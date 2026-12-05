package com.gdgocwidyatama.sukiwalls.ui.screens.preview

import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper

/** Keep the tapped object even when a refresh has replaced or removed its ID. */
fun previewWallpapers(selected: Wallpaper, catalog: List<Wallpaper>): List<Wallpaper> =
    (listOf(selected) + catalog).distinctBy { it.id }
