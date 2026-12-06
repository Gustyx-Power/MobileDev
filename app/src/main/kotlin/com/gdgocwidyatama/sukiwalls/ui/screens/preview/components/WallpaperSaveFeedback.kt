package com.gdgocwidyatama.sukiwalls.ui.screens.preview.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.WallpaperSaveFailure
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.WallpaperSaveStatus
import kotlinx.coroutines.delay

@Composable
internal fun WallpaperSaveFeedback(
    title: String,
    status: WallpaperSaveStatus,
    failure: WallpaperSaveFailure,
    onRetry: () -> Unit,
    onOpen: () -> Unit,
    onOpenSettings: () -> Unit = {},
    eventKey: Int = 0,
    visible: Boolean = true,
    onDismiss: () -> Unit = {},
) {
    if (status == WallpaperSaveStatus.READY || status == WallpaperSaveStatus.SAVING ||
        status == WallpaperSaveStatus.PERMISSION || !visible) return
    var showing by rememberSaveable(title, status, failure, eventKey) { mutableStateOf(true) }
    val accessibility = LocalAccessibilityManager.current
    LaunchedEffect(title, status, failure, eventKey) {
        val duration = if (status == WallpaperSaveStatus.ERROR) 10_000L else 4_000L
        delay(accessibility?.calculateRecommendedTimeoutMillis(duration,
            containsIcons = true, containsText = true, containsControls = true) ?: duration)
        showing = false
        onDismiss()
    }
    if (!showing) return
    val message = when (status) {
        WallpaperSaveStatus.SAVING -> R.string.preview_save_progress
        WallpaperSaveStatus.PERMISSION -> R.string.preview_save_wait_permission
        WallpaperSaveStatus.SUCCESS -> R.string.preview_save_success
        else -> when (failure) {
            WallpaperSaveFailure.PERMISSION -> R.string.preview_save_permission
            WallpaperSaveFailure.PERMISSION_SETTINGS -> R.string.preview_save_permission_settings
            WallpaperSaveFailure.SOURCE -> R.string.preview_save_source_error
            WallpaperSaveFailure.INTERRUPTED -> R.string.preview_save_interrupted
            WallpaperSaveFailure.STORAGE -> R.string.preview_save_error
        }
    }
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth().testTag("preview_save_feedback")) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(message, title), style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            when (status) {
                WallpaperSaveStatus.SAVING -> LinearProgressIndicator(Modifier.fillMaxWidth())
                WallpaperSaveStatus.SUCCESS -> TextButton(onClick = onOpen, modifier = Modifier.testTag("preview_save_open")) {
                    Text(stringResource(R.string.preview_save_open))
                }
                WallpaperSaveStatus.ERROR -> {
                    if (failure == WallpaperSaveFailure.PERMISSION_SETTINGS) {
                        TextButton(onClick = onOpenSettings, modifier = Modifier.testTag("preview_save_settings")) {
                            Text(stringResource(R.string.preview_save_settings))
                        }
                    }
                    TextButton(onClick = onRetry, modifier = Modifier.testTag("preview_save_retry")) {
                        Text(stringResource(R.string.preview_save_retry))
                    }
                }
                else -> Unit
            }
        }
    }
}
