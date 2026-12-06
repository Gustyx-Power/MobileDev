package com.gdgocwidyatama.sukiwalls.ui.screens.preview

import android.app.WallpaperManager
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.ui.restoreWallpaperState
import com.gdgocwidyatama.sukiwalls.ui.wallpaperSavedState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext

internal enum class WallpaperTarget(val flag: Int) {
    HOME(WallpaperManager.FLAG_SYSTEM),
    LOCK(WallpaperManager.FLAG_LOCK),
    BOTH(WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK),
}

internal enum class WallpaperApplyStatus { READY, APPLYING, SUCCESS, ERROR }
internal enum class WallpaperApplyStage { PREPARING, INSTALLING }

/** The application page captures one image; only explicit confirmation crosses the system boundary. */
@Stable
internal class WallpaperApplyController {
    var wallpaper by mutableStateOf<Wallpaper?>(null)
        private set
    var selectedTarget by mutableStateOf<WallpaperTarget?>(WallpaperTarget.BOTH)
        private set
    var status by mutableStateOf(WallpaperApplyStatus.READY)
        private set
    var stage by mutableStateOf(WallpaperApplyStage.PREPARING)
        private set

    val isVisible: Boolean get() = wallpaper != null
    val isApplying: Boolean get() = status == WallpaperApplyStatus.APPLYING

    fun open(wallpaper: Wallpaper) {
        if (isApplying) return
        this.wallpaper = wallpaper
        status = WallpaperApplyStatus.READY
        stage = WallpaperApplyStage.PREPARING
    }

    fun selectTarget(target: WallpaperTarget?) {
        if (isApplying || status == WallpaperApplyStatus.SUCCESS) return
        selectedTarget = target
        status = WallpaperApplyStatus.READY
    }

    fun dismiss() {
        if (isApplying) return
        wallpaper = null
        status = WallpaperApplyStatus.READY
        stage = WallpaperApplyStage.PREPARING
    }

    fun markInstalling() {
        if (isApplying) stage = WallpaperApplyStage.INSTALLING
    }

    fun returnToSelection() {
        if (status == WallpaperApplyStatus.ERROR) {
            status = WallpaperApplyStatus.READY
            stage = WallpaperApplyStage.PREPARING
        }
    }

    /** Clear the saved result before emitting navigation, including after recreation. */
    fun consumeSuccess(): Boolean {
        if (status != WallpaperApplyStatus.SUCCESS) return false
        dismiss()
        return true
    }

    suspend fun confirm(apply: suspend (Wallpaper, WallpaperTarget) -> Unit) {
        val image = wallpaper ?: return
        if (isApplying || status == WallpaperApplyStatus.SUCCESS) return
        coroutineContext.ensureActive()
        val target = selectedTarget ?: return
        stage = WallpaperApplyStage.PREPARING
        status = WallpaperApplyStatus.APPLYING
        try {
            apply(image, target)
            coroutineContext.ensureActive()
            status = WallpaperApplyStatus.SUCCESS
        } catch (cancelled: CancellationException) {
            status = WallpaperApplyStatus.READY
            throw cancelled
        } catch (_: Exception) {
            status = WallpaperApplyStatus.ERROR
        }
    }

    companion object {
        val Saver = listSaver<WallpaperApplyController, Any>(
            save = { controller ->
                listOf(controller.selectedTarget?.name ?: "NONE", controller.status.name) +
                    controller.wallpaper?.let(::wallpaperSavedState).orEmpty()
            },
            restore = { saved ->
                WallpaperApplyController().apply {
                    selectedTarget = (saved[0] as String).takeUnless { it == "NONE" }?.let(WallpaperTarget::valueOf)
                    if (saved.size > 2) {
                        wallpaper = restoreWallpaperState(saved.drop(2))
                        // Recreation never replays a system side effect automatically.
                        status = WallpaperApplyStatus.valueOf(saved[1] as String)
                            .takeUnless { it == WallpaperApplyStatus.APPLYING }
                            ?: WallpaperApplyStatus.READY
                    }
                }
            },
        )
    }
}
