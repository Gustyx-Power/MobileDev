package com.gdgocwidyatama.sukiwalls.ui.screens.contributors

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.data.model.Contributor
import com.gdgocwidyatama.sukiwalls.data.repository.ContributorRepository
import com.gdgocwidyatama.sukiwalls.data.repository.localContributors
import com.gdgocwidyatama.sukiwalls.data.repository.memberContributor
import com.gdgocwidyatama.sukiwalls.data.repository.prototypeContributors
import com.gdgocwidyatama.sukiwalls.ui.components.SukiScreenScaffold
import com.gdgocwidyatama.sukiwalls.ui.screens.contributors.components.AboutHero
import com.gdgocwidyatama.sukiwalls.ui.screens.contributors.components.AboutCommunityCards
import com.gdgocwidyatama.sukiwalls.ui.screens.contributors.components.MemberContributorCard
import com.gdgocwidyatama.sukiwalls.ui.screens.contributors.components.PeopleBehindCard
import com.gdgocwidyatama.sukiwalls.ui.screens.contributors.components.ProjectLinkCard

@Composable
fun ContributorsScreen(
    contributors: List<Contributor>,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) {
        ContributorRepository.refreshIfNeeded()
    }
    val people = remember(contributors) { prototypeContributors(contributors) }

    SukiScreenScaffold(
        title = stringResource(R.string.about_title),
        subtitle = stringResource(R.string.about_subtitle),
        modifier = modifier,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item(key = "hero") { AboutHero() }
            item(key = "community") { AboutCommunityCards() }
            item(key = "people") { PeopleBehindCard(people) }
            item(key = "member") { MemberContributorCard(memberContributor) }
            item(key = "project") { ProjectLinkCard() }
        }
    }
}

@Preview(name = "About • light", showBackground = true)
@Preview(name = "About • dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AboutPreview() {
    com.gdgocwidyatama.sukiwalls.theme.SukiTheme(dynamicColor = false) {
        ContributorsScreen(localContributors())
    }
}
