package com.gdgocwidyatama.sukiwalls.data.gallery

import java.io.File
import java.io.IOException
import org.junit.Assert.assertThrows
import org.junit.Test

class LegacyImageCompletionTest {
    @Test fun `legacy JPEG validation rejects a truncated decodable original`() {
        val original = File("src/main/res/drawable/hyperos_ocean_blue.jpg").readBytes()
        withImage(original) { requireLegacyImageCompletion(it, "image/jpeg") }
        withImage(original.copyOf(original.size * 3 / 4)) {
            assertThrows(IOException::class.java) { requireLegacyImageCompletion(it, "image/jpeg") }
        }
    }

    @Test fun `legacy PNG GIF WebP and BMP require their complete encoded envelope`() {
        // Container boundaries are independently specified here; BitmapFactory validates pixels separately.
        val png = hex("89504e470d0a1a0a0000000049454e44ae426082")
        val gif = hex("474946383961010001000000003b")
        val webp = hex("524946460c000000574542505650382000000000")
        val bmp = hex("424d0e000000000000000e000000")
        listOf("image/png" to png, "image/gif" to gif, "image/webp" to webp, "image/bmp" to bmp).forEach { (mime, bytes) ->
            withImage(bytes) { requireLegacyImageCompletion(it, mime) }
            withImage(bytes.copyOf(bytes.size - 1)) {
                assertThrows(IOException::class.java) { requireLegacyImageCompletion(it, mime) }
            }
        }
    }

    private fun hex(value: String) = value.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    private fun withImage(bytes: ByteArray, action: (File) -> Unit) {
        val file = File.createTempFile("legacy-image-", ".tmp")
        try { file.writeBytes(bytes); action(file) } finally { file.delete() }
    }
}
