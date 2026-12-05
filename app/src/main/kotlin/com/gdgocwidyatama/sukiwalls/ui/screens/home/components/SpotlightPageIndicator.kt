package com.gdgocwidyatama.sukiwalls.ui.screens.home.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R
import kotlinx.coroutines.launch

@Composable
internal fun SpotlightPageIndicator(pager: PagerState, count: Int) {
    val scope = rememberCoroutineScope()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center) {
        IconButton(enabled = pager.settledPage > 0 && !pager.isScrollInProgress,
            modifier = Modifier.testTag("home_spotlight_previous"),
            onClick = { scope.launch { pager.animateScrollToPage(pager.settledPage - 1) } }) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.home_spotlight_previous))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.clearAndSetSemantics { }) {
            repeat(count) { page ->
                val active = page == pager.settledPage
                val width by animateDpAsState(if (active) 24.dp else 6.dp, label = "spotlightDot")
                Box(Modifier.width(width).height(6.dp).background(
                    if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, CircleShape))
            }
        }
        IconButton(enabled = pager.settledPage < count - 1 && !pager.isScrollInProgress,
            modifier = Modifier.testTag("home_spotlight_next"),
            onClick = { scope.launch { pager.animateScrollToPage(pager.settledPage + 1) } }) {
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, stringResource(R.string.home_spotlight_next))
        }
    }
}
