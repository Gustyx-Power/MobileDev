package com.gdgocwidyatama.sukiwalls.ui.screens.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.data.repository.CatalogError
import com.gdgocwidyatama.sukiwalls.data.repository.WallpaperCatalogState
import com.gdgocwidyatama.sukiwalls.theme.SukiTheme

@Composable
fun CatalogStatusCard(state: WallpaperCatalogState, onRefresh: () -> Unit, modifier: Modifier = Modifier) {
    val title = when {
        state.isRefreshing -> R.string.catalog_loading_title
        state.error != null -> R.string.catalog_error_title
        state.isCached -> R.string.catalog_cached_title
        else -> R.string.catalog_ready_title
    }
    val description = when {
        state.isRefreshing -> stringResource(R.string.catalog_loading_body)
        state.error == CatalogError.STORAGE -> stringResource(R.string.catalog_storage_error)
        state.error != null -> stringResource(if (state.isCached) R.string.catalog_error_cached else R.string.catalog_error_fallback)
        state.isCached -> stringResource(R.string.catalog_cached_body)
        state.remoteCount == 0 -> stringResource(R.string.catalog_empty_remote)
        else -> pluralStringResource(R.plurals.catalog_remote_count, state.remoteCount, state.remoteCount)
    }
    Surface(
        modifier = modifier.fillMaxWidth().testTag("catalog_status"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(stringResource(title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FilledTonalIconButton(
                onClick = onRefresh,
                enabled = !state.isRefreshing,
                modifier = Modifier.size(48.dp).testTag("catalog_refresh"),
            ) {
                if (state.isRefreshing) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        Icons.Rounded.Refresh,
                        contentDescription = stringResource(if (state.error != null) R.string.catalog_retry else R.string.catalog_refresh),
                    )
                }
            }
        }
    }
}

@Preview(name = "Catalog • ready", showBackground = true)
@Preview(name = "Catalog • dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CatalogReadyPreview() {
    SukiTheme(dynamicColor = false) { CatalogStatusCard(WallpaperCatalogState(remoteCount = 20), {}) }
}

@Preview(name = "Catalog • loading", showBackground = true)
@Composable
private fun CatalogLoadingPreview() {
    SukiTheme(dynamicColor = false) { CatalogStatusCard(WallpaperCatalogState(isRefreshing = true), {}) }
}

@Preview(name = "Catalog • offline", showBackground = true)
@Composable
private fun CatalogOfflinePreview() {
    SukiTheme(dynamicColor = false) {
        CatalogStatusCard(WallpaperCatalogState(remoteCount = 20, isCached = true, error = CatalogError.CONNECTION), {})
    }
}
