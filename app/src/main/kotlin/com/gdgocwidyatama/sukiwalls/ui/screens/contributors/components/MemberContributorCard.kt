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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.gdgocwidyatama.sukiwalls.ui.components.NetworkImage
import com.gdgocwidyatama.sukiwalls.ui.components.expressive.EntranceMotion
import com.gdgocwidyatama.sukiwalls.ui.components.expressive.expressiveClickable

@Composable
fun MemberContributorCard(member: Contributor, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val label = stringResource(R.string.about_open_profile, member.name)
    val shape = RoundedCornerShape(30.dp)
    EntranceMotion(modifier) {
        Surface(shape = shape, color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.fillMaxWidth().clip(shape).testTag("about_member")
                .expressiveClickable(onClickLabel = label) { uriHandler.openUri(member.github) }) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(60.dp).clip(CircleShape)) {
                        NetworkImage(url = member.avatarUrl,
                            errorFallback = { ContributorInitial(member.avatarLetter) })
                    }
                    Text(stringResource(R.string.about_member_eyebrow),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1f).padding(horizontal = 14.dp))
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(20.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(member.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(member.role, style = MaterialTheme.typography.titleSmall)
                }
                Text("github.com/Gustyx-Power", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
