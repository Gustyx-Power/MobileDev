package com.gdgocwidyatama.sukiwalls.ui.screens.preview

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class WallpaperApplicationTest {
    @Test fun `image ready is reported after loading and before the system setter`() = runTest {
        val events = mutableListOf<String>()
        applyWallpaper(target = 2,
            loadImage = { events += "load"; Any() },
            onImageReady = { events += "ready" },
            setImage = { _, target -> assertEquals(2, target); events += "set"; 1 })
        assertEquals(listOf("load", "ready", "set"), events)
    }

    @Test fun `missing and cancelled loads never report image ready`() = runTest {
        for (cancelled in listOf(false, true)) {
            var ready = false
            try {
                applyWallpaper<Any>(target = 1,
                    loadImage = { if (cancelled) throw CancellationException("Closed") else null },
                    onImageReady = { ready = true },
                    setImage = { _, _ -> fail("Missing image reached setter"); 1 })
                fail("Loading must fail")
            } catch (_: IOException) {
            } catch (_: CancellationException) { }
            assertFalse(ready)
        }
    }

    @Test fun `cancellation in image ready callback cannot reach system setter`() = runTest {
        var applied = false
        try {
            applyWallpaper(target = 3, loadImage = { Any() },
                onImageReady = { throw CancellationException("Recreated") },
                setImage = { _, _ -> applied = true; 1 })
            fail("Cancellation must propagate")
        } catch (_: CancellationException) { }
        assertFalse(applied)
    }

    @Test fun `positive wallpaper ID applies the loaded image to the requested target`() = runTest {
        val image = Any()
        val calls = mutableListOf<Pair<Any, Int>>()
        applyWallpaper(target = 2, loadImage = { image }, setImage = { bitmap, target ->
            calls += bitmap to target
            42
        })
        assertEquals(listOf(image to 2), calls)
    }

    @Test fun `zero wallpaper ID is a failure instead of success`() = runTest {
        try {
            applyWallpaper(target = 3, loadImage = { Any() }, setImage = { _, _ -> 0 })
            fail("A zero application ID must fail")
        } catch (_: IOException) { }
    }

    @Test fun `missing image never invokes the system wallpaper boundary`() = runTest {
        var applied = false
        try {
            applyWallpaper<Any>(target = 1, loadImage = { null }, setImage = { _, _ -> applied = true; 1 })
            fail("A missing image must fail")
        } catch (_: IOException) { }
        assertFalse(applied)
    }

    @Test fun `system application exception reaches the caller unchanged`() = runTest {
        val denied = SecurityException("Wallpaper change denied")
        try {
            applyWallpaper(target = 1, loadImage = { Any() }, setImage = { _, _ -> throw denied })
            fail("Application errors must reach the UI failure handler")
        } catch (failure: SecurityException) {
            assertSame(denied, failure)
        }
    }

    @Test fun `cancelled image loading never applies a wallpaper`() = runTest {
        var applied = false
        val cancelled = CancellationException("Preview closed")
        try {
            applyWallpaper<Any>(target = 3, loadImage = { throw cancelled }, setImage = { _, _ -> applied = true; 7 })
            fail("Cancellation must propagate")
        } catch (failure: CancellationException) {
            assertSame(cancelled, failure)
        }
        assertFalse(applied)
    }
}
