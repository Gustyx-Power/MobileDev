package com.gdgocwidyatama.sukiwalls.ui.navigation

import androidx.compose.runtime.saveable.SaverScope
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.PreviewCollectionSaver
import org.junit.Assert.assertEquals
import org.junit.Test

class SavedPreviewStateTest {
    private val scope = object : SaverScope {
        override fun canBeSaved(value: Any) = true
    }
    private val opened = Wallpaper(
        id = "removed-from-catalog", title = "Ocean", author = "Artist", category = "Nature",
        imageUrl = "https://example.com/preview", thumbUrl = "https://example.com/thumb",
        downloadUrl = "https://example.com/original", drawableResId = 7, tags = listOf("blue", "sea"),
    )

    @Test fun `recreation restores preview with the captured image even when the catalog changes`() {
        val saved = with(AppScreenSaver) { scope.save(AppScreen.Preview(opened)) }!!
        assertEquals(AppScreen.Preview(opened), AppScreenSaver.restore(saved))
    }

    @Test fun `recreation keeps the browsed collection order and original image URLs`() {
        val later = opened.copy(id = "later", downloadUrl = "https://example.com/later-original")
        val original = mutableListOf(opened, later)
        val saved = with(PreviewCollectionSaver) { scope.save(original) }!!
        original.clear()
        assertEquals(listOf(opened, later), PreviewCollectionSaver.restore(saved))
    }

    @Test fun `saving navigation preserves settings and the selected main tab`() {
        listOf(AppScreen.Settings, AppScreen.MainTab(SukiTab.HOME), AppScreen.MainTab(SukiTab.CONTRIBUTORS)).forEach { screen ->
            val saved = with(AppScreenSaver) { scope.save(screen) }!!
            assertEquals(screen, AppScreenSaver.restore(saved))
        }
    }
}
