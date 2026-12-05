package com.gdgocwidyatama.sukiwalls.ui.screens.preview

import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import org.junit.Assert.*
import org.junit.Test

class PreviewCollectionTest {
    @Test fun `API wallpaper beyond the first five opens as the first preview item`() {
        val catalog = (0..19).map { wallpaper("api-$it") }
        val selected = catalog[17]
        val preview = previewWallpapers(selected, catalog)
        assertSame(selected, preview.first())
        assertEquals(20, preview.size)
        assertEquals(listOf("api-17", "api-0", "api-1"), preview.take(3).map { it.id })
    }

    @Test fun `selected item missing after refresh remains available in preview`() {
        val selected = wallpaper("removed")
        assertEquals(listOf(selected, wallpaper("new")), previewWallpapers(selected, listOf(wallpaper("new"))))
        assertEquals(listOf(selected), previewWallpapers(selected, emptyList()))
    }

    @Test fun `preview keeps the selected object's image and unique catalog order`() {
        val selected = wallpaper("same").copy(imageUrl = "https://cdn.example/selected.webp")
        val preview = previewWallpapers(selected, listOf(wallpaper("one"), wallpaper("same"), wallpaper("one"), wallpaper("two")))
        assertEquals(listOf("same", "one", "two"), preview.map { it.id })
        assertSame(selected, preview.first())
        assertEquals("https://cdn.example/selected.webp", preview.first().imageUrl)
    }

    private fun wallpaper(id: String) = Wallpaper(id, id, "pavelc4", "wuthering-waves", "https://cdn.example/$id.webp")
}
