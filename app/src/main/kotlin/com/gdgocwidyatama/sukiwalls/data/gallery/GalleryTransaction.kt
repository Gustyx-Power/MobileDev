package com.gdgocwidyatama.sukiwalls.data.gallery

import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.ensureActive

internal data class SavedWallpaper(val uri: String, val mimeType: String)
internal data class StagedWallpaper(val file: File, val mimeType: String, val extension: String)

internal interface GalleryDestination {
    fun insert(displayName: String, mimeType: String): String
    fun open(uri: String): OutputStream
    fun publish(uri: String)
    fun delete(uri: String)
}

/** The caller runs blocking I/O off the main thread. No partial media is reported as saved. */
internal suspend fun publishWallpaper(
    wallpaper: Wallpaper,
    stage: suspend (Wallpaper) -> StagedWallpaper,
    destination: GalleryDestination,
    uniqueSuffix: () -> String = { UUID.randomUUID().toString() },
): SavedWallpaper {
    var staged: StagedWallpaper? = null
    var uri: String? = null
    try {
        coroutineContext.ensureActive()
        val original = stage(wallpaper).also { staged = it }
        if (original.file.length() == 0L) throw IOException("Empty original image")
        val title = wallpaper.title.replace(Regex("[^\\p{L}\\p{N}_-]+"), "_").trim('_').take(60).ifBlank { "wallpaper" }
        coroutineContext.ensureActive()
        val inserted = destination.insert("SukiWalls_${title}_${uniqueSuffix()}.${original.extension}", original.mimeType)
            .also { uri = it }
        destination.open(inserted).use { output ->
            original.file.inputStream().use { copyOriginal(it, output, original.file.length()) }
        }
        coroutineContext.ensureActive()
        destination.publish(inserted)
        coroutineContext.ensureActive()
        return SavedWallpaper(inserted, original.mimeType)
    } catch (failure: Exception) {
        uri?.let { inserted ->
            try { destination.delete(inserted) } catch (cleanup: Exception) { failure.addSuppressed(cleanup) }
        }
        throw failure
    } finally {
        staged?.file?.delete()
    }
}

internal suspend fun copyOriginal(
    input: InputStream,
    output: OutputStream,
    expectedBytes: Long = -1,
    maximumBytes: Long = 64L * 1024 * 1024,
): Long {
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    var total = 0L
    while (true) {
        coroutineContext.ensureActive()
        val count = input.read(buffer)
        if (count == -1) break
        total += count
        if (total > maximumBytes) throw IOException("Original image exceeds export size limit")
        output.write(buffer, 0, count)
    }
    if (total == 0L || (expectedBytes >= 0 && total != expectedBytes)) throw IOException("Incomplete original image")
    return total
}

internal fun imageExtension(mimeType: String?): String? = when (mimeType) {
    "image/jpeg" -> "jpg"
    "image/png" -> "png"
    "image/webp" -> "webp"
    "image/gif" -> "gif"
    "image/heic", "image/heif" -> "heic"
    "image/avif" -> "avif"
    "image/bmp", "image/x-ms-bmp" -> "bmp"
    else -> null
}
