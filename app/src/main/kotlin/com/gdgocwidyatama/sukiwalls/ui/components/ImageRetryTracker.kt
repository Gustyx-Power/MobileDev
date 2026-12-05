package com.gdgocwidyatama.sukiwalls.ui.components

/** One attempt per action. Broadcasts never restart a successful or loading image. */
class ImageRetryTracker(initialSignal: Int) {
    private var lastSignal = initialSignal
    private var failed = false

    fun markFailed() { failed = true }

    fun markSucceeded() { failed = false }

    fun consumeSignal(signal: Int): Boolean {
        if (signal == lastSignal) return false
        lastSignal = signal
        return retry()
    }

    fun retry(): Boolean {
        if (!failed) return false
        failed = false
        return true
    }
}
