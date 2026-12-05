package com.gdgocwidyatama.sukiwalls.ui.screens.contributors.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.ui.components.expressive.EntranceMotion
import com.gdgocwidyatama.sukiwalls.ui.components.expressive.SukiEmblem

@Composable
fun AboutHero(modifier: Modifier = Modifier) {
    EntranceMotion(modifier) {
        Surface(shape = RoundedCornerShape(36.dp, 36.dp, 12.dp, 36.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer) {
            Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.about_based_by), style = MaterialTheme.typography.bodySmall)
                    }
                    SukiEmblem(Modifier.size(64.dp).rotate(-12f),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary)
                }
                Text(stringResource(R.string.about_hero_title), style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.about_hero_body), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
