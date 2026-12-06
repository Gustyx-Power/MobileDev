package com.gdgocwidyatama.sukiwalls.ui.screens.preview.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.gdgocwidyatama.sukiwalls.R

@Composable
internal fun PreviewTopBar(
    onBackClick: () -> Unit,
    onInfoClick: () -> Unit,
    modifier: Modifier = Modifier,
    onApplyClick: () -> Unit = {},
    applyEnabled: Boolean = true,
) {
    Row(modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        val floatingButton = Modifier.size(48.dp).background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
        IconButton(onClick = onBackClick, modifier = floatingButton.testTag("preview_back")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.action_back),
                tint = MaterialTheme.colorScheme.onSurface)
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onInfoClick, modifier = floatingButton.testTag("preview_info")) {
            Icon(Icons.Rounded.Info, stringResource(R.string.preview_info_title),
                tint = MaterialTheme.colorScheme.onSurface)
        }
        FilledTonalButton(onClick = onApplyClick, enabled = applyEnabled,
            modifier = Modifier.padding(start = 8.dp).heightIn(min = 48.dp).testTag("preview_apply")) {
            Text(stringResource(R.string.lockscreen_action_done))
        }
    }
}
