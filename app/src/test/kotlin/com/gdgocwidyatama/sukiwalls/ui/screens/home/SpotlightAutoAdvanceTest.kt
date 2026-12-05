package com.gdgocwidyatama.sukiwalls.ui.screens.home

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SpotlightAutoAdvanceTest {
    @Test fun `waits three seconds then wraps and follows the latest selected page`() = runTest {
        var page = 4
        val selected = mutableListOf<Int>()
        backgroundScope.launch {
            autoAdvanceSpotlight(5, { page }) { page = it; selected += it }
        }
        runCurrent()
        advanceTimeBy(2_999)
        runCurrent()
        assertTrue(selected.isEmpty())
        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf(0), selected)
        page = 2 // A manual selection must become the next advance's starting point.
        advanceTimeBy(3_000)
        runCurrent()
        assertEquals(listOf(0, 3), selected)
    }

    @Test fun `paused timer cancels and resuming waits a fresh three seconds`() = runTest {
        val selected = mutableListOf<Int>()
        val first = backgroundScope.launch { autoAdvanceSpotlight(5, { 0 }) { selected += it } }
        runCurrent()
        advanceTimeBy(2_000)
        first.cancelAndJoin()
        advanceTimeBy(10_000)
        runCurrent()
        assertTrue(selected.isEmpty())
        backgroundScope.launch { autoAdvanceSpotlight(5, { 0 }) { selected += it } }
        runCurrent()
        advanceTimeBy(2_999)
        runCurrent()
        assertTrue(selected.isEmpty())
        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf(1), selected)
    }

    @Test fun `empty and single item carousels never schedule an advance`() = runTest {
        val selected = mutableListOf<Int>()
        val jobs = (0..1).map { count ->
            backgroundScope.launch { autoAdvanceSpotlight(count, { 0 }) { selected += it } }
        }
        runCurrent()
        advanceTimeBy(10_000)
        runCurrent()
        assertTrue(selected.isEmpty())
        assertTrue(jobs.all { it.isCompleted })
    }
}
