package com.gdgocwidyatama.sukiwalls.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageRetryTrackerTest {
    @Test
    fun `a failed image consumes a new signal only once`() {
        val tracker = ImageRetryTracker(initialSignal = 0)
        tracker.markFailed()
        assertTrue(tracker.consumeSignal(1))
        tracker.markFailed()
        assertFalse(tracker.consumeSignal(1))
        assertTrue(tracker.consumeSignal(2))
    }

    @Test
    fun `successful and loading images ignore a broadcast retry`() {
        val tracker = ImageRetryTracker(initialSignal = 0)
        assertFalse(tracker.consumeSignal(1))
        tracker.markSucceeded()
        assertFalse(tracker.consumeSignal(2))
        tracker.markFailed()
        assertFalse(tracker.consumeSignal(2))
        assertTrue(tracker.consumeSignal(3))
    }

    @Test
    fun `newly composed image does not replay an old signal`() {
        val tracker = ImageRetryTracker(initialSignal = 8)
        tracker.markFailed()
        assertFalse(tracker.consumeSignal(8))
        assertTrue(tracker.consumeSignal(9))
    }

    @Test
    fun `manual retry requires a failure and cannot loop`() {
        val tracker = ImageRetryTracker(initialSignal = 0)
        assertFalse(tracker.retry())
        tracker.markFailed()
        assertTrue(tracker.retry())
        assertFalse(tracker.retry())
        tracker.markFailed()
        assertFalse(tracker.consumeSignal(0))
        assertTrue(tracker.retry())
        tracker.markSucceeded()
        assertFalse(tracker.retry())
    }
}
