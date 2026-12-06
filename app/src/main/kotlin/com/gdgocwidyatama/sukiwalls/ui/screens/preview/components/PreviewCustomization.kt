package com.gdgocwidyatama.sukiwalls.ui.screens.preview.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenClockColor
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenClockStyle
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenConfig

internal enum class ClockCustomizationTab { STYLE, COLOR }

@Composable
internal fun PreviewCustomizationPanel(
    mode: PreviewMode,
    config: LockscreenConfig,
    onCustomize: (ClockCustomizationTab) -> Unit,
    onShadingChange: (Boolean) -> Unit,
    onLockModeClick: () -> Unit,
    onSaveClick: () -> Unit = {},
    saveEnabled: Boolean = true,
    isSaving: Boolean = false,
    isSaved: Boolean = false,
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.extraLarge) {
        val columns = if (LocalDensity.current.fontScale > 1.3f) 2 else 4
        Column(Modifier.padding(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            (0..3).chunked(columns).forEach { actions ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    actions.forEach { action ->
                        val label = stringResource(when (action) {
                            0 -> R.string.preview_clock_short
                            1 -> R.string.preview_color_short
                            2 -> R.string.preview_shading_short
                            else -> if (isSaving) R.string.preview_saving_short else if (isSaved) R.string.preview_saved_short else R.string.preview_save
                        })
                        val description = if (action == 2) stringResource(R.string.preview_shading) else label
                        val icon = when (action) {
                            0 -> Icons.Rounded.Schedule
                            1 -> Icons.Rounded.Palette
                            2 -> Icons.Rounded.Contrast
                            else -> if (isSaved) Icons.Rounded.CheckCircle else Icons.Rounded.Download
                        }
                        val tag = when (action) { 0 -> "preview_clock_style"; 1 -> "preview_clock_color"; 2 -> "preview_shading"; else -> "preview_save" }
                        val base = Modifier.weight(1f).testTag(tag).semantics { contentDescription = description }
                        val interaction = if (action == 2) {
                            base.toggleable(config.isDepthEnabled, role = Role.Switch, onValueChange = onShadingChange)
                        } else base
                        val content: @Composable () -> Unit = {
                            Column(Modifier.heightIn(min = 48.dp).padding(horizontal = 4.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                if (action == 3 && isSaving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                                else Icon(icon, null, modifier = Modifier.size(20.dp))
                                Text(label, style = MaterialTheme.typography.labelMedium, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        }
                        if (action == 2) {
                            Surface(modifier = interaction, shape = MaterialTheme.shapes.large,
                                color = if (config.isDepthEnabled) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer) { content() }
                        } else {
                            Surface(onClick = {
                                if (action == 3) onSaveClick() else {
                                    if (mode == PreviewMode.HOME) onLockModeClick()
                                    onCustomize(if (action == 0) ClockCustomizationTab.STYLE else ClockCustomizationTab.COLOR)
                                }
                            }, enabled = action != 3 || saveEnabled, modifier = interaction, shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surfaceContainer) { content() }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ClockCustomizationSheet(
    tab: ClockCustomizationTab,
    config: LockscreenConfig,
    onStyleChange: (LockscreenClockStyle) -> Unit,
    onColorChange: (LockscreenClockColor) -> Unit,
    onDismissRequest: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.testTag("preview_customize_sheet"),
    ) {
        Column {
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(if (tab == ClockCustomizationTab.STYLE) R.string.lockscreen_tab_style else R.string.lockscreen_tab_color),
                    style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.preview_clock_sheet_description), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (tab == ClockCustomizationTab.STYLE) {
                        val columns = if (LocalDensity.current.fontScale > 1.3f) 1 else 2
                        LockscreenClockStyle.entries.chunked(columns).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                row.forEach { style ->
                                    val selected = style == config.clockStyle
                                    Surface(
                                        modifier = Modifier.weight(1f).testTag("preview_style_${style.name.lowercase()}")
                                            .selectable(selected, role = Role.RadioButton, onClick = { onStyleChange(style) }),
                                        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = MaterialTheme.shapes.large,
                                        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                                    ) {
                                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Box(Modifier.fillMaxWidth().height(104.dp).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
                                                ScaledPreviewClock(style, LockscreenClockColor.DYNAMIC_MONET)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(style.displayName, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                                if (selected) Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(20.dp),
                                                    tint = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }
                                }
                                if (row.size < columns) Spacer(Modifier.weight(1f))
                            }
                        }
                    } else {
                        LockscreenClockColor.entries.forEach { color ->
                            val selected = color == config.clockColor
                            Surface(
                                modifier = Modifier.fillMaxWidth().testTag("preview_color_${color.name.lowercase()}")
                                    .selectable(selected, role = Role.RadioButton, onClick = { onColorChange(color) }),
                                shape = MaterialTheme.shapes.large,
                                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            ) {
                                Row(Modifier.heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Box(Modifier.size(32.dp).background(color.color ?: MaterialTheme.colorScheme.primary, CircleShape)
                                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape))
                                    Text(color.displayName, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                                    RadioButton(selected, onClick = null)
                                }
                            }
                        }
                    }
                }
            }
            Button(onClick = onDismissRequest, modifier = Modifier.fillMaxWidth().padding(24.dp).testTag("preview_customize_done")) {
                Text(stringResource(R.string.lockscreen_action_done), modifier = Modifier.padding(vertical = 8.dp))
            }
        }
    }
}
