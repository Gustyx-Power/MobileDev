package com.gdgocwidyatama.sukiwalls.ui.screens.preview

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import com.gdgocwidyatama.sukiwalls.data.gallery.OriginalImageUnavailable
import com.gdgocwidyatama.sukiwalls.data.gallery.SavedWallpaper
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.ui.restoreWallpaperState
import com.gdgocwidyatama.sukiwalls.ui.wallpaperSavedState
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive

internal enum class WallpaperSaveStatus { READY, PERMISSION, SAVING, SUCCESS, ERROR }
internal enum class WallpaperSaveFailure { STORAGE, PERMISSION, PERMISSION_SETTINGS, SOURCE, INTERRUPTED }

@Stable
internal class WallpaperSaveController {
    var wallpaper by mutableStateOf<Wallpaper?>(null)
        private set
    var status by mutableStateOf(WallpaperSaveStatus.READY)
        private set
    var failure by mutableStateOf(WallpaperSaveFailure.STORAGE)
        private set
    var saved by mutableStateOf<SavedWallpaper?>(null)
        private set
    val isBusy: Boolean get() = status == WallpaperSaveStatus.SAVING || status == WallpaperSaveStatus.PERMISSION

    fun request(wallpaper: Wallpaper, needsPermission: Boolean): Boolean {
        if (isBusy || (status == WallpaperSaveStatus.SUCCESS && this.wallpaper == wallpaper)) return false
        this.wallpaper = wallpaper
        saved = null
        status = if (needsPermission) WallpaperSaveStatus.PERMISSION else WallpaperSaveStatus.READY
        return true
    }

    fun permissionResult(granted: Boolean, canAskAgain: Boolean = true): Boolean {
        if (status != WallpaperSaveStatus.PERMISSION) return false
        status = if (granted) WallpaperSaveStatus.READY else WallpaperSaveStatus.ERROR
        if (!granted) failure = if (canAskAgain) WallpaperSaveFailure.PERMISSION else WallpaperSaveFailure.PERMISSION_SETTINGS
        return granted
    }

    suspend fun save(export: suspend (Wallpaper) -> SavedWallpaper) {
        val captured = wallpaper ?: return
        if (status != WallpaperSaveStatus.READY && status != WallpaperSaveStatus.ERROR) return
        if (status == WallpaperSaveStatus.ERROR &&
            (failure == WallpaperSaveFailure.PERMISSION || failure == WallpaperSaveFailure.PERMISSION_SETTINGS)) return
        coroutineContext.ensureActive()
        status = WallpaperSaveStatus.SAVING
        try {
            saved = export(captured)
            status = WallpaperSaveStatus.SUCCESS
        } catch (cancelled: CancellationException) {
            failure = WallpaperSaveFailure.INTERRUPTED
            status = WallpaperSaveStatus.ERROR
            throw cancelled
        } catch (error: Exception) {
            failure = if (error is OriginalImageUnavailable) WallpaperSaveFailure.SOURCE else WallpaperSaveFailure.STORAGE
            status = WallpaperSaveStatus.ERROR
        }
    }

    companion object {
        val Saver = listSaver<WallpaperSaveController, Any>(
            save = { controller ->
                listOf(controller.status.name, controller.failure.name, controller.saved?.uri.orEmpty(), controller.saved?.mimeType.orEmpty()) +
                    controller.wallpaper?.let(::wallpaperSavedState).orEmpty()
            },
            restore = { state ->
                WallpaperSaveController().apply {
                    status = WallpaperSaveStatus.valueOf(state[0] as String)
                    failure = WallpaperSaveFailure.valueOf(state[1] as String)
                    if (state.size > 4) wallpaper = restoreWallpaperState(state.drop(4))
                    val uri = state[2] as String
                    if (uri.isNotBlank()) saved = SavedWallpaper(uri, state[3] as String)
                    if (status == WallpaperSaveStatus.SAVING) {
                        status = WallpaperSaveStatus.ERROR
                        failure = WallpaperSaveFailure.INTERRUPTED
                    }
                }
            },
        )
    }
}
