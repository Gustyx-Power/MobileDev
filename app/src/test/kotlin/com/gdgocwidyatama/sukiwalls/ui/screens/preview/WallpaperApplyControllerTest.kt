package com.gdgocwidyatama.sukiwalls.ui.screens.preview

import androidx.compose.runtime.saveable.SaverScope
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
class WallpaperApplyControllerTest {
    private val original = Wallpaper(
        id = "selected", title = "Selected wall", author = "Artist", category = "Nature",
        imageUrl = "https://example.com/preview.jpg", downloadUrl = "https://example.com/original.jpg",
    )
    private val other = original.copy(id = "other", title = "Another wall")

    private val saverScope = object : SaverScope {
        override fun canBeSaved(value: Any) = true
    }

    /** An empty selection is persisted explicitly instead of silently defaulting to BOTH. */
    private fun restoredWithoutSelection(): WallpaperApplyController {
        val controller = WallpaperApplyController().apply { open(original) }
        val saved = (with(WallpaperApplyController.Saver) { saverScope.save(controller) } as List<*>).toMutableList()
        saved[0] = "NONE"
        return WallpaperApplyController.Saver.restore(saved)!!
    }

    @Test fun `preparing changes to installing only when the loaded image is ready`() = runTest {
        val controller = WallpaperApplyController().apply { open(original) }
        controller.markInstalling()
        assertEquals(WallpaperApplyStage.PREPARING, controller.stage)
        controller.confirm { _, _ ->
            assertTrue(controller.isApplying)
            assertEquals(WallpaperApplyStage.PREPARING, controller.stage)
            controller.markInstalling()
            assertEquals(WallpaperApplyStage.INSTALLING, controller.stage)
            assertEquals(WallpaperApplyStatus.APPLYING, controller.status)
        }
        assertEquals(WallpaperApplyStatus.SUCCESS, controller.status)
    }

    @Test fun `error returns to target selection without discarding the captured image`() = runTest {
        val controller = WallpaperApplyController().apply { open(original); selectTarget(WallpaperTarget.LOCK) }
        controller.confirm { _, _ -> controller.markInstalling(); throw IOException("Denied") }
        assertFalse(controller.consumeSuccess())
        controller.returnToSelection()
        assertEquals(WallpaperApplyStatus.READY, controller.status)
        assertEquals(original, controller.wallpaper)
        assertEquals(WallpaperTarget.LOCK, controller.selectedTarget)
        controller.confirm { image, target ->
            assertEquals(WallpaperApplyStage.PREPARING, controller.stage)
            assertEquals(original, image)
            assertEquals(WallpaperTarget.LOCK, target)
        }
        assertTrue(controller.consumeSuccess())
    }

    @Test fun `success is consumed once and remains consumed after restoration`() = runTest {
        val controller = WallpaperApplyController().apply { open(original) }
        assertFalse(controller.consumeSuccess())
        controller.confirm { _, _ -> }
        val savedSuccess = with(WallpaperApplyController.Saver) { saverScope.save(controller) }!!
        val restored = WallpaperApplyController.Saver.restore(savedSuccess)!!
        assertTrue(restored.consumeSuccess())
        assertFalse(restored.consumeSuccess())
        assertFalse(restored.isVisible)
        val saved = with(WallpaperApplyController.Saver) { saverScope.save(restored) }!!
        assertFalse(WallpaperApplyController.Saver.restore(saved)!!.consumeSuccess())
    }

    @Test fun `installing restoration never replays work and starts next confirmation preparing`() = runTest {
        val controller = WallpaperApplyController().apply { open(original); selectTarget(WallpaperTarget.HOME) }
        val release = CompletableDeferred<Unit>()
        val operation = launch { controller.confirm { _, _ -> controller.markInstalling(); release.await() } }
        runCurrent()
        controller.returnToSelection()
        assertTrue(controller.isApplying)
        val saved = with(WallpaperApplyController.Saver) { saverScope.save(controller) }!!
        operation.cancel()
        operation.join()
        val restored = WallpaperApplyController.Saver.restore(saved)!!
        assertEquals(WallpaperApplyStatus.READY, restored.status)
        assertEquals(WallpaperApplyStage.PREPARING, restored.stage)
        assertEquals(WallpaperTarget.HOME, restored.selectedTarget)
        assertFalse(restored.consumeSuccess())
    }

    @Test fun `empty restored selection never applies to both screens implicitly`() = runTest {
        val controller = restoredWithoutSelection()
        controller.confirm { _, _ -> fail("Unchecked screens must never reach the wallpaper boundary") }
        assertNull(controller.selectedTarget)
        assertEquals(WallpaperApplyStatus.READY, controller.status)
        assertTrue(controller.isVisible)
    }

    @Test fun `empty selection survives another recreation without becoming both`() = runTest {
        val empty = restoredWithoutSelection()
        val saved = with(WallpaperApplyController.Saver) { saverScope.save(empty) }!!
        val restored = WallpaperApplyController.Saver.restore(saved)!!
        assertNull(restored.selectedTarget)
        restored.confirm { _, _ -> fail("Recreation must not choose an unchecked screen") }
    }

