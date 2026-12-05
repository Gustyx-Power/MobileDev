package com.gdgocwidyatama.sukiwalls.ui.screens.setup

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.data.repository.AppThemeMode
import com.gdgocwidyatama.sukiwalls.theme.SukiTheme
import com.gdgocwidyatama.sukiwalls.ui.components.expressive.SukiEmblem
import com.gdgocwidyatama.sukiwalls.ui.screens.setup.components.SetupBottomBar

@Composable
fun SetupScreen(
    currentThemeMode: AppThemeMode,
    onThemeModeSelected: (AppThemeMode) -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var artworkIndex by rememberSaveable { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current
    BackHandler(enabled = step > 0) { step -= 1 }

    SetupContent(
        step = step,
        artworkIndex = artworkIndex,
        currentThemeMode = currentThemeMode,
        onThemeModeSelected = onThemeModeSelected,
        onRemix = {
            artworkIndex = (artworkIndex + 1) % 4
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        },
        onBack = { if (step > 0) step -= 1 },
        onNext = { if (step < 2) step += 1 else onFinished() },
        modifier = modifier,
    )
}

@Composable
private fun SetupContent(
    step: Int,
    artworkIndex: Int,
    currentThemeMode: AppThemeMode,
    onThemeModeSelected: (AppThemeMode) -> Unit,
    onRemix: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SukiEmblem(Modifier.size(36.dp))
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(
                    text = "0${step + 1} / 03",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        bottomBar = { SetupBottomBar(step, 3, onBack, onNext) },
    ) { padding ->
        AnimatedContent(
            targetState = step,
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                (slideInHorizontally { it / 5 * direction } + fadeIn())
                    .togetherWith(slideOutHorizontally { -it / 5 * direction } + fadeOut())
            },
            label = "setupPage",
        ) { page ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            ) {
                item { SetupPageHeader(page) }
                item { SetupPageArtwork(page, artworkIndex, onRemix, currentThemeMode, onThemeModeSelected) }
            }
        }
    }
}

@Preview(name = "Setup • welcome", showBackground = true)
@Composable
private fun SetupWelcomePreview() {
    SukiTheme(dynamicColor = false) {
        SetupContent(0, 0, AppThemeMode.LIGHT, {}, {}, {}, {})
    }
}

@Preview(name = "Setup • dark appearance", showBackground = true)
@Composable
private fun SetupAppearancePreview() {
    SukiTheme(darkTheme = true, dynamicColor = false) {
        SetupContent(1, 1, AppThemeMode.DARK, {}, {}, {}, {})
    }
}
