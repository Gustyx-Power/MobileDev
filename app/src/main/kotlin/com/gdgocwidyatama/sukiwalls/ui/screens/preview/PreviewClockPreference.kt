package com.gdgocwidyatama.sukiwalls.ui.screens.preview

import com.gdgocwidyatama.sukiwalls.data.model.LockscreenClockStyle

fun initialPreviewClockStyle(preferred: LockscreenClockStyle?, category: String): LockscreenClockStyle =
    preferred ?: LockscreenClockStyle.entries.firstOrNull {
        it.displayName.equals(category, ignoreCase = true)
    } ?: LockscreenClockStyle.KLASIK
