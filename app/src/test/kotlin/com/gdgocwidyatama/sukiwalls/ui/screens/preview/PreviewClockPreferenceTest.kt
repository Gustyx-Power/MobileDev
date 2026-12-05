package com.gdgocwidyatama.sukiwalls.ui.screens.preview

import com.gdgocwidyatama.sukiwalls.data.model.LockscreenClockStyle
import com.gdgocwidyatama.sukiwalls.data.repository.parsePreferredClockStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PreviewClockPreferenceTest {
    @Test fun explicitPreferenceOverridesRemoteCategory() {
        assertEquals(LockscreenClockStyle.ROMBO, initialPreviewClockStyle(LockscreenClockStyle.ROMBO, "wuthering-waves"))
    }

    @Test fun existingUsersKeepRecognizedCategoryDefault() {
        assertEquals(LockscreenClockStyle.MAJALAH, initialPreviewClockStyle(null, "majalah"))
    }

    @Test fun unrelatedOrMissingCategoryKeepsKlasikDefault() {
        assertEquals(LockscreenClockStyle.KLASIK, initialPreviewClockStyle(null, "random"))
        assertEquals(LockscreenClockStyle.KLASIK, initialPreviewClockStyle(null, ""))
    }

    @Test fun persistedNamesRoundTripWithoutAcceptingUnknownValues() {
        assertEquals(LockscreenClockStyle.GEOMETRI, parsePreferredClockStyle("GEOMETRI"))
        assertNull(parsePreferredClockStyle(null))
        assertNull(parsePreferredClockStyle("old-style"))
        assertNull(parsePreferredClockStyle(""))
    }
}
