package com.gdgocwidyatama.sukiwalls.ui.screens.contributors.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.data.model.Contributor
import com.gdgocwidyatama.sukiwalls.data.repository.identity
import com.gdgocwidyatama.sukiwalls.data.repository.studyJamSpeaker
import com.gdgocwidyatama.sukiwalls.ui.components.NetworkImage
import com.gdgocwidyatama.sukiwalls.ui.components.expressive.EntranceMotion
import com.gdgocwidyatama.sukiwalls.ui.components.expressive.expressiveClickable

@Composable
fun PeopleBehindCard(people: List<Contributor>, modifier: Modifier = Modifier) {
    EntranceMotion(modifier) {
        Surface(shape = RoundedCornerShape(30.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth().testTag("about_people")) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Text(stringResource(R.string.about_contributors_title), style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                people.forEachIndexed { index, person ->
                    key(person.identity()) {
                        if (index > 0) HorizontalDivider()
                        PrototypeContributor(person)
                    }
                }
            }
        }
    }
}

@Composable
private fun PrototypeContributor(person: Contributor) {
    val uriHandler = LocalUriHandler.current
    val label = stringResource(R.string.about_open_profile, person.name)
    val isSpeaker = person.identity() == studyJamSpeaker.identity()
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
        .testTag("about_person_${person.identity()}")
        .expressiveClickable(onClickLabel = label) { uriHandler.openUri(person.github) }
        .padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(if (isSpeaker) 60.dp else 42.dp).clip(CircleShape)) {
                if (person.avatarUrl.isNullOrBlank()) ContributorInitial(person.avatarLetter)
                else NetworkImage(url = person.avatarUrl, errorFallback = { ContributorInitial(person.avatarLetter) })
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (isSpeaker) stringResource(R.string.about_speaker_handle) else person.name,
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (isSpeaker) Text(stringResource(R.string.about_prototype_eyebrow),
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(20.dp))
        }
        if (isSpeaker) Text(person.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(person.role, style = MaterialTheme.typography.titleSmall)
        if (isSpeaker) Text(person.bio, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
