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

fun List<Wallpaper>.spotlightWallpapers(limit: Int = 5): List<Wallpaper> {
    if (limit <= 0) return emptyList()
    val unique = distinctBy { it.id }
    val first = unique.featuredWallpaper() ?: return emptyList()
    val selected = mutableListOf(first)
    val categories = mutableSetOf(first.category)
    unique.forEach { wallpaper ->
        if (selected.size < limit && categories.add(wallpaper.category)) selected += wallpaper
    }
    unique.forEach { wallpaper ->
        if (selected.size < limit && selected.none { it.id == wallpaper.id }) selected += wallpaper
    }
    return selected
}

fun spotlightPage(items: List<Wallpaper>, selectedId: String?, previousPage: Int): Int =
    items.indexOfFirst { it.id == selectedId }.takeIf { it >= 0 }
        ?: previousPage.coerceIn(0, (items.size - 1).coerceAtLeast(0))

fun List<Wallpaper>.surpriseWallpaper(random: Random = Random.Default): Wallpaper? =
    randomOrNull(random)
