package com.gdgocwidyatama.sukiwalls.data.repository

import com.gdgocwidyatama.sukiwalls.data.cache.WallpaperCatalogCache
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.data.remote.WallpaperHttpException
import com.gdgocwidyatama.sukiwalls.data.remote.WallpaperPayloadException
import com.gdgocwidyatama.sukiwalls.data.remote.WallpaperRemoteSource
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OfflineFirstWallpaperRepositoryTest {
    private val bundled = listOf(wallpaper("local"), wallpaper("duplicate", "Old title"))

    @Test fun `refresh puts API first deduplicates IDs and preserves existing entries`() = runTest {
        val cache = FakeCache()
        val repository = OfflineFirstWallpaperRepository(
            FakeRemote { listOf(wallpaper("remote"), wallpaper("duplicate", "New title"), wallpaper("remote")) },
            cache, bundled, StandardTestDispatcher(testScheduler),
        )
        repository.refresh()

        with(repository.state.value) {
            assertEquals(listOf("remote", "duplicate", "local"), wallpapers.map { it.id })
            assertEquals("New title", wallpapers[1].title)
            assertEquals(2, remoteCount)
            assertFalse(isRefreshing)
            assertFalse(isCached)
            assertNull(error)
        }
        assertEquals(listOf("remote", "duplicate"), cache.items!!.map { it.id })
    }

    @Test fun `fresh offline repository loads the last successful catalog from cache`() = runTest {
        val cache = FakeCache()
        val dispatcher = StandardTestDispatcher(testScheduler)
        OfflineFirstWallpaperRepository(FakeRemote { listOf(wallpaper("remote")) }, cache, bundled, dispatcher).refresh()
        val offline = OfflineFirstWallpaperRepository(FakeRemote { throw IOException("offline") }, cache, bundled, dispatcher)
        offline.refresh()

        assertEquals(listOf("remote", "local", "duplicate"), offline.state.value.wallpapers.map { it.id })
        assertEquals(1, offline.state.value.remoteCount)
        assertTrue(offline.state.value.isCached)
        assertEquals(CatalogError.CONNECTION, offline.state.value.error)
        assertFalse(offline.state.value.isRefreshing)
    }

    @Test fun `cached catalog is visible while network refresh is still pending`() = runTest {
        val pending = CompletableDeferred<List<Wallpaper>>()
        val repository = OfflineFirstWallpaperRepository(
            FakeRemote { pending.await() }, FakeCache(listOf(wallpaper("cached"))), bundled, StandardTestDispatcher(testScheduler),
        )
        val job = launch { repository.refresh() }
        runCurrent()
        assertEquals(listOf("cached", "local", "duplicate"), repository.state.value.wallpapers.map { it.id })
        assertTrue(repository.state.value.isRefreshing)
        assertTrue(repository.state.value.isCached)
        pending.complete(listOf(wallpaper("fresh")))
        job.join()
        assertEquals("fresh", repository.state.value.wallpapers.first().id)
        assertFalse(repository.state.value.isCached)
    }

    @Test fun `failed refresh keeps the last catalog and a retry replaces its API portion`() = runTest {
        var result: suspend () -> List<Wallpaper> = { listOf(wallpaper("old")) }
        val repository = OfflineFirstWallpaperRepository(FakeRemote { result() }, FakeCache(), bundled, StandardTestDispatcher(testScheduler))
        repository.refresh()
        result = { throw WallpaperHttpException(503) }
        repository.refresh()
        assertEquals(listOf("old", "local", "duplicate"), repository.state.value.wallpapers.map { it.id })
        assertEquals(CatalogError.SERVER, repository.state.value.error)
        result = { listOf(wallpaper("new")) }
        repository.refresh()
        assertEquals(listOf("new", "local", "duplicate"), repository.state.value.wallpapers.map { it.id })
        assertNull(repository.state.value.error)
    }

    @Test fun `valid empty API response clears only remote entries including persisted ones`() = runTest {
        val cache = FakeCache(listOf(wallpaper("stale")))
        val repository = OfflineFirstWallpaperRepository(FakeRemote { emptyList() }, cache, bundled, StandardTestDispatcher(testScheduler))
        repository.refresh()
        assertEquals(bundled, repository.state.value.wallpapers)
        assertEquals(0, repository.state.value.remoteCount)
        assertEquals(emptyList<Wallpaper>(), cache.items)
        assertNull(repository.state.value.error)
    }

    @Test fun `corrupt cache does not block fresh data or destroy the initial catalog`() = runTest {
        val cache = FakeCache().apply { readFailure = IOException("corrupt cache") }
        val remote = FakeRemote { throw WallpaperPayloadException("bad envelope") }
        val repository = OfflineFirstWallpaperRepository(remote, cache, bundled, StandardTestDispatcher(testScheduler))
        repository.refresh()
        assertEquals(bundled, repository.state.value.wallpapers)
        assertEquals(CatalogError.INVALID_DATA, repository.state.value.error)
        remote.response = { listOf(wallpaper("fresh")) }
        repository.refresh()
        assertEquals("fresh", repository.state.value.wallpapers.first().id)
        assertNull(repository.state.value.error)
    }

    @Test fun `cache write failure still publishes fresh data and reports persistence failure`() = runTest {
        val cache = FakeCache(listOf(wallpaper("old"))).apply { writeFailure = IOException("disk full") }
        val repository = OfflineFirstWallpaperRepository(FakeRemote { listOf(wallpaper("new")) }, cache, bundled, StandardTestDispatcher(testScheduler))
        repository.refresh()
        assertEquals("new", repository.state.value.wallpapers.first().id)
        assertEquals(CatalogError.STORAGE, repository.state.value.error)
        assertFalse(repository.state.value.isRefreshing)
        assertFalse(repository.state.value.isCached)
        assertEquals("old", cache.items!!.single().id)
    }

    @Test fun `cancellation propagates resets loading and allows another refresh`() = runTest {
        val remote = FakeRemote { awaitCancellation() }
        val cache = FakeCache(listOf(wallpaper("cached")))
        val repository = OfflineFirstWallpaperRepository(remote, cache, bundled, StandardTestDispatcher(testScheduler))
        val job = launch { repository.refresh() }
        runCurrent()
        assertTrue(repository.state.value.isRefreshing)
        job.cancelAndJoin()
        assertTrue(job.isCancelled)
        assertFalse(repository.state.value.isRefreshing)
        assertNull(repository.state.value.error)
        assertEquals("cached", repository.state.value.wallpapers.first().id)
        remote.response = { listOf(wallpaper("retry")) }
        repository.refresh()
        assertEquals("retry", repository.state.value.wallpapers.first().id)
    }

    @Test fun `overlapping refreshes perform only one network call`() = runTest {
        val result = CompletableDeferred<List<Wallpaper>>()
        val remote = FakeRemote { result.await() }
        val repository = OfflineFirstWallpaperRepository(remote, FakeCache(), bundled, StandardTestDispatcher(testScheduler))
        val first = launch { repository.refresh() }
        runCurrent()
        val second = launch { repository.refresh() }
        runCurrent()
        assertEquals(1, remote.calls)
        result.complete(listOf(wallpaper("one")))
        first.join()
        second.join()
        assertEquals(1, remote.calls)
        assertFalse(repository.state.value.isRefreshing)
    }

    @Test fun `replacement refresh survives cancellation while the old owner is still cleaning up`() = runTest {
        val cleanup = CompletableDeferred<Unit>()
        val remote = FakeRemote {
            try {
                awaitCancellation()
            } finally {
                withContext(NonCancellable) { cleanup.await() }
            }
        }
        val repository = OfflineFirstWallpaperRepository(remote, FakeCache(), bundled, StandardTestDispatcher(testScheduler))
        val oldOwner = launch { repository.refresh() }
        runCurrent()
        oldOwner.cancel()
        runCurrent()
        remote.response = { listOf(wallpaper("replacement")) }

        val replacement = launch { repository.refresh() }
        runCurrent()
        cleanup.complete(Unit)
        oldOwner.join()
        replacement.join()

        assertEquals(2, remote.calls)
        assertEquals("replacement", repository.state.value.wallpapers.first().id)
        assertFalse(repository.state.value.isRefreshing)
        assertNull(repository.state.value.error)
    }

    private class FakeRemote(var response: suspend () -> List<Wallpaper>) : WallpaperRemoteSource {
        var calls = 0
        override suspend fun fetch(): List<Wallpaper> { calls++; return response() }
    }

    private class FakeCache(var items: List<Wallpaper>? = null) : WallpaperCatalogCache {
        var readFailure: IOException? = null
        var writeFailure: IOException? = null
        override fun read(): List<Wallpaper>? { readFailure?.let { throw it }; return items }
        override fun write(items: List<Wallpaper>) { writeFailure?.let { throw it }; this.items = items }
    }

    private fun wallpaper(id: String, title: String = id) = Wallpaper(id, title, "Creator", "wrc", "https://cdn.example/$id.webp")
}
