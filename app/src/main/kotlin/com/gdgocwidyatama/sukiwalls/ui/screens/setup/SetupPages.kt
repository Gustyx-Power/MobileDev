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
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenClockStyle
import com.gdgocwidyatama.sukiwalls.ui.components.expressive.EntranceMotion
import com.gdgocwidyatama.sukiwalls.ui.components.expressive.WallpaperCollage
import com.gdgocwidyatama.sukiwalls.ui.screens.setup.components.SetupHeader
import com.gdgocwidyatama.sukiwalls.ui.screens.setup.components.ThemeModePicker
import com.gdgocwidyatama.sukiwalls.ui.screens.setup.components.ThemePreview
import com.gdgocwidyatama.sukiwalls.ui.screens.setup.components.LockscreenPlayground

@Composable
internal fun SetupPageHeader(page: SetupStep) {
    SetupHeader(stringResource(page.eyebrow), stringResource(page.title), stringResource(page.subtitle))
}

@Composable
internal fun SetupPageArtwork(
    page: SetupStep,
    artworkIndex: Int,
    onRemix: () -> Unit,
    currentThemeMode: AppThemeMode,
    onThemeModeSelected: (AppThemeMode) -> Unit,
    clockStyle: LockscreenClockStyle,
    onClockStyleSelected: (LockscreenClockStyle) -> Unit,
) {
    when (page) {
        SetupStep.APPEARANCE -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ThemePreview(currentThemeMode)
            Text(
                stringResource(R.string.setup_preview_caption),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            ThemeModePicker(currentThemeMode, onThemeModeSelected)
        }
        SetupStep.LOCKSCREEN -> LockscreenPlayground(clockStyle, onClockStyleSelected)
        else -> EntranceMotion { Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            WallpaperCollage(artworkIndex, onRemix, Modifier.fillMaxWidth().height(280.dp))
            if (page == SetupStep.READY) {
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
        } }
    }
}