    @Test fun `explicit single selection after empty applies only to that captured screen`() = runTest {
        for ((choice, expectedFlag) in listOf(WallpaperTarget.HOME to 1, WallpaperTarget.LOCK to 2, WallpaperTarget.BOTH to 3)) {
            val controller = restoredWithoutSelection()
            controller.selectTarget(choice)
            val applied = mutableListOf<Pair<String, Int>>()
            controller.confirm { image, target -> applied += image.id to target.flag }
            assertEquals(listOf("selected" to expectedFlag), applied)
        }
    }

    @Test fun `opening and changing target wait for explicit confirmation`() = runTest {
        val controller = WallpaperApplyController()
        controller.open(original)
        controller.selectTarget(WallpaperTarget.HOME)

        assertTrue(controller.isVisible)
        assertEquals(WallpaperApplyStatus.READY, controller.status)
        val applied = mutableListOf<Pair<String, Int>>()
        controller.confirm { wallpaper, target -> applied += wallpaper.id to target.flag }

        assertEquals(listOf("selected" to 1), applied)
        assertEquals(WallpaperApplyStatus.SUCCESS, controller.status)
    }

    @Test fun `confirmation captures image and target while blocking duplicate operations`() = runTest {
        val controller = WallpaperApplyController()
        controller.open(original)
        controller.selectTarget(WallpaperTarget.LOCK)
        val release = CompletableDeferred<Unit>()
        val applied = mutableListOf<Pair<Wallpaper, Int>>()
        val operation = launch {
            controller.confirm { wallpaper, target ->
                release.await()
                applied += wallpaper to target.flag
            }
        }
        runCurrent()

        controller.selectTarget(WallpaperTarget.HOME)
        controller.open(other)
        controller.dismiss()
        controller.confirm { _, _ -> fail("A second confirmation must not start an operation") }

        assertTrue(controller.isVisible)
        assertEquals(WallpaperApplyStatus.APPLYING, controller.status)
        assertEquals(WallpaperTarget.LOCK, controller.selectedTarget)
        release.complete(Unit)
        operation.join()
        assertEquals(listOf(original to 2), applied)
        assertEquals(WallpaperApplyStatus.SUCCESS, controller.status)
    }

    @Test fun `failure remains visible and retries the captured original image`() = runTest {
        val controller = WallpaperApplyController()
        controller.open(original)
        controller.confirm { _, _ -> throw IOException("Original image unavailable") }

        assertTrue(controller.isVisible)
        assertEquals(WallpaperApplyStatus.ERROR, controller.status)

        val applied = mutableListOf<Pair<String, Int>>()
        controller.confirm { wallpaper, target -> applied += wallpaper.downloadUrl to target.flag }
        assertEquals(listOf("https://example.com/original.jpg" to 3), applied)
        assertEquals(WallpaperApplyStatus.SUCCESS, controller.status)
    }

    @Test fun `successful confirmation cannot apply again before opening a new sheet`() = runTest {
        val controller = WallpaperApplyController()
        controller.open(original)
        var calls = 0
        controller.confirm { _, _ -> calls++ }
        controller.confirm { _, _ -> calls++ }
        controller.dismiss()
        controller.confirm { _, _ -> calls++ }

        assertEquals(1, calls)
        assertFalse(controller.isVisible)

        controller.open(other)
        controller.confirm { wallpaper, _ ->
            assertEquals("other", wallpaper.id)
            calls++
        }
        assertEquals(2, calls)
    }

    @Test fun `cancellation propagates without pretending the application failed`() = runTest {
        val controller = WallpaperApplyController()
        controller.open(original)
        val cancelled = CancellationException("Preview was recreated")
        try {
            controller.confirm { _, _ -> throw cancelled }
            fail("Cancellation must reach the owning scope")
        } catch (failure: CancellationException) {
            assertSame(cancelled, failure)
        }
        assertEquals(WallpaperApplyStatus.READY, controller.status)
        assertTrue(controller.isVisible)
    }

    @Test fun `dismissed selection never reaches the wallpaper boundary`() = runTest {
        val controller = WallpaperApplyController()
        controller.open(original)
        controller.selectTarget(WallpaperTarget.HOME)
        controller.dismiss()
        controller.confirm { _, _ -> fail("A closed sheet must not apply wallpaper") }
        assertFalse(controller.isVisible)
    }

    @Test fun `recreation preserves the chosen target and original image without replaying an operation`() = runTest {
        val controller = WallpaperApplyController()
        controller.open(original)
        controller.selectTarget(WallpaperTarget.HOME)
        val release = CompletableDeferred<Unit>()
        val operation = launch { controller.confirm { _, _ -> release.await() } }
        runCurrent()
        val scope = object : SaverScope {
            override fun canBeSaved(value: Any) = true
        }
        val saved = with(WallpaperApplyController.Saver) { scope.save(controller) }!!
        operation.cancel()
        operation.join()

        val restored = WallpaperApplyController.Saver.restore(saved)!!
        assertTrue(restored.isVisible)
        assertEquals(WallpaperApplyStatus.READY, restored.status)
        assertEquals(WallpaperTarget.HOME, restored.selectedTarget)
        val applied = mutableListOf<Pair<Wallpaper, Int>>()
        restored.confirm { wallpaper, target -> applied += wallpaper to target.flag }
        assertEquals(listOf(original to 1), applied)
    }
}
