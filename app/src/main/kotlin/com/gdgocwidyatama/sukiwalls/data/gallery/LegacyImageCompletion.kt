package com.gdgocwidyatama.sukiwalls.data.gallery

import java.io.File
import java.io.IOException
import java.io.RandomAccessFile

/** BitmapFactory can return pixels for truncated input. Check the encoded boundary on API 26/27. */
internal fun requireLegacyImageCompletion(file: File, mimeType: String) {
    RandomAccessFile(file, "r").use { input ->
        val length = input.length()
        fun matches(offset: Long, vararg bytes: Int): Boolean {
            if (offset < 0 || offset + bytes.size > length) return false
            input.seek(offset)
            return bytes.all { input.read() == it }
        }
        fun littleEndianSize(offset: Long): Long {
            if (offset + 4 > length) return -1
            input.seek(offset)
            return (0..3).fold(0L) { value, index -> value or (input.read().toLong() shl (8 * index)) }
        }
        val complete = when (mimeType) {
            "image/jpeg" -> matches(0, 0xff, 0xd8) && matches(length - 2, 0xff, 0xd9)
            "image/png" -> matches(0, 137, 80, 78, 71, 13, 10, 26, 10) &&
                matches(length - 12, 0, 0, 0, 0, 73, 69, 78, 68, 174, 66, 96, 130)
            "image/gif" -> matches(0, 71, 73, 70, 56) && matches(length - 1, 59)
            "image/webp" -> matches(0, 82, 73, 70, 70) && matches(8, 87, 69, 66, 80) &&
                littleEndianSize(4) + 8 == length
            "image/bmp", "image/x-ms-bmp" -> matches(0, 66, 77) && littleEndianSize(2) == length
            else -> false // Newer formats require the strict ImageDecoder available from API 28.
        }
        if (!complete) throw IOException("Incomplete original image container")
    }
}
