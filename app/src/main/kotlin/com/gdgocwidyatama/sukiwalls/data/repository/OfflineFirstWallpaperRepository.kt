package com.gdgocwidyatama.sukiwalls.data.repository

import com.gdgocwidyatama.sukiwalls.data.cache.WallpaperCatalogCache
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.data.remote.WallpaperHttpException
import com.gdgocwidyatama.sukiwalls.data.remote.WallpaperPayloadException
import com.gdgocwidyatama.sukiwalls.data.remote.WallpaperRemoteSource
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

enum class CatalogError { CONNECTION, SERVER, INVALID_DATA, STORAGE }

data class WallpaperCatalogState(
    val wallpapers: List<Wallpaper> = emptyList(),
    val isRefreshing: Boolean = false,
    val remoteCount: Int = 0,
    val isCached: Boolean = false,
    val error: CatalogError? = null,
)

class OfflineFirstWallpaperRepository(
    private val remote: WallpaperRemoteSource,
    private val cache: WallpaperCatalogCache,
    private val initialWallpapers: List<Wallpaper>,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val refreshMutex = Mutex()
    @Volatile private var completedRefreshes = 0L
    private var hasReadCache = false
    private var hasRemoteCatalog = false
    private val mutableState = MutableStateFlow(WallpaperCatalogState(wallpapers = initialWallpapers.distinctBy { it.id }))
    val state: StateFlow<WallpaperCatalogState> = mutableState.asStateFlow()

    suspend fun refresh() {
        val completedAtRequest = completedRefreshes
        refreshMutex.withLock {
            // Coalesce callers after a completed attempt, but replace a cancelled owner.
            if (completedRefreshes != completedAtRequest) return
            refreshCatalog()
            completedRefreshes++
        }
    }

    private suspend fun refreshCatalog() {
        mutableState.update { it.copy(isRefreshing = true, error = null) }
        try {
            withContext(ioDispatcher) {
                if (!hasReadCache) {
                    val stored = try { cache.read() } catch (_: IOException) { null }
                    ensureActive()
                    hasReadCache = true
                    if (stored != null) {
                        hasRemoteCatalog = true
                        publish(stored, isCached = true)
                    }
                }
                val fresh = remote.fetch().distinctBy { it.id }
                ensureActive()
                hasRemoteCatalog = true
                publish(fresh, isCached = false)
                try {
                    cache.write(fresh)
                } catch (_: IOException) {
                    mutableState.update { it.copy(error = CatalogError.STORAGE) }
                }
            }
        } catch (failure: IOException) {
            val error = when (failure) {
                is WallpaperHttpException -> CatalogError.SERVER
                is WallpaperPayloadException -> CatalogError.INVALID_DATA
                else -> CatalogError.CONNECTION
            }
            mutableState.update { it.copy(error = error, isCached = hasRemoteCatalog) }
        } finally {
            mutableState.update { it.copy(isRefreshing = false) }
        }
    }

    private fun publish(remote: List<Wallpaper>, isCached: Boolean) {
        mutableState.update { it.copy(
            wallpapers = (remote + initialWallpapers).distinctBy { wallpaper -> wallpaper.id },
            remoteCount = remote.distinctBy { wallpaper -> wallpaper.id }.size,
            isCached = isCached,
            error = null,
        ) }
    }
}
