package com.gdgocwidyatama.sukiwalls.data.remote

import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import okhttp3.Call
import okhttp3.EventListener
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class WallpaperApiTest {
    private lateinit var server: MockWebServer
    private lateinit var client: OkHttpClient
    private lateinit var api: WallpaperApi

    @Before fun setUp() {
        server = MockWebServer().apply { start() }
        client = OkHttpClient.Builder().callTimeout(3, TimeUnit.SECONDS).build()
        api = WallpaperApi(client = client, baseUrl = server.url("/"))
    }

    @After fun tearDown() {
        server.shutdown()
        client.connectionPool.evictAll()
        client.dispatcher.executorService.shutdown()
    }

    @Test fun `actual items envelope preserves thumbnail preview and download URLs`() = runBlocking {
        server.enqueue(MockResponse().setBody("""
            {"revision":"2026-12-05","nextCursor":null,"items":[{
              "id":"rally-1","title":"Rally Finland","author":"GDGoC","category":"wrc",
              "width":1440,"height":3200,"createdAt":"2026-11-01",
              "thumbUrl":"https://cdn.example/rally-thumb.webp",
              "imageUrl":"https://cdn.example/rally.webp",
              "downloadUrl":"https://cdn.example/rally.jpg"
            }]}
        """.trimIndent()))

        val wallpaper = api.fetch().single()
        assertEquals("rally-1", wallpaper.id)
        assertEquals("Rally Finland", wallpaper.title)
        assertEquals("GDGoC", wallpaper.author)
        assertEquals("wrc", wallpaper.category)
        assertEquals("https://cdn.example/rally-thumb.webp", wallpaper.thumbUrl)
        assertEquals("https://cdn.example/rally.webp", wallpaper.imageUrl)
        assertEquals("https://cdn.example/rally.jpg", wallpaper.downloadUrl)
        val request = server.takeRequest()
        assertEquals("/wallpapers", request.path)
        assertEquals("application/json", request.getHeader("Accept"))
        assertTrue(request.getHeader("User-Agent")!!.contains("SukiWalls"))
    }

    @Test fun `missing or blank optional variants fall back to main image`() {
        val variants = listOf("", ",\"thumbUrl\":\"  \",\"downloadUrl\":null")
        variants.forEach { extra ->
            val item = WallpaperJson.decode("""{"total":1,"items":[${item("fallback", extra)}]}""").items.single()
            assertEquals("https://cdn.example/fallback.webp", item.thumbUrl)
            assertEquals("https://cdn.example/fallback.webp", item.downloadUrl)
        }
    }

    @Test fun `invalid entries are excluded without inventing IDs or blank image cards`() {
        val invalid = listOf(
            "null", "42", "{}", """{"id":"bad","title":"No image"}""",
            item("", ""), item("insecure").replace("https://", "file://"),
            item("blank-title").replace("Title blank-title", " "),
        )
        val page = WallpaperJson.decode("""{"items":[${(invalid + item("valid")).joinToString(",")}]}""")
        assertEquals(listOf("valid"), page.items.map { it.id })
        assertEquals(listOf("wrc"), page.items.single().tags)
    }

    @Test fun `all invalid nonempty items is a payload error but empty items is valid`() {
        assertThrows(WallpaperPayloadException::class.java) { WallpaperJson.decode("""{"items":[{}]}""") }
        assertEquals(emptyList<Any>(), WallpaperJson.decode("""{"items":[],"nextCursor":null}""").items)
    }

    @Test fun `missing envelope malformed JSON and non-array items are payload errors`() {
        listOf("[]", "not json", "{}", """{"items":null}""", """{"items":{}}""").forEach { body ->
            assertThrows(WallpaperPayloadException::class.java) { WallpaperJson.decode(body) }
        }
    }

    @Test fun `category and cursor are encoded and pages accumulate unique IDs`() = runBlocking {
        server.enqueue(MockResponse().setBody("""{"items":[${item("one")}],"nextCursor":"a +/?&"}"""))
        server.enqueue(MockResponse().setBody("""{"items":[${item("one")},${item("two")}],"nextCursor":null}"""))

        assertEquals(listOf("one", "two"), api.fetchWallpapers("bocchi & rock").map { it.id })
        val first = server.takeRequest().requestUrl!!
        val second = server.takeRequest().requestUrl!!
        assertEquals("bocchi & rock", first.queryParameter("category"))
        assertNull(first.queryParameter("cursor"))
        assertEquals("bocchi & rock", second.queryParameter("category"))
        assertEquals("a +/?&", second.queryParameter("cursor"))
    }

    @Test fun `repeated next cursor fails instead of looping or publishing a partial catalog`() = runBlocking {
        repeat(2) { server.enqueue(MockResponse().setBody("""{"items":[${item("one")}],"nextCursor":"same"}""")) }
        assertTrue(failureFromFetch() is WallpaperPayloadException)
        assertEquals(2, server.requestCount)
    }

    @Test fun `HTTP failure on a later page fails the whole refresh`() = runBlocking {
        server.enqueue(MockResponse().setBody("""{"items":[${item("one")}],"nextCursor":"next"}"""))
        server.enqueue(MockResponse().setResponseCode(503))
        val failure = failureFromFetch()
        assertTrue(failure is WallpaperHttpException)
        assertEquals(503, (failure as WallpaperHttpException).statusCode)
    }

    @Test fun `invalid response fails rather than silently returning no wallpapers`() = runBlocking {
        server.enqueue(MockResponse().setBody("<html>Service unavailable</html>"))
        assertTrue(failureFromFetch() is WallpaperPayloadException)
    }

    @Test fun `cancelling collection cancels the underlying HTTP request`() = runBlocking {
        val cancelled = CountDownLatch(1)
        client = client.newBuilder().eventListener(object : EventListener() {
            override fun canceled(call: Call) { cancelled.countDown() }
        }).build()
        api = WallpaperApi(client = client, baseUrl = server.url("/"))
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE))
        val job = launch(start = CoroutineStart.UNDISPATCHED) { api.fetch() }
        assertNotNull(server.takeRequest(2, TimeUnit.SECONDS))
        job.cancelAndJoin()
        assertTrue(job.isCancelled)
        assertTrue(cancelled.await(1, TimeUnit.SECONDS))
    }

    @Test fun `cache codec round trips the remote metadata and image variants`() {
        val original = WallpaperJson.decode("""{"items":[{
            "id":"quote","title":"Title quote","author":"Creator \"A\"","category":"wrc",
            "imageUrl":"https://cdn.example/quote.webp","thumbUrl":"https://cdn.example/thumb.webp",
            "downloadUrl":"https://cdn.example/full.jpg"
        }]}""").items
        assertEquals(original, WallpaperJson.decode(WallpaperJson.encode(original)).items)
    }

    private suspend fun failureFromFetch(): IOException {
        try {
            api.fetch()
            throw AssertionError("A failed request must not become an empty or partial catalog")
        } catch (failure: IOException) {
            return failure
        }
    }

    private fun item(id: String, extra: String = "") =
        """{"id":"$id","title":"Title $id","author":"GDGoC","category":"wrc","imageUrl":"https://cdn.example/$id.webp"$extra}"""
}
