package com.gdgocwidyatama.sukiwalls.ui.screens.home

import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperDiscoveryTest {
    private val catalog = listOf(
        Wallpaper("ocean", "Ocean Flow", "Suki Studio", "Abstract", tags = listOf("Blue", "Glass")),
        Wallpaper("dunes", "Warm Dunes", "Mira", "Nature", tags = listOf("Sand", "Minimal")),
        Wallpaper("night", "City Lights", "Suki Studio", "Photography", tags = listOf("Night", "Blue")),
    )

    @Test fun `spotlight handles empty single and nonpositive limits`() {
        assertTrue(emptyList<Wallpaper>().spotlightWallpapers().isEmpty())
        assertEquals(listOf("ocean"), listOf(catalog[0]).spotlightWallpapers().map { it.id })
        assertTrue(catalog.spotlightWallpapers(0).isEmpty())
    }

    @Test fun `spotlight starts bundled and prioritizes unique categories deterministically`() {
        val items = listOf(catalog[0], catalog[0].copy(id = "same-category"), catalog[1], catalog[2],
            catalog[0].copy(id = "bundled", drawableResId = 42), catalog[1].copy(id = "extra"), catalog[0])
        assertEquals(listOf("bundled", "dunes", "night", "ocean", "same-category"), items.spotlightWallpapers().map { it.id })
        assertEquals(listOf("bundled", "dunes", "night", "ocean", "same-category"), items.spotlightWallpapers().map { it.id })
    }

    @Test fun `spotlight deduplicates ids and respects explicit smaller limit`() {
        assertEquals(listOf("ocean", "dunes"), (catalog + catalog).spotlightWallpapers(2).map { it.id })
        assertEquals(3, (catalog + catalog).spotlightWallpapers().size)
    }

    @Test fun `spotlight keeps active identity after insertion or reorder`() {
        assertEquals(2, spotlightPage(listOf(catalog[2], catalog[0], catalog[1]), "dunes", 1))
        assertEquals(2, spotlightPage(listOf(catalog[2].copy(id = "insert")) + catalog, "dunes", 1))
    }

    @Test fun `spotlight removal clamps to a valid neighbor`() {
        assertEquals(1, spotlightPage(catalog.take(2), "removed", 4))
        assertEquals(0, spotlightPage(catalog, null, -2))
        assertEquals(0, spotlightPage(emptyList(), "removed", 4))
    }

    @Test
    fun `search finds title author category and tags ignoring case and padding`() {
        val cases = mapOf(
            "  OCEAN  " to listOf("ocean"),
            "mira" to listOf("dunes"),
            "photography" to listOf("night"),
            "glass" to listOf("ocean"),
            "blue" to listOf("ocean", "night"),
        )
        cases.forEach { (query, expected) ->
            assertEquals(query, expected, catalog.discoverWallpapers(query).map { it.id })
        }
    }

    @Test
    fun `search terms and selected category narrow the same collection`() {
        assertEquals(listOf("ocean"), catalog.discoverWallpapers("suki blue", "Abstract").map { it.id })
        assertTrue(catalog.discoverWallpapers("blue", "Nature").isEmpty())
    }

    @Test
    fun `blank query keeps catalog order and unknown category resets to all`() {
        assertEquals(listOf("ocean", "dunes", "night"), catalog.discoverWallpapers(" \n ").map { it.id })
        assertEquals(listOf("ocean", "night"), catalog.discoverWallpapers("blue", "Removed").map { it.id })
    }

    @Test
    fun `categories are unique nonblank and retain catalog ordering`() {
        val withDuplicates = catalog + catalog[0].copy(id = "extra") + catalog[0].copy(id = "blank", category = " ")
        assertEquals(listOf("Abstract", "Nature", "Photography"), withDuplicates.wallpaperCategories())
    }

    @Test
    fun `featured selection prefers an offline wallpaper and handles empty collections`() {
        val offline = catalog[1].copy(drawableResId = 42)
        assertEquals("dunes", (catalog + offline).featuredWallpaper()?.id)
        assertEquals("ocean", catalog.featuredWallpaper()?.id)
        assertNull(emptyList<Wallpaper>().featuredWallpaper())
        assertTrue(emptyList<Wallpaper>().discoverWallpapers("blue").isEmpty())
    }

    @Test
    fun `surprise belongs to visible results and is safe when none match`() {
        val visible = catalog.discoverWallpapers("blue")
        repeat(12) { seed ->
            assertTrue(visible.surpriseWallpaper(Random(seed))?.id in listOf("ocean", "night"))
        }
        assertEquals("dunes", listOf(catalog[1]).surpriseWallpaper(Random(1))?.id)
        assertNull(emptyList<Wallpaper>().surpriseWallpaper(Random(1)))
    }
}
