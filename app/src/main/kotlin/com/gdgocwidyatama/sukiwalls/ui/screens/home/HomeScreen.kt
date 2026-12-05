package com.gdgocwidyatama.sukiwalls.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.data.repository.WallpaperCatalogState
import com.gdgocwidyatama.sukiwalls.ui.screens.home.components.CatalogStatusCard
import com.gdgocwidyatama.sukiwalls.ui.screens.home.components.CollectionHeader
import com.gdgocwidyatama.sukiwalls.ui.screens.home.components.EmptyCollection
import com.gdgocwidyatama.sukiwalls.ui.screens.home.components.SpotlightCarousel
import com.gdgocwidyatama.sukiwalls.ui.screens.home.components.HomeHeader
import com.gdgocwidyatama.sukiwalls.ui.screens.home.components.WallpaperCard
import com.gdgocwidyatama.sukiwalls.ui.screens.home.components.WallpaperCategoryRow
import com.gdgocwidyatama.sukiwalls.ui.screens.home.components.WallpaperSearchField

@Composable
fun HomeScreen(
    wallpapers: List<Wallpaper>,
    onWallpaperClick: (Wallpaper) -> Unit,
    onSettingsClick: () -> Unit,
    query: String,
    onQueryChanged: (String) -> Unit,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit,
    gridState: LazyGridState,
    catalogState: WallpaperCatalogState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    spotlightId: String? = null,
    spotlightPage: Int = 0,
    onSpotlightChanged: (String, Int) -> Unit = { _, _ -> },
) {
    val categories = remember(wallpapers) { wallpapers.wallpaperCategories() }
    val activeCategory = selectedCategory?.takeIf { it in categories }
    val visibleWallpapers = remember(wallpapers, query, activeCategory) { wallpapers.discoverWallpapers(query, activeCategory) }
    val spotlight = remember(wallpapers) { wallpapers.spotlightWallpapers() }
    val isSpotlightVisible by remember(gridState) {
        derivedStateOf { gridState.layoutInfo.visibleItemsInfo.any { it.key == "featured" } }
    }
    val focusManager = LocalFocusManager.current

    Scaffold(modifier = modifier, containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(156.dp),
            state = gridState,
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding().testTag("home_grid"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 116.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item(key = "header", span = { GridItemSpan(maxLineSpan) }, contentType = "header") {
                HomeHeader(onSettingsClick)
            }
            if (query.isBlank() && activeCategory == null && spotlight.isNotEmpty()) {
                item(key = "featured", span = { GridItemSpan(maxLineSpan) }, contentType = "featured") {
                    SpotlightCarousel(spotlight, spotlightId, spotlightPage, onSpotlightChanged, onWallpaperClick,
                        isVisible = isSpotlightVisible && !gridState.isScrollInProgress)
                }
            }
            item(key = "search", span = { GridItemSpan(maxLineSpan) }, contentType = "search") {
                WallpaperSearchField(query, onQueryChanged)
            }
            item(key = "categories", span = { GridItemSpan(maxLineSpan) }, contentType = "categories") {
                WallpaperCategoryRow(categories, activeCategory, onCategorySelected)
            }
            item(key = "catalog_status", span = { GridItemSpan(maxLineSpan) }, contentType = "catalog_status") {
                CatalogStatusCard(catalogState, onRefresh)
            }
            item(key = "collection", span = { GridItemSpan(maxLineSpan) }, contentType = "collection") {
                CollectionHeader(
                    count = visibleWallpapers.size,
                    onSurprise = {
                        focusManager.clearFocus()
                        visibleWallpapers.surpriseWallpaper()?.let(onWallpaperClick)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (visibleWallpapers.isEmpty()) {
                item(key = "empty", span = { GridItemSpan(maxLineSpan) }, contentType = "empty") {
                    EmptyCollection(
                        hasCatalog = wallpapers.isNotEmpty(),
                        onReset = {
                            focusManager.clearFocus()
                            onQueryChanged("")
                            onCategorySelected(null)
                        },
                    )
                }
            }
            itemsIndexed(visibleWallpapers, key = { _, wallpaper -> wallpaper.id }, contentType = { _, _ -> "wallpaper" }) { index, wallpaper ->
                WallpaperCard(
                    wallpaper = wallpaper,
                    onWallpaperClick = { focusManager.clearFocus(); onWallpaperClick(it) },
                    alternateShape = index % 2 == 1,
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

@Preview(name = "Home • light", showBackground = true)
@Preview(name = "Home • dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomePreview() {
    com.gdgocwidyatama.sukiwalls.theme.SukiTheme(dynamicColor = false) {
        HomeScreen(
            wallpapers = listOf(
                Wallpaper("amber", "Golden Ribbon", "Suki Studio", "Abstract", drawableResId = R.drawable.hyperos_amber_gold),
                Wallpaper("blue", "Ocean Flow", "Suki Studio", "Abstract", drawableResId = R.drawable.hyperos_ocean_blue),
            ),
            onWallpaperClick = {}, onSettingsClick = {}, query = "", onQueryChanged = {},
            selectedCategory = null, onCategorySelected = {}, gridState = rememberLazyGridState(),
            catalogState = WallpaperCatalogState(remoteCount = 20), onRefresh = {},
        )
    }
}

@Preview(name = "Home • no matches", showBackground = true)
@Composable
private fun HomeNoMatchesPreview() {
    com.gdgocwidyatama.sukiwalls.theme.SukiTheme(dynamicColor = false) {
        HomeScreen(
            listOf(Wallpaper("amber", "Golden Ribbon", "Suki Studio", "Abstract")), {}, {},
            "unicorn", {}, null, {}, rememberLazyGridState(), WallpaperCatalogState(), {},
        )
    }
}
