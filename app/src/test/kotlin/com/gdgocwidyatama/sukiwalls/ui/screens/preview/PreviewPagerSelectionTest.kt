package com.gdgocwidyatama.sukiwalls.ui.screens.preview

import androidx.compose.foundation.pager.PagerState
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenClockStyle
import org.junit.Assert.*
import org.junit.Test

class PreviewPagerSelectionTest {
    @Test fun `browsing a wallpaper synchronizes every clock style before switching layers`() {
        val pagers = LockscreenClockStyle.entries.associateWith { PagerState { 20 } }
        val selection = PreviewPagerSelection(pagers)
        val source = pagers.getValue(LockscreenClockStyle.KLASIK)
        source.requestScrollToPage(7)

        selection.onWallpaperChanged(LockscreenClockStyle.KLASIK, source.currentPage)

        assertEquals(7, selection.wallpaperIndex)
        pagers.values.forEach { assertEquals(7, it.currentPage) }
    }

    @Test fun `browsing another clock style replaces remembered pages in previous styles`() {
        val pagers = LockscreenClockStyle.entries.associateWith { PagerState { 20 } }
        val selection = PreviewPagerSelection(pagers)
        pagers.getValue(LockscreenClockStyle.KLASIK).requestScrollToPage(2)
        selection.onWallpaperChanged(LockscreenClockStyle.KLASIK, 2)
        pagers.getValue(LockscreenClockStyle.ROMBO).requestScrollToPage(12)

        selection.onWallpaperChanged(LockscreenClockStyle.ROMBO, 12)

        assertEquals(12, selection.wallpaperIndex)
        pagers.values.forEach { assertEquals(12, it.currentPage) }
    }
}
