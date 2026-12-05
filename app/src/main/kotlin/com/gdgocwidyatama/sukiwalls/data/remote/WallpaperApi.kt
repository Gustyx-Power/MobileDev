package com.gdgocwidyatama.sukiwalls.data.remote

import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.data.network.SukiHttpClient
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

class WallpaperHttpException(val statusCode: Int) : IOException("Wallpaper service returned HTTP $statusCode")

class WallpaperApi(
    private val client: OkHttpClient = SukiHttpClient.client,
    private val baseUrl: HttpUrl = "https://lumiwalls.pavelc4.workers.dev/".toHttpUrl(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : WallpaperRemoteSource {
    override suspend fun fetch(): List<Wallpaper> = fetchWallpapers()

    suspend fun fetchWallpapers(category: String? = null): List<Wallpaper> = withContext(ioDispatcher) {
        val items = linkedMapOf<String, Wallpaper>()
        val seenCursors = mutableSetOf<String>()
        var cursor: String? = null
        do {
            ensureActive()
            val url = baseUrl.newBuilder().addPathSegment("wallpapers").apply {
                category?.trim()?.takeIf { it.isNotEmpty() && !it.equals("all", true) }?.let {
                    addQueryParameter("category", it)
                }
                cursor?.let { addQueryParameter("cursor", it) }
            }.build()
            val request = Request.Builder().url(url)
                .header("Accept", "application/json")
                .header("User-Agent", "SukiWalls/1.0 (Android; GDGoC Study Jam)")
                .build()
            val page = WallpaperJson.decode(client.newCall(request).awaitBody())
            page.items.forEach { items.putIfAbsent(it.id, it) }
            cursor = page.nextCursor
            if (cursor != null && (!seenCursors.add(cursor) || seenCursors.size >= 100)) {
                throw WallpaperPayloadException("Wallpaper pagination did not terminate")
            }
        } while (cursor != null)
        items.values.toList()
    }

    private suspend fun Call.awaitBody(): String = suspendCancellableCoroutine { continuation ->
        continuation.invokeOnCancellation { cancel() }
        enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (continuation.isActive) continuation.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                try {
                    val body = response.use {
                        if (!it.isSuccessful) throw WallpaperHttpException(it.code)
                        it.body?.string() ?: throw WallpaperPayloadException("Empty wallpaper response")
                    }
                    if (continuation.isActive) continuation.resume(body)
                } catch (failure: IOException) {
                    if (continuation.isActive) continuation.resumeWithException(failure)
                }
            }
        })
    }
}
