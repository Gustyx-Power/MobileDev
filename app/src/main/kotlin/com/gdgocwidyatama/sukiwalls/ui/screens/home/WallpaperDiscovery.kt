package com.gdgocwidyatama.sukiwalls.ui.screens.home

import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import kotlin.random.Random

fun List<Wallpaper>.wallpaperCategories(): List<String> =
    map { it.category }.filter { it.isNotBlank() }.distinct()

fun List<Wallpaper>.discoverWallpapers(
    query: String = "",
    category: String? = null,
): List<Wallpaper> {
    val activeCategory = category?.takeIf { it in wallpaperCategories() }
    val terms = query.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return filter { wallpaper ->
        val matchesCategory = activeCategory == null || wallpaper.category == activeCategory
        val metadata = listOf(wallpaper.title, wallpaper.author, wallpaper.category) + wallpaper.tags
        matchesCategory && terms.all { term -> metadata.any { it.contains(term, ignoreCase = true) } }
    }
}

fun List<Wallpaper>.featuredWallpaper(): Wallpaper? =
    firstOrNull { it.drawableResId != 0 } ?: firstOrNull()

fun List<Wallpaper>.surpriseWallpaper(random: Random = Random.Default): Wallpaper? =
    randomOrNull(random)
