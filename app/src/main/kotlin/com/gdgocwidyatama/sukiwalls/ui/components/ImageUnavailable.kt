package com.gdgocwidyatama.sukiwalls.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R

enum class ImageFailurePresentation { COMPACT, EXPANDED }

@Composable
internal fun ImageUnavailable(
    offline: Boolean,
    onRetry: (() -> Unit)?,
    presentation: ImageFailurePresentation,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(12.dp).then(
                if (presentation == ImageFailurePresentation.EXPANDED) {
                    Modifier.verticalScroll(rememberScrollState())
                } else Modifier,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                if (offline) Icons.Rounded.CloudOff else Icons.Rounded.BrokenImage,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(if (presentation == ImageFailurePresentation.EXPANDED) 32.dp else 24.dp),
            )
            Text(
                stringResource(when {
                    onRetry == null -> R.string.image_unavailable
                    offline -> R.string.image_unavailable_offline
                    else -> R.string.image_load_failed
                }),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            onRetry?.let {
                TextButton(onClick = it, modifier = Modifier.testTag("image_retry")) {
                    Text(stringResource(R.string.image_retry))
                }
            }
        }
    }
}
