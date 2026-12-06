package com.gdgocwidyatama.sukiwalls.ui.screens.preview

import androidx.compose.runtime.saveable.SaverScope
import com.gdgocwidyatama.sukiwalls.data.gallery.SavedWallpaper
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class WallpaperSaveControllerTest {
    private val image = Wallpaper("one", "Ocean", "Artist", "Nature", downloadUrl = "https://example.com/original.webp")
    private val other = image.copy(id = "two", title = "Other")
    private val saved = SavedWallpaper("content://media/external/images/media/42", "image/webp")

    @Test fun `permission captures selection and denial never exports`() = runTest {
        val controller = WallpaperSaveController()
        assertTrue(controller.request(image, needsPermission = true))
        assertFalse(controller.request(other, needsPermission = false))
        controller.save { fail("Permission must precede export"); saved }
        assertEquals(image, controller.wallpaper)
        assertFalse(controller.permissionResult(false))
        assertEquals(WallpaperSaveFailure.PERMISSION, controller.failure)
        assertEquals(WallpaperSaveStatus.ERROR, controller.status)
        controller.save { fail("Denied permission must be requested again before retry"); saved }
    }

    @Test fun `permission result exports original captured selection`() = runTest {
        val controller = WallpaperSaveController()
        controller.request(image, needsPermission = true)
        assertTrue(controller.permissionResult(true))
        controller.save { assertEquals(image, it); saved }
        assertEquals(saved, controller.saved)
        assertEquals(WallpaperSaveStatus.SUCCESS, controller.status)
    }

    @Test fun `permanent denial survives recreation and requires an explicit authorized retry`() = runTest {
        val controller = WallpaperSaveController()
        controller.request(image, needsPermission = true)
        assertFalse(controller.permissionResult(granted = false, canAskAgain = false))
        assertEquals(WallpaperSaveFailure.PERMISSION_SETTINGS, controller.failure)
        val restored = WallpaperSaveController.Saver.restore(snapshot(controller))!!
        assertEquals(WallpaperSaveFailure.PERMISSION_SETTINGS, restored.failure)
        assertEquals(image, restored.wallpaper)
        restored.save { fail("Permanently denied permission must not export"); saved }
        // Returning from Settings alone does nothing. The user explicitly retries after granting.
        assertEquals(WallpaperSaveStatus.ERROR, restored.status)
        assertTrue(restored.request(image, needsPermission = false))
        restored.save { assertEquals(image, it); saved }
        assertEquals(WallpaperSaveStatus.SUCCESS, restored.status)
    }

    @Test fun `saving blocks rapid duplicate taps and publishes one result`() = runTest {
        val controller = WallpaperSaveController()
        controller.request(image, needsPermission = false)
        val release = CompletableDeferred<Unit>()
        var calls = 0
        val job = launch { controller.save { calls++; release.await(); saved } }
        runCurrent()
        assertEquals(WallpaperSaveStatus.SAVING, controller.status)
        assertFalse(controller.request(other, needsPermission = false))
        controller.save { fail("Duplicate export"); saved }
        release.complete(Unit)
        job.join()
        assertEquals(1, calls)
        assertEquals(image, controller.wallpaper)
        assertFalse(controller.request(image, needsPermission = false))
        assertTrue(controller.request(other, needsPermission = false))
    }

    @Test fun `retry remains bound to failed wallpaper`() = runTest {
        val controller = WallpaperSaveController()
        controller.request(image, needsPermission = false)
        controller.save { throw IOException("Disk unavailable") }
        assertEquals(WallpaperSaveStatus.ERROR, controller.status)
        assertNull(controller.saved)
        controller.save { assertEquals(image.downloadUrl, it.downloadUrl); saved }
        assertEquals(WallpaperSaveStatus.SUCCESS, controller.status)
    }

    @Test fun `cancelled export propagates and becomes explicitly retryable`() = runTest {
        val controller = WallpaperSaveController()
        controller.request(image, needsPermission = false)
        try {
            controller.save { throw CancellationException("Recreated") }
            fail("Cancellation was swallowed")
        } catch (_: CancellationException) { }
        assertEquals(WallpaperSaveStatus.ERROR, controller.status)
        assertEquals(WallpaperSaveFailure.INTERRUPTED, controller.failure)
        assertNull(controller.saved)
    }

    @Test fun `recreation does not replay an interrupted save`() = runTest {
        val controller = WallpaperSaveController()
        controller.request(image, needsPermission = false)
        val release = CompletableDeferred<Unit>()
        val job = launch { controller.save { release.await(); saved } }
        runCurrent()
        val state = snapshot(controller)
        job.cancel(); job.join()
        val restored = WallpaperSaveController.Saver.restore(state)!!
        assertEquals(image, restored.wallpaper)
        assertEquals(WallpaperSaveStatus.ERROR, restored.status)
        assertEquals(WallpaperSaveFailure.INTERRUPTED, restored.failure)
        assertNull(restored.saved)
    }

    @Test fun `pending permission and successful content URI survive recreation`() = runTest {
        val controller = WallpaperSaveController()
        controller.request(image, needsPermission = true)
        val restored = WallpaperSaveController.Saver.restore(snapshot(controller))!!
        assertTrue(restored.permissionResult(true))
        restored.save { saved }
        val success = WallpaperSaveController.Saver.restore(snapshot(restored))!!
        assertEquals(saved, success.saved)
        assertEquals(WallpaperSaveStatus.SUCCESS, success.status)
        assertFalse(success.request(image, needsPermission = false))
    }

    private fun snapshot(controller: WallpaperSaveController): Any = with(WallpaperSaveController.Saver) {
        object : SaverScope { override fun canBeSaved(value: Any) = true }.save(controller)!!
    }
}
