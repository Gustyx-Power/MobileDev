package com.gdgocwidyatama.sukiwalls.data.cache

import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import java.io.File
import java.io.IOException
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileWallpaperCatalogCacheTest {
    @get:Rule val folder = TemporaryFolder()

    @Test fun `missing cache is distinct from a successful empty catalog`() {
        val file = File(folder.root, "catalog.json")
        val cache = FileWallpaperCatalogCache(file)
        assertNull(cache.read())
        cache.write(emptyList())
        assertEquals(emptyList<Wallpaper>(), FileWallpaperCatalogCache(file).read())
    }

    @Test fun `new cache instance reads all image variants from the persisted file`() {
        val file = File(folder.root, "nested/catalog.json")
        val items = listOf(Wallpaper("one", "One", "GDGoC", "wrc", "https://cdn.example/preview.webp", "https://cdn.example/thumb.webp", "https://cdn.example/full.jpg", tags = listOf("wrc")))
        FileWallpaperCatalogCache(file).write(items)
        assertEquals(items, FileWallpaperCatalogCache(file).read())
        assertEquals(listOf("catalog.json"), file.parentFile!!.list()!!.toList())
    }

    @Test fun `corrupt stored data is an error rather than a valid empty response`() {
        val file = folder.newFile("catalog.json").apply { writeText("{broken") }
        assertThrows(IOException::class.java) { FileWallpaperCatalogCache(file).read() }
    }

    @Test fun `failed replacement keeps the previous cache contents intact`() {
        val file = folder.newFile("catalog.json").apply { writeText("previous catalog") }
        File(folder.root, "catalog.json.tmp").mkdir()
        assertThrows(IOException::class.java) { FileWallpaperCatalogCache(file).write(emptyList()) }
        assertEquals("previous catalog", file.readText())
    }
}
