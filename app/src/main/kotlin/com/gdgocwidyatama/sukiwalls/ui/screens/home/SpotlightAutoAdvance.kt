package com.gdgocwidyatama.sukiwalls.ui.screens.home

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/** Cancellation pauses autoplay; a restarted timer gives the selected card a full interval. */
internal suspend fun autoAdvanceSpotlight(
    pageCount: Int,
    currentPage: () -> Int,
    onAdvance: suspend (Int) -> Unit,
) {
    if (pageCount < 2) return
    while (currentCoroutineContext().isActive) {
        delay(3_000)
        onAdvance((currentPage() + 1) % pageCount)
    }
}
