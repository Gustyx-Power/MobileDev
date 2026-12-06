package com.gdgocwidyatama.sukiwalls.ui.screens.preview.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenConfig
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.theme.SukiTheme

internal enum class PreviewMode { LOCK, HOME }

@Composable
internal fun PreviewStudioContent(
    wallpapers: List<Wallpaper>,
    pagerState: PagerState,
    wallpaper: Wallpaper,
    mode: PreviewMode,
    config: LockscreenConfig,
    onModeChange: (PreviewMode) -> Unit,
    onCustomize: (ClockCustomizationTab) -> Unit,
    onShadingChange: (Boolean) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBackClick: () -> Unit,
    onInfoClick: () -> Unit,
    onApplyClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSaveClick: () -> Unit = {},
    saveEnabled: Boolean = true,
    isSaving: Boolean = false,
    isSaved: Boolean = false,
    applyEnabled: Boolean = true,
    saveFeedback: @Composable () -> Unit = {},
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { insets ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(insets)
            .windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp)) {
            val wide = maxWidth >= 600.dp
            val largeText = LocalDensity.current.fontScale > 1.3f
            val detailsMaxHeight = maxHeight * if (largeText) 0.37f else 0.22f
            val scroll = rememberScrollState()
            val density = LocalDensity.current
            var dockHeight by remember { mutableStateOf(64.dp) }
            val preview: @Composable (Modifier) -> Unit = { paneModifier ->
                PreviewPane(wallpapers, pagerState, mode, config, onModeChange,
                    wallpaper, onBackClick, onInfoClick, onApplyClick, applyEnabled && !pagerState.isScrollInProgress,
                    paneModifier)
            }
            val details: @Composable (Modifier) -> Unit = { detailsModifier ->
                WallpaperDetails(wallpaper, pagerState, mode, config, onCustomize, onShadingChange,
                    onModeChange, onPrevious, onNext, onSaveClick, saveEnabled && !pagerState.isScrollInProgress,
                    isSaving, isSaved, { dockHeight = with(density) { it.toDp() } }, detailsModifier)
            }
            if (wide) {
                Row(
                     modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    preview(Modifier.weight(1f).fillMaxSize())
                    details(Modifier.weight(1f).widthIn(max = 480.dp).verticalScroll(scroll))
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    preview(Modifier.weight(1f).fillMaxWidth())
                    details(Modifier.heightIn(max = detailsMaxHeight)
                        .verticalScroll(scroll))
                }
            }
            Box(Modifier.align(if (wide) Alignment.BottomEnd else Alignment.BottomCenter)
                .padding(bottom = dockHeight + 8.dp).widthIn(max = 480.dp)
                .heightIn(max = maxHeight * 0.8f).verticalScroll(rememberScrollState())) {
                saveFeedback()
            }
        }
    }
}

@Composable
private fun PreviewPane(
    wallpapers: List<Wallpaper>,
    pager: PagerState,
    mode: PreviewMode,
    config: LockscreenConfig,
    onModeChange: (PreviewMode) -> Unit,
    wallpaper: Wallpaper,
    onBackClick: () -> Unit,
    onInfoClick: () -> Unit,
    onApplyClick: () -> Unit,
    applyEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    var topControlsHeight by remember { mutableStateOf(0.dp) }
    var bottomControlsHeight by remember { mutableStateOf(0.dp) }
    BoxWithConstraints(modifier, contentAlignment = Alignment.TopCenter) {
        // A short window scrolls a readable card rather than shrinking its controls.
        val cardWidth = minOf(maxWidth, maxOf(280.dp, maxHeight * (9f / 16f)))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.width(cardWidth).aspectRatio(9f / 16f)) {
        HorizontalPager(
            state = pager,
            key = { wallpapers[it].id },
            modifier = Modifier.fillMaxSize().testTag("preview_wallpapers"),
            pageSpacing = 16.dp,
        ) { page ->
            PreviewCanvasCard(wallpapers[page], config, mode,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = topControlsHeight + 12.dp, bottom = bottomControlsHeight + 16.dp))
        }
        PreviewTopBar(onBackClick, onInfoClick, onApplyClick = onApplyClick, applyEnabled = applyEnabled,
            modifier = Modifier.align(Alignment.TopCenter).onSizeChanged {
                topControlsHeight = with(density) { it.height.toDp() }
            })
        Column(Modifier.align(Alignment.BottomCenter).onSizeChanged {
            bottomControlsHeight = with(density) { it.height.toDp() }
        }.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(wallpaper.title, style = MaterialTheme.typography.titleSmall,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() }.testTag("preview_wallpaper_title"))
                    Text(stringResource(R.string.preview_crafted_by, wallpaper.author),
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Row(Modifier.selectableGroup().padding(4.dp)) {
                    PreviewMode.entries.forEach { value ->
                        Surface(shape = CircleShape,
                            color = if (mode == value) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.testTag("preview_mode_${value.name.lowercase()}")
                                 .selectable(mode == value, role = Role.RadioButton, onClick = { onModeChange(value) })) {
                            Text(stringResource(if (value == PreviewMode.LOCK) R.string.preview_mode_lock else R.string.preview_mode_home),
                                 modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 14.dp),
                                style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
        }
        }
    }
}

@Composable
private fun WallpaperDetails(
    wallpaper: Wallpaper,
    pager: PagerState,
    mode: PreviewMode,
    config: LockscreenConfig,
    onCustomize: (ClockCustomizationTab) -> Unit,
    onShadingChange: (Boolean) -> Unit,
    onModeChange: (PreviewMode) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSaveClick: () -> Unit,
    saveEnabled: Boolean,
    isSaving: Boolean,
    isSaved: Boolean,
    onDockHeightChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrevious, enabled = pager.settledPage > 0 && !pager.isScrollInProgress,
                modifier = Modifier.testTag("preview_previous")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.preview_previous))
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.preview_position, pager.settledPage + 1, pager.pageCount),
                    style = MaterialTheme.typography.labelLarge)
                Text(stringResource(if (mode == PreviewMode.LOCK) R.string.preview_lock_simulation else R.string.preview_home_simulation),
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onNext, enabled = pager.settledPage < pager.pageCount - 1 && !pager.isScrollInProgress,
                modifier = Modifier.testTag("preview_next")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, stringResource(R.string.preview_next))
            }
        }
        Box(Modifier.onSizeChanged { onDockHeightChange(it.height) }) {
        PreviewCustomizationPanel(mode, config, onCustomize, onShadingChange,
            onLockModeClick = { onModeChange(PreviewMode.LOCK) }, onSaveClick = onSaveClick,
            saveEnabled = saveEnabled, isSaving = isSaving, isSaved = isSaved)
        }
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Preview(showBackground = true, heightDp = 1000, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun StudioPreview() {
    val sample = Wallpaper("studio", "Ocean in slow motion", "Suki Studio", "Nature", drawableResId = R.drawable.hyperos_ocean_blue)
    SukiTheme(dynamicColor = false) {
        PreviewStudioContent(listOf(sample), rememberPagerState { 1 }, sample, PreviewMode.LOCK,
            LockscreenConfig(), {}, {}, {}, {}, {}, {}, {}, {})
    }
}
