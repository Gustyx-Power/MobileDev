package com.gdgocwidyatama.sukiwalls.ui.screens.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.ui.screens.home.spotlightPage
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlin.math.abs

@Composable
fun SpotlightCarousel(
    items: List<Wallpaper>,
    selectedId: String?,
    previousPage: Int,
    onSelectionChanged: (String, Int) -> Unit,
    onWallpaperClick: (Wallpaper) -> Unit,
    modifier: Modifier = Modifier,
    isVisible: Boolean = true,
) {
    if (items.isEmpty()) return
    var isPlaying by rememberSaveable { mutableStateOf(true) }
    // A changed ID sequence gets a pager aligned to the retained identity before publishing selection.
    key(items.map { it.id }) {
        val pager = rememberPagerState(initialPage = spotlightPage(items, selectedId, previousPage)) { items.size }
        var isTouched by remember { mutableStateOf(false) }
        SpotlightAutoplay(pager, enabled = isPlaying && isVisible && !isTouched && items.size > 1)
        val selectionChanged by rememberUpdatedState(onSelectionChanged)
        LaunchedEffect(pager) {
            snapshotFlow { pager.settledPage to pager.isScrollInProgress }
                .filter { !it.second }.map { it.first }.distinctUntilChanged().collect { page ->
                    items.getOrNull(page)?.let { selectionChanged(it.id, page) }
                }
        }
        val position = stringResource(R.string.home_spotlight_position, pager.settledPage + 1, items.size)
        Column(modifier.trackSpotlightTouch { isTouched = it }, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.home_spotlight), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                Text("${pager.settledPage + 1} / ${items.size}", style = MaterialTheme.typography.labelMedium)
                if (items.size > 1) IconButton(onClick = { isPlaying = !isPlaying },
                    modifier = Modifier.testTag("home_spotlight_autoplay")) {
                    Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        stringResource(if (isPlaying) R.string.home_spotlight_pause else R.string.home_spotlight_play))
                }
            }
            HorizontalPager(
                state = pager, key = { items[it].id },
                contentPadding = PaddingValues(horizontal = if (items.size > 1) 20.dp else 0.dp),
                pageSpacing = 10.dp, userScrollEnabled = items.size > 1,
                modifier = Modifier.fillMaxWidth().testTag("home_spotlight").semantics { stateDescription = position },
            ) { page ->
                val offset = (pager.currentPage - page) + pager.currentPageOffsetFraction
                FeaturedWallpaper(
                    wallpaper = items[page], onClick = { onWallpaperClick(items[page]) },
                    pageOffset = offset, settled = pager.settledPage == page && !pager.isScrollInProgress,
                    modifier = Modifier.graphicsLayer {
                        val scale = 1f - 0.05f * abs(offset).coerceIn(0f, 1f)
                        scaleX = scale
                        scaleY = scale
                    },
                )
            }
            if (items.size > 1) SpotlightPageIndicator(pager, items.size)
        }
    }
}
