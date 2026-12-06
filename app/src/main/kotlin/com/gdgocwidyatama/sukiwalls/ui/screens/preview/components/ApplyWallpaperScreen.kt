package com.gdgocwidyatama.sukiwalls.ui.screens.preview.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenConfig
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.WallpaperApplyStatus
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.WallpaperApplyStage
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.WallpaperTarget

/** Only the explicit confirmation callback may apply a wallpaper. */
@Composable
internal fun ApplyWallpaperScreen(
    wallpaper: Wallpaper,
    config: LockscreenConfig,
    selectedTarget: WallpaperTarget?,
    status: WallpaperApplyStatus,
    onSelectTarget: (WallpaperTarget?) -> Unit,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    stage: WallpaperApplyStage = WallpaperApplyStage.PREPARING,
    onFeedbackDismissRequest: () -> Unit = onDismissRequest,
    onSuccess: () -> Unit = {},
) {
    val feedbackVisible = status != WallpaperApplyStatus.READY
    BackHandler {
        if (status == WallpaperApplyStatus.ERROR) onFeedbackDismissRequest()
        else if (!feedbackVisible) onDismissRequest()
    }
    Scaffold(modifier = modifier.fillMaxSize().testTag("apply_screen"),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentWindowInsets = WindowInsets.safeDrawing) { insets ->
        Column(Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDismissRequest, enabled = !feedbackVisible, modifier = Modifier.testTag("apply_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.action_back))
                }
                Text(stringResource(R.string.apply_sheet_title), style = MaterialTheme.typography.headlineSmall)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(wallpaper.title, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.apply_sheet_subtitle), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(PreviewMode.LOCK, PreviewMode.HOME).forEach { mode ->
                    val selected = selectedTarget == WallpaperTarget.BOTH ||
                        selectedTarget == (if (mode == PreviewMode.LOCK) WallpaperTarget.LOCK else WallpaperTarget.HOME)
                    Surface(modifier = Modifier.weight(1f).testTag("apply_target_${mode.name.lowercase()}")
                        .selectable(selected, enabled = !feedbackVisible, role = Role.Button, onClick = {
                            val next = !selected
                            val lock = if (mode == PreviewMode.LOCK) next else selectedTarget == WallpaperTarget.LOCK || selectedTarget == WallpaperTarget.BOTH
                            val home = if (mode == PreviewMode.HOME) next else selectedTarget == WallpaperTarget.HOME || selectedTarget == WallpaperTarget.BOTH
                            onSelectTarget(when {
                                lock && home -> WallpaperTarget.BOTH
                                lock -> WallpaperTarget.LOCK
                                home -> WallpaperTarget.HOME
                                else -> null
                            })
                        }), shape = MaterialTheme.shapes.large,
                        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(if (selected) 2.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)) {
                        Column(Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            PreviewCanvasCard(wallpaper, config, mode,
                                Modifier.fillMaxWidth().aspectRatio(9f / 16f))
                            Text(stringResource(if (mode == PreviewMode.LOCK) R.string.preview_mode_lock else R.string.preview_mode_home),
                                style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
                        }
                    }
                }
            }
            if (selectedTarget == null) Text(stringResource(R.string.apply_select_screen),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(stringResource(R.string.preview_apply_explanation), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onConfirm,
                enabled = !feedbackVisible && selectedTarget != null,
                modifier = Modifier.fillMaxWidth().testTag("apply_confirm")) {
                Text(stringResource(R.string.apply_confirm), modifier = Modifier.padding(vertical = 8.dp))
            }
        }
    }
    if (feedbackVisible) WallpaperApplyFeedbackDialog(wallpaper, selectedTarget, status, stage,
        onRetry = onConfirm, onDismissRequest = onFeedbackDismissRequest, onSuccess = onSuccess)
}
