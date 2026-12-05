package com.gdgocwidyatama.sukiwalls.ui.screens.preview

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenClockStyle

internal class PreviewPagerSelection(
    private val pagers: Map<LockscreenClockStyle, PagerState>,
) {
    var wallpaperIndex by mutableIntStateOf(0)
        private set

    fun onWallpaperChanged(source: LockscreenClockStyle, page: Int) {
        wallpaperIndex = page
        pagers.forEach { (style, pager) ->
            if (style != source && pager.currentPage != page) pager.requestScrollToPage(page)
        }
    }
}
