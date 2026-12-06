package com.gdgocwidyatama.sukiwalls.data.gallery

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.data.network.SukiHttpClient
import java.io.File
import java.io.IOException
import java.io.OutputStream
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

internal class OriginalImageUnavailable(cause: Exception) : IOException("Cannot read original wallpaper", cause)

/** Exports encoded original bytes; preview overlays and decoded bitmaps never enter the destination. */
internal class WallpaperGalleryExporter(
    private val context: Context,
    private val client: OkHttpClient = SukiHttpClient.client,
) {
    suspend fun save(wallpaper: Wallpaper): SavedWallpaper {
        val destination = MediaStoreGalleryDestination(context)
        var published: SavedWallpaper? = null
        try {
            return withContext(Dispatchers.IO) {
                publishWallpaper(wallpaper, ::stageOriginal, destination).also { published = it }
            }
        } catch (cancelled: CancellationException) {
            // withContext can discard a completed result when its owning preview is recreated.
            // Roll back that exact row as well, rather than inviting a duplicate on retry.
            published?.let { image ->
                withContext(NonCancellable + Dispatchers.IO) { destination.delete(image.uri) }
            }
            throw cancelled
        }
    }

    // openRawResource also accepts file-backed drawables; retain their encoded bytes.
    @SuppressLint("ResourceType")
    private suspend fun stageOriginal(wallpaper: Wallpaper): StagedWallpaper {
        val directory = File(context.cacheDir, "gallery-export")
        if (!directory.exists() && !directory.mkdirs()) throw IOException("Cannot stage original image")
        val file = File.createTempFile("original-", ".tmp", directory)
        try {
            if (wallpaper.drawableResId != 0) {
                context.resources.openRawResource(wallpaper.drawableResId).use { input ->
                    file.outputStream().use { copyOriginal(input, it) }
                }
            } else {
                val url = wallpaper.downloadUrl.ifBlank { wallpaper.imageUrl }
                if (url.isBlank()) throw IOException("No original image URL")
                client.newCall(Request.Builder().url(url).build()).awaitResponse().use { response ->
                    if (!response.isSuccessful) throw IOException("Original download failed: ${response.code}")
                    val body = response.body ?: throw IOException("Missing original image")
                    body.byteStream().use { input ->
                        file.outputStream().use { copyOriginal(input, it, body.contentLength()) }
                    }
                }
            }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.path, bounds)
            val extension = imageExtension(bounds.outMimeType) ?: throw IOException("Unsupported image format")
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Invalid original image")
            // Validate decoding with a small sample, without allocating the full-resolution bitmap.
            val sample = BitmapFactory.Options().apply {
                var factor = 1
                while (bounds.outWidth / factor > 512 || bounds.outHeight / factor > 512) factor *= 2
                inSampleSize = factor
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(file)) { decoder, _, _ ->
                    decoder.setTargetSampleSize(sample.inSampleSize)
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    // Unlike BitmapFactory, reject partially decoded originals before MediaStore insertion.
                    decoder.setOnPartialImageListener { false }
                }.recycle()
            } else {
                requireLegacyImageCompletion(file, bounds.outMimeType)
                (BitmapFactory.decodeFile(file.path, sample) ?: throw IOException("Unreadable original image")).recycle()
            }
            return StagedWallpaper(file, bounds.outMimeType, extension)
        } catch (cancelled: CancellationException) {
            file.delete()
            throw cancelled
        } catch (failure: Exception) {
            file.delete()
            throw OriginalImageUnavailable(failure)
        }
    }
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
private suspend fun Call.awaitResponse(): Response = suspendCancellableCoroutine { continuation ->
    continuation.invokeOnCancellation { cancel() }
    enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            if (continuation.isActive) continuation.resumeWithException(e)
        }
        override fun onResponse(call: Call, response: Response) {
            continuation.resume(response) { response.close() }
        }
    })
}

internal class MediaStoreGalleryDestination(context: Context) : GalleryDestination {
    private val resolver = context.contentResolver

    override fun insert(displayName: String, mimeType: String): String {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/SukiWalls")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            } else {
                @Suppress("DEPRECATION")
                val directory = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "SukiWalls")
                if (!directory.exists() && !directory.mkdirs()) throw IOException("Cannot create gallery folder")
                @Suppress("DEPRECATION")
                put(MediaStore.Images.Media.DATA, File(directory, displayName).path)
            }
        }
        return resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)?.toString()
            ?: throw IOException("Cannot create gallery entry")
    }

    override fun open(uri: String): OutputStream = resolver.openOutputStream(Uri.parse(uri), "w")
        ?: throw IOException("Cannot open gallery output")

    override fun publish(uri: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val updated = resolver.update(Uri.parse(uri), ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
            if (updated != 1) throw IOException("Cannot publish gallery entry")
        }
    }

    override fun delete(uri: String) {
        resolver.delete(Uri.parse(uri), null, null)
    }
}
