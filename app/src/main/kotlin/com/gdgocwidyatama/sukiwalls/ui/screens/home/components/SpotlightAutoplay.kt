package com.gdgocwidyatama.sukiwalls.ui.screens.home.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.gdgocwidyatama.sukiwalls.ui.screens.home.autoAdvanceSpotlight

@Composable
internal fun SpotlightAutoplay(pager: PagerState, enabled: Boolean) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    // A manual page change, touch release, or resume starts a full reading interval.
    LaunchedEffect(pager, lifecycle, enabled, pager.settledPage) {
        if (enabled) lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            autoAdvanceSpotlight(pager.pageCount, { pager.settledPage }) { page ->
                if (!pager.isScrollInProgress) pager.animateScrollToPage(page)
            }
        }
    }
}

/** Observe the whole carousel, including its controls, without consuming child gestures. */
internal fun Modifier.trackSpotlightTouch(onTouch: (Boolean) -> Unit): Modifier = pointerInput(Unit) {
    try {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            onTouch(true)
            do {
                val event = awaitPointerEvent(PointerEventPass.Initial)
            } while (event.changes.any { it.pressed })
            onTouch(false)
        }
    } finally {
        onTouch(false)
    }
}
