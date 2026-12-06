package com.gdgocwidyatama.sukiwalls.data.gallery

import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.OutputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class GalleryTransactionTest {
    @get:Rule val temporary = TemporaryFolder()
    private val wallpaper = Wallpaper("one", "../Ocean / blue", "Artist", "Nature")
    private val bytes = byteArrayOf(1, 9, 2, 8, 3)

    @Test fun `original bytes remain unchanged and output closes before publication`() = runTest {
        val staged = staged()
        val destination = FakeDestination()
        val result = publishWallpaper(wallpaper, { staged }, destination) { "unique" }
        assertArrayEquals(bytes, destination.output.toByteArray())
        assertEquals(listOf("insert", "open", "close", "publish"), destination.events)
        assertEquals("image/webp", destination.mime)
        assertTrue(destination.name.endsWith(".webp"))
        assertFalse(destination.name.contains('/'))
        assertFalse(destination.name.contains(".."))
        assertEquals(SavedWallpaper("content://test/1", "image/webp"), result)
        assertFalse(staged.file.exists())
    }

    @Test fun `failed publication rolls back and deletes staging file`() = runTest {
        val staged = staged()
        val destination = FakeDestination(failAt = "publish")
        expectFailure { publishWallpaper(wallpaper, { staged }, destination) { "one" } }
        assertEquals("delete", destination.events.last())
        assertFalse(staged.file.exists())
    }

    @Test fun `stream failure and cancellation remove partial gallery output`() = runTest {
        for (cancel in listOf(false, true)) {
            val staged = staged()
            val destination = FakeDestination(failAt = "write", cancel = cancel)
            expectFailure { publishWallpaper(wallpaper, { staged }, destination) { "one" } }
            assertTrue("publish" !in destination.events)
            assertEquals("delete", destination.events.last())
            assertFalse(staged.file.exists())
        }
    }

    @Test fun `empty staged image never inserts a gallery row`() = runTest {
        val staged = StagedWallpaper(temporary.newFile(), "image/png", "png")
        val destination = FakeDestination()
        expectFailure { publishWallpaper(wallpaper, { staged }, destination) { "one" } }
        assertTrue(destination.events.isEmpty())
        assertFalse(staged.file.exists())
    }

    @Test fun `copy rejects empty truncated or oversized sources`() = runTest {
        for ((input, length, maximum) in listOf(Triple(byteArrayOf(), -1L, 20L), Triple(bytes, 9L, 20L), Triple(bytes, -1L, 4L))) {
            expectFailure { copyOriginal(ByteArrayInputStream(input), ByteArrayOutputStream(), length, maximum) }
        }
    }

    @Test fun `copy preserves format and format lookup rejects non images`() = runTest {
        val output = ByteArrayOutputStream()
        assertEquals(bytes.size.toLong(), copyOriginal(ByteArrayInputStream(bytes), output, bytes.size.toLong()))
        assertArrayEquals(bytes, output.toByteArray())
        assertEquals("jpg", imageExtension("image/jpeg"))
        assertEquals("webp", imageExtension("image/webp"))
        assertEquals("png", imageExtension("image/png"))
        assertNull(imageExtension("text/html"))
    }

    private fun staged() = StagedWallpaper(temporary.newFile().apply { writeBytes(bytes) }, "image/webp", "webp")

    private suspend fun expectFailure(block: suspend () -> Unit) {
        try { block(); fail("Expected failure") } catch (_: IOException) { } catch (_: CancellationException) { }
    }

    private class FakeDestination(private val failAt: String? = null, private val cancel: Boolean = false) : GalleryDestination {
        val events = mutableListOf<String>()
        val output = ByteArrayOutputStream()
        var name = ""
        var mime = ""
        override fun insert(displayName: String, mimeType: String): String {
            events += "insert"; name = displayName; mime = mimeType
            return "content://test/1"
        }
        override fun open(uri: String): OutputStream {
            events += "open"
            return object : OutputStream() {
                override fun write(value: Int) {
                    if (failAt == "write") {
                        if (cancel) throw CancellationException("Cancelled write")
                        throw IOException("Full disk")
                    }
                    output.write(value)
                }
                override fun close() { events += "close" }
            }
        }
        override fun publish(uri: String) {
            events += "publish"
            if (failAt == "publish") throw IOException("Cannot publish")
        }
        override fun delete(uri: String) { events += "delete" }
    }
}
