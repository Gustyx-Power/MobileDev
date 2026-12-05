package com.gdgocwidyatama.sukiwalls.ui.screens.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.data.repository.AppThemeMode
import com.gdgocwidyatama.sukiwalls.ui.components.expressive.WallpaperCollage
import com.gdgocwidyatama.sukiwalls.ui.screens.setup.components.SetupHeader
import com.gdgocwidyatama.sukiwalls.ui.screens.setup.components.ThemeModePicker
import com.gdgocwidyatama.sukiwalls.ui.screens.setup.components.ThemePreview

@Composable
internal fun SetupPageHeader(page: Int) {
    val (eyebrow, title, subtitle) = when (page) {
        0 -> Triple(R.string.setup_welcome_eyebrow, R.string.setup_welcome_title, R.string.setup_welcome_subtitle)
        1 -> Triple(R.string.setup_theme_eyebrow, R.string.setup_theme_title, R.string.setup_theme_subtitle)
        else -> Triple(R.string.setup_done_eyebrow, R.string.setup_done_title, R.string.setup_done_subtitle)
    }
    SetupHeader(stringResource(eyebrow), stringResource(title), stringResource(subtitle))
}

@Composable
internal fun SetupPageArtwork(
    page: Int,
    artworkIndex: Int,
    onRemix: () -> Unit,
    currentThemeMode: AppThemeMode,
    onThemeModeSelected: (AppThemeMode) -> Unit,
) {
    when (page) {
        1 -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ThemePreview()
            Text(
                stringResource(R.string.setup_preview_caption),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            ThemeModePicker(currentThemeMode, onThemeModeSelected)
        }
        else -> Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            WallpaperCollage(artworkIndex, onRemix, Modifier.fillMaxWidth().height(280.dp))
            if (page == 2) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(28.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(stringResource(R.string.setup_ready_badge), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "${stringResource(R.string.setup_ready_explore)}  →  ${stringResource(R.string.setup_ready_play)}  →  ${stringResource(R.string.setup_ready_apply)}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
