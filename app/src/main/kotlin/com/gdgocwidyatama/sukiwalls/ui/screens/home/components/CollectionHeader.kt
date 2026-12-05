package com.gdgocwidyatama.sukiwalls.ui.screens.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R

@Composable
fun CollectionHeader(count: Int, onSurprise: () -> Unit, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.home_collection), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                pluralStringResource(R.plurals.home_wallpaper_count, count, count),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FilledTonalButton(
            onClick = onSurprise,
            enabled = count > 0,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.heightIn(min = 48.dp).testTag("home_surprise"),
        ) {
            Icon(Icons.Rounded.Shuffle, null, modifier = Modifier.size(18.dp))
            Text(stringResource(R.string.home_surprise), modifier = Modifier.padding(start = 8.dp))
        }
    }
}
